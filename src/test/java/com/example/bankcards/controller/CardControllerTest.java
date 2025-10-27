package com.example.bankcards.controller;

import com.example.bankcards.WithMockUserEntity;
import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.CardEntity;
import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardLockRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardService cardService;

    @MockitoBean
    private CardRepository cardRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private CardDTO cardDto;
    private CardEntity cardEntity;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        cardDto = new CardDTO();
        cardDto.setId(1L);
        cardDto.setCardNumber("1234567890123456");

        cardEntity = new CardEntity();
        cardEntity.setId(1L);
        cardEntity.setCardNumber("1234567890123456");

        user = new UserEntity();
        user.setId(1L);
        user.setUsername("testuser");
    }

    @Test
    @WithMockUserEntity(id = 1L)
    void sendLockRequest_ShouldCallServiceAndReturnOk_WhenValidRequest() throws Exception {
        CardLockRequest request = new CardLockRequest();
        request.setCardId(1L);
        request.setReason("Lost card");

        doNothing().when(cardService).sendLockRequest(any(UserEntity.class), any(CardLockRequest.class));

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/my-cards/lock-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());

        verify(cardService).sendLockRequest(any(UserEntity.class), any(CardLockRequest.class));
    }

    @Test
    @WithMockUserEntity(id = 1L)
    void sendLockRequest_ShouldReturnNotFound_WhenCardDoesNotExist() throws Exception {
        CardLockRequest request = new CardLockRequest();
        request.setCardId(999L);
        request.setReason("Lost card");

        doThrow(new NotFoundException("Card not found"))
                .when(cardService).sendLockRequest(any(UserEntity.class), any(CardLockRequest.class));

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/my-cards/lock-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound());

        verify(cardService).sendLockRequest(any(UserEntity.class), any(CardLockRequest.class));
    }

    @Test
    @WithMockUserEntity(id = 1L)
    void getMyCards_ShouldReturnPageOfCards_WhenValidRequest() throws Exception {
        List<CardEntity> cardEntities = List.of(cardEntity);
        List<CardDTO> cards = List.of(cardDto);
        Page<CardDTO> page = new PageImpl<>(cards);

        when(cardService.getMyCards(anyLong(), anyInt())).thenReturn(page);
        doNothing().when(cardService).sendLockRequest(any(UserEntity.class), any(CardLockRequest.class));

        mockMvc.perform(get("/my-cards/0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].cardNumber").value("1234567890123456"));

        verify(cardService).getMyCards(anyLong(), anyInt());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void transfer_ShouldCallServiceAndReturnOk_WhenValidRequest() throws Exception {
        Long sendCardId = 1L;
        Long receiveCardId = 2L;
        Long amount = 100L;

        doNothing().when(cardService).transfer(sendCardId, receiveCardId, amount);

        String jsonRequest = """
            {
                "sendCardId": 1,
                "receiveCardId": 2,
                "amount": 100
            }
            """;

        mockMvc.perform(post("/my-cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());

        verify(cardService).transfer(eq(sendCardId), eq(receiveCardId), eq(amount));
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void getBalance_ShouldReturnBalance_WhenValidRequest() throws Exception {
        Long cardId = 1L;
        Long balance = 1000L;

        when(cardService.getBalance(cardId)).thenReturn(balance);

        mockMvc.perform(get("/my-cards/balance/{id}", cardId))
                .andExpect(status().isOk())
                .andExpect(content().string("1000"));

        verify(cardService).getBalance(cardId);
    }

    @Test
    void sendLockRequest_ShouldReturnForbidden_WhenNotAuthenticated() throws Exception {
        CardLockRequest request = new CardLockRequest();
        request.setCardId(1L);
        request.setReason("Lost card");

        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/my-cards/lock-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isUnauthorized());

        verify(cardService, never()).sendLockRequest(any(), any());
    }

    @Test
    @WithMockUser(roles = {"USER"})
    void transfer_ShouldReturnBadRequest_WhenJsonIsInvalid() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/my-cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(cardService, never()).transfer(anyLong(), anyLong(), anyLong());
    }
}