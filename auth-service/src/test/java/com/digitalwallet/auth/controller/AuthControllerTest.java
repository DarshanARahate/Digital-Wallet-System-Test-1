package com.digitalwallet.auth.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.digitalwallet.auth.dto.request.login.LoginRequest;
import com.digitalwallet.auth.dto.request.register.RegisterRequest;
import com.digitalwallet.auth.dto.response.auth.AuthResponse;
import com.digitalwallet.auth.service.AuthService;


@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService service;

    @InjectMocks
    private AuthController controller;

    // ---------------- REGISTER ----------------

    @Test
    void register_success() {

        RegisterRequest request = new RegisterRequest(
                "Darshan",
                "darshan@test.com",
                "123456"
        );

        when(service.register(request))
                .thenReturn("User registered successfully");

        String response = controller.register(request);

        assertNotNull(response);
        assertEquals("User registered successfully", response);

        verify(service, times(1)).register(request);
    }

    // ---------------- LOGIN ----------------

    @Test
    void login_success() {

        LoginRequest request = new LoginRequest(
                "darshan@test.com",
                "123456"
        );

        AuthResponse authResponse = new AuthResponse("jwt-token-123");

        when(service.login(request))
                .thenReturn(authResponse);

        AuthResponse response = controller.login(request);

        assertNotNull(response);
        assertEquals("jwt-token-123", response.token());

        verify(service, times(1)).login(request);
    }
}