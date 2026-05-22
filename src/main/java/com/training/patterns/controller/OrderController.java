package com.training.patterns.controller;

import com.training.patterns.dto.OrderRequest;
import com.training.patterns.dto.PaymentRequest;
import com.training.patterns.model.Order;
import com.training.patterns.model.OrderStatus;
import com.training.patterns.model.Payment;
import com.training.patterns.service.OrderService;
import com.training.patterns.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    public OrderController(OrderService orderService, PaymentService paymentService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    @PostMapping
    public Order create(@RequestBody OrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @GetMapping
    public List<Order> findAll() {
        return orderService.findAll();
    }

    @PostMapping("/{id}/pay")
    public Payment pay(@PathVariable Long id, @RequestBody PaymentRequest request) {
        Payment payment = paymentService.process(id, request);
        if ("APPROVED".equals(payment.getStatus())) {
            orderService.changeStatus(id, OrderStatus.PAID);
        }
        return payment;
    }

    @PostMapping("/{id}/ship")
    public Order ship(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return orderService.ship(id, body.getOrDefault("trackingCode", "TRK-" + id));
    }

    @PostMapping("/{id}/cancel")
    public Order cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @PostMapping("/{id}/refund")
    public Order refund(@PathVariable Long id) {
        return orderService.refund(id);
    }

    @PutMapping("/{id}/status")
    public Order changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return orderService.changeStatus(id, OrderStatus.valueOf(body.get("status")));
    }
}
