package com.taskportal.service;

import com.taskportal.dto.Dto;
import com.taskportal.entity.User;
import com.taskportal.exception.BadRequestException;
import com.taskportal.repository.UserRepository;
import com.taskportal.security.JwtUtils;
import com.taskportal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional
    public Dto.AuthResponse register(Dto.RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername()))
            throw new BadRequestException("Username already taken");
        if (userRepository.existsByEmail(req.getEmail()))
            throw new BadRequestException("Email already registered");

        User user = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .build();
        userRepository.save(user);

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        String token = jwtUtils.generateToken((UserPrincipal) auth.getPrincipal());
        return buildResponse(user, token);
    }

    public Dto.AuthResponse login(Dto.LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsernameOrEmail(), req.getPassword()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User user = userRepository.findByUsername(principal.getUsername()).orElseThrow();
        String token = jwtUtils.generateToken(principal);
        return buildResponse(user, token);
    }

    private Dto.AuthResponse buildResponse(User user, String token) {
        return Dto.AuthResponse.builder()
                .token(token).tokenType("Bearer")
                .userId(user.getId()).username(user.getUsername())
                .email(user.getEmail()).fullName(user.getFullName())
                .role(user.getRole().name()).build();
    }
}
