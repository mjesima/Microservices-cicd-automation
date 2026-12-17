package com.microservices.user;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Integer, Map<String, Object>> users =
            new ConcurrentHashMap<>();

    private final AtomicInteger nextId = new AtomicInteger(3);

    public UserController() {
        users.put(1, Map.of("id", 1, "name", "Sangeeth",
                "email", "sangeeth@example.com", "role", "Admin"));

        users.put(2, Map.of("id", 2, "name", "jess",
                "email", "jess@example.com", "role", "Customer"));

        users.put(3, Map.of("id", 3, "name", "lily",
                "email", "lily@example.com", "role", "Customer"));
    }

    @GetMapping
    public List<Map<String, Object>> getUsers() {
        return new ArrayList<>(users.values());
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUser(@PathVariable int id) {
        Map<String, Object> user = users.get(id);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return user;
    }

    @PostMapping
    public Map<String, Object> createUser(
            @RequestBody Map<String, String> request) {

        String name = request.get("name");
        String email = request.get("email");

        if (name == null || name.isBlank()
                || email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name and email are required");
        }

        int id = nextId.incrementAndGet();

        Map<String, Object> newUser = Map.of(
                "id", id,
                "name", name,
                "email", email,
                "role", "Customer"
        );

        users.put(id, newUser);

        return newUser;
    }
}
