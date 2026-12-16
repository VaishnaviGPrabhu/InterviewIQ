package com.interviewiq.service;

import com.interviewiq.dto.auth.LoginRequest;
import com.interviewiq.dto.auth.RegisterRequest;
import com.interviewiq.dto.auth.UserProfileResponse;
import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.User;
import com.interviewiq.exception.DuplicateResourceException;
import com.interviewiq.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SecurityContextRepository securityContextRepository;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userRepository, passwordEncoder, authenticationManager, securityContextRepository);
    }

    @Test
    void registerHashesPasswordWithBcryptAndSavesUser() {
        RegisterRequest request = new RegisterRequest(
                "Aarav Sharma",
                "Aarav@Example.com",
                "Secret123",
                Role.JAVA_DEVELOPER,
                Difficulty.INTERMEDIATE
        );

        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserProfileResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo("aarav@example.com");
        assertThat(savedUser.getPasswordHash()).isNotEqualTo("Secret123");
        assertThat(passwordEncoder.matches("Secret123", savedUser.getPasswordHash())).isTrue();
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.targetRole()).isEqualTo(Role.JAVA_DEVELOPER);
    }

    @Test
    void registerThrowsConflictWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest(
                "Aarav Sharma",
                "existing@example.com",
                "Secret123",
                Role.JAVA_DEVELOPER,
                Difficulty.BEGINNER
        );

        when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    void loginAuthenticatesAndPersistsSecurityContext() {
        LoginRequest request = new LoginRequest("aarav@example.com", "Secret123");
        HttpServletRequest httpReq = mock(HttpServletRequest.class);
        HttpServletResponse httpRes = mock(HttpServletResponse.class);
        Authentication auth = new UsernamePasswordAuthenticationToken("aarav@example.com", null);

        User user = new User();
        user.setId(5L);
        user.setFullName("Aarav Sharma");
        user.setEmail("aarav@example.com");
        user.setTargetRole(Role.SOFTWARE_DEVELOPER);
        user.setPreferredDifficulty(Difficulty.INTERMEDIATE);

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByEmailIgnoreCase("aarav@example.com")).thenReturn(Optional.of(user));

        UserProfileResponse response = authService.login(request, httpReq, httpRes);

        verify(securityContextRepository).saveContext(any(), eq(httpReq), eq(httpRes));
        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.email()).isEqualTo("aarav@example.com");
    }

    @Test
    void loginPropagatesBadCredentialsOnWrongPassword() {
        LoginRequest request = new LoginRequest("aarav@example.com", "WrongPass");
        HttpServletRequest httpReq = mock(HttpServletRequest.class);
        HttpServletResponse httpRes = mock(HttpServletResponse.class);

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request, httpReq, httpRes))
                .isInstanceOf(BadCredentialsException.class);
    }
}
