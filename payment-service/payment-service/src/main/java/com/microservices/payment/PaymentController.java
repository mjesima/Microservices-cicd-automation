package com.microservices.payment;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final Map<Integer, Map<String, Object>> payments =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(501);

    @GetMapping
    public List<Map<String, Object>> getPayments() {
        return new ArrayList<>(payments.values());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getPayment(@PathVariable int id) {
        Map<String, Object> payment = payments.get(id);

        if (payment == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Payment not found");
        }

        return payment;
    }

    @PostMapping
    public Map<String, Object> createPayment(
            @RequestBody Map<String, Object> request) {

        Object orderValue = request.get("orderId");
        Object amountValue = request.get("amount");
        String method = (String) request.get("paymentMethod");

        if (!(orderValue instanceof Number)
                || !(amountValue instanceof Number)
                || method == null || method.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "orderId, amount and paymentMethod are required");
        }

        int orderId = ((Number) orderValue).intValue();
        double amount = ((Number) amountValue).doubleValue();

        if (orderId <= 0 || amount <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order ID and amount must be greater than zero");
        }

        int paymentId = nextId.incrementAndGet();

        Map<String, Object> newPayment = Map.of(
                "paymentId", paymentId,
                "orderId", orderId,
                "amount", amount,
                "paymentMethod", method,
                "status", "SUCCESS"
        );

        payments.put(paymentId, newPayment);

        return newPayment;
    }
}
