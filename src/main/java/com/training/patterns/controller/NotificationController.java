package com.training.patterns.controller;

import com.training.patterns.dto.NotificationRequest;
import com.training.patterns.model.Customer;
import com.training.patterns.service.CustomerService;
import com.training.patterns.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CustomerService customerService;

    public NotificationController(NotificationService notificationService, CustomerService customerService) {
        this.notificationService = notificationService;
        this.customerService = customerService;
    }

    @PostMapping
    public Map<String, String> send(@RequestBody NotificationRequest request) {
        Customer customer = customerService.findById(request.customerId());
        notificationService.notifyCustomer(customer, request.message(), request);
        return Map.of("status", "sent");
    }
}
