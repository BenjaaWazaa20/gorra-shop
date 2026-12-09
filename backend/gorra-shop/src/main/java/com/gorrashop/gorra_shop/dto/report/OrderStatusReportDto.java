package com.gorrashop.gorra_shop.dto.report;

public record OrderStatusReportDto(
        String estado,
        long totalPedidos
) {
}