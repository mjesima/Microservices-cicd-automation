package com.microservices.user;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping
    public List<Map<String, Object>> getUsers() {
        return List.of(
            Map.of("id", 1, "name", "Arun", "role", "Admin"),
            Map.of("id", 2, "name", "Priya", "role", "Customer"),
            Map.of("id", 3, "name", "Rahul", "role", "Customer")
        );
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUser(@PathVariable int id) {
        return Map.of("id", id, "name", "Arun", "role", "Admin");
    }
}
