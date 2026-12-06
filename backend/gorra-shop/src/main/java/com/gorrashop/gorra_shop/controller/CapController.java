
package com.gorrashop.gorra_shop.controller;

import java.math.BigDecimal;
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

import com.gorrashop.gorra_shop.dto.CapDto;
import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.service.CapService;

@RestController
@RequestMapping("/api/caps")
public class CapController {

    private final CapService capService;

    public CapController(CapService capService) {

        this.capService = capService;
    }

    // ==========================================
    // 1. LISTAR TODAS LAS GORRAS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<Cap>> findAll() {

        return ResponseEntity.ok(
            capService.findAll()
        );
    }

    // ==========================================
    // 2. LISTAR GORRAS ACTIVAS
    // ==========================================

    @GetMapping("/active")
    public ResponseEntity<List<Cap>> findActive() {

        return ResponseEntity.ok(
            capService.findActive()
        );
    }

    // ==========================================
    // 3. BUSCAR GORRA POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Cap> findById(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
            capService.findById(id)
        );
    }

    // ==========================================
    // 4. BUSCAR GORRAS POR NOMBRE
    // ==========================================

    @GetMapping("/search")
    public ResponseEntity<List<Cap>> searchByName(
            @RequestParam("name") String name) {

        return ResponseEntity.ok(
            capService.searchByName(name)
        );
    }

    // ==========================================
    // 5. BUSCAR GORRAS POR MARCA
    // ==========================================

    @GetMapping("/brand")
    public ResponseEntity<List<Cap>> searchByBrand(
            @RequestParam("name") String brand) {

        return ResponseEntity.ok(
            capService.searchByBrand(brand)
        );
    }

    // ==========================================
    // 6. FILTRAR GORRAS POR CATEGORIA
    // ==========================================

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Cap>> findByCategory(
            @PathVariable("categoryId")
            String categoryId) {

        return ResponseEntity.ok(
            capService.findByCategory(categoryId)
        );
    }

    // ==========================================
    // 7. FILTRAR POR RANGO DE PRECIOS
    // ==========================================

    @GetMapping("/price")
    public ResponseEntity<List<Cap>> findByPriceRange(
            @RequestParam("min") BigDecimal min,
            @RequestParam("max") BigDecimal max) {

        return ResponseEntity.ok(
            capService.findByPriceRange(min, max)
        );
    }

    // ==========================================
    // 8. FILTRAR POR CATEGORIA Y PRECIO
    // ==========================================

    @GetMapping("/category/{categoryId}/price")
    public ResponseEntity<List<Cap>>
            findByCategoryAndPriceRange(
                @PathVariable("categoryId")
                String categoryId,
                @RequestParam("min") BigDecimal min,
                @RequestParam("max") BigDecimal max) {

        return ResponseEntity.ok(
            capService.findByCategoryAndPriceRange(
                categoryId,
                min,
                max
            )
        );
    }

    // ==========================================
    // 9. ORDENAR POR PRECIO ASCENDENTE
    // ==========================================

    @GetMapping("/sort/price/asc")
    public ResponseEntity<List<Cap>> findByPriceAsc() {

        return ResponseEntity.ok(
            capService.findByPriceAsc()
        );
    }

    // ==========================================
    // 10. ORDENAR POR PRECIO DESCENDENTE
    // ==========================================

    @GetMapping("/sort/price/desc")
    public ResponseEntity<List<Cap>> findByPriceDesc() {

        return ResponseEntity.ok(
            capService.findByPriceDesc()
        );
    }

    // ==========================================
    // 11. CONSULTAR GORRAS CON STOCK BAJO
    // ==========================================

    @GetMapping("/low-stock")
    public ResponseEntity<List<Cap>> findLowStock(
            @RequestParam(
                value = "max",
                defaultValue = "5"
            ) Integer stock) {

        return ResponseEntity.ok(
            capService.findLowStock(stock)
        );
    }

    // ==========================================
    // 12. REGISTRAR GORRA
    // ==========================================

    @PostMapping
    public ResponseEntity<Cap> create(
            @Valid @RequestBody CapDto dto) {

        Cap cap = capService.create(dto);

        URI location = URI.create(
            "/api/caps/" + cap.getId().toHexString()
        );

        return ResponseEntity
            .created(location)
            .body(cap);
    }

    // ==========================================
    // 13. ACTUALIZAR GORRA
    // ==========================================

    @PutMapping("/{id}")
    public ResponseEntity<Cap> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CapDto dto) {

        return ResponseEntity.ok(
            capService.update(id, dto)
        );
    }

    // ==========================================
    // 14. ACTIVAR O DESACTIVAR GORRA
    // ==========================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<Cap> changeStatus(
            @PathVariable("id") String id,
            @RequestParam("active") boolean active) {

        return ResponseEntity.ok(
            capService.changeStatus(id, active)
        );
    }

    // ==========================================
    // 15. ELIMINAR GORRA
    // ==========================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") String id) {

        capService.delete(id);

        return ResponseEntity
            .noContent()
            .build();
    }
}
