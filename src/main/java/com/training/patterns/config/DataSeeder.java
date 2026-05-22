package com.training.patterns.config;

import com.training.patterns.model.Customer;
import com.training.patterns.model.Product;
import com.training.patterns.repository.CustomerRepository;
import com.training.patterns.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(ProductRepository productRepository, CustomerRepository customerRepository) {
        return args -> {
            productRepository.save(new Product(null, "Notebook Dell", new BigDecimal("4500.00"), 10, "PHYSICAL", 2.5));
            productRepository.save(new Product(null, "Curso de Java", new BigDecimal("199.00"), 9999, "DIGITAL", 0.0));
            productRepository.save(new Product(null, "Mouse Logitech", new BigDecimal("120.00"), 50, "PHYSICAL", 0.3));
            productRepository.save(new Product(null, "Assinatura Premium", new BigDecimal("29.90"), 9999, "SUBSCRIPTION", 0.0));

            customerRepository.save(new Customer(null, "Ana Silva", "ana@email.com", "11999991111", "Rua A, 100", "REGULAR"));
            customerRepository.save(new Customer(null, "Bruno Costa", "bruno@email.com", "11999992222", "Rua B, 200", "PREMIUM"));
            customerRepository.save(new Customer(null, "Carla Souza", "carla@email.com", "11999993333", "Rua C, 300", "VIP"));

            System.out.println("\n=== Dados de exemplo carregados ===");
            System.out.println("Produtos: " + productRepository.findAll().size());
            System.out.println("Clientes: " + customerRepository.findAll().size());
            System.out.println("====================================\n");
        };
    }
}
