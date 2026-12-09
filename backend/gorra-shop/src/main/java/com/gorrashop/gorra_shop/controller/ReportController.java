package com.gorrashop.gorra_shop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gorrashop.gorra_shop.dto.report.*;
import com.gorrashop.gorra_shop.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // ==========================================
    // REPORTES DE VENTAS
    // ==========================================

    @GetMapping("/sales-summary")
    public SalesSummaryDto getSalesSummary() {
        return reportService.getSalesSummary();
    }

    @GetMapping("/top-products")
    public List<TopProductDto> getTopProducts() {
        return reportService.getTopProducts();
    }

    @GetMapping("/category-sales")
    public List<CategorySalesDto> getCategorySales() {
        return reportService.getCategorySales();
    }

    @GetMapping("/monthly-sales")
    public List<MonthlySalesDto> getMonthlySales() {
        return reportService.getMonthlySales();
    }

    // ==========================================
    // REPORTES DE CLIENTES
    // ==========================================

    @GetMapping("/top-customers")
    public List<TopCustomerDto> getTopCustomers() {
        return reportService.getTopCustomers();
    }

    // ==========================================
    // REPORTES DE INVENTARIO
    // ==========================================

    @GetMapping("/inventory-summary")
    public InventorySummaryDto getInventorySummary() {
        return reportService.getInventorySummary();
    }

    @GetMapping("/low-stock")
    public List<LowStockDto> getLowStock() {
        return reportService.getLowStock();
    }

    // ==========================================
    // REPORTES DE PEDIDOS
    // ==========================================

    @GetMapping("/order-status")
    public List<OrderStatusReportDto> getOrderStatusReport() {
        return reportService.getOrderStatusReport();
    }
}