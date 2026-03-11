package com.hospital.ehrbase.auth.dto;

import com.hospital.ehrbase.auth.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for authentication responses
 * Contains user information and JWT token
 * 
 * @author Ulises BGZ
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
    private String token;
    private String refreshToken;
    private String message;

    /**
     * Constructor for successful authentication with refresh token
     */
    public AuthResponse(User user, String token, String refreshToken) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.role = user.getRole();
        this.token = token;
        this.refreshToken = refreshToken;
        this.message = "Authentication successful";
    }

    /**
     * Constructor for successful authentication (backward compatibility)
     */
    public AuthResponse(User user, String token) {
        this(user, token, null);
    }

    /**
     * Constructor for error responses
     */
    public AuthResponse(String message) {
        this.message = message;
    }
}
