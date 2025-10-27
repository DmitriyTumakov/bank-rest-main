package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.CardEntity;
import com.example.bankcards.service.AdminService;
import com.example.bankcards.util.CardCreationRequest;
import com.example.bankcards.util.CardStatus;
import com.example.bankcards.util.CardType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private CardDTO cardDto;
    private CardEntity cardEntity;

    @BeforeEach
    void setUp() {
        cardDto = new CardDTO();
        cardDto.setId(1L);
        cardDto.setCardNumber("1234567890123456");

        cardEntity = new CardEntity();
        cardEntity.setId(1L);
        cardEntity.setCardNumber("1234567890123456");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_ShouldReturnCardDto_WhenValidRequest() throws Exception {
        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber("1234567890123456");
        request.setOwnerId(1L);
        request.setCardType(CardType.DEBIT);

        when(adminService.createCard(any(CardCreationRequest.class))).thenReturn(cardDto);

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/admin/create-card")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.cardNumber").value("1234567890123456"));

        verify(adminService).createCard(any(CardCreationRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCard_ShouldReturnBadRequest_WhenJsonIsInvalid() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/admin/create-card")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(adminService, never()).createCard(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllCards_ShouldReturnListOfCards() throws Exception {
        CardEntity card1 = new CardEntity();
        card1.setId(1L);
        card1.setCardNumber("1234567890123456");

        CardEntity card2 = new CardEntity();
        card2.setId(2L);
        card2.setCardNumber("9876543210987654");

        List<CardEntity> cards = List.of(card1, card2);

        when(adminService.getAllCards()).thenReturn(cards);

        mockMvc.perform(get("/admin/get-all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].cardNumber").value("1234567890123456"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].cardNumber").value("9876543210987654"));

        verify(adminService).getAllCards();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCard_ShouldCallServiceAndReturnOk() throws Exception {
        Long cardId = 1L;

        doNothing().when(adminService).deleteCard(cardId);

        mockMvc.perform(delete("/admin/delete/{id}", cardId))
                .andExpect(status().isOk());

        verify(adminService).deleteCard(cardId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void lockCard_ShouldCallServiceAndReturnOk() throws Exception {
        Long cardId = 1L;

        doNothing().when(adminService).changeCardStatus(eq(cardId), eq(CardStatus.LOCKED));

        mockMvc.perform(patch("/admin/lock/{id}", cardId))
                .andExpect(status().isOk());

        verify(adminService).changeCardStatus(cardId, CardStatus.LOCKED);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void activateCard_ShouldCallServiceAndReturnOk() throws Exception {
        Long cardId = 1L;

        doNothing().when(adminService).changeCardStatus(eq(cardId), eq(CardStatus.ACTIVE));

        mockMvc.perform(patch("/admin/activate/{id}", cardId))
                .andExpect(status().isOk());

        verify(adminService).changeCardStatus(cardId, CardStatus.ACTIVE);
    }

    @Test
    void createCard_ShouldReturnForbidden_WhenNotAuthenticated() throws Exception {
        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber("1234567890123456");
        request.setOwnerId(1L);
        request.setCardType(CardType.DEBIT);

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/admin/create-card")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isUnauthorized());

        verify(adminService, never()).createCard(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void createCard_ShouldReturnForbidden_WhenUserHasWrongRole() throws Exception {
        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber("1234567890123456");
        request.setOwnerId(1L);
        request.setCardType(CardType.DEBIT);

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/admin/create-card")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isForbidden());

        verify(adminService, never()).createCard(any());
    }
}