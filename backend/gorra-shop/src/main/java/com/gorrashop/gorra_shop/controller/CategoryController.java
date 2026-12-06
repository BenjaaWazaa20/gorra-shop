
package com.gorrashop.gorra_shop.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorrashop.gorra_shop.dto.CategoryDto;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService) {

        this.categoryService = categoryService;
    }

    // ==========================================
    // 1. LISTAR TODAS LAS CATEGORIAS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<Category>> findAll() {

        return ResponseEntity.ok(
            categoryService.findAll()
        );
    }

    // ==========================================
    // 2. LISTAR CATEGORIAS ACTIVAS
    // ==========================================

    @GetMapping("/active")
    public ResponseEntity<List<Category>> findActive() {

        return ResponseEntity.ok(
            categoryService.findActive()
        );
    }

    // ==========================================
    // 3. BUSCAR CATEGORIA POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Category> findById(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
            categoryService.findById(id)
        );
    }

    // ==========================================
    // 4. BUSCAR CATEGORIAS POR NOMBRE
    // ==========================================

    @GetMapping("/search")
    public ResponseEntity<List<Category>> searchByName(
            @RequestParam("name") String name) {

        return ResponseEntity.ok(
            categoryService.searchByName(name)
        );
    }

    // ==========================================
    // 5. REGISTRAR CATEGORIA
    // ==========================================

    @PostMapping
    public ResponseEntity<Category> create(
            @Valid @RequestBody CategoryDto dto) {

        Category category = categoryService.create(dto);

        URI location = URI.create(
            "/api/categories/"
                + category.getId().toHexString()
        );

        return ResponseEntity
            .created(location)
            .body(category);
    }

    // ==========================================
    // 6. ACTUALIZAR CATEGORIA
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<Category> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CategoryDto dto) {

        return ResponseEntity.ok(
            categoryService.update(id, dto)
        );
    }

    // ==========================================
    // 7. ACTIVAR O DESACTIVAR CATEGORIA
    // ==========================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<Category> changeStatus(
            @PathVariable("id") String id,
            @RequestParam("active") boolean active) {

        return ResponseEntity.ok(
            categoryService.changeStatus(id, active)
        );
    }

    // ==========================================
    // 8. ELIMINAR CATEGORIA
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") String id) {

        categoryService.delete(id);

        return ResponseEntity
            .noContent()
            .build();
    }
}
