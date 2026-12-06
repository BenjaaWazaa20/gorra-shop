
package com.gorrashop.gorra_shop.exception;

public class InsufficientStockException extends ConflictException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(
            String productName,
            int requested,
            int available) {

        super(
            "Stock insuficiente para " + productName
            + ". Cantidad solicitada: " + requested
            + ". Cantidad disponible: " + available
        );
    }

}
