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
 * Integration tests for US-006: create a shelf, covering AC-012 (a uniquely named shelf is created
 * and appears in the owner's list), AC-013 (a duplicate name for the same user is rejected as
 * taken), AC-014 (an empty or over-long name is rejected with a validation message) and AC-015
 * (uniqueness applies only within a user's own shelves).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us006CreateShelfIT {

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

  @Test
  void testTc051CreateShelfWithUniqueNameSucceeds() throws Exception {
    String email = "susan" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);

    MvcResult createResult =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("To Read")))
            .andExpect(status().isCreated())
            .andReturn();
    String createBody = createResult.getResponse().getContentAsString();
    assertThat(createBody).contains("To Read");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("To Read");
  }

  @Test
  void testTc053CreatingADuplicateShelfNameFails() throws Exception {
    String email = "susan" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);

    mockMvc
        .perform(
            post("/shelves")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("To Read")))
        .andExpect(status().isCreated());

    MvcResult secondResult =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("To Read")))
            .andExpect(status().isConflict())
            .andReturn();
    String body = secondResult.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("taken");
  }

  @Test
  void testTc055CreatingAShelfWithEmptyNameFails() throws Exception {
    String email = "susan" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);

    MvcResult result =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("")))
            .andExpect(status().isBadRequest())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("name");
    assertThat(body).contains("100");
  }

  @Test
  void testTc056CreatingAShelfWithNameOver100CharactersFails() throws Exception {
    String email = "susan" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String longName = "A".repeat(101);

    MvcResult result =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson(longName)))
            .andExpect(status().isBadRequest())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("100");
  }

  @Test
  void testTc059CreatingAShelfNamedToReadSucceedsEvenThoughAnotherUserOwnsOne() throws Exception {
    String mariaEmail = "maria" + UUID.randomUUID() + "@example.com";
    String mariaPw = UUID.randomUUID().toString() + "Aa1!";
    String mariaToken = signUpAndSignIn(mariaEmail, mariaPw);

    mockMvc
        .perform(
            post("/shelves")
                .header("Authorization", "Bearer " + mariaToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("To Read")))
        .andExpect(status().isCreated());

    String susanEmail = "susan" + UUID.randomUUID() + "@example.com";
    String susanPw = UUID.randomUUID().toString() + "Aa1!";
    String susanToken = signUpAndSignIn(susanEmail, susanPw);

    MvcResult createResult =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + susanToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("To Read")))
            .andExpect(status().isCreated())
            .andReturn();
    String createBody = createResult.getResponse().getContentAsString();
    assertThat(createBody).contains("To Read");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + susanToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("To Read");
  }
}
