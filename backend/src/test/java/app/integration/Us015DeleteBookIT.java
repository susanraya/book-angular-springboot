package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
 * Integration tests for US-015: delete a book from a shelf, covering AC-033 (deleting an owned book
 * permanently removes it from the shelf with no trash or undo, and it no longer appears in the
 * list).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us015DeleteBookIT {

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
  void testTc075DeleteAnOwnedBook() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "To Read");
    String bookId = createBook(token, shelfId, "The Hobbit", "J.R.R. Tolkien");

    mockMvc
        .perform(delete("/books/" + bookId).header("Authorization", "Bearer " + token))
        .andExpect(status().is2xxSuccessful());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).doesNotContain("The Hobbit");
    assertThat(listBody).doesNotContain(bookId);
  }

  @Test
  void testTc076CannotDeleteAnotherUsersBook() throws Exception {
    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);
    String shelfId = createShelf(bobToken, "Classics");
    String bookId = createBook(bobToken, shelfId, "1984", "George Orwell");

    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);

    mockMvc
        .perform(delete("/books/" + bookId).header("Authorization", "Bearer " + aliceToken))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("1984");
  }

  @Test
  void testTc077DeleteABookThatNoLongerExists() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Favorites");
    String bookId = createBook(token, shelfId, "Dune", "Frank Herbert");

    mockMvc
        .perform(delete("/books/" + bookId).header("Authorization", "Bearer " + token))
        .andExpect(status().is2xxSuccessful());

    mockMvc
        .perform(delete("/books/" + bookId).header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }
}
