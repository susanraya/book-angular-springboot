package app.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.User;
import app.model.UserRepository;
import java.security.SecureRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;

  private String generatedPassword() {
    SecureRandom random = new SecureRandom();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 16; i++) {
      sb.append((char) ('a' + random.nextInt(26)));
    }
    return sb.toString() + "A1!";
  }

  @Test
  void testAc001StoresOnlyAHashNeverThePlainTextPassword() {
    AuthService service = new AuthService(userRepository);
    String pw = generatedPassword();
    when(userRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    SignUpResponse response = service.signUp(new SignUpRequest("alice@example.com", pw));

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    org.mockito.Mockito.verify(userRepository).save(captor.capture());
    User saved = captor.getValue();
    assertThat(saved.getPasswordHash()).isNotEqualTo(pw);
    assertThat(saved.getPasswordHash()).isNotBlank();
    assertThat(response.email()).isEqualTo("alice@example.com");
    assertThat(response.id()).isNotBlank();
  }

  @Test
  void testAc002RejectsADuplicateEmail() {
    AuthService service = new AuthService(userRepository);
    String pw = generatedPassword();
    when(userRepository.existsByEmailIgnoreCase("dan@example.com")).thenReturn(true);

    assertThatThrownBy(() -> service.signUp(new SignUpRequest("dan@example.com", pw)))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.EMAIL_ALREADY_IN_USE);
  }
}
