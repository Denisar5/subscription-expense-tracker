package com.denis.subtracker.service;

import com.denis.subtracker.dto.CreateUserRequest;
import com.denis.subtracker.dto.UserResponse;
import com.denis.subtracker.entity.User;
import com.denis.subtracker.exception.DuplicateResourceException;
import com.denis.subtracker.exception.ResourceNotFoundException;
import com.denis.subtracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Transactional
    public UserResponse createUser(CreateUserRequest  createUserRequest) {
        String normalizedEmail = createUserRequest.email().trim().toLowerCase();
        if(userRepository.existsByEmail(createUserRequest.email())){
            throw new DuplicateResourceException("Email already exists");
        }

        User user = new User(normalizedEmail, passwordEncoder.encode(createUserRequest.password()));
        User savedUser = userRepository.save(user);

        return toResponse(savedUser);

    }

    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found " + id));
        return toResponse(user);
    }

    @Transactional
    public void deleteUserById(UUID id) {
        if(!userRepository.existsById(id)){
            throw new ResourceNotFoundException("User not found " + id);
        }
        userRepository.deleteById(id);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
