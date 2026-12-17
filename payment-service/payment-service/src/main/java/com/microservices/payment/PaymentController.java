package com.microservices.payment;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @GetMapping
    public Map<String, Object> getPayment() {
        return Map.of(
            "paymentId", 501,
            "orderId", 101,
            "amount", 55000,
            "paymentMethod", "UPI",
            "status", "SUCCESS"
        );
    }
}
