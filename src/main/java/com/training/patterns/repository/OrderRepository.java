package com.training.patterns.repository;

import com.training.patterns.model.Order;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final Map<Long, Order> data = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(sequence.getAndIncrement());
        }
        data.put(order.getId(), order);
        return order;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Order> findAll() {
        return new ArrayList<>(data.values());
    }
}
