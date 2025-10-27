package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.CardEntity;
import com.example.bankcards.entity.LockRequestEntity;
import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.TransactionException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.LockRequestRepository;
import com.example.bankcards.util.CardLockRequest;
import com.example.bankcards.util.LockRequestStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private LockRequestRepository lockRequestRepository;

    @Mock
    private ModelMapper modelMapper;

    private CardService cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardService(cardRepository, lockRequestRepository, modelMapper);
    }

    @Test
    void sendLockRequest_ShouldSaveLockRequest_WhenCardExists() {
        Long cardId = 1L;
        String reason = "Lost card";
        UserEntity user = new UserEntity();
        user.setId(1L);

        CardEntity card = new CardEntity();
        card.setId(cardId);

        CardLockRequest lockRequest = new CardLockRequest();
        lockRequest.setCardId(cardId);
        lockRequest.setReason(reason);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(lockRequestRepository.save(any(LockRequestEntity.class))).thenAnswer(i -> i.getArgument(0));

        cardService.sendLockRequest(user, lockRequest);

        verify(cardRepository).findById(cardId);
        verify(lockRequestRepository).save(any(LockRequestEntity.class));

        ArgumentCaptor<LockRequestEntity> captor = ArgumentCaptor.forClass(LockRequestEntity.class);
        verify(lockRequestRepository).save(captor.capture());
        LockRequestEntity savedEntity = captor.getValue();
        assertEquals(user, savedEntity.getOwner());
        assertEquals(card, savedEntity.getCard());
        assertEquals(LockRequestStatus.CREATED, savedEntity.getRequestStatus());
        assertEquals(reason, savedEntity.getReason());
        assertNotNull(savedEntity.getRequestDate());
    }

    @Test
    void sendLockRequest_ShouldThrowNotFoundException_WhenCardDoesNotExist() {
        Long cardId = 999L;
        UserEntity user = new UserEntity();
        CardLockRequest lockRequest = new CardLockRequest();
        lockRequest.setCardId(cardId);

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException thrown = assertThrows(NotFoundException.class, () -> {
            cardService.sendLockRequest(user, lockRequest);
        });

        assertEquals("Card not found!", thrown.getMessage());
        verify(cardRepository).findById(cardId);
        verify(lockRequestRepository, never()).save(any());
    }

    @Test
    void getMyCards_ShouldReturnPageOfCardDTOs_WhenCardsExist() {
        Long userId = 1L;
        int page = 0;

        CardEntity card1 = new CardEntity();
        card1.setId(1L);
        CardEntity card2 = new CardEntity();
        card2.setId(2L);

        List<CardEntity> cards = List.of(card1, card2);

        CardDTO cardDto1 = new CardDTO();
        cardDto1.setId(1L);
        CardDTO cardDto2 = new CardDTO();
        cardDto2.setId(2L);

        when(cardRepository.findByOwnerId(userId)).thenReturn(cards);
        when(modelMapper.map(card1, CardDTO.class)).thenReturn(cardDto1);
        when(modelMapper.map(card2, CardDTO.class)).thenReturn(cardDto2);

        Page<CardDTO> result = cardService.getMyCards(userId, page);

        assertEquals(2, result.getTotalElements());
        assertEquals(cardDto1, result.getContent().get(0));

        verify(cardRepository).findByOwnerId(userId);
        verify(modelMapper).map(card1, CardDTO.class);
        verify(modelMapper).map(card2, CardDTO.class);
    }

    @Test
    void getMyCards_ShouldReturnEmptyPage_WhenNoCardsFound() {
        Long userId = 1L;
        int page = 0;

        when(cardRepository.findByOwnerId(userId)).thenReturn(Collections.emptyList());

        Page<CardDTO> result = cardService.getMyCards(userId, page);

        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(cardRepository).findByOwnerId(userId);
    }

    @Test
    void getBalance_ShouldReturnBalance_WhenCardExists() {
        Long cardId = 1L;
        Long balance = 1000L;

        CardEntity card = new CardEntity();
        card.setId(cardId);
        card.setBalance(balance);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        Long result = cardService.getBalance(cardId);

        assertEquals(balance, result);
        verify(cardRepository).findById(cardId);
    }

    @Test
    void getBalance_ShouldThrowNotFoundException_WhenCardDoesNotExist() {
        Long cardId = 999L;

        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException thrown = assertThrows(NotFoundException.class, () -> {
            cardService.getBalance(cardId);
        });

        assertEquals("Card not found!", thrown.getMessage());
        verify(cardRepository).findById(cardId);
    }

    @Test
    void transfer_ShouldWithdrawFromSenderAndDepositToReceiver() {
        Long senderId = 1L;
        Long receiverId = 2L;
        Long amount = 500L;

        CardEntity sender = new CardEntity();
        sender.setId(senderId);
        sender.setBalance(1000L);

        CardEntity receiver = new CardEntity();
        receiver.setId(receiverId);
        receiver.setBalance(200L);

        when(cardRepository.findById(senderId)).thenReturn(Optional.of(sender));
        when(cardRepository.findById(receiverId)).thenReturn(Optional.of(receiver));

        cardService.transfer(senderId, receiverId, amount);

        assertEquals(500L, sender.getBalance());
        assertEquals(700L, receiver.getBalance());

        verify(cardRepository, times(2)).save(any(CardEntity.class));
        verify(cardRepository).save(sender);
        verify(cardRepository).save(receiver);
    }

    @Test
    void transfer_ShouldThrowTransactionException_WhenSenderCardDoesNotExist() {
        Long senderId = 999L;
        Long receiverId = 2L;
        Long amount = 500L;

        when(cardRepository.findById(senderId)).thenReturn(Optional.empty());

        TransactionException thrown = assertThrows(TransactionException.class, () -> {
            cardService.transfer(senderId, receiverId, amount);
        });

        assertEquals("Sender card not found!", thrown.getMessage());
        verify(cardRepository).findById(senderId);
        verify(cardRepository, never()).findById(receiverId);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void transfer_ShouldThrowTransactionException_WhenReceiverCardDoesNotExist() {
        Long senderId = 1L;
        Long receiverId = 999L;
        Long amount = 500L;

        CardEntity sender = new CardEntity();
        sender.setId(senderId);
        sender.setBalance(1000L);

        when(cardRepository.findById(senderId)).thenReturn(Optional.of(sender));
        when(cardRepository.findById(receiverId)).thenReturn(Optional.empty());

        TransactionException thrown = assertThrows(TransactionException.class, () -> {
            cardService.transfer(senderId, receiverId, amount);
        });

        assertEquals("Receiver card not found!", thrown.getMessage());
        verify(cardRepository).findById(senderId);
        verify(cardRepository).findById(receiverId);
        verify(cardRepository, never()).save(any());
    }

    @Test
    void transfer_ShouldThrowTransactionException_WhenReceiverCardDontHaveEnoughMoney() {
        Long senderId = 1L;
        Long receiverId = 2L;
        Long amount = 500L;

        CardEntity sender = new CardEntity();
        sender.setId(senderId);
        sender.setBalance(400L);

        CardEntity receiver = new CardEntity();
        sender.setId(receiverId);
        sender.setBalance(0L);

        when(cardRepository.findById(senderId)).thenReturn(Optional.of(sender));
        when(cardRepository.findById(receiverId)).thenReturn(Optional.of(receiver));

        TransactionException thrown = assertThrows(TransactionException.class, () -> {
            cardService.transfer(senderId, receiverId, amount);
        });

        assertEquals("You do not have enough money!", thrown.getMessage());
        verify(cardRepository).findById(senderId);
        verify(cardRepository).findById(receiverId);
        verify(cardRepository, never()).save(any());
    }
}