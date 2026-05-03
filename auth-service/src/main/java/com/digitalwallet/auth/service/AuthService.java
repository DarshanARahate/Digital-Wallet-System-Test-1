package com.digitalwallet.auth.service;

import com.digitalwallet.auth.component.JwtUtil;
import com.digitalwallet.auth.dto.request.login.LoginRequest;
import com.digitalwallet.auth.dto.request.register.RegisterRequest;
import com.digitalwallet.auth.dto.response.auth.AuthResponse;
import com.digitalwallet.auth.entity.User;
import com.digitalwallet.auth.exception.BadRequestException;
import com.digitalwallet.auth.exception.UnauthorizedException;
import com.digitalwallet.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String register(RegisterRequest request) {

        if (repository.existsByUsername(request.username())) {
            throw new BadRequestException("User already exists");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role("USER")
                .build();

        repository.save(user);

        return "User Registered Successfully";
    }

    public AuthResponse login(LoginRequest request) {
        User user = repository.getUserByUsername(request.username())
                .orElseThrow(() ->new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return new AuthResponse(token);
    }
}
