package com.eyewear.module.auth.service.impl;

import com.eyewear.common.constant.RoleName;
import com.eyewear.common.exception.AppException;
import com.eyewear.common.util.JwtUtil;
import com.eyewear.module.auth.dto.*;
import com.eyewear.module.auth.service.AuthService;
import com.eyewear.module.user.entity.Role;
import com.eyewear.module.user.entity.User;
import com.eyewear.module.user.repository.RoleRepository;
import com.eyewear.module.user.repository.UserRepository;
import com.eyewear.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Value("${app.jwt.expiration:86400000}")
    private long jwtExpiration;

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);
        AuthMeResponse currentUser = buildCurrentUser(userDetails.getId());

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(currentUser)
                .build();
    }

    @Override
    @Transactional
    public AuthMeResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already in use", HttpStatus.CONFLICT);
        }
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
                .orElseThrow(() -> new AppException("Default role not found"));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .roles(Set.of(customerRole))
                .build();
        User saved = userRepository.save(user);
        return buildCurrentUser(saved.getId());
    }

    @Override
    public AuthMeResponse getMe(CustomUserDetails userDetails) {
        return buildCurrentUser(userDetails.getId());
    }

    private AuthMeResponse buildCurrentUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        String role = user.getRoles().stream()
                .map(r -> r.getName().name())
                .findFirst().orElse(RoleName.CUSTOMER.name());

        return AuthMeResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .role(role)
                .status(user.getStatus().name())
                .build();
    }
}
