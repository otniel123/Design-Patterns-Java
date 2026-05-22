package com.training.patterns.external;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Cliente "externo" dos Correios. Cada chamada é cara (simulada com sleep).
 * Use um PROXY para fazer cache desses resultados.
 */
@Component
public class CorreiosClient {

    public BigDecimal fetchPacRate(String cep) {
        simulateNetworkLatency();
        System.out.println("[CORREIOS API] Consultando PAC para CEP " + cep);
        // Em um mundo real isso viria de fora
        return new BigDecimal("15.00");
    }

    public BigDecimal fetchSedexRate(String cep) {
        simulateNetworkLatency();
        System.out.println("[CORREIOS API] Consultando SEDEX para CEP " + cep);
        return new BigDecimal("25.00");
    }

    private void simulateNetworkLatency() {
        try {
            Thread.sleep(800); // 800ms por chamada -> proxy de cache faz muita diferença
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
