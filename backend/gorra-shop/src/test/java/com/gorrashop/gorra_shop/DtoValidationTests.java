
package com.gorrashop.gorra_shop;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import com.gorrashop.gorra_shop.dto.UserDto;
import com.gorrashop.gorra_shop.dto.CategoryDto;
import com.gorrashop.gorra_shop.dto.CapDto;
import com.gorrashop.gorra_shop.dto.OrderDto;
import com.gorrashop.gorra_shop.dto.OrderProductDto;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTests {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cleanup() {

        factory.close();
    }

    @Test
    void verifyValidUser() {

        UserDto user = new UserDto(
            "Juan Perez",
            "juan@example.com",
            "4611234567",
            "Calle Principal 123"
        );

        assertTrue(validator.validate(user).isEmpty());

        System.out.println("[OK] Cliente valido");
    }

    @Test
    void verifyInvalidUser() {

        UserDto user = new UserDto(
            "",
            "correo-invalido",
            "123",
            ""
        );

        assertEquals(
            4,
            validator.validate(user)
                .stream()
                .map(v -> v.getPropertyPath().toString())
                .distinct()
                .count()
        );

        System.out.println("[OK] Cliente invalido rechazado");
    }

    @Test
    void verifyValidCategory() {

        CategoryDto category = new CategoryDto(
            "Snapback",
            "Gorras urbanas ajustables",
            true
        );

        assertTrue(validator.validate(category).isEmpty());

        System.out.println("[OK] Categoria valida");
    }

    @Test
    void verifyInvalidCategory() {

        CategoryDto category = new CategoryDto(
            "",
            "Descripcion",
            null
        );

        assertFalse(validator.validate(category).isEmpty());

        System.out.println("[OK] Categoria invalida rechazada");
    }

    @Test
    void verifyValidCap() {

        CapDto cap = new CapDto(
            "Black Crown",
            "Gorra urbana de color negro",
            "Urban Caps",
            new BigDecimal("599.00"),
            25,
            "020000000000000000000001",
            "/images/black-crown.jpg",
            true
        );

        assertTrue(validator.validate(cap).isEmpty());

        System.out.println("[OK] Gorra valida");
    }

    @Test
    void verifyInvalidCap() {

        CapDto cap = new CapDto(
            "Black Crown",
            "Gorra urbana",
            "Urban Caps",
            new BigDecimal("-100.00"),
            -5,
            "categoria-invalida",
            "/images/black-crown.jpg",
            true
        );

        assertEquals(3, validator.validate(cap).size());

        System.out.println("[OK] Gorra invalida rechazada");
    }

    @Test
    void verifyValidOrder() {

        OrderProductDto product = new OrderProductDto(
            "030000000000000000000001",
            2
        );

        OrderDto order = new OrderDto(
            "010000000000000000000001",
            List.of(product)
        );

        assertTrue(validator.validate(order).isEmpty());

        System.out.println("[OK] Pedido valido");
    }

    @Test
    void verifyEmptyOrder() {

        OrderDto order = new OrderDto(
            "010000000000000000000001",
            List.of()
        );

        assertFalse(validator.validate(order).isEmpty());

        System.out.println("[OK] Pedido vacio rechazado");
    }

    @Test
    void verifyInvalidOrderProduct() {

        OrderProductDto product = new OrderProductDto(
            "030000000000000000000001",
            0
        );

        OrderDto order = new OrderDto(
            "010000000000000000000001",
            List.of(product)
        );

        assertFalse(validator.validate(order).isEmpty());

        System.out.println("[OK] Cantidad invalida rechazada");
    }
}
