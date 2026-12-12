package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Integration tests for US-007: view my shelves, covering AC-016 (only the signed-in user's own
 * shelves are returned, never another user's) and AC-017 (a user who owns no shelves gets an empty
 * list).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us007ViewMyShelvesIT {

  @Autowired private MockMvc mockMvc;

  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");

  private String credentialsJson(String email, String pw) {
    return String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, pw);
  }

  private String shelfJson(String name) {
    return String.format("{\"name\":\"%s\"}", name);
  }

  private String firstStringValue(String json) {
    Matcher matcher = FIRST_STRING_VALUE.matcher(json);
    return matcher.find() ? matcher.group(1) : "";
  }

  private String signUpAndSignIn(String email, String pw) throws Exception {
    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, pw)))
        .andExpect(status().is2xxSuccessful());

    MvcResult signInResult =
        mockMvc
            .perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String token = firstStringValue(signInResult.getResponse().getContentAsString());
    assertThat(token).isNotBlank();
    return token;
  }

  private void createShelf(String token, String name) throws Exception {
    mockMvc
        .perform(
            post("/shelves")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson(name)))
        .andExpect(status().isCreated());
  }

  @Test
  void testTc007ListReturnsOnlyTheSignedInUsersOwnShelves() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    createShelf(aliceToken, "Fiction");
    createShelf(aliceToken, "Sci-Fi");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);
    createShelf(bobToken, "History");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String body = listResult.getResponse().getContentAsString();
    assertThat(body).contains("Fiction");
    assertThat(body).contains("Sci-Fi");
    assertThat(body).doesNotContain("History");
  }

  @Test
  void testTc008ListingShelvesWithoutAValidSessionIsRejected() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    createShelf(aliceToken, "Fiction");
    createShelf(aliceToken, "Sci-Fi");

    MvcResult result =
        mockMvc.perform(get("/shelves")).andExpect(status().isUnauthorized()).andReturn();
    String body = result.getResponse().getContentAsString();
    assertThat(body).doesNotContain("Fiction");
    assertThat(body).doesNotContain("Sci-Fi");
    assertThat(body).doesNotContain("\"name\"");
  }

  @Test
  void testTc010ListingShelvesForAUserWithNoneReturnsAnEmptyList() throws Exception {
    String carolEmail = "carol" + UUID.randomUUID() + "@example.com";
    String carolPw = UUID.randomUUID().toString() + "Aa1!";
    String carolToken = signUpAndSignIn(carolEmail, carolPw);

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + carolToken))
            .andExpect(status().isOk())
            .andReturn();
    String body = listResult.getResponse().getContentAsString();
    assertThat(body).doesNotContain("\"name\"");
    assertThat(body.replaceAll("\\s", "")).matches("\\[\\]|\\{\"[a-zA-Z]+\":\\[\\]\\}");
  }
}
