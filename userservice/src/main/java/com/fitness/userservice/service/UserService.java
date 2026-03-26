package com.fitness.userservice.service;

import com.fitness.userservice.UserRepository;
import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse register(RegisterRequest request) {
        log.info("Registering user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.info("Email already exists: {}", request.getEmail());
            User existingUser = userRepository.findByEmail(request.getEmail());

            if (existingUser.getKeycloakId() == null ||
                    !existingUser.getKeycloakId().equals(request.getKeycloakId())) {
                existingUser.setKeycloakId(request.getKeycloakId());
                if (existingUser.getFirstName() == null && request.getFirstName() != null) {
                    existingUser.setFirstName(request.getFirstName());
                }
                if (existingUser.getLastName() == null && request.getLastName() != null) {
                    existingUser.setLastName(request.getLastName());
                }
                existingUser = userRepository.save(existingUser);
            }
            return mapToResponse(existingUser);
        }

        User user = new User();
        user.setKeycloakId(request.getKeycloakId());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        User savedUser = userRepository.save(user);
        log.info("User registered: {}", savedUser.getId());
        return mapToResponse(savedUser);
    }

    public UserResponse getUserProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        return mapToResponse(user);
    }

    public Boolean validateUser(String userId) {
        return userRepository.existsByKeycloakId(userId);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setKeycloakId(user.getKeycloakId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}