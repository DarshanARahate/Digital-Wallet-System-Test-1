package com.digitalwallet.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.digitalwallet.auth.component.JwtUtil;
import com.digitalwallet.auth.dto.request.login.LoginRequest;
import com.digitalwallet.auth.dto.request.register.RegisterRequest;
import com.digitalwallet.auth.dto.response.auth.AuthResponse;
import com.digitalwallet.auth.entity.User;
import com.digitalwallet.auth.exception.BadRequestException;
import com.digitalwallet.auth.exception.UnauthorizedException;
import com.digitalwallet.auth.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .username("darshan")
                .email("test@test.com")
                .password("encodedPass")
                .role("USER")
                .build();
    }

    // ---------------- REGISTER ----------------

    @Test
    void register_success() {

        RegisterRequest request = new RegisterRequest(
                "darshan",
                "test@test.com",
                "123456"
        );

        when(repository.existsByUsername("darshan")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encodedPass");

        when(repository.save(any(User.class))).thenReturn(user);

        String result = service.register(request);

        assertEquals("User Registered Successfully", result);

        verify(repository).save(any(User.class));
        verify(passwordEncoder).encode("123456");
    }

    @Test
    void register_userAlreadyExists_shouldThrowException() {

        RegisterRequest request = new RegisterRequest(
                "darshan",
                "test@test.com",
                "123456"
        );

        when(repository.existsByUsername("darshan")).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> service.register(request));

        verify(repository, never()).save(any());
    }

    // ---------------- LOGIN SUCCESS ----------------

    @Test
    void login_success() {

        LoginRequest request = new LoginRequest(
                "darshan",
                "123456"
        );

        when(repository.getUserByUsername("darshan"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("123456", "encodedPass"))
                .thenReturn(true);

        when(jwtUtil.generateToken("darshan"))
                .thenReturn("jwt-token-123");

        AuthResponse response = service.login(request);

        assertNotNull(response);
        assertEquals("jwt-token-123", response.token());

        verify(jwtUtil).generateToken("darshan");
    }

    // ---------------- LOGIN FAIL - USER NOT FOUND ----------------

    @Test
    void login_userNotFound_shouldThrowException() {

        LoginRequest request = new LoginRequest(
                "invalid",
                "123456"
        );

        when(repository.getUserByUsername("invalid"))
                .thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class,
                () -> service.login(request));
    }

    // ---------------- LOGIN FAIL - WRONG PASSWORD ----------------

    @Test
    void login_wrongPassword_shouldThrowException() {

        LoginRequest request = new LoginRequest(
                "darshan",
                "wrongPass"
        );

        when(repository.getUserByUsername("darshan"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPass", "encodedPass"))
                .thenReturn(false);

        assertThrows(UnauthorizedException.class,
                () -> service.login(request));

        verify(jwtUtil, never()).generateToken(any());
    }
}