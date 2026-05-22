package com.training.patterns.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Configuração global da aplicação.
 *
 * Hoje está como bean Spring (que tecnicamente já é singleton via DI).
 *
 * OPORTUNIDADE - SINGLETON "clássico":
 *  - Remova o @Component e os @Value.
 *  - Crie um getInstance() estático, construtor privado e leia o application.properties
 *    manualmente (ou hardcode constantes).
 *  - Acesse via SystemConfiguration.getInstance().getTaxRate() em todos os services.
 *  - Bônus: faça thread-safe (double-checked locking ou enum singleton).
 */
@Component
public class SystemConfiguration {

    @Value("${app.tax.rate}")
    private BigDecimal taxRate;

    @Value("${app.currency}")
    private String currency;

    @Value("${app.premium.discount}")
    private BigDecimal premiumDiscount;

    @Value("${app.vip.discount}")
    private BigDecimal vipDiscount;

    @Value("${app.shipping.free.threshold}")
    private BigDecimal freeShippingThreshold;

    public BigDecimal getTaxRate() { return taxRate; }
    public String getCurrency() { return currency; }
    public BigDecimal getPremiumDiscount() { return premiumDiscount; }
    public BigDecimal getVipDiscount() { return vipDiscount; }
    public BigDecimal getFreeShippingThreshold() { return freeShippingThreshold; }
}
