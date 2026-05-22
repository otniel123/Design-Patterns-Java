package com.training.patterns.dto;

public record NotificationRequest(
        Long customerId,
        String message,
        // canais opcionais a habilitar: oportunidade DECORATOR / OBSERVER
        boolean email,
        boolean sms,
        boolean push
) {}
