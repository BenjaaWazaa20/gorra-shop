
package com.gorrashop.gorra_shop.config;

import java.time.Instant;
import java.util.Locale;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.model.UserRole;
import com.gorrashop.gorra_shop.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String email = System.getenv("GORRA_ADMIN_EMAIL");
        String password = System.getenv("GORRA_ADMIN_PASSWORD");

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (password.length() < 12
                || password.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalArgumentException(
                "La contrasena administrativa debe tener "
                + "al menos 12 caracteres y maximo 72 bytes."
            );
        }

        if (userRepository.existsByEmail(email)) {

            System.out.println(
                "[ADMIN] La cuenta indicada ya existe. "
                + "No se realizaron modificaciones."
            );

            return;
        }

        User admin = new User();

        admin.setName("Administrador");
        admin.setEmail(email);
        admin.setPhone("0000000000");
        admin.setAddress("Administracion Gorra Shop");
        admin.setCreatedAt(Instant.now());

        admin.setPasswordHash(
            passwordEncoder.encode(password)
        );

        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);

        System.out.println(
            "[ADMIN] Cuenta administrativa creada correctamente."
        );
    }
}
