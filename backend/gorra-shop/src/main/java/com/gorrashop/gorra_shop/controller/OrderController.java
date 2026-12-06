
package com.gorrashop.gorra_shop.controller;

import java.net.URI;
import java.time.Instant;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gorrashop.gorra_shop.dto.OrderDto;
import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.OrderStatus;
import com.gorrashop.gorra_shop.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {

        this.orderService = orderService;
    }

    // ==========================================
    // 1. LISTAR TODOS LOS PEDIDOS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<Order>> findAll() {

        return ResponseEntity.ok(
            orderService.findAll()
        );
    }

    // ==========================================
    // 2. CONSULTAR PEDIDO POR ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<Order> findById(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
            orderService.findById(id)
        );
    }

    // ==========================================
    // 3. CONSULTAR PEDIDOS POR CLIENTE
    // ==========================================

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> findByUser(
            @PathVariable("userId") String userId) {

        return ResponseEntity.ok(
            orderService.findByUser(userId)
        );
    }

    // ==========================================
    // 4. CONSULTAR PEDIDOS POR ESTADO
    // ==========================================

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> findByStatus(
            @PathVariable("status") OrderStatus status) {

        return ResponseEntity.ok(
            orderService.findByStatus(status)
        );
    }

    // ==========================================
    // 5. CONSULTAR PEDIDOS POR FECHAS
    // ==========================================

    @GetMapping("/date-range")
    public ResponseEntity<List<Order>> findByDateRange(

            @RequestParam("start")
            @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE_TIME
            )
            Instant startDate,

            @RequestParam("end")
            @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE_TIME
            )
            Instant endDate) {

        return ResponseEntity.ok(
            orderService.findByDateRange(
                startDate,
                endDate
            )
        );
    }

    // ==========================================
    // 6. CREAR PEDIDO
    // ==========================================

    @PostMapping
    public ResponseEntity<Order> create(
            @Valid @RequestBody OrderDto dto) {

        Order order = orderService.create(dto);

        URI location = URI.create(
            "/api/orders/" + order.getId().toHexString()
        );

        return ResponseEntity
            .created(location)
            .body(order);
    }

    // ==========================================
    // 7. CAMBIAR ESTADO DEL PEDIDO
    // ==========================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> changeStatus(
            @PathVariable("id") String id,
            @RequestParam("status")
            OrderStatus status) {

        return ResponseEntity.ok(
            orderService.changeStatus(id, status)
        );
    }

    // ==========================================
    // 8. CANCELAR PEDIDO
    // ==========================================

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Order> cancel(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
            orderService.cancel(id)
        );
    }
}
