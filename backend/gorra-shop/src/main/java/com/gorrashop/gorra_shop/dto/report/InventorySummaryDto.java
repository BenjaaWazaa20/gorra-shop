package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record InventorySummaryDto(
        long totalProductos,
        long totalUnidades,
        BigDecimal valorInventario,
        long productosActivos,
        long productosInactivos,
        long productosStockBajo,
        long productosAgotados
) {
}