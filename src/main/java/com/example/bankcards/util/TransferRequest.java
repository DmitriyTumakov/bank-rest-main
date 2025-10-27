package com.example.bankcards.util;

import lombok.Data;

@Data
public class TransferRequest {

    Long sendCardId;

    Long receiveCardId;

    Long amount;
}
