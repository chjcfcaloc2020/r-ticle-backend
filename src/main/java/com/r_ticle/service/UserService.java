package com.r_ticle.service;

import com.r_ticle.dto.request.UserRequest;
import com.r_ticle.dto.response.UserResponse;
import com.r_ticle.entity.Role;
import com.r_ticle.entity.Status;
import com.r_ticle.entity.User;
import com.r_ticle.exception.ResourceAlreadyExistsException;
import com.r_ticle.exception.ResourceNotFoundException;
import com.r_ticle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(UserRequest userRequest) {
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already exists");
        }
        if (userRepository.existsByUsername(userRequest.getUsername())) {
            throw new ResourceAlreadyExistsException("Username already exists");
        }
        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(userRequest.getRole() != null ? userRequest.getRole() : Role.READER);
        user.setVerified(userRequest.isVerified());
        user.setStatus(userRequest.getStatus() != null ? userRequest.getStatus() : Status.ACTIVE);
        return convertToUserResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::convertToUserResponse).collect(Collectors.toList());
    }

    public UserResponse getUserById(String id) {
        User user = findUserById(id);
        return convertToUserResponse(user);
    }

    public UserResponse updateUser(String id, UserRequest userRequest) {
        User user = findUserById(id);
        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        if (userRequest.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }
        if (userRequest.getRole() != null) {
            user.setRole(userRequest.getRole());
        }
        user.setVerified(userRequest.isVerified());
        if (userRequest.getStatus() != null) {
            user.setStatus(userRequest.getStatus());
        }
        return convertToUserResponse(userRepository.save(user));
    }

    public UserResponse getUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User me = findUserByUsername(auth.getName());
        return convertToUserResponse(me);
    }

    public UserResponse updateUser(UserRequest userRequest) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User me = findUserByUsername(auth.getName());
        me.setUsername(userRequest.getUsername());
        me.setEmail(userRequest.getEmail());
        if (userRequest.getPassword() != null) {
            me.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }
        if (userRequest.getRole() != null) {
            me.setRole(userRequest.getRole());
        }
        me.setVerified(userRequest.isVerified());
        if (userRequest.getStatus() != null) {
            me.setStatus(userRequest.getStatus());
        }
        return convertToUserResponse(userRepository.save(me));
    }

    public void deleteUser(String id) {
        User user = findUserById(id);
        userRepository.delete(user);
    }

    public void verifyUserEmail(String id) {
        User user = findUserById(id);
        user.setVerified(true);
        userRepository.save(user);
    }

    public void banUser(String id) {
        User user = findUserById(id);
        user.setStatus(Status.BANNED);
        userRepository.save(user);
    }

    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .isVerified(user.isVerified())
                .status(user.getStatus())
                .build();
    }

    private User findUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with ID = " + id + " not found"));
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
