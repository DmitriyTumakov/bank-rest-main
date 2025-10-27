package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.CardEntity;
import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.exception.CardException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardCreationRequest;
import com.example.bankcards.util.CardStatus;
import com.example.bankcards.util.CardType;
import org.hibernate.annotations.NotFound;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(cardRepository, userRepository, modelMapper);
    }

    @Test
    void createCard_ShouldCreateCardAndReturnDto_WhenCardNumberDoesNotExistAndUserExists() {
        String cardNumber = "1234567890123456";
        Long ownerId = 1L;

        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber(cardNumber);
        request.setOwnerId(ownerId);
        request.setCardType(CardType.DEBIT);

        UserEntity user = new UserEntity();
        user.setId(ownerId);

        CardEntity cardEntity = CardEntity.builder()
                .ownerId(user)
                .cardNumber(cardNumber)
                .type(CardType.DEBIT)
                .status(CardStatus.INACTIVE)
                .balance(0L)
                .isDeleted(false)
                .build();

        CardDTO cardDto = new CardDTO();

        when(cardRepository.findByCardNumber(cardNumber)).thenReturn(Optional.empty());
        when(userRepository.findById(ownerId)).thenReturn(Optional.of(user));
        when(cardRepository.save(any(CardEntity.class))).thenReturn(cardEntity);
        when(modelMapper.map(any(CardEntity.class), eq(CardDTO.class))).thenReturn(cardDto);

        CardDTO result = adminService.createCard(request);

        assertEquals(cardDto, result);

        verify(cardRepository).findByCardNumber(cardNumber);
        verify(userRepository).findById(ownerId);
        verify(cardRepository).save(any(CardEntity.class));
        verify(modelMapper).map(cardEntity, CardDTO.class);
    }

    @Test
    void createCard_ShouldThrowCardStatusException_WhenCardNumberAlreadyExists() {
        String cardNumber = "1234567890123456";
        Long ownerId = 1L;

        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber(cardNumber);
        request.setOwnerId(ownerId);

        when(cardRepository.findByCardNumber(cardNumber)).thenReturn(Optional.of(new CardEntity()));

        CardException thrown = assertThrows(CardException.class, () -> {
            adminService.createCard(request);
        });

        assertEquals("Card number already exists", thrown.getMessage());
        verify(cardRepository).findByCardNumber(cardNumber);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void createCard_ShouldThrowNotFoundException_WhenUserDoesNotExist() {
        String cardNumber = "1234567890123456";
        Long ownerId = 999L;

        CardCreationRequest request = new CardCreationRequest();
        request.setCardNumber(cardNumber);
        request.setOwnerId(ownerId);

        when(cardRepository.findByCardNumber(cardNumber)).thenReturn(Optional.empty());
        when(userRepository.findById(ownerId)).thenReturn(Optional.empty());

        NotFoundException thrown = assertThrows(NotFoundException.class, () -> {
            adminService.createCard(request);
        });

        assertEquals("User not found", thrown.getMessage());
        verify(cardRepository).findByCardNumber(cardNumber);
        verify(userRepository).findById(ownerId);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void getAllCards_ShouldReturnAllCards() {
        List<CardEntity> cards = List.of(new CardEntity(), new CardEntity());
        when(cardRepository.findAll()).thenReturn(cards);

        List<CardEntity> result = adminService.getAllCards();

        assertEquals(cards, result);
        verify(cardRepository).findAll();
    }

    @Test
    void getAllCards_ShouldReturnEmptyList_WhenNoCardsExist() {
        when(cardRepository.findAll()).thenReturn(Collections.emptyList());

        List<CardEntity> result = adminService.getAllCards();

        assertTrue(result.isEmpty());
        verify(cardRepository).findAll();
    }

    @Test
    void deleteCard_ShouldMarkCardAsDeleted_WhenCardExists() {
        Long cardId = 1L;

        CardEntity card = new CardEntity();
        card.setId(cardId);
        card.setDeleted(false);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        adminService.deleteCard(cardId);

        assertTrue(card.isDeleted());
        verify(cardRepository).findById(cardId);
        verify(cardRepository).save(card);
    }

    @Test
    void deleteCard_ShouldThrowNotFoundException_WhenCardDoesNotExist() {
        Long cardId = 999L;

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException thrown = assertThrows(NotFoundException.class, () -> {
            adminService.deleteCard(cardId);
        });

        assertEquals("Card not found", thrown.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void changeCardStatus_ShouldUpdateStatus_WhenCardExistsAndStatusIsDifferent() {
        Long cardId = 1L;
        CardStatus newStatus = CardStatus.ACTIVE;

        CardEntity card = new CardEntity();
        card.setId(cardId);
        card.setStatus(CardStatus.INACTIVE);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        adminService.changeCardStatus(cardId, newStatus);

        assertEquals(newStatus, card.getStatus());
        verify(cardRepository).findById(cardId);
        verify(cardRepository).save(card);
    }

    @Test
    void changeCardStatus_ShouldThrowNotFoundException_WhenCardDoesNotExist() {
        Long cardId = 999L;
        CardStatus newStatus = CardStatus.ACTIVE;

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException thrown = assertThrows(NotFoundException.class, () -> {
            adminService.changeCardStatus(cardId, newStatus);
        });

        assertEquals("Card not found", thrown.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void changeCardStatus_ShouldThrowCardStatusException_WhenStatusIsSame() {
        Long cardId = 1L;
        CardStatus currentStatus = CardStatus.ACTIVE;

        CardEntity card = new CardEntity();
        card.setId(cardId);
        card.setStatus(currentStatus);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        CardException thrown = assertThrows(CardException.class, () -> {
            adminService.changeCardStatus(cardId, currentStatus);
        });

        assertEquals("Card status is already ACTIVE", thrown.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).save(any());
    }
}