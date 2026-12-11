package app.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import app.api.ApiException;
import app.api.ErrorCode;
import app.model.Session;
import app.model.SessionRepository;
import app.model.User;
import app.model.UserRepository;
import java.security.SecureRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private SessionRepository sessionRepository;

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
    AuthService service = new AuthService(userRepository, sessionRepository);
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
    AuthService service = new AuthService(userRepository, sessionRepository);
    String pw = generatedPassword();
    when(userRepository.existsByEmailIgnoreCase("dan@example.com")).thenReturn(true);

    assertThatThrownBy(() -> service.signUp(new SignUpRequest("dan@example.com", pw)))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.EMAIL_ALREADY_IN_USE);
  }

  @Test
  void testAc004EstablishesASessionForCorrectCredentials() {
    AuthService service = new AuthService(userRepository, sessionRepository);
    String pw = generatedPassword();
    User user = new User();
    user.setId("u-1");
    user.setEmail("alice@example.com");
    user.setPasswordHash(new BCryptPasswordEncoder().encode(pw));

    when(userRepository.findByEmailIgnoreCase("alice@example.com"))
        .thenReturn(java.util.Optional.of(user));
    when(sessionRepository.save(any(Session.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    SignInResponse response = service.signIn(new SignInRequest("alice@example.com", pw));

    assertThat(response.token()).isNotBlank();

    ArgumentCaptor<Session> captor = ArgumentCaptor.forClass(Session.class);
    org.mockito.Mockito.verify(sessionRepository).save(captor.capture());
    Session saved = captor.getValue();
    assertThat(saved.getUser()).isEqualTo(user);
    assertThat(saved.getToken()).isEqualTo(response.token());
  }

  @Test
  void testAc005RejectsAnUnregisteredEmailWithoutRevealingWhyProvidedEmail() {
    AuthService service = new AuthService(userRepository, sessionRepository);
    String pw = generatedPassword();

    when(userRepository.findByEmailIgnoreCase("ghost@example.com"))
        .thenReturn(java.util.Optional.empty());

    assertThatThrownBy(() -> service.signIn(new SignInRequest("ghost@example.com", pw)))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
  }

  @Test
  void testAc005RejectsAWrongPasswordWithoutRevealingWhyProvidedPassword() {
    AuthService service = new AuthService(userRepository, sessionRepository);
    String correctPw = generatedPassword();
    String wrongPw = generatedPassword();
    User user = new User();
    user.setId("u-2");
    user.setEmail("carol@example.com");
    user.setPasswordHash(new BCryptPasswordEncoder().encode(correctPw));

    when(userRepository.findByEmailIgnoreCase("carol@example.com"))
        .thenReturn(java.util.Optional.of(user));

    assertThatThrownBy(() -> service.signIn(new SignInRequest("carol@example.com", wrongPw)))
        .isInstanceOf(ApiException.class)
        .extracting(ex -> ((ApiException) ex).getErrorCode())
        .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
  }
}
