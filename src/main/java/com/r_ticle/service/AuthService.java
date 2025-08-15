package com.r_ticle.service;

import com.r_ticle.dto.request.LoginRequest;
import com.r_ticle.dto.request.RegisterRequest;
import com.r_ticle.dto.response.LoginResponse;
import com.r_ticle.entity.Role;
import com.r_ticle.entity.Status;
import com.r_ticle.entity.User;
import com.r_ticle.exception.ResourceAlreadyExistsException;
import com.r_ticle.exception.ResourceNotFoundException;
import com.r_ticle.repository.UserRepository;
import com.r_ticle.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : Role.READER);
        user.setVerified(request.isVerified());
        user.setStatus(request.getStatus() != null ? request.getStatus() : Status.ACTIVE);
        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Username not found"));
        String token = jwtUtil.generateToken(user.getUsername());
        return new LoginResponse(token, user.getRole());
    }
}
