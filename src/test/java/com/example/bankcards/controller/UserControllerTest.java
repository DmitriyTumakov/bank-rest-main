package com.example.bankcards.controller;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.UserLoginRequest;
import com.example.bankcards.util.UserRegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private UserDTO userDto;
    private UserRegisterRequest registerRequest;
    private UserLoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        userDto = new UserDTO();
        userDto.setId(1L);
        userDto.setUsername("testuser");

        registerRequest = new UserRegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setPassword("password123");

        loginRequest = new UserLoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    void register_ShouldCallServiceAndReturnUserId() throws Exception {
        Long userId = 1L;
        when(userService.createUser(any(UserRegisterRequest.class))).thenReturn(userId);

        String jsonRequest = objectMapper.writeValueAsString(registerRequest);

        mockMvc.perform(post("/profile/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        verify(userService).createUser(any(UserRegisterRequest.class));
    }

    @Test
    void login_ShouldCallServiceAndReturnToken() throws Exception {
        String token = "mocked-jwt-token";
        when(userService.login(anyString(), anyString())).thenReturn(token);

        String jsonRequest = objectMapper.writeValueAsString(loginRequest);

        mockMvc.perform(post("/profile/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(content().string(token));

        verify(userService).login(anyString(), anyString());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getUser_ShouldCallServiceAndReturnUserDTO() throws Exception {
        Long userId = 1L;
        when(userService.getUser(eq(userId))).thenReturn(userDto);

        mockMvc.perform(get("/profile/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.username").value("testuser"));

        verify(userService).getUser(eq(userId));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getUser_ShouldReturnNotFound_WhenUserDoesNotExist() throws Exception {
        Long userId = 999L;
        when(userService.getUser(eq(userId))).thenThrow(new NotFoundException("User not found"));

        mockMvc.perform(get("/profile/" + userId))
                .andExpect(status().isNotFound());

        verify(userService).getUser(eq(userId));
    }
}