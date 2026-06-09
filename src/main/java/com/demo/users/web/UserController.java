package com.demo.users.web;

import com.demo.users.model.User;
import com.demo.users.model.UserRequest;
import com.demo.users.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public Map<String, Object> listUsers() {
        List<User> users = userService.findAll();
        return Map.of(
                "count", users.size(),
                "users", users
        );
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
        return userService.update(id, request);
    }
}
