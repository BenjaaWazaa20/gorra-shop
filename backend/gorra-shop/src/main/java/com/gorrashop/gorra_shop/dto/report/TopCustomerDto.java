package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record TopCustomerDto(
        String userId,
        String nombre,
        String email,
        long totalCompras,
        BigDecimal totalGastado,
        BigDecimal ticketPromedio
) {
}