package com.smartslot.service;

import com.smartslot.dto.UserRequest;
import com.smartslot.dto.UserResponse;
import com.smartslot.entity.User;
import com.smartslot.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserResponse mapToResponse(User user) {

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setActive(user.getActive());

        return response;
    }

    // Get all users
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get user by ID
    public Optional<UserResponse> getUserById(Long id) {

        return userRepository.findById(id)
                .map(this::mapToResponse);
    }

    // Create a new user
    public UserResponse createUser(UserRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // Update user profile
    public UserResponse updateUser(Long id, UserRequest request) {

        User existingUser = userRepository.findById(id)
                .orElseThrow();

        if (request.getName() != null) {
            existingUser.setName(request.getName());
        }

        if (request.getEmail() != null) {
            existingUser.setEmail(request.getEmail());
        }

        User savedUser = userRepository.save(existingUser);

        return mapToResponse(savedUser);
    }

    public void deactivateUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow();

        user.setActive(false);

        userRepository.save(user);
    }
}