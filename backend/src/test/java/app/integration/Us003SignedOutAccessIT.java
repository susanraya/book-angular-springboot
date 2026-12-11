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
 * Integration tests for US-003: sign-in page is the only view for a signed-out visitor, covering
 * AC-006 (any other URL redirects/rejects with no shelf or book data shown) and AC-007 (sign-up
 * path is reachable without a session).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us003SignedOutAccessIT {

  @Autowired private MockMvc mockMvc;

  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");

  private String credentialsJson(String email, String pw) {
    return String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, pw);
  }

  private String firstStringValue(String json) {
    Matcher matcher = FIRST_STRING_VALUE.matcher(json);
    return matcher.find() ? matcher.group(1) : "";
  }

  @Test
  void testTc017ListingShelvesWithoutSessionIsBlocked() throws Exception {
    MvcResult result =
        mockMvc.perform(get("/shelves")).andExpect(status().isUnauthorized()).andReturn();
    String body = result.getResponse().getContentAsString();
    assertThat(body).doesNotContain("\"name\"");
  }

  @Test
  void testTc018ListingShelfBooksWithoutSessionIsBlocked() throws Exception {
    String shelfId = "SH-9001";

    MvcResult result =
        mockMvc
            .perform(get("/shelves/" + shelfId + "/books"))
            .andExpect(status().isUnauthorized())
            .andReturn();
    String body = result.getResponse().getContentAsString();
    assertThat(body).doesNotContain("\"title\"");
    assertThat(body).doesNotContain("\"author\"");
  }

  @Test
  void testTc019RevokedSessionCannotAccessShelfData() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString();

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
    String tok = firstStringValue(signInResult.getResponse().getContentAsString());
    assertThat(tok).isNotBlank();

    mockMvc
        .perform(post("/auth/sign-out").header("Authorization", "Bearer " + tok))
        .andExpect(status().is2xxSuccessful());

    MvcResult shelvesResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + tok))
            .andExpect(status().isUnauthorized())
            .andReturn();
    String body = shelvesResult.getResponse().getContentAsString();
    assertThat(body).doesNotContain("\"name\"");
  }

  @Test
  void testTc023SignUpEndpointIsReachableWithoutSession() throws Exception {
    String pw = UUID.randomUUID().toString();

    MvcResult result =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson("", pw)))
            .andExpect(status().isBadRequest())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("email");
    assertThat(body).doesNotContain("unauthorized");
  }
}
