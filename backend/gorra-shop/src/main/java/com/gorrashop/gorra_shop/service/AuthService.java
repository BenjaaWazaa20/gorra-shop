
package com.gorrashop.gorra_shop.service;

import java.time.Instant;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.gorrashop.gorra_shop.dto.RegisterDto;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.model.UserRole;
import com.gorrashop.gorra_shop.repository.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Service
@Validated
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTRAR NUEVO CLIENTE

    public User register(@NotNull @Valid RegisterDto dto) {

        String email = dto.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Verificar correo duplicado

        if (userRepository.existsByEmail(email)) {

            throw new ConflictException(
                    "No se pudo registrar la cuenta con este correo."
            );
        }

        // Crear nuevo usuario

        User user = new User();

        user.setName(dto.name().trim());
        user.setEmail(email);
        user.setPhone(dto.phone());
        user.setAddress(dto.address().trim());
        user.setCreatedAt(Instant.now());

        // Proteger contraseña con BCrypt

        user.setPasswordHash(
                passwordEncoder.encode(dto.password())
        );

        // Asignar permisos de cliente

        user.setRole(UserRole.USER);
        user.setEnabled(true);

        // Guardar en MongoDB

        try {

            return userRepository.save(user);

        } catch (DuplicateKeyException ex) {

            throw new ConflictException(
                    "No se pudo registrar la cuenta con este correo."
            );
        }
    }
}
