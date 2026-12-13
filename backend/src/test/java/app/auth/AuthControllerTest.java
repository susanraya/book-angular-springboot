package app.auth;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.api.ApiException;
import app.api.ApiExceptionHandler;
import app.api.ErrorCode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock private AuthService authService;

  private MockMvc mockMvc;

  private static String signUpJson(String email, String password) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
  }

  @BeforeEach
  void setUp() {
    AuthController controller = new AuthController(authService);
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
  }

  private String generatedPassword() {
    SecureRandom random = new SecureRandom();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 16; i++) {
      sb.append((char) ('a' + random.nextInt(26)));
    }
    return sb.toString() + "A1!";
  }

  @Test
  void testAc001CreatesTheAccountForAValidRequest() throws Exception {
    String pw = generatedPassword();
    when(authService.signUp(any(SignUpRequest.class)))
        .thenReturn(new SignUpResponse("u-1", "alice@example.com", LocalDateTime.now()));

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson("alice@example.com", pw)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("alice@example.com"));
  }

  @Test
  void testAc002ReturnsConflictWhenEmailAlreadyInUse() throws Exception {
    String pw = generatedPassword();
    when(authService.signUp(any(SignUpRequest.class)))
        .thenThrow(new ApiException(ErrorCode.EMAIL_ALREADY_IN_USE));

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson("dan@example.com", pw)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_IN_USE"));
  }

  @Test
  void testAc003RejectsABlankEmail() throws Exception {
    String pw = generatedPassword();

    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson("", pw)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value(containsString("Email")));
  }

  @Test
  void testAc003RejectsABlankPassword() throws Exception {
    mockMvc
        .perform(
            post("/auth/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(signUpJson("frank@example.com", "")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value(containsString("Password")));
  }
}
