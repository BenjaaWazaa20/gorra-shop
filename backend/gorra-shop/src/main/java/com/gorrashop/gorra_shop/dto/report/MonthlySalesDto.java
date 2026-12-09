package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record MonthlySalesDto(
        String mes,
        BigDecimal totalVentas,
        long totalPedidos,
        BigDecimal ticketPromedio
) {
}