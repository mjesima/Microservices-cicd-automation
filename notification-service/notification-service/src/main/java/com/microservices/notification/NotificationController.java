package com.microservices.notification;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @GetMapping
    public Map<String, Object> getNotification() {
        return Map.of(
            "notificationId", 901,
            "orderId", 101,
            "message", "Your order has been placed successfully!",
            "channel", "Email",
            "status", "SENT"
        );
    }
}
