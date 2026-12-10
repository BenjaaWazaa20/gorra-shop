
package com.gorrashop.gorra_shop.controller;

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

import com.gorrashop.gorra_shop.model.ShoppingCart;
import com.gorrashop.gorra_shop.service.CartService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    // CONSTRUCTOR

    public CartController(CartService cartService) {

        this.cartService = cartService;
    }

    // MOSTRAR CARRITO

    @GetMapping
    public String showCart(
            HttpSession session,
            Model model) {

        ShoppingCart cart = cartService.getCart(session);

        model.addAttribute("cart", cart);
        model.addAttribute("items", cart.getItems());
        model.addAttribute("total", cart.getTotal());

        model.addAttribute(
                "totalProducts",
                cart.getTotalProducts()
        );

        model.addAttribute(
                "totalQuantity",
                cart.getTotalQuantity()
        );

        return "cart";
    }

    // AGREGAR PRODUCTO

    @PostMapping("/add")
    public String addProduct(
            @RequestParam("capId") String capId,
            @RequestParam("quantity") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            cartService.addProduct(
                    session,
                    capId,
                    quantity
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Producto agregado correctamente al carrito."
            );

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/cart";
    }

    // ACTUALIZAR CANTIDAD

    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam("capId") String capId,
            @RequestParam("quantity") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            cartService.updateQuantity(
                    session,
                    capId,
                    quantity
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Cantidad actualizada correctamente."
            );

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/cart";
    }

    // ELIMINAR PRODUCTO

    @PostMapping("/remove")
    public String removeProduct(
            @RequestParam("capId") String capId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            cartService.removeProduct(
                    session,
                    capId
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Producto eliminado del carrito."
            );

        } catch (BadRequestException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/cart";
    }

    // VACIAR CARRITO

    @PostMapping("/clear")
    public String clearCart(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        cartService.clearCart(session);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "El carrito se ha vaciado correctamente."
        );

        return "redirect:/cart";
    }
}
