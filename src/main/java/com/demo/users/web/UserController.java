package com.demo.users.web;

import com.demo.users.model.User;
import com.demo.users.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
