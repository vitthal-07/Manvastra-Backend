package com.manvastra.service;

import com.manvastra.dto.auth.AuthResponse;
import com.manvastra.dto.auth.LoginRequest;
import com.manvastra.dto.auth.RegisterRequest;
import com.manvastra.entity.User;
import com.manvastra.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        User user = userService.findByEmail(request.getEmail());
        String token = jwtTokenProvider.generateToken(user);

        return new AuthResponse(
                userService.convertToDto(user),
                token,
                null // refresh token can be implemented later
        );
    }

    public AuthResponse register(RegisterRequest request) {
        if (userService.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(User.Role.USER);

        User savedUser = userService.save(user);
        String token = jwtTokenProvider.generateToken(savedUser);

        return new AuthResponse(
                userService.convertToDto(savedUser),
                token,
                null);
    }
}