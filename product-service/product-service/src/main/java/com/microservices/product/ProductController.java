package com.microservices.product;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    @GetMapping
    public List<Map<String, Object>> getProducts() {
        return List.of(
            Map.of("id", 1, "name", "Laptop", "price", 55000),
            Map.of("id", 2, "name", "Mobile", "price", 20000),
            Map.of("id", 3, "name", "Headphones", "price", 2000)
        );
    }
}

