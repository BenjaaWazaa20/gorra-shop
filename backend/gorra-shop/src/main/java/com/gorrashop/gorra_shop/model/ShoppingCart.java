
package com.gorrashop.gorra_shop.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final Map<String, CartItem> items =
            new LinkedHashMap<>();

    // OBTENER TODOS LOS PRODUCTOS

    public List<CartItem> getItems() {

        return List.copyOf(items.values());
    }

    // BUSCAR PRODUCTO EN EL CARRITO

    public CartItem getItem(String capId) {

        return items.get(capId);
    }

    // AGREGAR O REEMPLAZAR PRODUCTO

    public void addItem(CartItem item) {

        items.put(item.getCapId(), item);
    }

    // ELIMINAR PRODUCTO

    public void removeItem(String capId) {

        items.remove(capId);
    }

    // VACIAR CARRITO

    public void clear() {

        items.clear();
    }

    // VERIFICAR SI ESTA VACIO

    public boolean isEmpty() {

        return items.isEmpty();
    }

    // TOTAL DE PRODUCTOS DIFERENTES

    public int getTotalProducts() {

        return items.size();
    }

    // TOTAL DE UNIDADES

    public int getTotalQuantity() {

        return items.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    // CALCULAR TOTAL DEL CARRITO

    public BigDecimal getTotal() {

        return items.values()
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}
