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
 * Integration tests for US-014: edit a book's title and author, covering AC-031 (changing title
 * and/or author to non-empty values updates the book and the shelf list) and AC-032 (clearing the
 * title or the author is rejected with a validation message).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us014EditBookIT {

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

  private String bookJson(String title, String author) {
    return String.format("{\"title\":\"%s\",\"author\":\"%s\"}", title, author);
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

  private String createBook(String token, String shelfId, String title, String author)
      throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson(title, author)))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String body = result.getResponse().getContentAsString();
    Matcher matcher = ID_VALUE.matcher(body);
    assertThat(matcher.find()).isTrue();
    return matcher.group(1);
  }

  @Test
  void testTc068EditTitleAndAuthorOfAnOwnedBook() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "To Read");
    String bookId = createBook(token, shelfId, "Dune", "Frank Herbert");

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson("Dune Messiah", "Frank Herbert Jr")))
            .andExpect(status().isOk())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString();
    assertThat(patchBody).contains("Dune Messiah");
    assertThat(patchBody).contains("Frank Herbert Jr");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Dune Messiah");
    assertThat(listBody).contains("Frank Herbert Jr");
  }

  @Test
  void testTc069EditOnlyTheAuthorOfAnOwnedBook() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "To Read");
    String bookId = createBook(token, shelfId, "Foundation", "I. Asimov");

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson("Foundation", "Isaac Asimov")))
            .andExpect(status().isOk())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString();
    assertThat(patchBody).contains("Foundation");
    assertThat(patchBody).contains("Isaac Asimov");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Foundation");
    assertThat(listBody).contains("Isaac Asimov");
  }

  @Test
  void testTc071RejectEditAttemptOnABookOwnedByAnotherUser() throws Exception {
    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);
    String shelfId = createShelf(bobToken, "Classics");
    String bookId = createBook(bobToken, shelfId, "Moby Dick", "Herman Melville");

    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson("Moby Dick Revised", "H. Melville")))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Moby Dick");
    assertThat(listBody).doesNotContain("Moby Dick Revised");
    assertThat(listBody).contains("Herman Melville");
  }

  @Test
  void testTc072RejectEditWhenTitleIsCleared() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "To Read");
    String bookId = createBook(token, shelfId, "Dune", "Frank Herbert");

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson("", "Frank Herbert")))
            .andExpect(status().isBadRequest())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString().toLowerCase();
    assertThat(patchBody).contains("title");
    assertThat(patchBody).contains("author");
    assertThat(patchBody).contains("required");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Dune");
    assertThat(listBody).contains("Frank Herbert");
  }

  @Test
  void testTc073RejectEditWhenAuthorIsCleared() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "To Read");
    String bookId = createBook(token, shelfId, "Foundation", "Isaac Asimov");

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson("Foundation", "")))
            .andExpect(status().isBadRequest())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString().toLowerCase();
    assertThat(patchBody).contains("title");
    assertThat(patchBody).contains("author");
    assertThat(patchBody).contains("required");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Foundation");
    assertThat(listBody).contains("Isaac Asimov");
  }
}
