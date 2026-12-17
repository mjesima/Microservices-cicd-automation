package com.microservices.order;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @GetMapping
    public List<Map<String, Object>> getOrders() {
        return List.of(
            Map.of("orderId", 101, "customerId", 1, "product", "Laptop", "quantity", 1, "totalPrice", 55000),
            Map.of("orderId", 102, "customerId", 2, "product", "Mobile", "quantity", 2, "totalPrice", 40000)
        );
    }
}
