package com.hospital.ehrbase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Main application class for EHRBase Hospital System
 * 
 * This application integrates:
 * - Spring Boot 3.5.9
 * - Spring Security with JWT
 * - EHRBase (openEHR) integration
 * - PostgreSQL databases
 * 
 * @author Ulises BGZ
 * @version 1.0.0
 */
@SpringBootApplication
public class Application extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        
        System.out.println("\n" +
            "========================================\n" +
            "  EHRBase Hospital System - STARTED\n" +
            "========================================\n" +
            "  API Base URL: http://localhost:8081/api\n" +
            "  Auth Endpoints:\n" +
            "    - POST /api/auth/login\n" +
            "    - POST /api/auth/signup\n" +
            "    - GET  /api/auth/validate\n" +
            "  User Endpoints:\n" +
            "    - GET  /api/users\n" +
            "    - GET  /api/users/{id}\n" +
            "  EHR Endpoints:\n" +
            "    - POST /api/ehr/create\n" +
            "    - GET  /api/ehr/{ehrId}\n" +
            "========================================\n"
        );
    }

    /**
     * Password encoder bean for BCrypt hashing
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
