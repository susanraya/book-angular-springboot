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
 * Integration tests for US-013: toggle a book between read and not-read, covering AC-029 (toggling
 * a not-read book marks it read and the shelf list reflects it) and AC-030 (toggling a read book
 * marks it not-read and the shelf list reflects it).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us013ToggleReadStatusIT {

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

  private String bookReadJson(String title, String author, boolean read) {
    return String.format("{\"title\":\"%s\",\"author\":\"%s\",\"read\":%s}", title, author, read);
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
  void testTc061ToggleAnOwnedNotReadBookToRead() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fantasy");
    String bookId = createBook(token, shelfId, "Dune", "Frank Herbert");

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookReadJson("Dune", "Frank Herbert", true)))
            .andExpect(status().isOk())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString();
    assertThat(patchBody).contains("\"read\":true");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("\"read\":true");
  }

  @Test
  void testTc062CannotToggleABookOwnedByAnotherUser() throws Exception {
    String bobEmail = "bob" + UUID.randomUUID() + "@example.com";
    String bobPw = UUID.randomUUID().toString() + "Aa1!";
    String bobToken = signUpAndSignIn(bobEmail, bobPw);
    String bobShelfId = createShelf(bobToken, "Classics");
    String bookId = createBook(bobToken, bobShelfId, "1984", "George Orwell");

    String aliceEmail = "alice" + UUID.randomUUID() + "@example.com";
    String alicePw = UUID.randomUUID().toString() + "Aa1!";
    String aliceToken = signUpAndSignIn(aliceEmail, alicePw);

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("1984", "George Orwell", true)))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + bobShelfId + "/books")
                    .header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("\"read\":false");
  }

  @Test
  void testTc064CannotToggleABookThatDoesNotExist() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fantasy");
    String missingBookId = "book-013-missing-" + UUID.randomUUID();

    mockMvc
        .perform(
            patch("/books/" + missingBookId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("Unknown Title", "Unknown Author", true)))
        .andExpect(status().isNotFound());

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).doesNotContain(missingBookId);
  }

  @Test
  void testTc065ToggleAnOwnedReadBookBackToNotRead() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fantasy");
    String bookId = createBook(token, shelfId, "Dune Messiah", "Frank Herbert");

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("Dune Messiah", "Frank Herbert", true)))
        .andExpect(status().isOk());

    MvcResult patchResult =
        mockMvc
            .perform(
                patch("/books/" + bookId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookReadJson("Dune Messiah", "Frank Herbert", false)))
            .andExpect(status().isOk())
            .andReturn();
    String patchBody = patchResult.getResponse().getContentAsString();
    assertThat(patchBody).contains("\"read\":false");

    MvcResult listResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String listBody = listResult.getResponse().getContentAsString();
    assertThat(listBody).contains(bookId);
    assertThat(listBody).contains("\"read\":false");
  }

  @Test
  void testTc067ShelfListReflectsEachIntermediateStateAcrossRepeatedToggles() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(email, pw);
    String shelfId = createShelf(token, "Fantasy");
    String bookId = createBook(token, shelfId, "Children of Dune", "Frank Herbert");

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("Children of Dune", "Frank Herbert", true)))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("Children of Dune", "Frank Herbert", false)))
        .andExpect(status().isOk());

    MvcResult firstListResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String firstListBody = firstListResult.getResponse().getContentAsString();
    assertThat(firstListBody).contains(bookId);
    assertThat(firstListBody).contains("\"read\":false");

    mockMvc
        .perform(
            patch("/books/" + bookId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookReadJson("Children of Dune", "Frank Herbert", true)))
        .andExpect(status().isOk());

    MvcResult secondListResult =
        mockMvc
            .perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String secondListBody = secondListResult.getResponse().getContentAsString();
    assertThat(secondListBody).contains(bookId);
    assertThat(secondListBody).contains("\"read\":true");
  }
}
