package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
 * Integration tests for US-016: book isolation between users, covering AC-034 (a book or shelf
 * belonging to another user appears as 'not found' and cannot be viewed, edited, toggled, renamed
 * or deleted).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us016BookIsolationIT {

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

  private String bookReadJson(boolean read) {
    return String.format("{\"read\":%s}", read);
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
  void testTc079EditingAnotherUsersBookReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    String bookId = createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + bobToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson("Dune Messiah", "F. Herbert")))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Dune");
    assertThat(listBody).contains("Frank Herbert");
    assertThat(listBody).doesNotContain("Dune Messiah");
    assertThat(listBody).doesNotContain("F. Herbert");
    assertThat(listBody).contains("\"read\":false");
  }

  @Test
  void testTc080TogglingReadStatusOnAnotherUsersBookReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    String bookId = createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + bobToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson(true)))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("\"read\":false");
  }

  @Test
  void testTc081DeletingAnotherUsersBookReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    String bookId = createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    mockMvc
        .perform(delete("/books/" + bookId).header("Authorization", "Bearer " + bobToken))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Dune");
    assertThat(listBody).contains("Frank Herbert");
  }

  @Test
  void testTc082ViewingAnotherUsersBookOrShelfReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    MvcResult result =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isNotFound())
            .andReturn();
    String body = result.getResponse().getContentAsString();
    assertThat(body).doesNotContain("Dune");
    assertThat(body).doesNotContain("Frank Herbert");
  }

  @Test
  void testTc084RenamingAnotherUsersShelfReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    String bookId = createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    mockMvc
        .perform(
            patch("/shelves/" + shelfId)
                .header("Authorization", "Bearer " + bobToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(shelfJson("Classics")))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains("Fiction");
    assertThat(listBody).doesNotContain("Classics");

    MvcResult booksResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String booksBody = booksResult.getResponse().getContentAsString();
    assertThat(booksBody).contains(bookId);
    assertThat(booksBody).contains("Dune");
    assertThat(booksBody).contains("Frank Herbert");
  }

  @Test
  void testTc085DeletingAnotherUsersShelfReturnsNotFound() throws Exception {
    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);
    String shelfId = createShelf(aliceToken, "Fiction");
    String bookId = createBook(aliceToken, shelfId, "Dune", "Frank Herbert");

    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);

    mockMvc
        .perform(delete("/shelves/" + shelfId).header("Authorization", "Bearer " + bobToken))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("Dune");
    assertThat(listBody).contains("Frank Herbert");
  }
}
