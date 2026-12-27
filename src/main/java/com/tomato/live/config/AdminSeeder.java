package com.tomato.live.config;

import com.tomato.live.entity.Role;
import com.tomato.live.entity.User;
import com.tomato.live.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password
    ) {
        return args -> {

            if (!userRepository.existsByEmail(email)) {

                User admin = new User();

                admin.setName("Tomato Admin");
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);
                admin.setCreatedAt(LocalDateTime.now());

                userRepository.save(admin);

                System.out.println("Admin account created successfully");
            }
        };
    }
}