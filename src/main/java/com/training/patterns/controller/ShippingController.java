package com.training.patterns.controller;

import com.training.patterns.service.ShippingService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/shipping")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    /**
     * Endpoint para testar isoladamente Strategy/Proxy/Adapter de frete.
     * Ex: GET /shipping/quote?type=PAC&weight=2.5&cep=01000-000
     */
    @GetMapping("/quote")
    public Map<String, Object> quote(
            @RequestParam String type,
            @RequestParam double weight,
            @RequestParam(defaultValue = "00000-000") String cep
    ) {
        long start = System.currentTimeMillis();
        BigDecimal value = shippingService.calculate(type, weight, cep);
        long elapsed = System.currentTimeMillis() - start;
        return Map.of(
                "type", type,
                "weightKg", weight,
                "cep", cep,
                "value", value,
                "elapsedMs", elapsed
        );
    }
}
