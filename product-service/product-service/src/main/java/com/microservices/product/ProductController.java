package com.microservices.product;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final Map<Integer, Map<String, Object>> products =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(3);

    public ProductController() {
        products.put(1, Map.of(
                "id", 1, "name", "Laptop", "price", 55000));

        products.put(2, Map.of(
                "id", 2, "name", "Mobile", "price", 20000));

        products.put(3, Map.of(
                "id", 3, "name", "Headphones", "price", 2000));
    }

    @GetMapping
    public List<Map<String, Object>> getProducts() {
        return new ArrayList<>(products.values());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getProduct(@PathVariable int id) {
        Map<String, Object> product = products.get(id);

        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found");
        }

        return product;
    }

    @PostMapping
    public Map<String, Object> addProduct(
            @RequestBody Map<String, Object> request) {

        String name = (String) request.get("name");
        Object priceValue = request.get("price");

        if (name == null || name.isBlank()
                || !(priceValue instanceof Number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product name and numeric price are required");
        }

        double price = ((Number) priceValue).doubleValue();

        if (price <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price must be greater than zero");
        }

        int id = nextId.incrementAndGet();

        Map<String, Object> newProduct = Map.of(
                "id", id,
                "name", name,
                "price", price
        );

        products.put(id, newProduct);

        return newProduct;
    }
}

