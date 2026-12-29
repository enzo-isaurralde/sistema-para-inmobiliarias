package com.inmobiliaria.real_estate_system.controller;

import com.inmobiliaria.real_estate_system.dto.request.UserLoginRequest;
import com.inmobiliaria.real_estate_system.dto.request.UserRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JsonMapper jsonMapper;  // <-- Jackson 3 de Boot 4

    @Test
    void register_devuelve200ConToken() throws Exception {
        UserRegisterRequest req = new UserRegisterRequest();
        req.setUsername("nuevo_user_test");
        req.setEmail("nuevo_user_test@test.com");
        req.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.username").value("nuevo_user_test"))
                .andExpect(jsonPath("$.data.user.role").value("USER"));
    }

    @Test
    void login_conCredencialesInvalidasDevuelve400() throws Exception {
        UserLoginRequest req = new UserLoginRequest();
        req.setUsername("no_existe");
        req.setPassword("incorrecta");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/admin/houses"))
                .andExpect(status().isUnauthorized());
    }
}