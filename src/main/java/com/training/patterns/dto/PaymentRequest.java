package com.training.patterns.dto;

import java.math.BigDecimal;

public record PaymentRequest(
        String method,      // "CREDIT_CARD", "PIX", "BOLETO"
        BigDecimal amount,
        String cardNumber,  // só usado se method=CREDIT_CARD (oportunidade Strategy/Factory)
        String cardHolder,
        String cvv
) {}
