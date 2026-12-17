package com.microservices.notification;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final Map<Integer, Map<String, Object>> notifications =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(900);

    @GetMapping
    public List<Map<String, Object>> getNotifications() {
        return new ArrayList<>(notifications.values());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getNotification(@PathVariable int id) {
        Map<String, Object> notification = notifications.get(id);

        if (notification == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Notification not found");
        }

        return notification;
    }

    @PostMapping
    public Map<String, Object> createNotification(
            @RequestBody Map<String, Object> request) {

        Object orderValue = request.get("orderId");
        String message = (String) request.get("message");
        String channel = (String) request.get("channel");

        if (!(orderValue instanceof Number)
                || message == null || message.isBlank()
                || channel == null || channel.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "orderId, message and channel are required");
        }

        int orderId = ((Number) orderValue).intValue();

        if (orderId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order ID must be greater than zero");
        }

        int notificationId = nextId.incrementAndGet();

        Map<String, Object> newNotification = Map.of(
                "notificationId", notificationId,
                "orderId", orderId,
                "message", message,
                "channel", channel,
                "status", "CREATED"
        );

        notifications.put(notificationId, newNotification);

        return newNotification;
    }
}
