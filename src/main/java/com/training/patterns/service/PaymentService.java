package com.training.patterns.service;

import com.training.patterns.dto.PaymentRequest;
import com.training.patterns.model.Payment;
import com.training.patterns.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PaymentService propositalmente RUIM.
 *
 * OPORTUNIDADES:
 *  - STRATEGY: cada método de pagamento (CREDIT_CARD, PIX, BOLETO) deveria ser uma
 *    PaymentStrategy diferente, todas implementando a mesma interface.
 *  - FACTORY METHOD: substitua o switch por uma PaymentStrategyFactory que devolve
 *    a strategy correta a partir do nome do método.
 *  - PROXY: você pode envolver cada strategy em um proxy que adiciona log/auditoria/retry
 *    sem mexer na strategy original.
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment process(Long orderId, PaymentRequest request) {
        String status;
        String transactionId = UUID.randomUUID().toString();

        // ❌ Switch feioso: refatore com Strategy + Factory
        switch (request.method()) {
            case "CREDIT_CARD" -> {
                if (request.cardNumber() == null || request.cardNumber().isBlank()) {
                    throw new RuntimeException("Card number required");
                }
                System.out.println("[PAY] Validando cartão " + maskCard(request.cardNumber()));
                System.out.println("[PAY] Cobrando R$ " + request.amount() + " no cartão");
                status = "APPROVED";
            }
            case "PIX" -> {
                System.out.println("[PAY] Gerando QR Code PIX para R$ " + request.amount());
                status = "APPROVED";
            }
            case "BOLETO" -> {
                System.out.println("[PAY] Emitindo boleto bancário para R$ " + request.amount());
                status = "PENDING";
            }
            default -> throw new RuntimeException("Método de pagamento desconhecido: " + request.method());
        }

        Payment payment = new Payment(
                null,
                orderId,
                request.method(),
                request.amount(),
                status,
                transactionId,
                LocalDateTime.now()
        );
        return paymentRepository.save(payment);
    }

    private String maskCard(String card) {
        return card.length() < 4 ? "****" : "****-****-****-" + card.substring(card.length() - 4);
    }
}
