package com.example.ecommerceproductservice.service;

import com.example.ecommerceproductservice.dto.request.LoginRequest;
import com.example.ecommerceproductservice.dto.request.RegisterRequest;
import com.example.ecommerceproductservice.dto.response.AuthResponse;
import com.example.ecommerceproductservice.entity.Role;
import com.example.ecommerceproductservice.entity.User;
import com.example.ecommerceproductservice.exception.AuthenticationException;
import com.example.ecommerceproductservice.exception.DuplicateResourceException;
import com.example.ecommerceproductservice.repository.UserRepository;
import com.example.ecommerceproductservice.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        logger.info("Registered new user: {}", savedUser.getUsername());

        String token = jwtTokenProvider.generateTokenFromUsername(savedUser.getUsername());
        return new AuthResponse(token, savedUser.getUsername(),
                savedUser.getEmail(), savedUser.getRole().name());
    }

    public AuthResponse authenticate(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));

            String token = jwtTokenProvider.generateToken(authentication);

            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new AuthenticationException("User not found"));

            logger.info("User authenticated: {}", user.getUsername());
            return new AuthResponse(token, user.getUsername(),
                    user.getEmail(), user.getRole().name());

        } catch (BadCredentialsException ex) {
            throw new AuthenticationException("Invalid username or password");
        }
    }
}
