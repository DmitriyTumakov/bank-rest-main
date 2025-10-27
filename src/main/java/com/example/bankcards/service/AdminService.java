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
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public CardDTO createCard(CardCreationRequest request) {
        if (request.getCardNumber().length() < 12) {
            throw new CardException("Card number must be at least 12 characters");
        }
        if (cardRepository.findByCardNumber(request.getCardNumber()).isPresent()) {
            throw new CardException("Card number already exists");
        }
        Optional<UserEntity> userOpt = userRepository.findById(request.getOwnerId());
        UserEntity user = userOpt.orElseThrow(() -> new NotFoundException("User not found"));

        CardEntity cardEntity = CardEntity.builder()
                .ownerId(user)
                .cardNumber(request.getCardNumber())
                .type(request.getCardType())
                .status(CardStatus.INACTIVE)
                .balance(0L)
                .isDeleted(false).build();
        cardRepository.save(cardEntity);
        return modelMapper.map(cardEntity, CardDTO.class);
    }

    public List<CardEntity> getAllCards() {
        return cardRepository.findAll();
    }

    public void deleteCard(Long id) {
        Optional<CardEntity> cardEntity = cardRepository.findById(id);
        if (cardEntity.isPresent()) {
            CardEntity card = cardEntity.get();
            card.setDeleted(true);
            cardRepository.save(card);
        } else {
            throw new NotFoundException("Card not found");
        }
    }

    public void changeCardStatus(Long id, CardStatus status) {
        Optional<CardEntity> cardEntity = cardRepository.findById(id);
        if (cardEntity.isPresent()) {
            CardEntity card = cardEntity.get();
            if (card.getStatus() == status) {
                throw new CardException("Card status is already " + status);
            } else {
                card.setStatus(status);
                cardRepository.save(card);
            }
        } else {
            throw new NotFoundException("Card not found");
        }
    }
}
