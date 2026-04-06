package com.mfa.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfa.demo.dto.request.LoginRequest;
import com.mfa.demo.dto.request.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.DisplayName.class)
class MfaDemoApplicationTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    // ─── Context ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("1. Application context loads")
    void contextLoads() { /* passes if no exception */ }

    // ─── Register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("2. Register – valid payload returns 201 with token")
    void registerSuccess() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser");
        req.setEmail("test@mfa.local");
        req.setPassword("Test@1234");
        req.setConfirmPassword("Test@1234");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("3. Register – duplicate username returns 409")
    void registerDuplicate() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser");        // already registered above
        req.setEmail("other@mfa.local");
        req.setPassword("Test@1234");
        req.setConfirmPassword("Test@1234");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("4. Register – mismatched passwords returns 400")
    void registerPasswordMismatch() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("newuser2");
        req.setEmail("u2@mfa.local");
        req.setPassword("Test@1234");
        req.setConfirmPassword("Different@99");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ─── Login ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("5. Login – valid credentials return 200 with token")
    void loginSuccess() throws Exception {
        // Ensure user exists (seed independently)
        RegisterRequest reg = new RegisterRequest();
        reg.setUsername("loginuser");
        reg.setEmail("login@mfa.local");
        reg.setPassword("Login@1234");
        reg.setConfirmPassword("Login@1234");
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reg)));

        LoginRequest req = new LoginRequest();
        req.setUsername("loginuser");
        req.setPassword("Login@1234");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").exists());
    }

    @Test
    @DisplayName("6. Login – wrong password returns 401")
    void loginWrongPassword() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");          // seeded by DataSeeder
        req.setPassword("WrongPass!");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    // ─── Protected endpoint ───────────────────────────────────────────────────

    @Test
    @DisplayName("7. Protected endpoint – no token returns 403")
    void protectedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. Protected endpoint – with valid token returns 200")
    void protectedWithToken() throws Exception {
        // Register + login to get a token
        RegisterRequest reg = new RegisterRequest();
        reg.setUsername("protecteduser");
        reg.setEmail("protected@mfa.local");
        reg.setPassword("Secure@99");
        reg.setConfirmPassword("Secure@99");

        String regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(regResult)
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("protecteduser"));
    }
}
