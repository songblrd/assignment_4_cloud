package com.example.order_service.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.client.ResilientClients;
import com.example.order_service.config.RabbitConfig;
import com.example.order_service.dto.OrderPlacedEvent;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.model.Order;
import com.example.order_service.exception.BadRequestException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ResilientClients clients;        // Feign calls wrapped in circuit breakers
    private final RabbitTemplate rabbitTemplate;   // publishes OrderPlaced events

    public OrderService(OrderRepository orderRepository, ResilientClients clients, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.clients = clients;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> createOrder(List<OrderRequest> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // price each line from product-service
        List<BigDecimal> prices = new ArrayList<>();
        for (OrderRequest line : lines) {
            ProductResponse product = clients.getProduct(line.productId());
            prices.add(product.price());
        }

        // reserve stock with inventory-service (409 if any line is short)
        clients.reserve(lines);

        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            OrderRequest line = lines.get(i);
            BigDecimal price = prices.get(i);
            orders.add(new Order(
                line.productId(),
                line.quantity(),
                price.multiply(BigDecimal.valueOf(line.quantity())),
                "CONFIRMED"
            ));
        }

        List<Order> saved = orderRepository.saveAll(orders);

        BigDecimal total = saved.stream()
            .map(Order::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // publish and return -- order-service doesn't know or care who listens
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY,
                new OrderPlacedEvent("OrderPlaced", saved.stream().map(Order::getId).toList(),
                    null, total, Instant.now().toString()));
        } catch (Exception e) {
            // broker unreachable -- the order is already saved, so don't fail the checkout over it
            System.err.println("Could not publish OrderPlaced: " + e.getMessage());
        }

        return saved;
    }
}