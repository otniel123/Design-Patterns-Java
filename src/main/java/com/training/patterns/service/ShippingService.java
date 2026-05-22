package com.training.patterns.service;

import com.training.patterns.external.CorreiosClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ShippingService propositalmente RUIM.
 *
 * OPORTUNIDADES:
 *  - STRATEGY: cada modalidade de frete (PAC, SEDEX, EXPRESS, INTERNATIONAL) deveria
 *    ser uma ShippingStrategy distinta.
 *  - PROXY: a chamada ao {@link CorreiosClient} é lenta e cara. Crie um
 *    CorreiosClientProxy que faça CACHE dos resultados (mesma origem/destino/peso
 *    durante X minutos).
 *  - ADAPTER: o cálculo internacional usa o {@link com.training.patterns.external.LegacyDhlSystem}
 *    com interface incompatível → crie um Adapter.
 */
@Service
public class ShippingService {

    private final CorreiosClient correiosClient;

    public ShippingService(CorreiosClient correiosClient) {
        this.correiosClient = correiosClient;
    }

    public BigDecimal calculate(String type, double weightKg, String destinationCep) {
        // ❌ Switch feioso. Refatore com Strategy.
        switch (type) {
            case "PAC" -> {
                // Chamada lenta - candidata a PROXY com cache
                BigDecimal base = correiosClient.fetchPacRate(destinationCep);
                return base.multiply(BigDecimal.valueOf(weightKg)).setScale(2, RoundingMode.HALF_UP);
            }
            case "SEDEX" -> {
                BigDecimal base = correiosClient.fetchSedexRate(destinationCep);
                return base.multiply(BigDecimal.valueOf(weightKg)).setScale(2, RoundingMode.HALF_UP);
            }
            case "EXPRESS" -> {
                return new BigDecimal("50.00").add(BigDecimal.valueOf(weightKg * 10))
                        .setScale(2, RoundingMode.HALF_UP);
            }
            case "INTERNATIONAL" -> {
                // ❌ Cálculo internacional precisa do sistema legado da DHL,
                // que tem interface totalmente diferente. Crie um ADAPTER.
                throw new RuntimeException("INTERNATIONAL ainda não implementado: use o LegacyDhlSystem via ADAPTER");
            }
            default -> throw new RuntimeException("Tipo de frete desconhecido: " + type);
        }
    }
}
