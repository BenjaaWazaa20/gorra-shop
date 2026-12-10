
package com.gorrashop.gorra_shop.model;

import java.math.BigDecimal;

public class CartItem {

    private final String capId;
    private final String name;
    private final String brand;
    private final String image;
    private final BigDecimal price;
    private final int stock;

    private int quantity;

    // CONSTRUCTOR

    public CartItem(
            String capId,
            String name,
            String brand,
            String image,
            BigDecimal price,
            int stock,
            int quantity) {

        this.capId = capId;
        this.name = name;
        this.brand = brand;
        this.image = image;
        this.price = price;
        this.stock = stock;

        setQuantity(quantity);
    }

    // GETTERS

    public String getCapId() {
        return capId;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getImage() {
        return image;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    // MODIFICAR CANTIDAD

    public void setQuantity(int quantity) {

        if (quantity < 1 || quantity > stock) {

            throw new IllegalArgumentException(
                    "Cantidad fuera del stock disponible."
            );
        }

        this.quantity = quantity;
    }

    // CALCULAR SUBTOTAL

    public BigDecimal getSubtotal() {

        return price.multiply(
                BigDecimal.valueOf(quantity)
        );
    }
}
