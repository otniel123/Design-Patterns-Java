package com.training.patterns.external;

import org.springframework.stereotype.Component;

/**
 * Sistema legado da DHL.
 *
 * Repare como a interface é HORRÍVEL:
 *  - método com nome esquisito
 *  - usa gramas em vez de kg
 *  - devolve uma string formatada tipo "USD:32.50" em vez de BigDecimal
 *  - usa código de país em vez do nosso "destinationCep"
 *
 * OPORTUNIDADE: crie um InternationalShippingAdapter que implemente a mesma
 * "interface" das outras estratégias de frete e por trás delegue para essa
 * classe, traduzindo unidades e parseando a resposta.
 */
@Component
public class LegacyDhlSystem {

    public String computeIntlFreight_v2(int grams, String countryCode) {
        System.out.println("[DHL LEGACY] Calculando frete internacional para " + countryCode);
        double base = 30.0;
        double perKg = 12.0;
        double total = base + (grams / 1000.0) * perKg;
        // Retorno propositalmente horrível
        return "USD:" + String.format("%.2f", total);
    }
}
