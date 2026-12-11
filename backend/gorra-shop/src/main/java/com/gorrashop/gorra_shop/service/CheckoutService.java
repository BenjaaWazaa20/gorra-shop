
package com.gorrashop.gorra_shop.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.dto.OrderDto;
import com.gorrashop.gorra_shop.dto.OrderProductDto;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.ShoppingCart;
import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.model.UserRole;

import com.gorrashop.gorra_shop.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class CheckoutService {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserRepository userRepository;

    public CheckoutService(
            CartService cartService,
            OrderService orderService,
            UserRepository userRepository) {

        this.cartService = cartService;
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // ==========================================
    // 1. OBTENER CLIENTE AUTENTICADO
    // ==========================================

    public User getCustomer(String email) {

        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Cliente no encontrado"
                )
            );

        if (!Boolean.TRUE.equals(user.getEnabled())) {

            throw new BadRequestException(
                "La cuenta no esta habilitada"
            );
        }

        if (user.getRole() != UserRole.USER) {

            throw new BadRequestException(
                "Solo los clientes pueden realizar compras"
            );
        }

        return user;
    }

    // ==========================================
    // 2. CONFIRMAR PEDIDO
    // ==========================================

    public Order placeOrder(
            String email,
            HttpSession session) {

        // Obtener cliente autenticado

        User customer = getCustomer(email);

        // Obtener carrito de la sesion

        ShoppingCart cart = cartService.getCart(session);

        // Validar carrito

        if (cart.isEmpty()) {

            throw new BadRequestException(
                "El carrito de compras esta vacio"
            );
        }

        // Obtener productos del carrito

        List<OrderProductDto> products =
            cart.getItems()
                .stream()
                .map(item ->
                    new OrderProductDto(
                        item.getCapId(),
                        item.getQuantity()
                    )
                )
                .toList();

        // Obtener precios esperados del carrito

        Map<ObjectId, BigDecimal> expectedPrices =
            new LinkedHashMap<>();

        cart.getItems().forEach(item -> {

            if (!ObjectId.isValid(item.getCapId())) {

                throw new BadRequestException(
                    "El identificador de la gorra no es valido"
                );
            }

            expectedPrices.put(
                new ObjectId(item.getCapId()),
                item.getPrice()
            );
        });

        // Construir DTO del pedido

        OrderDto orderDto = new OrderDto(
            customer.getId().toHexString(),
            products
        );

        // Crear pedido validando precios e inventario

        Order order = orderService.createWithExpectedPrices(
            orderDto,
            expectedPrices
        );

        // Limpiar carrito solamente si el pedido
        // se registro correctamente

        cartService.clearCart(session);

        return order;
    }
}
