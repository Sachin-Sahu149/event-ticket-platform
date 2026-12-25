package com.sachin.eventplatform.user.service;


import com.sachin.eventplatform.auth.dto.LoginRequest;
import com.sachin.eventplatform.auth.dto.LoginResponse;
import com.sachin.eventplatform.auth.dto.RegisterRequest;
import com.sachin.eventplatform.auth.dto.RegisterResponse;
import com.sachin.eventplatform.auth.security.JwtService;
import com.sachin.eventplatform.user.entity.Role;
import com.sachin.eventplatform.user.entity.RoleName;
import com.sachin.eventplatform.user.entity.User;
import com.sachin.eventplatform.user.mapper.UserMapper;
import com.sachin.eventplatform.user.repository.RoleRepository;
import com.sachin.eventplatform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already register");
        }
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER).orElseThrow(() -> new IllegalStateException("CUSTOMER role is not configured"));
        User user = User.builder()
                .name(request.name().trim())
                .email(request.email().trim())
                .phone(request.phoneNumber())
                .passwordHash(passwordEncoder.encode(request.password()))
                .emailVerified(false)
                .enabled(true)
                .build();
        user.getRoles().add(customerRole);
        User savedUser = userRepository.save(user);
        return userMapper.toRegisterResponse(savedUser);
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if (!user.isEnabled()) {
            throw new IllegalStateException("User account is disabled ");
        }
        Set<RoleName> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        String accessToken = jwtService.generateAccessToken(user.getId(), email, roles);
        String refreshToken = jwtService.generateRefreshToken(user.getId(), email, roles);

        return new LoginResponse(accessToken, refreshToken, "Bearer");

    }

    @Transactional(readOnly = true)
    public RegisterResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> {
            return new IllegalArgumentException("User not found");
        });

        return userMapper.toRegisterResponse(user);
    }
}
