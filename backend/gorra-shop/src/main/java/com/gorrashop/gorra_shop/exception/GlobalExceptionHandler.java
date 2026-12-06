
package com.gorrashop.gorra_shop.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.OptimisticLockingFailureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    private static final Logger logger =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - Recurso no encontrado
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    // 400 - Peticion incorrecta
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            BadRequestException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    // 409 - Conflictos y stock insuficiente
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflict(
            ConflictException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.CONFLICT,
            ex.getMessage(),
            request,
            Map.of()
        );
    }

    // 409 - Datos duplicados en MongoDB
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(
            DuplicateKeyException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.CONFLICT,
            "Ya existe un registro con esos datos",
            request,
            Map.of()
        );
    }

    // 400 - Validacion de DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError error :
                ex.getBindingResult().getFieldErrors()) {

            errors.putIfAbsent(
                error.getField(),
                error.getDefaultMessage()
            );
        }

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Error de validacion de datos",
            request,
            errors
        );
    }

    // 400 - Restricciones de validacion
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getConstraintViolations().forEach(violation ->
            errors.putIfAbsent(
                violation.getPropertyPath().toString(),
                violation.getMessage()
            )
        );

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Error de validacion de datos",
            request,
            errors
        );
    }

    // 400 - Parametro con tipo incorrecto
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Parametro invalido: " + ex.getName(),
            request,
            Map.of()
        );
    }

    // 400 - JSON incorrecto
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "El cuerpo de la peticion no es valido",
            request,
            Map.of()
        );
    }

    // 500 - Error inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
            Exception ex,
            HttpServletRequest request) throws Exception {

        // Conservar los estados HTTP definidos por Spring.
        if (ex instanceof org.springframework.web.ErrorResponse) {
            throw ex;
        }

        logger.error(
            "Error inesperado en Gorra Shop",
            ex
        );

        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocurrio un error interno en el servidor",
            request,
            Map.of()
        );
    }

    // Construccion centralizada de respuestas
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors) {

        ErrorResponse response = new ErrorResponse(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI(),
            errors
        );

        return ResponseEntity
            .status(status)
            .body(response);
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLocking(
        OptimisticLockingFailureException ex,
        HttpServletRequest request) {

    return buildResponse(
        HttpStatus.CONFLICT,
        "El registro fue modificado por otra operacion. "
            + "Actualiza los datos e intenta nuevamente.",
        request,
        Map.of()
    );
    }
}
