package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Integration tests for US-017: configure the per-shelf book limit, covering AC-035 (with no
 * MAX_BOOKS_PER_SHELF value explicitly configured, the per-shelf book limit defaults to 50 and
 * applies to all users) and AC-036 (with MAX_BOOKS_PER_SHELF configured to a non-default value,
 * every user's shelf enforces that configured limit and shows 'shelf is full' once reached).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us017MaxBooksPerShelfIT {

  @Autowired private MockMvc mockMvc;

  private static final Pattern ID_MATCH = Pattern.compile("\"id\"");
  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");
  private static final Pattern ID_VALUE = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]*)\"");

  private static String credentialsJson(String email, String pw) {
    return String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, pw);
  }

  private static String shelfJson(String name) {
    return String.format("{\"name\":\"%s\"}", name);
  }

  private static String bookJson(String title, String author) {
    return String.format("{\"title\":\"%s\",\"author\":\"%s\"}", title, author);
  }

  private static String firstStringValue(String json) {
    Matcher matcher = FIRST_STRING_VALUE.matcher(json);
    return matcher.find() ? matcher.group(1) : "";
  }

  private static long countBooks(String json) {
    return ID_MATCH.matcher(json).results().count();
  }

  private static String signUpAndSignIn(MockMvc mvc, String email, String pw) throws Exception {
    mvc.perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, pw)))
        .andExpect(status().is2xxSuccessful());

    MvcResult signInResult =
        mvc.perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String token = firstStringValue(signInResult.getResponse().getContentAsString());
    assertThat(token).isNotBlank();
    return token;
  }

  private static String createShelf(MockMvc mvc, String token, String name) throws Exception {
    MvcResult result =
        mvc.perform(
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

  private static void createBookExpectCreated(
      MockMvc mvc, String token, String shelfId, String title, String author) throws Exception {
    mvc.perform(
            post("/shelves/" + shelfId + "/books")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson(title, author)))
        .andExpect(status().isCreated());
  }

  private static String listBooksJson(MockMvc mvc, String token, String shelfId) throws Exception {
    MvcResult result =
        mvc.perform(
                get("/shelves/" + shelfId + "/books").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    return result.getResponse().getContentAsString();
  }

  /**
   * Covers AC-035: with no MAX_BOOKS_PER_SHELF value explicitly configured, the per-shelf book
   * limit defaults to 50 and applies to all users. Runs in the default application context, where
   * no override is set, so the default of 50 is in effect.
   */
  @Test
  void testTc087DefaultPerShelfLimitOf50IsEnforcedWhenNoConfigIsSet() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";
    String token = signUpAndSignIn(mockMvc, email, pw);
    String shelfId = createShelf(mockMvc, token, "Default Shelf");

    for (int i = 1; i <= 49; i++) {
      createBookExpectCreated(mockMvc, token, shelfId, "Book " + i, "Author " + i);
    }

    String listJson = listBooksJson(mockMvc, token, shelfId);
    assertThat(countBooks(listJson)).isEqualTo(49);

    mockMvc
        .perform(
            post("/shelves/" + shelfId + "/books")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson("Book 50", "Author 50")))
        .andExpect(status().isCreated());

    String fullListJson = listBooksJson(mockMvc, token, shelfId);
    assertThat(countBooks(fullListJson)).isEqualTo(50);

    MvcResult rejectedResult =
        mockMvc
            .perform(
                post("/shelves/" + shelfId + "/books")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(bookJson("Book 51", "Author 51")))
            .andExpect(status().isConflict())
            .andReturn();
    String rejectedBody = rejectedResult.getResponse().getContentAsString().toLowerCase();
    assertThat(rejectedBody).contains("full");

    String finalListJson = listBooksJson(mockMvc, token, shelfId);
    assertThat(countBooks(finalListJson)).isEqualTo(50);
    assertThat(finalListJson).doesNotContain("Book 51");
  }

  /**
   * Covers AC-036: with MAX_BOOKS_PER_SHELF configured to 3, every user's shelf enforces that
   * configured limit and shows 'shelf is full' once reached. Runs in its own application context,
   * started with MAX_BOOKS_PER_SHELF overridden to 3, so the test can prove the configured value
   * (rather than the default) is what every shelf enforces.
   */
  @Nested
  @SpringBootTest
  @AutoConfigureMockMvc
  @TestPropertySource(properties = "MAX_BOOKS_PER_SHELF=3")
  class ConfiguredLimitTests {

    @Autowired private MockMvc configuredMockMvc;

    @Test
    void testTc089ConfiguredLimitIsEnforcedConsistentlyAcrossDifferentUsersShelves()
        throws Exception {
      String carolEmail = "carol" + UUID.randomUUID() + "@example.com";
      String carolPw = UUID.randomUUID().toString() + "Aa1!";
      String carolToken = signUpAndSignIn(configuredMockMvc, carolEmail, carolPw);
      String carolShelfId = createShelf(configuredMockMvc, carolToken, "Carol Shelf");
      createBookExpectCreated(configuredMockMvc, carolToken, carolShelfId, "Book C1", "Author C1");
      createBookExpectCreated(configuredMockMvc, carolToken, carolShelfId, "Book C2", "Author C2");

      configuredMockMvc
          .perform(
              post("/shelves/" + carolShelfId + "/books")
                  .header("Authorization", "Bearer " + carolToken)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(bookJson("Book C3", "Author C3")))
          .andExpect(status().isCreated());

      String carolFullListJson = listBooksJson(configuredMockMvc, carolToken, carolShelfId);
      assertThat(countBooks(carolFullListJson)).isEqualTo(3);

      MvcResult carolRejected =
          configuredMockMvc
              .perform(
                  post("/shelves/" + carolShelfId + "/books")
                      .header("Authorization", "Bearer " + carolToken)
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(bookJson("Book C4", "Author C4")))
              .andExpect(status().isConflict())
              .andReturn();
      assertThat(carolRejected.getResponse().getContentAsString().toLowerCase()).contains("full");

      String daveEmail = "dave" + UUID.randomUUID() + "@example.com";
      String davePw = UUID.randomUUID().toString() + "Aa1!";
      String daveToken = signUpAndSignIn(configuredMockMvc, daveEmail, davePw);
      String daveShelfId = createShelf(configuredMockMvc, daveToken, "Dave Shelf");
      createBookExpectCreated(configuredMockMvc, daveToken, daveShelfId, "Book D1", "Author D1");
      createBookExpectCreated(configuredMockMvc, daveToken, daveShelfId, "Book D2", "Author D2");

      configuredMockMvc
          .perform(
              post("/shelves/" + daveShelfId + "/books")
                  .header("Authorization", "Bearer " + daveToken)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(bookJson("Book D3", "Author D3")))
          .andExpect(status().isCreated());

      String daveFullListJson = listBooksJson(configuredMockMvc, daveToken, daveShelfId);
      assertThat(countBooks(daveFullListJson)).isEqualTo(3);

      MvcResult daveRejected =
          configuredMockMvc
              .perform(
                  post("/shelves/" + daveShelfId + "/books")
                      .header("Authorization", "Bearer " + daveToken)
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(bookJson("Book D4", "Author D4")))
              .andExpect(status().isConflict())
              .andReturn();
      assertThat(daveRejected.getResponse().getContentAsString().toLowerCase()).contains("full");

      String carolFinalListJson = listBooksJson(configuredMockMvc, carolToken, carolShelfId);
      assertThat(carolFinalListJson).doesNotContain("Book C4");

      String daveFinalListJson = listBooksJson(configuredMockMvc, daveToken, daveShelfId);
      assertThat(daveFinalListJson).doesNotContain("Book D4");
    }
  }
}
