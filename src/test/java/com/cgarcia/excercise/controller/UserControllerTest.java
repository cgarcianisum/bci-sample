package com.cgarcia.excercise.controller;

import com.cgarcia.excercise.dto.UserRequest;
import com.cgarcia.excercise.dto.UserResponse;
import com.cgarcia.excercise.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService; // Mock del servicio

    @Autowired
    private ObjectMapper objectMapper;


    // 1. Registro exitoso → 201
    @Test
    void register_success() throws Exception {
        UserResponse response = UserResponse.builder()
                .id("abc123")
                .token("jwt-token")
                .active(true)
                .build();

        when(userService.register(any(UserRequest.class))).thenReturn(response);

        UserRequest req = new UserRequest();
        req.setName("Juan Perez");
        req.setEmail("juan@test.com");
        req.setPassword("Password1");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("abc123"))
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.active").value(true));
    }


    // 2. Email inválido → 400
    @Test
    void register_invalidEmail() throws Exception {
        UserRequest req = new UserRequest();
        req.setName("Test");
        req.setEmail("invalid-email");
        req.setPassword("Password1");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje")
                        .value("Correo con formato inválido (aaaaaaa@dominio.cl)"));
    }


    // 3. Password inválida → 400
    @Test
    void register_invalidPassword() throws Exception {
        UserRequest req = new UserRequest();
        req.setName("Test");
        req.setEmail("valid@test.com");
        req.setPassword("123"); // inválida

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje")
                        .value("Contraseña inválida. Formato esperado: mínimo 8 caracteres, con al menos una mayúscula, una minúscula y un número"));
    }


    // 4. Email duplicado → 409
    @Test
    void register_emailAlreadyExists() throws Exception {

        when(userService.register(any(UserRequest.class)))
                .thenThrow(new RuntimeException("El correo ya registrado"));

        UserRequest req = new UserRequest();
        req.setName("Test");
        req.setEmail("dup@test.com");
        req.setPassword("Password1");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El correo ya registrado"));
    }
}
