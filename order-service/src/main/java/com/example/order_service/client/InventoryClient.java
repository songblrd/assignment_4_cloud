package com.example.order_service.client;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.order_service.dto.OrderRequest;

// OpenFeign client -- reserves stock with inventory-service, found through Eureka
@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @PostMapping("/api/inventory/reserve")
    void reserve(@RequestBody List<OrderRequest> lines);
}