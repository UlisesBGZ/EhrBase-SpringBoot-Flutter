package com.hospital.ehrbase.auth.service;

import com.hospital.ehrbase.auth.model.RefreshToken;
import com.hospital.ehrbase.auth.model.User;
import com.hospital.ehrbase.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing refresh tokens
 * 
 * Handles creation, validation, and revocation of refresh tokens
 * 
 * @author Ulises BGZ
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {
    
    private final RefreshTokenRepository refreshTokenRepository;
    
    @Value("${jwt.refresh-token-expiration:604800000}") // Default 7 days
    private Long refreshTokenDurationMs;
    
    /**
     * Create a new refresh token for a user
     * 
     * @param user The user for whom to create the token
     * @param ipAddress IP address of the request
     * @param userAgent User agent string
     * @return The created RefreshToken
     */
    @Transactional
    public RefreshToken createRefreshToken(User user, String ipAddress, String userAgent) {
        // Revoke any existing tokens for this user
        refreshTokenRepository.revokeAllByUserId(user.getId());
        
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(refreshTokenDurationMs / 1000));
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(userAgent);
        refreshToken.setRevoked(false);
        
        refreshToken = refreshTokenRepository.save(refreshToken);
        
        log.info("Created refresh token for user: {} with expiration: {}", 
                 user.getUsername(), refreshToken.getExpiresAt());
        
        return refreshToken;
    }
    
    /**
     * Find a refresh token by token string
     * 
     * @param token The token string
     * @return Optional containing the RefreshToken if found
     */
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }
    
    /**
     * Verify that a refresh token is valid
     * 
     * @param token The refresh token to verify
     * @return true if valid, false otherwise
     */
    public boolean verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            log.warn("Refresh token expired: {}", token.getToken());
            refreshTokenRepository.delete(token);
            return false;
        }
        
        if (token.getRevoked()) {
            log.warn("Refresh token revoked: {}", token.getToken());
            return false;
        }
        
        return true;
    }
    
    /**
     * Revoke a specific refresh token
     * 
     * @param token The token to revoke
     */
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            log.info("Revoked refresh token: {}", token);
        });
    }
    
    /**
     * Revoke all refresh tokens for a user
     * 
     * @param userId The user ID
     */
    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
        log.info("Revoked all refresh tokens for user ID: {}", userId);
    }
    
    /**
     * Delete all expired tokens (maintenance task)
     */
    @Transactional
    public void deleteExpiredTokens() {
        refreshTokenRepository.deleteAllExpired(LocalDateTime.now());
        log.info("Deleted all expired refresh tokens");
    }
    
    /**
     * Get count of valid tokens for a user
     * 
     * @param userId The user ID
     * @return Count of valid tokens
     */
    public long getValidTokenCount(Long userId) {
        return refreshTokenRepository.countValidTokensByUserId(userId, LocalDateTime.now());
    }
}
