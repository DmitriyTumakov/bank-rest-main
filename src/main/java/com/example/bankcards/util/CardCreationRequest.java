package com.example.bankcards.util;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Data;

@Data
public class CardCreationRequest {

    @Schema(description = "Номер карты", example = "888888888888")
    private String cardNumber;

    @Schema(description = "Id владельца карты", example = "1L")
    private Long ownerId;

    @Schema(description = "Тип карты", example = "DEBIT")
    private CardType cardType;
}
