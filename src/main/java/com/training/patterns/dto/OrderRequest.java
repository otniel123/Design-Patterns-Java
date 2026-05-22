package com.training.patterns.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest(
        Long customerId,
        List<ItemRequest> items,
        String shippingType,    // "PAC", "SEDEX", "EXPRESS", "INTERNATIONAL"
        String paymentMethod,   // "CREDIT_CARD", "PIX", "BOLETO"
        String shippingAddress,
        String couponCode
) {
    public record ItemRequest(Long productId, int quantity) {}
}
