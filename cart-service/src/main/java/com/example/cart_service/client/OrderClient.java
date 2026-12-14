package com.example.cart_service.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.cart_service.dto.OrderLineRequest;
import com.example.cart_service.dto.OrderResponse;

@FeignClient(name = "order-service")
public interface OrderClient {

    @PostMapping("/api/orders")
    List<OrderResponse> createOrders(@RequestBody List<OrderLineRequest> lines);
}
