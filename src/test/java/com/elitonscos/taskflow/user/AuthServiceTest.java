package com.elitonscos.taskflow.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.elitonscos.taskflow.dto.AuthResponse;
import com.elitonscos.taskflow.dto.LoginRequest;
import com.elitonscos.taskflow.dto.RegisterRequest;
import com.elitonscos.taskflow.exception.ApiException;
import com.elitonscos.taskflow.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void register_creates_a_new_user_and_returns_a_token() {
        RegisterRequest request = new RegisterRequest("ana@example.com", "Ana", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashed");
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token-abc");

        AuthResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("token-abc");
        assertThat(response.user().email()).isEqualTo("ana@example.com");
        assertThat(response.user().displayName()).isEqualTo("Ana");
    }

    @Test
    void register_rejects_an_email_that_is_already_taken() {
        RegisterRequest request = new RegisterRequest("ana@example.com", "Ana", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request)).isInstanceOf(ApiException.class);
    }

    @Test
    void login_returns_a_token_for_valid_credentials() {
        LoginRequest request = new LoginRequest("ana@example.com", "password123");
        User user = new User("ana@example.com", "Ana", "hashed");
        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token-xyz");

        AuthResponse response = authService.login(request);

        assertThat(response.token()).isEqualTo("token-xyz");
        assertThat(response.user().email()).isEqualTo("ana@example.com");
    }
}
