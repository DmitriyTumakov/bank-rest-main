package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.CardEntity;
import com.example.bankcards.service.AdminService;
import com.example.bankcards.util.CardCreationRequest;
import com.example.bankcards.util.CardStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Создание карты")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-card")
    public ResponseEntity<CardDTO> createCard(@RequestBody CardCreationRequest request) {
        return ResponseEntity.ok(adminService.createCard(request));
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Вывод всех карт пользователей")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-all")
    public ResponseEntity<List<CardEntity>> getAllCards() {
        return ResponseEntity.ok(adminService.getAllCards());
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Удаление карты")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        adminService.deleteCard(id);
        return ResponseEntity.ok().build();
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Блокировка карты")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/lock/{id}")
    public ResponseEntity<Void> lockCard(@PathVariable Long id) {
        adminService.changeCardStatus(id, CardStatus.LOCKED);
        return ResponseEntity.ok().build();
    }

    @Parameter(name = "Auth-Token",
            in = ParameterIn.HEADER,
            schema = @Schema(implementation = String.class),
            description = "Authentication token",
            required = true)
    @Operation(summary = "Активация карты")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/activate/{id}")
    public ResponseEntity<Void> activateCard(@PathVariable Long id) {
        adminService.changeCardStatus(id, CardStatus.ACTIVE);
        return ResponseEntity.ok().build();
    }
}