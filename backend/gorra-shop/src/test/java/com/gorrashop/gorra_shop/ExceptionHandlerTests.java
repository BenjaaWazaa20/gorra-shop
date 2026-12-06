
package com.gorrashop.gorra_shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import com.gorrashop.gorra_shop.exception.*;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionHandlerTests {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setup() {

        handler = new GlobalExceptionHandler();

        request = new MockHttpServletRequest();
        request.setRequestURI("/api/caps");
    }

    @Test
    void verifyNotFound() {

        var response = handler.handleNotFound(
            new ResourceNotFoundException(
                "Gorra no encontrada"
            ),
            request
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
            "Gorra no encontrada",
            response.getBody().message()
        );

        System.out.println("[OK] Error 404");
    }

    @Test
    void verifyBadRequest() {

        var response = handler.handleBadRequest(
            new BadRequestException(
                "Identificador invalido"
            ),
            request
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            response.getStatusCode()
        );

        System.out.println("[OK] Error 400");
    }

    @Test
    void verifyConflict() {

        var response = handler.handleConflict(
            new ConflictException(
                "El correo ya existe"
            ),
            request
        );

        assertEquals(
            HttpStatus.CONFLICT,
            response.getStatusCode()
        );

        System.out.println("[OK] Error 409");
    }

    @Test
    void verifyInsufficientStock() {

        var exception = new InsufficientStockException(
            "Black Crown",
            15,
            5
        );

        var response = handler.handleConflict(
            exception,
            request
        );

        assertEquals(
            HttpStatus.CONFLICT,
            response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertTrue(
            response.getBody().message()
                .contains("Black Crown")
        );

        System.out.println("[OK] Stock insuficiente");
    }

    @Test
    void verifyDuplicateKey() {

        var response = handler.handleDuplicateKey(
            new DuplicateKeyException(
                "Duplicate key"
            ),
            request
        );

        assertEquals(
            HttpStatus.CONFLICT,
            response.getStatusCode()
        );

        System.out.println("[OK] Registro duplicado");
    }

    @Test
    void verifyInternalError() throws Exception {

        var response = handler.handleGeneralException(
            new RuntimeException(
                "Error interno de prueba"
            ),
            request
        );

        assertEquals(
            HttpStatus.INTERNAL_SERVER_ERROR,
            response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertFalse(
            response.getBody().message()
                .contains("Error interno de prueba")
        );

        System.out.println("[OK] Error 500 controlado");
    }

    @Test
    void verifyResponseStructure() {

        var response = handler.handleNotFound(
            new ResourceNotFoundException(
                "Producto inexistente"
            ),
            request
        );

        ErrorResponse body = response.getBody();

        assertNotNull(body);
        assertNotNull(body.timestamp());
        assertEquals(404, body.status());
        assertEquals("Not Found", body.error());
        assertEquals("/api/caps", body.path());
        assertTrue(body.errors().isEmpty());

        System.out.println("[OK] Estructura de respuesta");
    }
}
