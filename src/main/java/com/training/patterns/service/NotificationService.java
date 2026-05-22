package com.training.patterns.service;

import com.training.patterns.dto.NotificationRequest;
import com.training.patterns.model.Customer;
import org.springframework.stereotype.Service;

/**
 * NotificationService propositalmente RUIM.
 *
 * OPORTUNIDADES:
 *  - OBSERVER: em vez de chamar sendEmail/sendSms/sendPush manualmente, o OrderService
 *    deveria publicar eventos (OrderCreated, OrderPaid, OrderShipped...) e ter
 *    Observers inscritos (EmailNotifier, SmsNotifier, PushNotifier, AuditLogger, StockAlertObserver).
 *  - DECORATOR: envolver um Notifier com decoradores (LoggingNotifier, RetryNotifier,
 *    EncryptedNotifier) sem alterar a implementação base.
 *  - FACTORY METHOD: criar um NotifierFactory que devolve o canal certo a partir do
 *    tipo ("EMAIL" | "SMS" | "PUSH").
 */
@Service
public class NotificationService {

    public void notifyCustomer(Customer customer, String message, NotificationRequest opts) {
        // ❌ Tudo hardcoded, com ifs. Refatore com Observer/Decorator.
        if (opts.email()) {
            sendEmail(customer.getEmail(), message);
        }
        if (opts.sms()) {
            sendSms(customer.getPhone(), message);
        }
        if (opts.push()) {
            sendPush(customer.getId(), message);
        }
    }

    public void notifyAll(Customer customer, String message) {
        sendEmail(customer.getEmail(), message);
        sendSms(customer.getPhone(), message);
        sendPush(customer.getId(), message);
        log(customer, message);
    }

    private void sendEmail(String email, String message) {
        System.out.println("📧 [EMAIL] para " + email + ": " + message);
    }

    private void sendSms(String phone, String message) {
        System.out.println("📱 [SMS] para " + phone + ": " + message);
    }

    private void sendPush(Long customerId, String message) {
        System.out.println("🔔 [PUSH] para customer #" + customerId + ": " + message);
    }

    private void log(Customer c, String msg) {
        System.out.println("📝 [LOG] notificação para " + c.getName() + ": " + msg);
    }
}
