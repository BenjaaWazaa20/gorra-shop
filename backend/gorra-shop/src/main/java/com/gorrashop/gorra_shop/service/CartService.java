
package com.gorrashop.gorra_shop.service;

import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.InsufficientStockException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.model.CartItem;
import com.gorrashop.gorra_shop.model.ShoppingCart;

import jakarta.servlet.http.HttpSession;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "shoppingCart";

    private final CapService capService;
    private final CategoryService categoryService;

    // ==========================================
    // 1. CONSTRUCTOR
    // ==========================================

    public CartService(
            CapService capService,
            CategoryService categoryService) {

        this.capService = capService;
        this.categoryService = categoryService;
    }

    // ==========================================
    // 2. OBTENER CARRITO DE LA SESION
    // ==========================================

    public ShoppingCart getCart(HttpSession session) {

        ShoppingCart cart = (ShoppingCart)
                session.getAttribute(CART_SESSION_KEY);

        if (cart == null) {

            cart = new ShoppingCart();

            session.setAttribute(
                    CART_SESSION_KEY,
                    cart
            );
        }

        return cart;
    }

    // ==========================================
    // 3. AGREGAR PRODUCTO
    // ==========================================

    public void addProduct(
            HttpSession session,
            String capId,
            int quantity) {

        validateQuantity(quantity);

        Cap cap = findAvailableCap(capId);

        ShoppingCart cart = getCart(session);

        String normalizedId = cap.getId().toHexString();

        CartItem existingItem = cart.getItem(normalizedId);

        int currentQuantity = existingItem == null
                ? 0
                : existingItem.getQuantity();

        int newQuantity;

        try {

            newQuantity = Math.addExact(
                    currentQuantity,
                    quantity
            );

        } catch (ArithmeticException ex) {

            throw new BadRequestException(
                    "La cantidad solicitada es demasiado grande."
            );
        }

        validateStock(cap, newQuantity);

        cart.addItem(
                createCartItem(cap, newQuantity)
        );
    }

    // ==========================================
    // 4. ACTUALIZAR CANTIDAD
    // ==========================================

    public void updateQuantity(
            HttpSession session,
            String capId,
            int quantity) {

        validateQuantity(quantity);

        String normalizedId = normalizeId(capId);

        ShoppingCart cart = getCart(session);

        if (cart.getItem(normalizedId) == null) {

            throw new ResourceNotFoundException(
                    "El producto no se encuentra en el carrito."
            );
        }

        Cap cap = findAvailableCap(normalizedId);

        validateStock(cap, quantity);

        cart.addItem(
                createCartItem(cap, quantity)
        );
    }

    // ==========================================
    // 5. ACTUALIZAR PRECIOS Y EXISTENCIAS
    // ==========================================

    public boolean refreshCart(HttpSession session) {

        synchronized (session) {

            ShoppingCart cart = getCart(session);

            if (cart.isEmpty()) {

                return false;
            }

            List<CartItem> updatedItems =
                    new ArrayList<>();

            boolean pricesChanged = false;

            // Consultar informacion actual de MongoDB

            for (CartItem item : cart.getItems()) {

                Cap cap = findAvailableCap(
                        item.getCapId()
                );

                // Validar existencias actuales

                validateStock(
                        cap,
                        item.getQuantity()
                );

                // Detectar cambios de precio

                if (cap.getPrice().compareTo(
                        item.getPrice()) != 0) {

                    pricesChanged = true;
                }

                // Crear producto actualizado
                // conservando la cantidad original

                updatedItems.add(
                        createCartItem(
                                cap,
                                item.getQuantity()
                        )
                );
            }

            // Actualizar carrito solamente cuando
            // todos los productos sean validos

            for (CartItem updatedItem : updatedItems) {

                cart.addItem(updatedItem);
            }

            return pricesChanged;
        }
    }

    // ==========================================
    // 6. ELIMINAR PRODUCTO
    // ==========================================

    public void removeProduct(
            HttpSession session,
            String capId) {

        getCart(session).removeItem(
                normalizeId(capId)
        );
    }

    // ==========================================
    // 7. VACIAR CARRITO
    // ==========================================

    public void clearCart(HttpSession session) {

        getCart(session).clear();
    }

    // ==========================================
    // 8. CONTAR UNIDADES
    // ==========================================

    public int getTotalQuantity(HttpSession session) {

        return getCart(session).getTotalQuantity();
    }

    // ==========================================
    // 9. CONSULTAR PRODUCTO DISPONIBLE
    // ==========================================

    private Cap findAvailableCap(String capId) {

        Cap cap = capService.findById(
                normalizeId(capId)
        );

        if (!Boolean.TRUE.equals(cap.getActive())) {

            throw new ConflictException(
                    "El producto no esta disponible."
            );
        }

        Category category = categoryService.findById(
                cap.getCategoryId().toHexString()
        );

        if (!Boolean.TRUE.equals(category.getActive())) {

            throw new ConflictException(
                    "La categoria del producto no esta disponible."
            );
        }

        if (cap.getPrice() == null
                || cap.getPrice().signum() <= 0) {

            throw new ConflictException(
                    "El producto no tiene un precio valido."
            );
        }

        return cap;
    }

    // ==========================================
    // 10. VALIDAR CANTIDAD
    // ==========================================

    private void validateQuantity(int quantity) {

        if (quantity < 1) {

            throw new BadRequestException(
                    "La cantidad debe ser mayor o igual a 1."
            );
        }
    }

    // ==========================================
    // 11. VALIDAR EXISTENCIAS
    // ==========================================

    private void validateStock(Cap cap, int quantity) {

        if (quantity > cap.getStock()) {

            throw new InsufficientStockException(
                    cap.getName(),
                    quantity,
                    cap.getStock()
            );
        }
    }

    // ==========================================
    // 12. VALIDAR IDENTIFICADOR
    // ==========================================

    private String normalizeId(String capId) {

        if (capId == null || !ObjectId.isValid(capId)) {

            throw new BadRequestException(
                    "El identificador del producto no es valido."
            );
        }

        return new ObjectId(capId).toHexString();
    }

    // ==========================================
    // 13. CONSTRUIR PRODUCTO DEL CARRITO
    // ==========================================

    private CartItem createCartItem(
            Cap cap,
            int quantity) {

        return new CartItem(
                cap.getId().toHexString(),
                cap.getName(),
                cap.getBrand(),
                cap.getImage(),
                cap.getPrice(),
                cap.getStock(),
                quantity
        );
    }
}
