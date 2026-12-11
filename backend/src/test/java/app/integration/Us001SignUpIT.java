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
 * Integration tests for US-001: sign up with email and password, covering AC-001 (account created,
 * password never exposed), AC-002 (duplicate email rejected) and AC-003 (blank-field validation).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us001SignUpIT {

  @Autowired private MockMvc mockMvc;

  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");

  private String signUpJson(String email, String pw) {
    return String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, pw);
  }

  private String firstStringValue(String json) {
    Matcher matcher = FIRST_STRING_VALUE.matcher(json);
    return matcher.find() ? matcher.group(1) : "";
  }

  @Test
  void testTc033SignUpSucceedsAndNeverExposesPlainTextPassword() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString();

    MvcResult signUpResult =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(signUpJson(email, pw)))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String signUpBody = signUpResult.getResponse().getContentAsString();
    assertThat(signUpBody).doesNotContain(pw);

    MvcResult signInResult =
        mockMvc
            .perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(signUpJson(email, pw)))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String signInBody = signInResult.getResponse().getContentAsString();
    assertThat(signInBody).doesNotContain(pw);
    String token = firstStringValue(signInBody);
    assertThat(token).isNotBlank();

    MvcResult meResult =
        mockMvc
            .perform(get("/me").header("Authorization", "Bearer " + token))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String meBody = meResult.getResponse().getContentAsString();
    assertThat(meBody).doesNotContain(pw);
    assertThat(meBody).contains(email);
  }

  @Test
  void testTc035SignUpRejectedWhenEmailAlreadyRegistered() throws Exception {
    String email = "dan" + UUID.randomUUID() + "@example.com";
    String firstPw = UUID.randomUUID().toString();
    String secondPw = UUID.randomUUID().toString();

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson(email, firstPw)))
        .andExpect(status().is2xxSuccessful());

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson(email, secondPw)))
        .andExpect(status().isConflict());
  }

  @Test
  void testTc037SignUpRejectedWhenEmailIsBlank() throws Exception {
    String pw = UUID.randomUUID().toString();

    MvcResult result =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(signUpJson("", pw)))
            .andExpect(status().isBadRequest())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("email");
  }

  @Test
  void testTc038SignUpRejectedWhenPasswordIsBlank() throws Exception {
    String email = "frank" + UUID.randomUUID() + "@example.com";

    MvcResult result =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(signUpJson(email, "")))
            .andExpect(status().isBadRequest())
            .andReturn();
    String body = result.getResponse().getContentAsString().toLowerCase();
    assertThat(body).contains("password");
  }
}
