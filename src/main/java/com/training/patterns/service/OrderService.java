package com.training.patterns.service;

import com.training.patterns.config.SystemConfiguration;
import com.training.patterns.dto.OrderRequest;
import com.training.patterns.model.*;
import com.training.patterns.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderService propositalmente RUIM.
 *
 * OPORTUNIDADES (MUITAS):
 *
 *  - BUILDER: a montagem do Order usa 12+ setters seguidos. Crie um Order.Builder
 *    fluente, opcionalmente com etapas obrigatórias.
 *
 *  - STRATEGY (desconto): a lógica de desconto por tier de cliente (REGULAR/PREMIUM/VIP/
 *    + cupom) está com if/else. Crie uma DiscountStrategy.
 *
 *  - TEMPLATE METHOD: o fluxo "calcular subtotal -> aplicar desconto -> calcular frete ->
 *    calcular imposto -> persistir -> notificar" é o mesmo para todo pedido, mas
 *    pedidos PHYSICAL, DIGITAL e SUBSCRIPTION têm passos específicos diferentes
 *    (digital não tem frete, assinatura cria recorrência, físico decrementa estoque).
 *    Crie um OrderProcessor abstrato com o template e subclasses concretas.
 *
 *  - COMMAND: cada operação (PlaceOrder, CancelOrder, RefundOrder, ShipOrder) deveria
 *    ser um Command, permitindo undo, fila e histórico. Hoje tudo é método direto.
 *
 *  - OBSERVER: as chamadas a notificationService.notifyAll(...) deveriam virar eventos
 *    publicados, com observers inscritos.
 *
 *  - SINGLETON: a leitura da {@link SystemConfiguration} hoje é via bean Spring (já
 *    singleton por DI). Para treinar o padrão de verdade, refatore SystemConfiguration
 *    para ser um Singleton "clássico" (getInstance()) e remova o @Component.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final CustomerService customerService;
    private final ShippingService shippingService;
    private final NotificationService notificationService;
    private final SystemConfiguration config;

    public OrderService(OrderRepository orderRepository,
                        ProductService productService,
                        CustomerService customerService,
                        ShippingService shippingService,
                        NotificationService notificationService,
                        SystemConfiguration config) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.customerService = customerService;
        this.shippingService = shippingService;
        this.notificationService = notificationService;
        this.config = config;
    }

    public Order placeOrder(OrderRequest request) {
        Customer customer = customerService.findById(request.customerId());

        // Monta items e calcula subtotal + peso
        List<OrderItem> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        double totalWeight = 0.0;
        for (var i : request.items()) {
            Product p = productService.findById(i.productId());
            OrderItem item = new OrderItem(p.getId(), i.quantity(), p.getPrice());
            items.add(item);
            subtotal = subtotal.add(item.subtotal());
            totalWeight += p.getWeightKg() * i.quantity();
        }

        // ❌ Cálculo de frete: digital deveria ter frete zero, mas hoje todo pedido paga.
        //    Refatore com TEMPLATE METHOD onde o passo "calcular frete" muda por tipo.
        BigDecimal shipping = shippingService.calculate(request.shippingType(), totalWeight, "00000-000");

        // Frete grátis acima de threshold
        if (subtotal.compareTo(config.getFreeShippingThreshold()) >= 0) {
            shipping = BigDecimal.ZERO;
        }

        // ❌ Desconto: aplique STRATEGY aqui
        BigDecimal discount = BigDecimal.ZERO;
        if ("PREMIUM".equals(customer.getTier())) {
            discount = subtotal.multiply(config.getPremiumDiscount());
        } else if ("VIP".equals(customer.getTier())) {
            discount = subtotal.multiply(config.getVipDiscount());
        }
        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            // Cupom fixo simplão; troque por uma CouponStrategy de verdade
            if ("BLACKFRIDAY".equals(request.couponCode())) {
                discount = discount.add(subtotal.multiply(new BigDecimal("0.30")));
            } else if ("FRETE0".equals(request.couponCode())) {
                shipping = BigDecimal.ZERO;
            }
        }

        BigDecimal tax = subtotal.multiply(config.getTaxRate());
        BigDecimal total = subtotal.subtract(discount).add(shipping).add(tax);

        // ❌ Construção horrível com 12 setters. Aplique BUILDER.
        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setItems(items);
        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setShippingCost(shipping.setScale(2, RoundingMode.HALF_UP));
        order.setDiscount(discount.setScale(2, RoundingMode.HALF_UP));
        order.setTax(tax.setScale(2, RoundingMode.HALF_UP));
        order.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        order.setStatus(OrderStatus.CREATED);
        order.setShippingType(request.shippingType());
        order.setPaymentMethod(request.paymentMethod());
        order.setShippingAddress(request.shippingAddress());
        order.setCouponCode(request.couponCode());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderRepository.save(order);

        // Decrementa estoque (não deveria acontecer para DIGITAL/SUBSCRIPTION - TEMPLATE METHOD)
        for (OrderItem it : items) {
            productService.decreaseStock(it.getProductId(), it.getQuantity());
        }

        // ❌ Notificações hardcoded. Vire OBSERVER.
        notificationService.notifyAll(customer, "Pedido #" + order.getId() + " criado. Total: " + order.getTotal());

        return order;
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order changeStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        // ❌ Cada transição de status deveria virar um evento publicado (OBSERVER)
        //    e/ou um Command separado (PayCommand, ShipCommand, CancelCommand, RefundCommand).
        Customer c = customerService.findById(order.getCustomerId());
        notificationService.notifyAll(c, "Pedido #" + orderId + " agora está " + newStatus);

        return order;
    }

    public Order cancel(Long orderId) {
        return changeStatus(orderId, OrderStatus.CANCELLED);
    }

    public Order ship(Long orderId, String trackingCode) {
        Order order = findById(orderId);
        order.setTrackingCode(trackingCode);
        return changeStatus(orderId, OrderStatus.SHIPPED);
    }

    public Order refund(Long orderId) {
        return changeStatus(orderId, OrderStatus.REFUNDED);
    }
}
