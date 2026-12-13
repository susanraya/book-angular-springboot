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
 * Integration tests for US-002: sign in with email and password, covering AC-004 (correct
 * credentials establish a server-side session) and AC-005 (unregistered email or wrong password is
 * rejected with a generic incorrect-credentials message).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us002SignInIT {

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
  void testTc001SignInWithCorrectCredentialsEstablishesValidSession() throws Exception {
    String email = "alice.walsh" + UUID.randomUUID() + "@example.com";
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
    String token = firstStringValue(signInBody);
    assertThat(token).isNotBlank();

    MvcResult meResult =
        mockMvc
            .perform(get("/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String meBody = meResult.getResponse().getContentAsString();
    assertThat(meBody).contains(email);
  }

  @Test
  void testTc003SignInWithUnregisteredEmailIsRejectedWithoutRevealingReason() throws Exception {
    String email = "ghost.user" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString();

    MvcResult result =
        mockMvc
            .perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isUnauthorized())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("email or password");
    assertThat(body).doesNotContain("not registered");
    assertThat(body).doesNotContain("no account");
  }

  @Test
  void testTc004SignInWithWrongPasswordIsRejectedWithoutRevealingReason() throws Exception {
    String email = "carol.jennings" + UUID.randomUUID() + "@example.com";
    String correctPw = UUID.randomUUID().toString();
    String wrongPw = UUID.randomUUID().toString();

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(credentialsJson(email, correctPw)))
        .andExpect(status().is2xxSuccessful());

    MvcResult result =
        mockMvc
            .perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, wrongPw)))
            .andExpect(status().isUnauthorized())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("email or password");
    assertThat(body).doesNotContain("wrong password");
    assertThat(body).doesNotContain("incorrect password");
  }
}
