package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record SalesSummaryDto(
        BigDecimal totalVentas,
        long totalPedidos,
        BigDecimal ticketPromedio,
        BigDecimal ventaMinima,
        BigDecimal ventaMaxima
) {
}