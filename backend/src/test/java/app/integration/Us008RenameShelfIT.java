package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
 * Integration tests for US-008: rename a shelf, covering AC-018 (renaming to an unused valid name
 * updates the shelf and is shown in the owner's shelf list), AC-019 (renaming to the exact name of
 * another owned shelf is rejected as taken) and AC-020 (an empty or over-long name is rejected with
 * a validation message).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us008RenameShelfIT {

  @Autowired private MockMvc mockMvc;

  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");
  private static final Pattern ID_VALUE = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]*)\"");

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

  private String createShelf(String token, String name) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/shelves")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson(name)))
            .andExpect(status().isCreated())
            .andReturn();
    String body = result.getResponse().getContentAsString();
    Matcher matcher = ID_VALUE.matcher(body);
    assertThat(matcher.find()).isTrue();
    return matcher.group(1);
  }

  @Test
  void testTc024RenameOwnedShelfToAnUnusedValidNameSucceeds() throws Exception {
    String email = "nora" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fiction");

    MvcResult renameResult =
        mockMvc
            .perform(
                patch("/shelves/" + shelfId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("Classic Novels")))
            .andExpect(status().isOk())
            .andReturn();
    String renameBody = renameResult.getResponse().getContentAsString();
    assertThat(renameBody).contains("Classic Novels");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("Classic Novels");
    assertThat(listBody).contains(shelfId);
    assertThat(listBody).doesNotContain("Fiction");
  }

  @Test
  void testTc026RenameRejectedWhenShelfNotOwnedByRequester() throws Exception {
    String omarEmail = "omar" + UUID.randomUUID() + "@example.com";
    String omarPw = UUID.randomUUID().toString() + "Aa1!";
    String omarToken = signUpAndSignIn(omarEmail, omarPw);
    String shelfId = createShelf(omarToken, "Mystery");

    String noraEmail = "nora" + UUID.randomUUID() + "@example.com";
    String noraPw = UUID.randomUUID().toString() + "Aa1!";
    String noraToken = signUpAndSignIn(noraEmail, noraPw);

    mockMvc
        .perform(
            patch("/shelves/" + shelfId)
                .header("Authorization", "Bearer " + noraToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Hijacked Shelf")))
        .andExpect(status().isNotFound());

    MvcResult noraListResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + noraToken))
            .andExpect(status().isOk())
            .andReturn();
    String noraListBody = noraListResult.getResponse().getContentAsString();
    assertThat(noraListBody).doesNotContain("Hijacked Shelf");
    assertThat(noraListBody).doesNotContain(shelfId);

    MvcResult omarListResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + omarToken))
            .andExpect(status().isOk())
            .andReturn();
    String omarListBody = omarListResult.getResponse().getContentAsString();
    assertThat(omarListBody).contains("Mystery");
  }

  @Test
  void testTc027RenameRejectedWhenNewNameMatchesAnotherOwnedShelf() throws Exception {
    String email = "nora" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    createShelf(token, "Fiction");
    String sciFiId = createShelf(token, "Sci-Fi");

    MvcResult renameResult =
        mockMvc
            .perform(
                patch("/shelves/" + sciFiId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("Fiction")))
            .andExpect(status().isConflict())
            .andReturn();
    String renameBody = renameResult.getResponse().getContentAsString().toLowerCase();
    assertThat(renameBody).contains("taken");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("Sci-Fi");
  }

  @Test
  void testTc029RenameRejectedWhenNewNameIsEmpty() throws Exception {
    String email = "nora" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fiction");

    MvcResult renameResult =
        mockMvc
            .perform(
                patch("/shelves/" + shelfId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson("")))
            .andExpect(status().isBadRequest())
            .andReturn();
    String renameBody = renameResult.getResponse().getContentAsString().toLowerCase();
    assertThat(renameBody).contains("name");
    assertThat(renameBody).contains("100");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("Fiction");
  }

  @Test
  void testTc030RenameRejectedWhenNewNameExceeds100Characters() throws Exception {
    String email = "nora" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fiction");
    String longName = "x".repeat(101);

    MvcResult renameResult =
        mockMvc
            .perform(
                patch("/shelves/" + shelfId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(shelfJson(longName)))
            .andExpect(status().isBadRequest())
            .andReturn();
    String renameBody = renameResult.getResponse().getContentAsString().toLowerCase();
    assertThat(renameBody).contains("100");

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("Fiction");
  }
}
