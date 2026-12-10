
package com.gorrashop.gorra_shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.gorrashop.gorra_shop.config.PasswordConfig;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTests {

    private PasswordEncoder passwordEncoder;

    private static final String PASSWORD =
            "GorraShop2026!";

    @BeforeEach
    void setUp() {

        passwordEncoder =
                new PasswordConfig().passwordEncoder();
    }

    // PRUEBA 1: GENERAR HASH

    @Test
    void shouldEncodePassword() {

        String hash = passwordEncoder.encode(PASSWORD);

        assertNotNull(hash);
        assertNotEquals(PASSWORD, hash);
        assertEquals(60, hash.length());
        assertTrue(hash.startsWith("$2a$12$"));

        System.out.println("[OK] Hash BCrypt generado");
    }

    // PRUEBA 2: CONTRASEÑA CORRECTA

    @Test
    void shouldMatchCorrectPassword() {

        String hash = passwordEncoder.encode(PASSWORD);

        assertTrue(
                passwordEncoder.matches(PASSWORD, hash)
        );

        System.out.println("[OK] Contraseña correcta");
    }

    // PRUEBA 3: CONTRASEÑA INCORRECTA

    @Test
    void shouldRejectIncorrectPassword() {

        String hash = passwordEncoder.encode(PASSWORD);

        assertFalse(
                passwordEncoder.matches(
                        "PasswordIncorrecta", hash
                )
        );

        System.out.println("[OK] Contraseña incorrecta rechazada");
    }

    // PRUEBA 4: HASHES DIFERENTES

    @Test
    void shouldGenerateDifferentHashes() {

        String firstHash =
                passwordEncoder.encode(PASSWORD);

        String secondHash =
                passwordEncoder.encode(PASSWORD);

        assertNotEquals(firstHash, secondHash);

        assertTrue(
                passwordEncoder.matches(PASSWORD, firstHash)
        );

        assertTrue(
                passwordEncoder.matches(PASSWORD, secondHash)
        );

        System.out.println("[OK] Sales aleatorias verificadas");
    }
}
