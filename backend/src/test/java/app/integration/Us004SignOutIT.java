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
 * Integration tests for US-004: sign out and end my session, covering AC-008 (signing out ends the
 * session) and AC-009 (a revoked token cannot be used afterward to reach data that requires
 * sign-in).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us004SignOutIT {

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
  void testTc012SignOutRevokesTheSessionToken() throws Exception {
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
    String signInBody = signInResult.getResponse().getContentAsString();
    String tok = firstStringValue(signInBody);
    assertThat(tok).isNotBlank();

    MvcResult meResult =
        mockMvc
            .perform(get("/me").header("Authorization", "Bearer " + tok))
            .andExpect(status().isOk())
            .andReturn();
    String meBody = meResult.getResponse().getContentAsString();
    assertThat(meBody).contains(email);

    mockMvc
        .perform(post("/auth/sign-out").header("Authorization", "Bearer " + tok))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/me").header("Authorization", "Bearer " + tok))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc014RevokedTokenCannotListShelves() throws Exception {
    String email = "bob" + UUID.randomUUID() + "@example.com";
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
        .andExpect(status().isOk());

    MvcResult shelvesResult =
        mockMvc
            .perform(get("/shelves").header("Authorization", "Bearer " + tok))
            .andExpect(status().isUnauthorized())
            .andReturn();
    String body = shelvesResult.getResponse().getContentAsString();
    assertThat(body).doesNotContain("\"name\"");
  }
}
