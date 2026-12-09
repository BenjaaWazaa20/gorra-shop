package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record CategorySalesDto(
        String categoryId,
        String nombre,
        long unidadesVendidas,
        BigDecimal ingresosGenerados
) {
}