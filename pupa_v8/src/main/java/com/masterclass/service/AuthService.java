package com.masterclass.service;

import com.masterclass.dto.auth.AuthResponse;
import com.masterclass.dto.auth.LoginRequest;
import com.masterclass.dto.auth.RegisterRequest;
import com.masterclass.dto.user.UserResponse;
import com.masterclass.entity.User;
import com.masterclass.entity.UserRole;
import com.masterclass.exception.BadRequestException;
import com.masterclass.repository.UserRepository;
import com.masterclass.security.JwtService;
import com.masterclass.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("Email already registered");
        }
        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName().trim());
        user.setRole(UserRole.USER);
        user = userRepository.save(user);
        log.info("Зарегистрирован пользователь: {}", user.getEmail());

        UserPrincipal principal = new UserPrincipal(user);
        return AuthResponse.of(jwtService.generateToken(principal), UserResponse.from(user));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().trim().toLowerCase(), request.password()));
        User user = userRepository
                .findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadRequestException("User not found"));
        log.info("Вход пользователя: {}", user.getEmail());
        UserPrincipal principal = new UserPrincipal(user);
        return AuthResponse.of(jwtService.generateToken(principal), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(UserPrincipal principal) {
        User user = userRepository
                .findById(principal.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        return UserResponse.from(user);
    }
}
