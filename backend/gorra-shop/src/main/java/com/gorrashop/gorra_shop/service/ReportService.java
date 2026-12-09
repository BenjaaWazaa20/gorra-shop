package com.gorrashop.gorra_shop.service;

import java.math.BigDecimal;
import java.util.List;

import org.bson.Document;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.dto.report.*;

@Service
public class ReportService {

    private final MongoTemplate mongoTemplate;

    private static final List<String> SALES_STATUSES =
            List.of("PAID", "SHIPPED", "DELIVERED");

    private static final int TOP_LIMIT = 10;

    private static final int LOW_STOCK_LIMIT = 5;

    public ReportService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private List<Document> executeAggregation(
            String collection,
            Document... stages
    ) {

        List<AggregationOperation> operations =
                java.util.Arrays.stream(stages)
                        .<AggregationOperation>map(
                                stage -> context -> stage
                        )
                        .toList();

        Aggregation aggregation =
                Aggregation.newAggregation(operations);

        return mongoTemplate.aggregate(
                aggregation,
                collection,
                Document.class
        ).getMappedResults();
    }

    private Document salesMatch() {

        return new Document(
                "$match",
                new Document(
                        "status",
                        new Document("$in", SALES_STATUSES)
                )
        );
    }

    private BigDecimal getDecimal(
            Document document,
            String field
    ) {

        Object value = document.get(field);

        if (value instanceof Decimal128 decimal) {
            return decimal.bigDecimalValue();
        }

        if (value instanceof BigDecimal decimal) {
            return decimal;
        }

        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }

        throw new IllegalStateException(
                "Valor monetario invalido: " + field
        );
    }

    private long getLong(
            Document document,
            String field
    ) {

        Object value = document.get(field);

        if (value instanceof Number number) {
            return number.longValue();
        }

        throw new IllegalStateException(
                "Valor numerico invalido: " + field
        );
    }

    private String getId(
            Document document,
            String field
    ) {

        Object value = document.get(field);

        if (value instanceof ObjectId objectId) {
            return objectId.toHexString();
        }

        if (value instanceof String id) {
            return id;
        }

        throw new IllegalStateException(
                "Identificador invalido: " + field
        );
    }

    // ==========================================
    // REPORTES
    // ==========================================
        public SalesSummaryDto getSalesSummary() {

        List<Document> results = executeAggregation(
                "orders",

                salesMatch(),

                new Document("$group",
                        new Document("_id", null)
                                .append("totalVentas",
                                        new Document("$sum", "$total"))
                                .append("totalPedidos",
                                        new Document("$sum", 1))
                                .append("ticketPromedio",
                                        new Document("$avg", "$total"))
                                .append("ventaMinima",
                                        new Document("$min", "$total"))
                                .append("ventaMaxima",
                                        new Document("$max", "$total"))
                ),

                new Document("$project",
                        new Document("_id", 0)
                                .append("totalVentas", 1)
                                .append("totalPedidos", 1)
                                .append("ticketPromedio",
                                        new Document("$round",
                                                List.of("$ticketPromedio", 2)))
                                .append("ventaMinima", 1)
                                .append("ventaMaxima", 1)
                )
        );

        if (results.isEmpty()) {

            return new SalesSummaryDto(
                    BigDecimal.ZERO,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        Document result = results.getFirst();

        return new SalesSummaryDto(
                getDecimal(result, "totalVentas"),
                getLong(result, "totalPedidos"),
                getDecimal(result, "ticketPromedio"),
                getDecimal(result, "ventaMinima"),
                getDecimal(result, "ventaMaxima")
        );
    }

        public List<TopProductDto> getTopProducts() {

        List<Document> results = executeAggregation(
                "orders",

                salesMatch(),

                new Document("$unwind", "$products"),

                new Document("$group",
                        new Document("_id", "$products.capId")
                                .append("nombre",
                                        new Document("$first",
                                                "$products.name"))
                                .append("unidadesVendidas",
                                        new Document("$sum",
                                                "$products.quantity"))
                                .append("ingresosGenerados",
                                        new Document("$sum",
                                                new Document("$multiply",
                                                        List.of(
                                                                "$products.quantity",
                                                                "$products.price"
                                                        )))
                                )
                ),

                new Document("$sort",
                        new Document("unidadesVendidas", -1)
                                .append("ingresosGenerados", -1)
                                .append("_id", 1)
                ),

                new Document("$limit", TOP_LIMIT),

                new Document("$project",
                        new Document("_id", 0)
                                .append("capId", "$_id")
                                .append("nombre", 1)
                                .append("unidadesVendidas", 1)
                                .append("ingresosGenerados", 1)
                )
        );

        return results.stream()
                .map(result -> new TopProductDto(
                        getId(result, "capId"),
                        result.getString("nombre"),
                        getLong(result, "unidadesVendidas"),
                        getDecimal(result, "ingresosGenerados")
                ))
                .toList();
    }

        public List<CategorySalesDto> getCategorySales() {

        List<Document> results = executeAggregation(
                "orders",

                salesMatch(),

                new Document("$unwind", "$products"),

                new Document("$lookup",
                        new Document("from", "caps")
                                .append("localField", "products.capId")
                                .append("foreignField", "_id")
                                .append("as", "gorra")
                ),

                new Document("$unwind", "$gorra"),

                new Document("$lookup",
                        new Document("from", "categories")
                                .append("localField", "gorra.categoryId")
                                .append("foreignField", "_id")
                                .append("as", "categoria")
                ),

                new Document("$unwind", "$categoria"),

                new Document("$group",
                        new Document("_id", "$categoria._id")
                                .append("nombre",
                                        new Document("$first",
                                                "$categoria.name"))
                                .append("unidadesVendidas",
                                        new Document("$sum",
                                                "$products.quantity"))
                                .append("ingresosGenerados",
                                        new Document("$sum",
                                                new Document("$multiply",
                                                        List.of(
                                                                "$products.quantity",
                                                                "$products.price"
                                                        )))
                                )
                ),

                new Document("$sort",
                        new Document("ingresosGenerados", -1)
                                .append("_id", 1)
                ),

                new Document("$project",
                        new Document("_id", 0)
                                .append("categoryId", "$_id")
                                .append("nombre", 1)
                                .append("unidadesVendidas", 1)
                                .append("ingresosGenerados", 1)
                )
        );

        return results.stream()
                .map(result -> new CategorySalesDto(
                        getId(result, "categoryId"),
                        result.getString("nombre"),
                        getLong(result, "unidadesVendidas"),
                        getDecimal(result, "ingresosGenerados")
                ))
                .toList();
    }

        public List<MonthlySalesDto> getMonthlySales() {

        List<Document> results = executeAggregation(
                "orders",

                salesMatch(),

                new Document("$group",
                        new Document("_id",
                                new Document("$dateToString",
                                        new Document("format", "%Y-%m")
                                                .append("date", "$date")
                                                .append("timezone", "UTC")
                                )
                        )
                                .append("totalVentas",
                                        new Document("$sum", "$total"))
                                .append("totalPedidos",
                                        new Document("$sum", 1))
                                .append("ticketPromedio",
                                        new Document("$avg", "$total"))
                ),

                new Document("$sort",
                        new Document("_id", 1)
                ),

                new Document("$project",
                        new Document("_id", 0)
                                .append("mes", "$_id")
                                .append("totalVentas", 1)
                                .append("totalPedidos", 1)
                                .append("ticketPromedio",
                                        new Document("$round",
                                                List.of("$ticketPromedio", 2)))
                )
        );

        return results.stream()
                .map(result -> new MonthlySalesDto(
                        result.getString("mes"),
                        getDecimal(result, "totalVentas"),
                        getLong(result, "totalPedidos"),
                        getDecimal(result, "ticketPromedio")
                ))
                .toList();
    }

        public List<TopCustomerDto> getTopCustomers() {

        List<Document> results = executeAggregation(
                "orders",

                salesMatch(),

                new Document("$group",
                        new Document("_id", "$userId")
                                .append("totalCompras",
                                        new Document("$sum", 1))
                                .append("totalGastado",
                                        new Document("$sum", "$total"))
                                .append("ticketPromedio",
                                        new Document("$avg", "$total"))
                ),

                new Document("$lookup",
                        new Document("from", "users")
                                .append("localField", "_id")
                                .append("foreignField", "_id")
                                .append("as", "cliente")
                ),

                new Document("$unwind", "$cliente"),

                new Document("$sort",
                        new Document("totalCompras", -1)
                                .append("totalGastado", -1)
                                .append("_id", 1)
                ),

                new Document("$limit", TOP_LIMIT),

                new Document("$project",
                        new Document("_id", 0)
                                .append("userId", "$_id")
                                .append("nombre", "$cliente.name")
                                .append("email", "$cliente.email")
                                .append("totalCompras", 1)
                                .append("totalGastado", 1)
                                .append("ticketPromedio",
                                        new Document("$round",
                                                List.of("$ticketPromedio", 2)))
                )
        );

        return results.stream()
                .map(result -> new TopCustomerDto(
                        getId(result, "userId"),
                        result.getString("nombre"),
                        result.getString("email"),
                        getLong(result, "totalCompras"),
                        getDecimal(result, "totalGastado"),
                        getDecimal(result, "ticketPromedio")
                ))
                .toList();
    }

        public InventorySummaryDto getInventorySummary() {

        List<Document> results = executeAggregation(
                "caps",

                new Document("$group",
                        new Document("_id", null)
                                .append("totalProductos",
                                        new Document("$sum", 1))
                                .append("totalUnidades",
                                        new Document("$sum", "$stock"))
                                .append("valorInventario",
                                        new Document("$sum",
                                                new Document("$multiply",
                                                        List.of(
                                                                "$price",
                                                                "$stock"
                                                        ))))
                                .append("productosActivos",
                                        new Document("$sum",
                                                new Document("$cond",
                                                        List.of("$active", 1, 0))))
                                .append("productosInactivos",
                                        new Document("$sum",
                                                new Document("$cond",
                                                        List.of("$active", 0, 1))))
                                .append("productosStockBajo",
                                        new Document("$sum",
                                                new Document("$cond",
                                                        List.of(
                                                                new Document("$lte",
                                                                        List.of(
                                                                                "$stock",
                                                                                LOW_STOCK_LIMIT
                                                                        )),
                                                                1,
                                                                0
                                                        ))))
                                .append("productosAgotados",
                                        new Document("$sum",
                                                new Document("$cond",
                                                        List.of(
                                                                new Document("$eq",
                                                                        List.of("$stock", 0)),
                                                                1,
                                                                0
                                                        ))))
                ),

                new Document("$project",
                        new Document("_id", 0))
        );

        if (results.isEmpty()) {

            return new InventorySummaryDto(
                    0,
                    0,
                    BigDecimal.ZERO,
                    0,
                    0,
                    0,
                    0
            );
        }

        Document result = results.getFirst();

        return new InventorySummaryDto(
                getLong(result, "totalProductos"),
                getLong(result, "totalUnidades"),
                getDecimal(result, "valorInventario"),
                getLong(result, "productosActivos"),
                getLong(result, "productosInactivos"),
                getLong(result, "productosStockBajo"),
                getLong(result, "productosAgotados")
        );
    }

        public List<LowStockDto> getLowStock() {

        List<Document> results = executeAggregation(
                "caps",

                new Document("$match",
                        new Document("stock",
                                new Document("$lte", LOW_STOCK_LIMIT))
                ),

                new Document("$lookup",
                        new Document("from", "categories")
                                .append("localField", "categoryId")
                                .append("foreignField", "_id")
                                .append("as", "categoria")
                ),

                new Document("$unwind", "$categoria"),

                new Document("$project",
                        new Document("_id", 0)
                                .append("capId", "$_id")
                                .append("nombre", "$name")
                                .append("marca", "$brand")
                                .append("categoria", "$categoria.name")
                                .append("precio", "$price")
                                .append("stock", 1)
                                .append("activo", "$active")
                                .append("estadoInventario",
                                        new Document("$cond",
                                                List.of(
                                                        new Document("$eq",
                                                                List.of("$stock", 0)),
                                                        "AGOTADO",
                                                        "STOCK BAJO"
                                                )))
                ),

                new Document("$sort",
                        new Document("stock", 1)
                                .append("nombre", 1)
                                .append("capId", 1)
                )
        );

        return results.stream()
                .map(result -> new LowStockDto(
                        getId(result, "capId"),
                        result.getString("nombre"),
                        result.getString("marca"),
                        result.getString("categoria"),
                        getDecimal(result, "precio"),
                        Math.toIntExact(getLong(result, "stock")),
                        result.getBoolean("activo"),
                        result.getString("estadoInventario")
                ))
                .toList();
    }

        public List<OrderStatusReportDto> getOrderStatusReport() {

        List<Document> results = executeAggregation(
                "orders",

                new Document("$group",
                        new Document("_id", "$status")
                                .append("totalPedidos",
                                        new Document("$sum", 1))
                ),

                new Document("$sort",
                        new Document("_id", 1)
                ),

                new Document("$project",
                        new Document("_id", 0)
                                .append("estado", "$_id")
                                .append("totalPedidos", 1)
                )
        );

        return results.stream()
                .map(result -> new OrderStatusReportDto(
                        result.getString("estado"),
                        getLong(result, "totalPedidos")
                ))
                .toList();
    }

}