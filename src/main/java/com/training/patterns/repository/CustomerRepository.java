package com.training.patterns.repository;

import com.training.patterns.model.Customer;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CustomerRepository {

    private final Map<Long, Customer> data = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Customer save(Customer customer) {
        if (customer.getId() == null) {
            customer.setId(sequence.getAndIncrement());
        }
        data.put(customer.getId(), customer);
        return customer;
    }

    public Optional<Customer> findById(Long id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<Customer> findAll() {
        return new ArrayList<>(data.values());
    }
}
