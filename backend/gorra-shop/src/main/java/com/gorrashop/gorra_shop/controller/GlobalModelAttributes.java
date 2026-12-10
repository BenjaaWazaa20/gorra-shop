
package com.gorrashop.gorra_shop.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.stereotype.Controller;

import com.gorrashop.gorra_shop.model.ShoppingCart;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAttributes {

    @ModelAttribute("cartCount")
    public int cartCount(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return 0;
        }

        Object attribute = session.getAttribute("shoppingCart");

        if (attribute instanceof ShoppingCart cart) {
            return cart.getTotalQuantity();
        }

        return 0;
    }
}
