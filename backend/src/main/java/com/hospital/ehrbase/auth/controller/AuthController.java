package com.hospital.ehrbase.auth.controller;

import com.hospital.ehrbase.auth.dto.AuthResponse;
import com.hospital.ehrbase.auth.dto.LoginRequest;
import com.hospital.ehrbase.auth.dto.RefreshTokenRequest;
import com.hospital.ehrbase.auth.dto.SignupRequest;
import com.hospital.ehrbase.auth.model.RefreshToken;
import com.hospital.ehrbase.auth.service.AuthService;
import com.hospital.ehrbase.auth.service.RefreshTokenService;
import com.hospital.ehrbase.auth.exception.TokenRefreshException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication endpoints
 * 
 * Endpoints:
 * - POST /auth/login: User login
 * - POST /auth/signup: User registration
 * - GET /auth/validate: Validate JWT token
 * - POST /auth/refresh: Refresh access token
 * - POST /auth/logout: Logout and revoke tokens
 * - POST /auth/create-admin: Create admin user
 * 
 * @author Ulises BGZ
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;
    
    @Autowired
    private RefreshTokenService refreshTokenService;

    /**
     * User login
     * POST /auth/login
     * 
     * @param request Login credentials (username, password)
     * @param httpRequest HTTP servlet request for IP and User-Agent
     * @return AuthResponse with access token, refresh token, and user info
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            AuthResponse response = authService.loginWithRefreshToken(
                request, 
                getClientIP(httpRequest), 
                httpRequest.getHeader("User-Agent")
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse("Authentication failed: " + e.getMessage()));
        }
    }

    /**
     * Refresh access token using refresh token
     * POST /auth/refresh
     * 
     * @param request Refresh token request
     * @return New access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            String requestRefreshToken = request.getRefreshToken();
            
            return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshToken -> {
                    if (!refreshTokenService.verifyExpiration(refreshToken)) {
                        throw new TokenRefreshException("Refresh token expired. Please login again.");
                    }
                    
                    String newAccessToken = authService.generateTokenForUser(refreshToken.getUser());
                    
                    AuthResponse response = new AuthResponse();
                    response.setToken(newAccessToken);
                    response.setRefreshToken(requestRefreshToken);
                    response.setMessage("Token refreshed successfully");
                    
                    return ResponseEntity.ok(response);
                })
                .orElseThrow(() -> new TokenRefreshException("Refresh token not found"));
        } catch (TokenRefreshException e) {
            return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new AuthResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new AuthResponse("Token refresh failed: " + e.getMessage()));
        }
    }

    /**
     * Logout user and revoke refresh token
     * POST /auth/logout
     * 
     * @param request Refresh token request
     * @return Success message
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            refreshTokenService.revokeToken(refreshToken);
            return ResponseEntity.ok(new AuthResponse("Logout successful"));
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new AuthResponse("Logout failed: " + e.getMessage()));
        }
    }

    /**
     * User signup/registration
     * POST /auth/signup
     * 
     * @param request Signup data (username, email, password, etc.)
     * @return AuthResponse with token and user info
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        try {
            AuthResponse response = authService.signup(request);
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new AuthResponse("Registration failed: " + e.getMessage()));
        }
    }

    /**
     * Validate JWT token
     * GET /auth/validate
     * 
     * @param token JWT token (from Authorization header)
     * @return Validation result
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        try {
            // Remove "Bearer " prefix
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            boolean isValid = authService.validateToken(token);
            
            if (isValid) {
                String username = authService.getUsernameFromToken(token);
                return ResponseEntity.ok()
                    .body(new AuthResponse("Token is valid for user: " + username));
            } else {
                return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Invalid or expired token"));
            }
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse("Token validation failed: " + e.getMessage()));
        }
    }

    /**
     * Create admin user (for testing)
     * POST /auth/create-admin
     * 
     * @param request Signup data
     * @return AuthResponse with token and admin user info
     */
    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(@Valid @RequestBody SignupRequest request) {
        try {
            AuthResponse response = authService.createAdmin(request);
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new AuthResponse("Admin creation failed: " + e.getMessage()));
        }
    }

    /**
     * Health check
     * GET /auth/health
     * 
     * @return Status message
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok()
            .body(new AuthResponse("Auth service is running"));
    }

    /**
     * Helper method to get client IP address
     * 
     * @param request HTTP servlet request
     * @return Client IP address
     */
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
