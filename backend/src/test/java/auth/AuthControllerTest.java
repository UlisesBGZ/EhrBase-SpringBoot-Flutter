package com.hospital.ehrbase.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.ehrbase.auth.dto.LoginRequest;
import com.hospital.ehrbase.auth.dto.SignupRequest;
import com.hospital.ehrbase.auth.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController
 * Tests authentication endpoints: login, signup, validate, create-admin
 * 
 * @author Ulises BGZ
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Test 1: Successful login with valid credentials
     */
    @Test
    void testLoginSuccess() throws Exception {
        // First create a user
        SignupRequest signupRequest = new SignupRequest(
            "testuser",
            "test@hospital.com",
            "Test1234!",
            "Test",
            "User",
            User.Role.USER
        );
        
        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated());

        // Then login
        LoginRequest loginRequest = new LoginRequest("testuser", "Test1234!");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@hospital.com"));
    }

    /**
     * Test 2: Login with invalid username
     */
    @Test
    void testLoginInvalidUsername() throws Exception {
        LoginRequest loginRequest = new LoginRequest("nonexistent", "password");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Test 3: Login with wrong password
     */
    @Test
    void testLoginWrongPassword() throws Exception {
        // Create user first
        SignupRequest signupRequest = new SignupRequest(
            "testuser2",
            "test2@hospital.com",
            "Correct123!",
            "Test",
            "User",
            User.Role.USER
        );
        
        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated());

        // Try login with wrong password
        LoginRequest loginRequest = new LoginRequest("testuser2", "WrongPassword");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Test 4: Successful signup with valid data
     */
    @Test
    void testSignupSuccess() throws Exception {
        SignupRequest signupRequest = new SignupRequest(
            "newuser",
            "newuser@hospital.com",
            "Strong123!",
            "New",
            "User",
            User.Role.USER
        );

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("newuser"))
                .andExpect(jsonPath("$.email").value("newuser@hospital.com"));
    }

    /**
     * Test 5: Signup with duplicate username
     */
    @Test
    void testSignupDuplicateUsername() throws Exception {
        SignupRequest signupRequest = new SignupRequest(
            "duplicateuser",
            "user1@hospital.com",
            "Pass123!",
            "User",
            "One",
            User.Role.USER
        );

        // First signup
        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated());

        // Try to signup with same username but different email
        signupRequest.setEmail("user2@hospital.com");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test 6: Signup with duplicate email
     */
    @Test
    void testSignupDuplicateEmail() throws Exception {
        SignupRequest signupRequest = new SignupRequest(
            "user1",
            "duplicate@hospital.com",
            "Pass123!",
            "User",
            "One",
            User.Role.USER
        );

        // First signup
        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated());

        // Try to signup with same email but different username
        signupRequest.setUsername("user2");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test 7: Validate valid token
     */
    @Test
    void testValidateTokenValid() throws Exception {
        // Create and login user
        SignupRequest signupRequest = new SignupRequest(
            "tokenuser",
            "token@hospital.com",
            "Token123!",
            "Token",
            "User",
            User.Role.USER
        );
        
        String response = mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extract token
        String token = objectMapper.readTree(response).get("token").asText();

        // Validate token
        mockMvc.perform(get("/auth/validate")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    /**
     * Test 8: Validate invalid token
     */
    @Test
    void testValidateTokenInvalid() throws Exception {
        mockMvc.perform(get("/auth/validate")
                .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Test 9: Validate without token
     */
    @Test
    void testValidateTokenMissing() throws Exception {
        mockMvc.perform(get("/auth/validate"))
                .andExpect(status().isUnauthorized());
    }

    /**
     * Test 10: Create admin user
     */
    @Test
    void testCreateAdmin() throws Exception {
        SignupRequest signupRequest = new SignupRequest(
            "adminuser",
            "admin@hospital.com",
            "Admin123!",
            "Admin",
            "User",
            User.Role.ADMIN
        );

        mockMvc.perform(post("/auth/create-admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    /**
     * Test 11: Signup with invalid email format
     */
    @Test
    void testSignupInvalidEmail() throws Exception {
        SignupRequest signupRequest = new SignupRequest(
            "testuser3",
            "invalidemail",
            "Pass123!",
            "Test",
            "User",
            User.Role.USER
        );

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest());
    }

    /**
     * Test 12: Health check endpoint
     */
    @Test
    void testAuthHealthCheck() throws Exception {
        mockMvc.perform(get("/auth/health"))
                .andExpect(status().isOk());
    }
}
