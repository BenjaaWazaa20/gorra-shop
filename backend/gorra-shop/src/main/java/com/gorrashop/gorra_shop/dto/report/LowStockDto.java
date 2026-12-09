package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record LowStockDto(
        String capId,
        String nombre,
        String marca,
        String categoria,
        BigDecimal precio,
        int stock,
        boolean activo,
        String estadoInventario
) {
}