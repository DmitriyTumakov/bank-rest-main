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
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository cardRepository;
    private final LockRequestRepository lockRequestRepository;
    private final ModelMapper modelMapper;

    private final int PAGE_SIZE = 10;

    public void sendLockRequest (UserEntity user, CardLockRequest lockRequest) {
        Optional<CardEntity> cardEntity = cardRepository.findById(lockRequest.getCardId());
        if (cardEntity.isPresent()) {
            CardEntity card = cardEntity.get();
            LockRequestEntity lockRequestEntity = LockRequestEntity.builder()
                    .owner(user)
                    .card(card)
                    .requestDate(LocalDateTime.now())
                    .requestStatus(LockRequestStatus.CREATED)
                    .reason(lockRequest.getReason()).build();
            lockRequestRepository.save(lockRequestEntity);
        } else {
            throw new NotFoundException("Card not found!");
        }
    }

    public Page<CardDTO> getMyCards(Long id, int page) {
        List<CardEntity> cards = cardRepository.findByOwnerId(id);
        Pageable pageable = PageRequest.of(page, 10);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), cards.size());
        List<CardDTO> cardDTOS = (start >= cards.size()) ?
                Collections.emptyList() :
                cards.subList(start, end)
                        .stream().map(this::convertToDto)
                        .collect(Collectors.toList());
        return new PageImpl<>(cardDTOS, pageable, cards.size());
    }

    public void transfer(Long sendCardId, Long receiveCardId, Long amount) {
        if (sendCardId.equals(receiveCardId)) {
            throw new TransactionException("You cannot send money to the same card!");
        }
        CardEntity sendCard = cardRepository.findById(sendCardId).orElseThrow(() -> new TransactionException("Sender card not found!"));
        CardEntity receiveCard = cardRepository.findById(receiveCardId).orElseThrow(() -> new TransactionException("Receiver card not found!"));
        if (sendCard.getBalance() < amount) {
            throw new TransactionException("You do not have enough money!");
        }
        withdraw(sendCard, amount);
        deposit(receiveCard, amount);
    }

    public Long getBalance(Long id) {
        Optional<CardEntity> cardEntity = cardRepository.findById(id);
        if (cardEntity.isPresent()) {
            CardEntity card = cardEntity.get();
            return card.getBalance();
        } else {
            throw new NotFoundException("Card not found!");
        }
    }

    private CardDTO convertToDto(CardEntity cardEntity) {
        CardDTO cardDTO = modelMapper.map(cardEntity, CardDTO.class);
        cardDTO.setCardNumber(maskCardNumber(cardDTO.getCardNumber()));
        return cardDTO;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber != null) {
            int totalSize = cardNumber.length();
            int maskSize = totalSize - 4;
            StringBuilder sb = new StringBuilder(cardNumber);
            for (int i = 0; i < maskSize; i++) {
                sb.setCharAt(i, '*');
            }
            return sb.toString();
        }
        return null;
    }

    private void deposit(CardEntity receiver, Long amount) {
        receiver.setBalance(receiver.getBalance() + amount);
        cardRepository.save(receiver);
    }

    private void withdraw(CardEntity sender, Long amount) {
        sender.setBalance(sender.getBalance() - amount);
        cardRepository.save(sender);
    }
}
