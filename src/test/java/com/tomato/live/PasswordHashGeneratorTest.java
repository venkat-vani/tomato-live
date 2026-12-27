package com.tomato.live;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordHashGeneratorTest {

    @Test
    void generateAndVerifyPasswordHash() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "Tomato@2026";

        String hash = encoder.encode(password);

        System.out.println("NEW PASSWORD HASH: " + hash);
        System.out.println("HASH LENGTH: " + hash.length());
        System.out.println("PASSWORD MATCH: " +
                encoder.matches(password, hash));
    }
}