
package com.smartslot.service;

import com.smartslot.dto.UserRequest;
import com.smartslot.dto.UserResponse;
import com.smartslot.entity.User;
import com.smartslot.exception.UserNotFoundException;
import com.smartslot.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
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

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found. User ID: {}", id);

                    return new UserNotFoundException(
                            "User not found with id: " + id
                    );
                });

        return mapToResponse(user);
    }

    public UserResponse createUser(UserRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);

        log.info("User created successfully. User ID: {}, Role: {}",
                savedUser.getId(), savedUser.getRole());

        return mapToResponse(savedUser);
    }

    public UserResponse updateUser(Long userId, UserRequest request) {

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User update failed. User ID: {} not found",
                            userId);

                    return new UserNotFoundException(
                            "User not found with id: " + userId
                    );
                });

        if (request.getName() != null) {
            existingUser.setName(request.getName());
        }

        if (request.getEmail() != null) {
            existingUser.setEmail(request.getEmail());
        }

        User savedUser = userRepository.save(existingUser);

        log.info("User updated successfully. User ID: {}",
                savedUser.getId());

        return mapToResponse(savedUser);
    }

    public void deactivateUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User deactivation failed. User ID: {} not found",
                            userId);

                    return new UserNotFoundException(
                            "User not found with id: " + userId
                    );
                });

        user.setActive(false);

        userRepository.save(user);

        log.info("User deactivated successfully. User ID: {}",
                userId);
    }
}
