package com.example.bankcards.dto;

import com.example.bankcards.util.CardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardDTO {

    Long id;

    String cardNumber;

    String name;

    Long balance;

    CardStatus cardStatus;
}
