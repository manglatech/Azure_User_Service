package com.demo.users.service;

import com.demo.users.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final List<User> DEMO_USERS = List.of(
            new User(1L, "Alice Johnson", "alice.johnson@example.com"),
            new User(2L, "Bob Smith", "bob.smith@example.com"),
            new User(3L, "Carol Davis", "carol.davis@example.com"),
            new User(4L, "Dhaval Patel", "dhaval.patel@example.com"),
            new User(5L, "Eva Martinez", "eva.martinez@example.com")
    );

    public List<User> findAll() {
        return DEMO_USERS;
    }
}
