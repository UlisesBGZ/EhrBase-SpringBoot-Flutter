package com.hospital.ehrbase.auth.service;

import com.hospital.ehrbase.auth.dto.UserDTO;
import com.hospital.ehrbase.auth.model.User;
import com.hospital.ehrbase.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User management service
 * Handles CRUD operations for users (admin only)
 * 
 * @author Ulises BGZ
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Get all users
     * @return List of all users
     */
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID
     * @param id User ID
     * @return UserDTO
     * @throws RuntimeException if user not found
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return new UserDTO(user);
    }

    /**
     * Get user by username
     * @param username Username
     * @return UserDTO
     * @throws RuntimeException if user not found
     */
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return new UserDTO(user);
    }

    /**
     * Update user
     * @param id User ID
     * @param updatedUser Updated user data
     * @return Updated UserDTO
     * @throws RuntimeException if user not found
     */
    public UserDTO updateUser(Long id, User updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Update fields
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getFirstName() != null) {
            user.setFirstName(updatedUser.getFirstName());
        }

        if (updatedUser.getLastName() != null) {
            user.setLastName(updatedUser.getLastName());
        }

        if (updatedUser.getRole() != null) {
            user.setRole(updatedUser.getRole());
        }

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        user = userRepository.save(user);
        return new UserDTO(user);
    }

    /**
     * Delete user
     * @param id User ID
     * @throws RuntimeException if user not found
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Toggle user status (enable/disable)
     * @param id User ID
     * @return Updated UserDTO
     * @throws RuntimeException if user not found
     */
    public UserDTO toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        user.setEnabled(!user.getEnabled());
        user = userRepository.save(user);
        
        return new UserDTO(user);
    }

    /**
     * Check if user exists
     * @param username Username
     * @return true if exists, false otherwise
     */
    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Get total user count
     * @return Total number of users
     */
    public long getUserCount() {
        return userRepository.count();
    }
}
