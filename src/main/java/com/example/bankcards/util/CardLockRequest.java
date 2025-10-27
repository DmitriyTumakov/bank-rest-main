package com.example.bankcards.util;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CardLockRequest {

    @Schema(description = "Id карты", example = "1L")
    private Long cardId;

    @Schema(description = "Причина блокировки карты", example = "Утеряна", nullable = true)
    private String reason;
}
