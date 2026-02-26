package com.hospital.ehrbase.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * CORS configuration to allow cross-origin requests
 * Necessary for Flutter web/mobile apps to connect to the backend
 * 
 * @author Ulises BGZ
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Value("${cors.allowed-methods}")
    private List<String> allowedMethods;

    @Value("${cors.allowed-headers}")
    private List<String> allowedHeaders;

    @Value("${cors.allow-credentials}")
    private boolean allowCredentials;

    @Value("${cors.max-age}")
    private long maxAge;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow all origins that match the pattern
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        
        // Specific origins from config
        configuration.setAllowedOrigins(allowedOrigins);
        
        // HTTP methods
        configuration.setAllowedMethods(allowedMethods);
        
        // Headers
        configuration.setAllowedHeaders(allowedHeaders);
        
        // Allow credentials (cookies, auth headers)
        configuration.setAllowCredentials(allowCredentials);
        
        // Expose Authorization header
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        
        // Max age for preflight requests
        configuration.setMaxAge(maxAge);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
