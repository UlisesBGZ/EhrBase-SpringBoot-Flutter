package com.hospital.ehrbase.auth.service;

import com.hospital.ehrbase.auth.dto.AuthResponse;
import com.hospital.ehrbase.auth.dto.LoginRequest;
import com.hospital.ehrbase.auth.dto.SignupRequest;
import com.hospital.ehrbase.auth.model.RefreshToken;
import com.hospital.ehrbase.auth.model.User;
import com.hospital.ehrbase.auth.repository.UserRepository;
import com.hospital.ehrbase.auth.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication service
 * Handles user login, signup, and token validation
 * 
 * @author Ulises BGZ
 */
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    /**
     * User login
     * @param request Login credentials
     * @return AuthResponse with token and user info
     * @throws RuntimeException if authentication fails
     */
    public AuthResponse login(LoginRequest request) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );

            // Get user from database
            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

            return new AuthResponse(user, token);

        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * User signup/registration
     * @param request Signup data
     * @return AuthResponse with token and user info
     * @throws RuntimeException if username or email already exists
     */
    public AuthResponse signup(SignupRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(request.getRole() != null ? request.getRole() : User.Role.USER);
        user.setEnabled(true);

        // Save user
        user = userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse(user, token);
    }

    /**
     * Validate JWT token
     * @param token JWT token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            return jwtUtil.validateToken(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get username from token
     * @param token JWT token
     * @return username
     */
    public String getUsernameFromToken(String token) {
        return jwtUtil.extractUsername(token);
    }

    /**
     * Create admin user (for testing)
     * @param request Signup data with ADMIN role
     * @return AuthResponse with token and user info
     */
    public AuthResponse createAdmin(SignupRequest request) {
        request.setRole(User.Role.ADMIN);
        return signup(request);
    }

    /**
     * User login with refresh token
     * @param request Login credentials
     * @param ipAddress Client IP address
     * @param userAgent User agent string
     * @return AuthResponse with access token, refresh token, and user info
     * @throws RuntimeException if authentication fails
     */
    public AuthResponse loginWithRefreshToken(LoginRequest request, String ipAddress, String userAgent) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );

            // Get user from database
            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT access token
            String accessToken = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
            
            // Generate refresh token
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, ipAddress, userAgent);

            return new AuthResponse(user, accessToken, refreshToken.getToken());

        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * Generate new access token for a user
     * @param user User entity
     * @return JWT access token
     */
    public String generateTokenForUser(User user) {
        return jwtUtil.generateToken(user.getUsername(), user.getRole().name());
    }
}
