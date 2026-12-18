package com.microservices.order;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final Map<Integer, Map<String, Object>> orders =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(102);

    private final RestClient restClient = RestClient.create();

    private static final String USER_SERVICE =
            "http://user-service-container:8081";

    private static final String PRODUCT_SERVICE =
            "http://product-service-container:8082";

    private static final String PAYMENT_SERVICE =
            "http://payment-service-container:8084";
    
    private static final String NOTIFICATION_SERVICE =
        "http://notification-service-container:8085";

    public OrderController() {

        orders.put(101, Map.of(
                "orderId", 101,
                "customerId", 1,
                "productId", 1,
                "product", "Laptop",
                "quantity", 1,
                "unitPrice", 55000,
                "totalPrice", 55000,
                "status", "CREATED"
        ));

        orders.put(102, Map.of(
                "orderId", 102,
                "customerId", 2,
                "productId", 2,
                "product", "Mobile",
                "quantity", 2,
                "unitPrice", 20000,
                "totalPrice", 40000,
                "status", "CREATED"
        ));
    }

    @GetMapping
    public List<Map<String, Object>> getOrders() {
        return new ArrayList<>(orders.values());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable int id) {

        Map<String, Object> order = orders.get(id);

        if (order == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
            );
        }

        return order;
    }

    @PostMapping
    public Map<String, Object> createOrder(
            @RequestBody Map<String, Object> request) {

        Object customerValue = request.get("customerId");
        Object productValue = request.get("productId");
        Object quantityValue = request.get("quantity");

        if (!(customerValue instanceof Number)
                || !(productValue instanceof Number)
                || !(quantityValue instanceof Number)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "customerId, productId and quantity are required numbers"
            );
        }

        int customerId = ((Number) customerValue).intValue();
        int productId = ((Number) productValue).intValue();
        int quantity = ((Number) quantityValue).intValue();

        if (customerId <= 0 || productId <= 0 || quantity <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All values must be greater than zero"
            );
        }

        Map<?, ?> user;
        Map<?, ?> product;

        // Fetch customer details from User Service
        try {

            user = restClient.get()
                    .uri(USER_SERVICE + "/users/{id}", customerId)
                    .retrieve()
                    .body(Map.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found"
            );

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service is unavailable"
            );
        }

        // Fetch product details from Product Service
        try {

            product = restClient.get()
                    .uri(PRODUCT_SERVICE + "/products/{id}", productId)
                    .retrieve()
                    .body(Map.class);

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found"
            );

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service is unavailable"
            );
        }

        if (user == null || product == null
                || !(product.get("price") instanceof Number)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Invalid response from another service"
            );
        }

        String customerName = String.valueOf(user.get("name"));
        String productName = String.valueOf(product.get("name"));

        double unitPrice =
                ((Number) product.get("price")).doubleValue();

        double totalPrice = quantity * unitPrice;

        int orderId = nextId.incrementAndGet();

        // Send payment request to Payment Service
        Map<?, ?> payment;

        try {

            payment = restClient.post()
                    .uri(PAYMENT_SERVICE + "/payments")
                    .body(Map.of(
                            "orderId", orderId,
                            "amount", totalPrice,
                            "paymentMethod", "UPI"
                    ))
                    .retrieve()
                    .body(Map.class);

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment Service is unavailable"
            );
        }

        if (payment == null
                || !"SUCCESS".equals(payment.get("status"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Payment processing failed"
            );
        }

        // Create final order with payment details
        Map<String, Object> newOrder = Map.ofEntries(
                Map.entry("orderId", orderId),
                Map.entry("customerId", customerId),
                Map.entry("customerName", customerName),
                Map.entry("productId", productId),
                Map.entry("product", productName),
                Map.entry("quantity", quantity),
                Map.entry("unitPrice", unitPrice),
                Map.entry("totalPrice", totalPrice),
                Map.entry("paymentId", payment.get("paymentId")),
                Map.entry("paymentMethod", payment.get("paymentMethod")),
                Map.entry("paymentStatus", payment.get("status")),
                Map.entry("status", "CONFIRMED")
        );

// Save the confirmed order
orders.put(orderId, newOrder);

// Automatically create notification
Map<String, Object> response = new HashMap<>(newOrder);

try {

    Map<?, ?> notification = restClient.post()
            .uri(NOTIFICATION_SERVICE + "/notifications")
            .body(Map.of(
                    "orderId", orderId,
                    "message", "Your order has been placed successfully!",
                    "channel", "Email"
            ))
            .retrieve()
            .body(Map.class);

    if (notification != null) {
        response.put("notificationId", notification.get("notificationId"));
        response.put("notificationStatus", notification.get("status"));
    }

} catch (RestClientException ex) {

    response.put("notificationStatus", "FAILED");
}

orders.put(orderId, response);

return response;
    }
}
