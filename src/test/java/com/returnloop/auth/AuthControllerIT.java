package com.returnloop.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.returnloop.auth.dto.LoginRequest;
import com.returnloop.auth.dto.RegisterRequest;
import com.returnloop.notification.NotificationChannel;
import com.returnloop.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AuthControllerIT extends IntegrationTestBase {

    @Test
    void register_validBuyer_returns201() throws Exception {
        RegisterRequest req = new RegisterRequest(
                "Alice Buyer",
                "alice-it@test.local",
                "Passw0rd!",
                "01712345678",
                "BUYER",
                null,
                null,
                NotificationChannel.EMAIL
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice-it@test.local"))
                .andExpect(jsonPath("$.role").value("BUYER"));
    }

    @Test
    void login_validCredentials_returns200WithJwt() throws Exception {
        String email = "login-it@test.local";
        registerAndLogin("BUYER", email);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new LoginRequest(email, "Passw0rd!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(email));
    }

    @Test
    void login_wrongPassword_returns401() throws Exception {
        String email = "wrongpw-it@test.local";
        registerAndLogin("BUYER", email);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new LoginRequest(email, "WrongPass123!"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}
