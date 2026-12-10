
package com.gorrashop.gorra_shop.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.repository.UserRepository;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Validar correo recibido

        if (username == null || username.isBlank()) {

            throw new UsernameNotFoundException(
                    "Credenciales incorrectas"
            );
        }

        // Normalizar correo

        String email = username.trim()
                .toLowerCase(Locale.ROOT);

        // Buscar usuario en MongoDB

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Credenciales incorrectas"
                        )
                );

        // Verificar datos de autenticacion

        if (user.getPasswordHash() == null
                || user.getPasswordHash().isBlank()
                || user.getRole() == null) {

            throw new UsernameNotFoundException(
                    "Credenciales incorrectas"
            );
        }

        // Convertir usuario de MongoDB
        // en usuario de Spring Security

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(!Boolean.TRUE.equals(user.getEnabled()))
                .build();
    }
}
