package app.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.model.User;
import app.model.UserRepository;
import java.util.Optional;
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
 * Integration tests for US-005: sessions expire and passwords are protected, covering AC-010 (a
 * session is treated as expired once it has been inactive or valid longer than the configured
 * session lifetime, and signing out ends it) and AC-011 (only a secure hash of the password is ever
 * stored, never the plain text).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Us005SessionExpiryIT {

  @Autowired private MockMvc mockMvc;

  @Autowired private UserRepository userRepository;

  private static final Pattern FIRST_STRING_VALUE =
      Pattern.compile("\"[^\"]+\"\\s*:\\s*\"([^\"]*)\"");

  private static final long THIRTY_ONE_MINUTES_MILLIS = 31L * 60L * 1000L;

  private String credentialsJson(String email, String pw) {
    return String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, pw);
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

  @Test
  void testTc041ValidSessionGrantsAccessToAProtectedEndpoint() throws Exception {
    String email = "dave" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    String token = signUpAndSignIn(email, pw);

    MvcResult meResult =
        mockMvc
            .perform(get("/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String meBody = meResult.getResponse().getContentAsString();
    assertThat(meBody).contains(email);
  }

  @Test
  void testTc042SessionExpiresAfterInactivityBeyondTheConfiguredLifetime() throws Exception {
    String email = "erin" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    String token = signUpAndSignIn(email, pw);

    Thread.sleep(THIRTY_ONE_MINUTES_MILLIS);

    mockMvc
        .perform(get("/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());

    mockMvc
        .perform(get("/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc043SessionExpiresAfterTotalDurationExceedsTheConfiguredLifetimeEvenWhileActive()
      throws Exception {
    String email = "frank" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    String token = signUpAndSignIn(email, pw);

    for (int i = 0; i < 5; i++) {
      Thread.sleep(5L * 60L * 1000L);
      MvcResult meResult =
          mockMvc
              .perform(get("/me").header("Authorization", "Bearer " + token))
              .andExpect(status().isOk())
              .andReturn();
      String meBody = meResult.getResponse().getContentAsString();
      assertThat(meBody).contains(email);
    }

    Thread.sleep(6L * 60L * 1000L);

    mockMvc
        .perform(get("/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc044SigningOutRevokesTheSessionImmediately() throws Exception {
    String email = "grace" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    String token = signUpAndSignIn(email, pw);

    mockMvc
        .perform(post("/auth/sign-out").header("Authorization", "Bearer " + token))
        .andExpect(status().is2xxSuccessful());

    mockMvc
        .perform(get("/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testTc048StoredUserRecordContainsOnlyASecureHashOfThePassword() throws Exception {
    String email = "alice" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    MvcResult signUpResult =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String signUpBody = signUpResult.getResponse().getContentAsString();
    assertThat(signUpBody).doesNotContain(pw);
    assertThat(signUpBody).doesNotContain("password");

    Optional<User> stored = userRepository.findByEmailIgnoreCase(email);
    assertThat(stored).isPresent();
    User user = stored.get();
    String hash = user.getPasswordHash();
    assertThat(hash).isNotBlank();
    assertThat(hash).isNotEqualTo(pw);
    assertThat(hash).doesNotContain(pw);
    assertThat(hash).startsWith("$2");
  }

  @Test
  void testTc049ApiResponsesNeverExposeThePlainTextPasswordOrItsHash() throws Exception {
    String email = "bob" + UUID.randomUUID() + "@example.com";
    String pw = UUID.randomUUID().toString() + "Aa1!";

    MvcResult signUpResult =
        mockMvc
            .perform(
                post("/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().is2xxSuccessful())
            .andReturn();
    String signUpBody = signUpResult.getResponse().getContentAsString();
    assertThat(signUpBody).doesNotContain(pw);

    MvcResult signInResult =
        mockMvc
            .perform(
                post("/auth/sign-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsJson(email, pw)))
            .andExpect(status().isOk())
            .andReturn();
    String signInBody = signInResult.getResponse().getContentAsString();
    assertThat(signInBody).doesNotContain(pw);
    String token = firstStringValue(signInBody);
    assertThat(token).isNotBlank();

    Optional<User> stored = userRepository.findByEmailIgnoreCase(email);
    assertThat(stored).isPresent();
    String hash = stored.get().getPasswordHash();
    assertThat(signUpBody).doesNotContain(hash);
    assertThat(signInBody).doesNotContain(hash);

    MvcResult meResult =
        mockMvc
            .perform(get("/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
    String meBody = meResult.getResponse().getContentAsString();
    assertThat(meBody).contains(email);
    assertThat(meBody).doesNotContain(pw);
    assertThat(meBody).doesNotContain(hash);

    Optional<User> afterCheck = userRepository.findByEmailIgnoreCase(email);
    assertThat(afterCheck).isPresent();
    assertThat(afterCheck.get().getPasswordHash()).startsWith("$2");
  }
}
