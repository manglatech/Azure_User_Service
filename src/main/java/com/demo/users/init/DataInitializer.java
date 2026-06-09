package com.demo.users.init;

import com.demo.users.model.User;
import com.demo.users.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User("Alice Johnson", "alice.johnson@example.com"),
                    new User("Bob Smith", "bob.smith@example.com"),
                    new User("Carol Davis", "carol.davis@example.com"),
                    new User("Dhaval Patel", "dhaval.patel@example.com"),
                    new User("Eva Martinez", "eva.martinez@example.com")
            ));
        }
    }
}
