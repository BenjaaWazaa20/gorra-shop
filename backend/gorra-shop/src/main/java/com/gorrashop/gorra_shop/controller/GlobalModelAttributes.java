
package com.gorrashop.gorra_shop.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.gorrashop.gorra_shop.model.ShoppingCart;
import com.gorrashop.gorra_shop.repository.UserRepository;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    public GlobalModelAttributes(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    // CONTADOR DEL CARRITO

    @ModelAttribute("cartCount")
    public int cartCount(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return 0;
        }

        Object attribute =
                session.getAttribute("shoppingCart");

        if (attribute instanceof ShoppingCart cart) {
            return cart.getTotalQuantity();
        }

        return 0;
    }

    // VERIFICAR SESION AUTENTICADA

    @ModelAttribute("loggedIn")
    public boolean loggedIn() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication
                    instanceof AnonymousAuthenticationToken);
    }

    // NOMBRE DEL USUARIO

    @ModelAttribute("currentUserName")
    public String currentUserName() {

        if (!loggedIn()) {
            return "";
        }

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .map(user -> user.getName())
                .orElse("Mi cuenta");
    }

    // VERIFICAR ROL ADMINISTRADOR

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {

        if (!loggedIn()) {
            return false;
        }

        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority()
                            .equals("ROLE_ADMIN")
                );
    }
}
