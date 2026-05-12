package com.finance.tracker.auth;

import com.finance.tracker.BaseIntegrationTest;
import com.finance.tracker.auth.dto.AuthResponse;
import com.finance.tracker.auth.dto.LoginRequest;
import com.finance.tracker.auth.dto.RefreshTokenRequest;
import com.finance.tracker.auth.dto.RegisterRequest;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest extends BaseIntegrationTest {

    @Test
    void register_WithValidData_ShouldReturn201() throws Exception {
        // Arrange
        RegisterRequest request = new RegisterRequest(
            "newuser", "new@example.com", "password123"
        );
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(response, AuthResponse.class);
        assertNotNull(authResponse.accessToken());
        assertNotNull(authResponse.refreshToken());
        assertEquals("Bearer", authResponse.tokenType());
    }

    @Test
    void register_WithDuplicateUsername_ShouldReturn409() throws Exception {
        // Arrange
        RegisterRequest request1 = new RegisterRequest(
            "testuser", "test1@example.com", "password123"
        );
        RegisterRequest request2 = new RegisterRequest(
            "testuser", "test2@example.com", "password456"
        );
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    void register_WithDuplicateEmail_ShouldReturn409() throws Exception {
        // Arrange
        RegisterRequest request1 = new RegisterRequest(
            "user1", "test@example.com", "password123"
        );
        RegisterRequest request2 = new RegisterRequest(
            "user2", "test@example.com", "password456"
        );
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    void login_WithValidCredentials_ShouldReturnTokens() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest(
            "testuser", "test@example.com", "password123"
        );
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());
        
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(response, AuthResponse.class);
        assertNotNull(authResponse.accessToken());
        assertNotNull(authResponse.refreshToken());
        assertEquals("Bearer", authResponse.tokenType());
    }

    @Test
    void login_WithInvalidPassword_ShouldReturn401() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest(
            "testuser", "test@example.com", "password123"
        );
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());
        
        LoginRequest loginRequest = new LoginRequest("testuser", "wrongpassword");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WithNonExistentUser_ShouldReturn401() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("nonexistent", "password123");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_WithoutToken_ShouldReturn401() throws Exception {
        int status = mockMvc.perform(get("/api/accounts"))
                .andReturn().getResponse().getStatus();

        assertTrue(status == 401 || status == 403,
            "Expected 401 or 403 but got " + status);
    }

    @Test
    void protectedEndpoint_WithValidToken_ShouldReturn200() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/accounts")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void me_WithValidToken_ShouldReturnUserProfile() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void refresh_WithValidToken_ShouldReturnNewTokens() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest(
            "testuser", "test@example.com", "password123"
        );
        
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String registerResponse = registerResult.getResponse().getContentAsString();
        AuthResponse registerAuthResponse = objectMapper.readValue(registerResponse, AuthResponse.class);
        String refreshToken = registerAuthResponse.refreshToken();
        
        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(refreshToken);
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(response, AuthResponse.class);
        assertNotNull(authResponse.accessToken());
        assertNotNull(authResponse.refreshToken());
        assertNotEquals(refreshToken, authResponse.refreshToken());
    }

    @Test
    void logout_WithValidToken_ShouldReturn204() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest(
            "testuser", "test@example.com", "password123"
        );
        
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String registerResponse = registerResult.getResponse().getContentAsString();
        AuthResponse registerAuthResponse = objectMapper.readValue(registerResponse, AuthResponse.class);
        String refreshToken = registerAuthResponse.refreshToken();
        
        RefreshTokenRequest logoutRequest = new RefreshTokenRequest(refreshToken);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(logoutRequest)))
                .andExpect(status().isNoContent());
    }
}