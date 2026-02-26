package com.hospital.ehrbase.auth.controller;

import com.hospital.ehrbase.auth.dto.UserDTO;
import com.hospital.ehrbase.auth.model.User;
import com.hospital.ehrbase.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for user management (Admin only)
 * 
 * Endpoints:
 * - GET /users: Get all users
 * - GET /users/{id}: Get user by ID
 * - PUT /users/{id}: Update user
 * - DELETE /users/{id}: Delete user
 * - PATCH /users/{id}/toggle-status: Enable/disable user
 * - GET /users/count: Get total user count
 * 
 * @author Ulises BGZ
 */
@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Get all users
     * GET /users
     * 
     * @return List of all users
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UserDTO> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Failed to retrieve users: " + e.getMessage()));
        }
    }

    /**
     * Get user by ID
     * GET /users/{id}
     * 
     * @param id User ID
     * @return User details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            UserDTO user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(createErrorResponse("User not found: " + e.getMessage()));
        }
    }

    /**
     * Update user
     * PUT /users/{id}
     * 
     * @param id User ID
     * @param user Updated user data
     * @return Updated user
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            UserDTO updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse("Failed to update user: " + e.getMessage()));
        }
    }

    /**
     * Delete user
     * DELETE /users/{id}
     * 
     * @param id User ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(createSuccessResponse("User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(createErrorResponse("Failed to delete user: " + e.getMessage()));
        }
    }

    /**
     * Toggle user status (enable/disable)
     * PATCH /users/{id}/toggle-status
     * 
     * @param id User ID
     * @return Updated user
     */
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        try {
            UserDTO user = userService.toggleUserStatus(id);
            String status = user.getEnabled() ? "enabled" : "disabled";
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User " + status + " successfully");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(createErrorResponse("Failed to toggle user status: " + e.getMessage()));
        }
    }

    /**
     * Get total user count
     * GET /users/count
     * 
     * @return Total number of users
     */
    @GetMapping("/count")
    public ResponseEntity<?> getUserCount() {
        try {
            long count = userService.getUserCount();
            Map<String, Object> response = new HashMap<>();
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Failed to get user count: " + e.getMessage()));
        }
    }

    /**
     * Check if user exists
     * GET /users/exists/{username}
     * 
     * @param username Username to check
     * @return Exists status
     */
    @GetMapping("/exists/{username}")
    public ResponseEntity<?> userExists(@PathVariable String username) {
        try {
            boolean exists = userService.userExists(username);
            Map<String, Object> response = new HashMap<>();
            response.put("exists", exists);
            response.put("username", username);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Failed to check user existence: " + e.getMessage()));
        }
    }

    // Helper methods
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("error", message);
        return response;
    }

    private Map<String, String> createSuccessResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return response;
    }
}
