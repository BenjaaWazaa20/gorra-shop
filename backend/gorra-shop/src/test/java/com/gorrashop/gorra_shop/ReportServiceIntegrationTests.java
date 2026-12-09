package com.gorrashop.gorra_shop;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gorrashop.gorra_shop.dto.report.*;
import com.gorrashop.gorra_shop.service.ReportService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ReportServiceIntegrationTests {

    @Autowired
    private ReportService reportService;

    // ==========================================
    // PRUEBA 1: RESUMEN GENERAL DE VENTAS
    // ==========================================

    @Test
    void verifySalesSummary() {

        SalesSummaryDto report =
                reportService.getSalesSummary();

        assertEquals(12L, report.totalPedidos());

        assertMoney("22474.00", report.totalVentas());
        assertMoney("1872.83", report.ticketPromedio());
        assertMoney("678.00", report.ventaMinima());
        assertMoney("3996.00", report.ventaMaxima());

        System.out.println(
                "[OK] Resumen general de ventas"
        );
    }

    // ==========================================
    // PRUEBA 2: PRODUCTOS MAS VENDIDOS
    // ==========================================

    @Test
    void verifyTopProducts() {

        List<TopProductDto> products =
                reportService.getTopProducts();

        assertEquals(10, products.size());

        TopProductDto first = products.getFirst();

        assertEquals(
                "030000000000000000000003",
                first.capId()
        );

        assertEquals("Midnight Fitted", first.nombre());
        assertEquals(4L, first.unidadesVendidas());

        assertMoney("3596.00", first.ingresosGenerados());

        long totalUnits = products.stream()
                .mapToLong(TopProductDto::unidadesVendidas)
                .sum();

        assertEquals(32L, totalUnits);

        BigDecimal totalRevenue = products.stream()
                .map(TopProductDto::ingresosGenerados)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertMoney("20778.00", totalRevenue);

        for (int i = 1; i < products.size(); i++) {

            assertTrue(
                    products.get(i - 1).unidadesVendidas()
                            >= products.get(i).unidadesVendidas()
            );
        }

        System.out.println(
                "[OK] Productos mas vendidos"
        );
    }

    // ==========================================
    // PRUEBA 3: VENTAS POR CATEGORIA
    // ==========================================

    @Test
    void verifyCategorySales() {

        List<CategorySalesDto> categories =
                reportService.getCategorySales();

        assertEquals(12, categories.size());

        CategorySalesDto first = categories.getFirst();

        assertEquals("Premium", first.nombre());
        assertEquals(3L, first.unidadesVendidas());

        assertMoney("3897.00", first.ingresosGenerados());

        long totalUnits = categories.stream()
                .mapToLong(CategorySalesDto::unidadesVendidas)
                .sum();

        assertEquals(36L, totalUnits);

        BigDecimal totalRevenue = categories.stream()
                .map(CategorySalesDto::ingresosGenerados)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertMoney("22474.00", totalRevenue);

        for (int i = 1; i < categories.size(); i++) {

            assertTrue(
                    categories.get(i - 1).ingresosGenerados()
                            .compareTo(
                                    categories.get(i)
                                            .ingresosGenerados()
                            ) >= 0
            );
        }

        System.out.println(
                "[OK] Ventas por categoria"
        );
    }

    // ==========================================
    // PRUEBA 4: VENTAS MENSUALES
    // ==========================================

    @Test
    void verifyMonthlySales() {

        List<MonthlySalesDto> months =
                reportService.getMonthlySales();

        assertEquals(3, months.size());

        assertEquals("2026-09", months.get(0).mes());
        assertEquals("2026-10", months.get(1).mes());
        assertEquals("2026-11", months.get(2).mes());

        assertMoney("3922.00", months.get(0).totalVentas());
        assertMoney("8398.00", months.get(1).totalVentas());
        assertMoney("10154.00", months.get(2).totalVentas());

        assertMoney("980.50", months.get(0).ticketPromedio());
        assertMoney("2099.50", months.get(1).ticketPromedio());
        assertMoney("2538.50", months.get(2).ticketPromedio());

        for (MonthlySalesDto month : months) {
            assertEquals(4L, month.totalPedidos());
        }

        BigDecimal totalRevenue = months.stream()
                .map(MonthlySalesDto::totalVentas)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertMoney("22474.00", totalRevenue);

        System.out.println(
                "[OK] Ventas mensuales"
        );
    }

    // ==========================================
    // PRUEBA 5: RANKING DE CLIENTES
    // ==========================================

    @Test
    void verifyTopCustomers() {

        List<TopCustomerDto> customers =
                reportService.getTopCustomers();

        assertEquals(10, customers.size());

        TopCustomerDto first = customers.getFirst();

        assertEquals(
                "010000000000000000000003",
                first.userId()
        );

        assertEquals("Miguel Hernandez", first.nombre());
        assertEquals("cliente3@example.com", first.email());
        assertEquals(1L, first.totalCompras());

        assertMoney("3996.00", first.totalGastado());
        assertMoney("3996.00", first.ticketPromedio());

        for (TopCustomerDto customer : customers) {
            assertEquals(1L, customer.totalCompras());
        }

        BigDecimal totalSpent = customers.stream()
                .map(TopCustomerDto::totalGastado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertMoney("20848.00", totalSpent);

        System.out.println(
                "[OK] Ranking de clientes"
        );
    }

    // ==========================================
    // PRUEBA 6: RESUMEN DEL INVENTARIO
    // ==========================================

    @Test
    void verifyInventorySummary() {

        InventorySummaryDto report =
                reportService.getInventorySummary();

        assertEquals(20L, report.totalProductos());
        assertEquals(363L, report.totalUnidades());

        assertMoney("208407.00", report.valorInventario());

        assertEquals(20L, report.productosActivos());
        assertEquals(0L, report.productosInactivos());
        assertEquals(1L, report.productosStockBajo());
        assertEquals(0L, report.productosAgotados());

        System.out.println(
                "[OK] Resumen del inventario"
        );
    }

    // ==========================================
    // PRUEBA 7: PRODUCTOS CON STOCK BAJO
    // ==========================================

    @Test
    void verifyLowStock() {

        List<LowStockDto> products =
                reportService.getLowStock();

        assertEquals(1, products.size());

        LowStockDto product = products.getFirst();

        assertEquals(
                "03000000000000000000000f",
                product.capId()
        );

        assertEquals("Limited Purple", product.nombre());
        assertEquals("Gorra Shop", product.marca());
        assertEquals("Edicion Limitada", product.categoria());

        assertMoney("1499.00", product.precio());

        assertEquals(5, product.stock());
        assertTrue(product.activo());

        assertEquals(
                "STOCK BAJO",
                product.estadoInventario()
        );

        System.out.println(
                "[OK] Productos con stock bajo"
        );
    }

    // ==========================================
    // PRUEBA 8: PEDIDOS POR ESTADO
    // ==========================================

    @Test
    void verifyOrderStatusReport() {

        List<OrderStatusReportDto> statuses =
                reportService.getOrderStatusReport();

        assertEquals(5, statuses.size());

        List<String> expectedStatuses = List.of(
                "CANCELLED",
                "DELIVERED",
                "PAID",
                "PENDING",
                "SHIPPED"
        );

        List<String> actualStatuses = statuses.stream()
                .map(OrderStatusReportDto::estado)
                .toList();

        assertEquals(expectedStatuses, actualStatuses);

        for (OrderStatusReportDto status : statuses) {
            assertEquals(4L, status.totalPedidos());
        }

        long totalOrders = statuses.stream()
                .mapToLong(OrderStatusReportDto::totalPedidos)
                .sum();

        assertEquals(20L, totalOrders);

        System.out.println(
                "[OK] Pedidos por estado"
        );
    }

    // ==========================================
    // METODO AUXILIAR PARA IMPORTES MONETARIOS
    // ==========================================

    private void assertMoney(
            String expected,
            BigDecimal actual
    ) {

        assertNotNull(actual);

        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Importe monetario incorrecto"
        );
    }
}