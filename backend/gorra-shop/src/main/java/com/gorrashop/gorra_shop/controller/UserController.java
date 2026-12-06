
package com.gorrashop.gorra_shop.controller;

import java.util.List;
import java.net.URI;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorrashop.gorra_shop.dto.UserDto;
import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // ==========================================
    // 1. LISTAR TODOS LOS CLIENTES
    // ==========================================

    @GetMapping
    public ResponseEntity<List<User>> findAll() {

        return ResponseEntity.ok(
            userService.findAll()
        );
    }

    // ==========================================
    // 2. BUSCAR CLIENTE POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<User> findById(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
            userService.findById(id)
        );
    }

    // ==========================================
    // 3. REGISTRAR CLIENTE
    // ==========================================

    @PostMapping
    public ResponseEntity<User> create(
            @Valid @RequestBody UserDto dto) {

        User user = userService.create(dto);

        URI location = URI.create(
            "/api/users/" + user.getId().toHexString()
        );

        return ResponseEntity
            .created(location)
            .body(user);
    }

    // ==========================================
    // 4. ACTUALIZAR CLIENTE
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<User> update(
            @PathVariable("id") String id,
            @Valid @RequestBody UserDto dto) {

        return ResponseEntity.ok(
            userService.update(id, dto)
        );
    }

    // ==========================================
    // 5. ELIMINAR CLIENTE
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") String id) {

        userService.delete(id);

        return ResponseEntity
            .noContent()
            .build();
    }
}
