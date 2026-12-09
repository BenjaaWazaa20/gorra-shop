package com.gorrashop.gorra_shop.dto.report;

import java.math.BigDecimal;

public record TopProductDto(
        String capId,
        String nombre,
        long unidadesVendidas,
        BigDecimal ingresosGenerados
) {
}