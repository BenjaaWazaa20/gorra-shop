
package com.gorrashop.gorra_shop.controller;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.ShoppingCart;
import com.gorrashop.gorra_shop.model.User;

import com.gorrashop.gorra_shop.service.CartService;
import com.gorrashop.gorra_shop.service.CheckoutService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private static final String CHECKOUT_TOKEN =
            "checkoutToken";

    private static final String CHECKOUT_SNAPSHOT =
            "checkoutSnapshot";

    private final CheckoutService checkoutService;
    private final CartService cartService;

    // ==========================================
    // 1. CONSTRUCTOR
    // ==========================================

    public CheckoutController(
            CheckoutService checkoutService,
            CartService cartService) {

        this.checkoutService = checkoutService;
        this.cartService = cartService;
    }

    // ==========================================
    // 2. MOSTRAR CHECKOUT
    // ==========================================

    @GetMapping
    public String showCheckout(
            Principal principal,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        synchronized (session) {

            invalidateCheckout(session);

            ShoppingCart cart =
                    cartService.getCart(session);

            if (cart.isEmpty()) {

                redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Tu carrito de compras esta vacio."
                );

                return "redirect:/cart";
            }

            try {

                User customer =
                        checkoutService.getCustomer(
                            principal.getName()
                        );

                // Actualizar precios y existencias

                boolean pricesChanged =
                        cartService.refreshCart(session);

                if (pricesChanged) {

                    model.addAttribute(
                        "warningMessage",
                        "Los precios de algunos productos "
                            + "han cambiado. Revisa el nuevo "
                            + "total antes de confirmar."
                    );
                }

                // Generar token de un solo uso

                String token =
                        UUID.randomUUID().toString();

                session.setAttribute(
                    CHECKOUT_TOKEN,
                    token
                );

                // Guardar estado del carrito mostrado

                session.setAttribute(
                    CHECKOUT_SNAPSHOT,
                    createCartSnapshot(cart)
                );

                // Datos del cliente

                model.addAttribute(
                    "customerName",
                    customer.getName()
                );

                model.addAttribute(
                    "customerEmail",
                    customer.getEmail()
                );

                model.addAttribute(
                    "customerPhone",
                    customer.getPhone()
                );

                model.addAttribute(
                    "customerAddress",
                    customer.getAddress()
                );

                // Datos del carrito

                model.addAttribute(
                    "items",
                    cart.getItems()
                );

                model.addAttribute(
                    "total",
                    cart.getTotal()
                );

                model.addAttribute(
                    "totalQuantity",
                    cart.getTotalQuantity()
                );

                model.addAttribute(
                    "totalProducts",
                    cart.getTotalProducts()
                );

                model.addAttribute(
                    "checkoutToken",
                    token
                );

                return "checkout";

            } catch (BadRequestException |
                     ConflictException |
                     ResourceNotFoundException ex) {

                invalidateCheckout(session);

                redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
                );

                return "redirect:/cart";
            }
        }
    }

    // ==========================================
    // 3. CONFIRMAR PEDIDO
    // ==========================================

    @PostMapping("/confirm")
    public String confirmOrder(
            Principal principal,
            HttpSession session,
            @RequestParam(
                name = "checkoutToken",
                required = false
            ) String checkoutToken,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {

            return "redirect:/login";
        }

        synchronized (session) {

            try {

                ShoppingCart cart =
                        cartService.getCart(session);

                if (cart.isEmpty()) {

                    invalidateCheckout(session);

                    throw new BadRequestException(
                        "Tu carrito de compras esta vacio."
                    );
                }

                // Obtener token almacenado

                String savedToken = (String)
                        session.getAttribute(
                            CHECKOUT_TOKEN
                        );

                // Validar token de confirmacion

                if (checkoutToken == null
                        || savedToken == null
                        || !savedToken.equals(
                            checkoutToken)) {

                    throw new ConflictException(
                        "La confirmacion ha expirado "
                            + "o ya fue utilizada. "
                            + "Revisa tu carrito nuevamente."
                    );
                }

                // Obtener estado original del carrito

                Object savedSnapshot =
                        session.getAttribute(
                            CHECKOUT_SNAPSHOT
                        );

                // Invalidar token antes de procesar

                invalidateCheckout(session);

                // Comprobar cambios en el carrito

                if (savedSnapshot == null
                        || !savedSnapshot.equals(
                            createCartSnapshot(cart))) {

                    throw new ConflictException(
                        "El contenido de tu carrito "
                            + "ha cambiado. Revisa tu "
                            + "compra nuevamente."
                    );
                }

                // Consultar precios y existencias actuales

                boolean pricesChanged =
                        cartService.refreshCart(session);

                // Solicitar nueva confirmacion
                // si los precios cambiaron

                if (pricesChanged) {

                    redirectAttributes.addFlashAttribute(
                        "warningMessage",
                        "Los precios de algunos productos "
                            + "han cambiado. Revisa el nuevo "
                            + "total y confirma nuevamente."
                    );

                    return "redirect:/checkout";
                }

                // Registrar pedido

                Order order =
                        checkoutService.placeOrder(
                            principal.getName(),
                            session
                        );

                // Datos de confirmacion

                redirectAttributes.addFlashAttribute(
                    "orderId",
                    order.getId().toHexString()
                );

                redirectAttributes.addFlashAttribute(
                    "orderTotal",
                    order.getTotal()
                );

                redirectAttributes.addFlashAttribute(
                    "orderStatus",
                    order.getStatus().name()
                );

                return "redirect:/checkout/success";

            } catch (BadRequestException |
                     ConflictException |
                     ResourceNotFoundException ex) {

                redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
                );

                return "redirect:/cart";
            }
        }
    }

    // ==========================================
    // 4. MOSTRAR CONFIRMACION EXITOSA
    // ==========================================

    @GetMapping("/success")
    public String showSuccess(Model model) {

        if (!model.containsAttribute("orderId")) {

            return "redirect:/catalog";
        }

        return "checkout-success";
    }

    // ==========================================
    // 5. GUARDAR ESTADO DEL CARRITO
    // ==========================================

    private List<String> createCartSnapshot(
            ShoppingCart cart) {

        return cart.getItems()
            .stream()
            .map(item ->
                item.getCapId()
                    + "|"
                    + item.getQuantity()
                    + "|"
                    + item.getPrice()
                        .stripTrailingZeros()
                        .toPlainString()
            )
            .sorted()
            .toList();
    }

    // ==========================================
    // 6. INVALIDAR CONFIRMACION
    // ==========================================

    private void invalidateCheckout(
            HttpSession session) {

        session.removeAttribute(CHECKOUT_TOKEN);

        session.removeAttribute(CHECKOUT_SNAPSHOT);
    }
}
