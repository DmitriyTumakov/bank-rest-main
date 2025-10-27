package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardLockRequest;
import com.example.bankcards.util.TransferRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/my-cards")
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Создание запроса блокировки карты")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/lock-request")
    public ResponseEntity<Void> sendLockRequest(@AuthenticationPrincipal UserEntity user, @RequestBody CardLockRequest lockRequest) {
        cardService.sendLockRequest(user, lockRequest);
        return ResponseEntity.ok().build();
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Получение списка всех карт пользователя")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{page}")
    public Page<CardDTO> getMyCards(@AuthenticationPrincipal UserEntity user, @RequestParam(value = "page", defaultValue = "0") int page) {
        return cardService.getMyCards(user.getId(), page);
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Перевод между картами")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@RequestBody TransferRequest request) {
        cardService.transfer(request.getSendCardId(), request.getReceiveCardId(), request.getAmount());
        return ResponseEntity.ok().build();
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Просмотр баланса карты")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/balance/{id}")
    public ResponseEntity<Long> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getBalance(id));
    }
}
