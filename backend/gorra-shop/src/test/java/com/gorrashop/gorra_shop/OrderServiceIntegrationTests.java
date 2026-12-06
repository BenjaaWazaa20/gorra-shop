
package com.gorrashop.gorra_shop;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.mongodb.MongoException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.bson.types.ObjectId;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

import com.gorrashop.gorra_shop.dto.OrderDto;
import com.gorrashop.gorra_shop.dto.OrderProductDto;

import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.InsufficientStockException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.OrderProduct;
import com.gorrashop.gorra_shop.model.OrderStatus;
import com.gorrashop.gorra_shop.model.User;

import com.gorrashop.gorra_shop.repository.CapRepository;
import com.gorrashop.gorra_shop.repository.CategoryRepository;
import com.gorrashop.gorra_shop.repository.OrderRepository;
import com.gorrashop.gorra_shop.repository.UserRepository;

import com.gorrashop.gorra_shop.service.OrderService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderServiceIntegrationTests {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CapRepository capRepository;

    private ObjectId userId;
    private ObjectId categoryId;
    private ObjectId cap1Id;
    private ObjectId cap2Id;

    // ==========================================
    // PREPARAR DATOS TEMPORALES
    // ==========================================

    @BeforeEach
    void setUp() {

        userId = new ObjectId();
        categoryId = new ObjectId();
        cap1Id = new ObjectId();
        cap2Id = new ObjectId();

        // Cliente temporal

        User user = new User();

        user.setId(userId);
        user.setName("Cliente de prueba");
        user.setEmail(
            "test-" + userId.toHexString()
                + "@example.com"
        );
        user.setPhone("0000000000");
        user.setAddress("Direccion de prueba");
        user.setCreatedAt(Instant.now());

        userRepository.insert(user);

        // Categoria temporal

        Category category = new Category();

        category.setId(categoryId);
        category.setName(
            "TEST-" + categoryId.toHexString()
        );
        category.setDescription("Categoria temporal");
        category.setActive(true);

        categoryRepository.insert(category);

        // Productos temporales

        createTestCap(
            cap1Id,
            "Test Black Crown",
            "599.00",
            10
        );

        createTestCap(
            cap2Id,
            "Test Sport Runner",
            "399.00",
            5
        );
    }

    // ==========================================
    // ELIMINAR SOLO LOS DATOS TEMPORALES
    // ==========================================

    @AfterEach
    void cleanUp() {

        if (userId != null) {

            orderRepository.deleteAll(
                orderRepository.findByUserId(userId)
            );
        }

        if (cap1Id != null) {
            capRepository.deleteById(cap1Id);
        }

        if (cap2Id != null) {
            capRepository.deleteById(cap2Id);
        }

        if (categoryId != null) {
            categoryRepository.deleteById(categoryId);
        }

        if (userId != null) {
            userRepository.deleteById(userId);
        }
    }

    // ==========================================
    // 1. REGISTRAR UNA COMPRA
    // ==========================================

    @Test
    void verifyCreateOrder() {

        Order order = orderService.create(
            createOrderDto(2, 1)
        );

        assertNotNull(order.getId());

        assertEquals(
            OrderStatus.PENDING,
            order.getStatus()
        );

        assertEquals(userId, order.getUserId());

        assertNotNull(order.getDate());

        assertTrue(order.getInventoryReserved());

        assertEquals(2, order.getProducts().size());

        assertTrue(
            orderRepository.existsById(order.getId())
        );

        System.out.println(
            "[OK] Pedido registrado correctamente"
        );
    }

    // ==========================================
    // 2. CALCULAR TOTAL AUTOMATICAMENTE
    // ==========================================

    @Test
    void verifyOrderTotal() {

        Order order = orderService.create(
            createOrderDto(2, 1)
        );

        BigDecimal expected =
            new BigDecimal("1597.00");

        assertEquals(
            0,
            expected.compareTo(order.getTotal())
        );

        System.out.println(
            "[OK] Total calculado correctamente"
        );
    }

    // ==========================================
    // 3. DESCONTAR EXISTENCIAS
    // ==========================================

    @Test
    void verifyStockDiscount() {

        orderService.create(
            createOrderDto(2, 1)
        );

        assertEquals(8, getStock(cap1Id));

        assertEquals(4, getStock(cap2Id));

        System.out.println(
            "[OK] Existencias descontadas"
        );
    }

    // ==========================================
    // 4. RECHAZAR STOCK INSUFICIENTE
    // ==========================================

    @Test
    void verifyInsufficientStock() {

        OrderDto dto = createOrderDto(11, 1);

        assertThrows(
            InsufficientStockException.class,
            () -> orderService.create(dto)
        );

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        assertTrue(
            orderRepository.findByUserId(userId)
                .isEmpty()
        );

        System.out.println(
            "[OK] Compra sin stock rechazada"
        );
    }

    // ==========================================
    // 5. ROLLBACK DE COMPRA PARCIAL
    // ==========================================

    @Test
    void verifyPartialOrderRollback() {

        // La primera gorra tiene stock suficiente.
        // La segunda no tiene stock suficiente.

        OrderDto dto = createOrderDto(2, 6);

        Long initialVersion = capRepository
            .findById(cap1Id)
            .orElseThrow()
            .getVersion();

        assertThrows(
            InsufficientStockException.class,
            () -> orderService.create(dto)
        );

        // La primera actualizacion debe revertirse.

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        assertEquals(
            initialVersion,
            capRepository.findById(cap1Id)
                .orElseThrow()
                .getVersion()
        );

        assertTrue(
            orderRepository.findByUserId(userId)
                .isEmpty()
        );

        System.out.println(
            "[OK] Rollback completo de compra parcial"
        );
    }

    // ==========================================
    // 6. AGRUPAR PRODUCTOS REPETIDOS
    // ==========================================

    @Test
    void verifyRepeatedProducts() {

        OrderDto dto = new OrderDto(
            userId.toHexString(),
            List.of(
                new OrderProductDto(
                    cap1Id.toHexString(), 2
                ),
                new OrderProductDto(
                    cap1Id.toHexString(), 3
                )
            )
        );

        Order order = orderService.create(dto);

        assertEquals(1, order.getProducts().size());

        assertEquals(
            5,
            order.getProducts().get(0).getQuantity()
        );

        assertEquals(
            0,
            new BigDecimal("2995.00")
                .compareTo(order.getTotal())
        );

        assertEquals(5, getStock(cap1Id));

        System.out.println(
            "[OK] Productos repetidos agrupados"
        );
    }

    // ==========================================
    // 7. RECHAZAR CLIENTE INEXISTENTE
    // ==========================================

    @Test
    void verifyUnknownUser() {

        OrderDto dto = new OrderDto(
            new ObjectId().toHexString(),
            List.of(
                new OrderProductDto(
                    cap1Id.toHexString(), 1
                )
            )
        );

        assertThrows(
            ResourceNotFoundException.class,
            () -> orderService.create(dto)
        );

        assertEquals(10, getStock(cap1Id));

        System.out.println(
            "[OK] Cliente inexistente rechazado"
        );
    }

    // ==========================================
    // 8. RECHAZAR PRODUCTO INACTIVO
    // ==========================================

    @Test
    void verifyInactiveCap() {

        Cap cap = capRepository.findById(cap1Id)
            .orElseThrow();

        cap.setActive(false);

        capRepository.save(cap);

        assertThrows(
            ConflictException.class,
            () -> orderService.create(
                createOrderDto(1, 1)
            )
        );

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        System.out.println(
            "[OK] Producto inactivo rechazado"
        );
    }

    // ==========================================
    // 9. RECHAZAR CATEGORIA INACTIVA
    // ==========================================

    @Test
    void verifyInactiveCategory() {

        Category category = categoryRepository
            .findById(categoryId)
            .orElseThrow();

        category.setActive(false);

        categoryRepository.save(category);

        assertThrows(
            ConflictException.class,
            () -> orderService.create(
                createOrderDto(1, 1)
            )
        );

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        System.out.println(
            "[OK] Categoria inactiva rechazada"
        );
    }

    // ==========================================
    // 10. CANCELAR Y DEVOLVER EXISTENCIAS
    // ==========================================

    @Test
    void verifyCancelOrder() {

        Order order = orderService.create(
            createOrderDto(2, 1)
        );

        Order cancelled = orderService.cancel(
            order.getId().toHexString()
        );

        assertEquals(
            OrderStatus.CANCELLED,
            cancelled.getStatus()
        );

        assertFalse(
            cancelled.getInventoryReserved()
        );

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        Order stored = orderRepository
            .findById(order.getId())
            .orElseThrow();

        assertEquals(
            OrderStatus.CANCELLED,
            stored.getStatus()
        );

        assertFalse(stored.getInventoryReserved());

        System.out.println(
            "[OK] Pedido cancelado y stock devuelto"
        );
    }

    // ==========================================
    // 11. EVITAR DEVOLUCIONES DUPLICADAS
    // ==========================================

    @Test
    void verifyRepeatedCancellation() {

        Order order = orderService.create(
            createOrderDto(2, 1)
        );

        String id = order.getId().toHexString();

        orderService.cancel(id);

        orderService.cancel(id);

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        System.out.println(
            "[OK] Cancelacion duplicada controlada"
        );
    }

    // ==========================================
    // 12. CANCELAR PEDIDO HISTORICO
    // ==========================================

    @Test
    void verifyHistoricalOrderCancellation() {

        OrderProduct product = new OrderProduct();

        product.setCapId(cap1Id);
        product.setName("Test Black Crown");
        product.setQuantity(2);
        product.setPrice(
            new BigDecimal("599.00")
        );

        Order historical = new Order();

        historical.setUserId(userId);
        historical.setDate(Instant.now());
        historical.setStatus(OrderStatus.PENDING);
        historical.setProducts(List.of(product));
        historical.setTotal(
            new BigDecimal("1198.00")
        );

        // Simular un pedido que nunca desconto stock.

        historical.setInventoryReserved(false);

        historical = orderRepository.save(historical);

        Order cancelled = orderService.cancel(
            historical.getId().toHexString()
        );

        assertEquals(
            OrderStatus.CANCELLED,
            cancelled.getStatus()
        );

        assertFalse(
            cancelled.getInventoryReserved()
        );

        assertEquals(10, getStock(cap1Id));

        assertEquals(5, getStock(cap2Id));

        System.out.println(
            "[OK] Pedido historico cancelado sin alterar stock"
        );
    }

    // ==========================================
    // 13. VALIDAR TRANSICIONES DE ESTADO
    // ==========================================

    @Test
    void verifyStatusTransitions() {

        Order order = orderService.create(
            createOrderDto(1, 1)
        );

        String id = order.getId().toHexString();

        // No se puede pasar directamente a DELIVERED.

        assertThrows(
            ConflictException.class,
            () -> orderService.changeStatus(
                id,
                OrderStatus.DELIVERED
            )
        );

        assertEquals(
            OrderStatus.PAID,
            orderService.changeStatus(
                id,
                OrderStatus.PAID
            ).getStatus()
        );

        assertEquals(
            OrderStatus.SHIPPED,
            orderService.changeStatus(
                id,
                OrderStatus.SHIPPED
            ).getStatus()
        );

        // Un pedido enviado no puede cancelarse.

        assertThrows(
            ConflictException.class,
            () -> orderService.cancel(id)
        );

        assertEquals(
            OrderStatus.DELIVERED,
            orderService.changeStatus(
                id,
                OrderStatus.DELIVERED
            ).getStatus()
        );

        assertEquals(9, getStock(cap1Id));

        assertEquals(4, getStock(cap2Id));

        System.out.println(
            "[OK] Transiciones de estado validadas"
        );
    }

    // ==========================================
    // 14. VERIFICAR BLOQUEO OPTIMISTA
    // ==========================================

    @Test
    void verifyOptimisticLocking() {

        Cap firstCopy = capRepository
            .findById(cap1Id)
            .orElseThrow();

        Cap secondCopy = capRepository
            .findById(cap1Id)
            .orElseThrow();

        firstCopy.setStock(8);

        capRepository.save(firstCopy);

        secondCopy.setStock(7);

        assertThrows(
            OptimisticLockingFailureException.class,
            () -> capRepository.save(secondCopy)
        );

        assertEquals(8, getStock(cap1Id));

        System.out.println(
            "[OK] Escritura con version obsoleta rechazada"
        );
    }


    // ==========================================
    // 15. VERIFICAR COMPRAS CONCURRENTES
    // ==========================================

    @Test
    void verifyConcurrentPurchases() throws Exception {

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch ready =
            new CountDownLatch(2);

        CountDownLatch start =
            new CountDownLatch(1);

        OrderDto dto = new OrderDto(
            userId.toHexString(),
            List.of(
                new OrderProductDto(
                    cap1Id.toHexString(),
                    7
                )
            )
        );

        Callable<Boolean> purchase = () -> {

            ready.countDown();

            if (!start.await(10, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                    "Tiempo de espera agotado"
                );
            }

            try {

                orderService.create(dto);

                return true;

            } catch (RuntimeException ex) {

                if (isExpectedPurchaseConflict(ex)) {

                    return false;
                }

                throw ex;
            }
        };

        try {

            Future<Boolean> firstPurchase =
                executor.submit(purchase);

            Future<Boolean> secondPurchase =
                executor.submit(purchase);

            assertTrue(
                ready.await(10, TimeUnit.SECONDS),
                "Los hilos no iniciaron correctamente"
            );

            // Liberar ambas solicitudes

            start.countDown();

            boolean firstResult =
                firstPurchase.get(30, TimeUnit.SECONDS);

            boolean secondResult =
                secondPurchase.get(30, TimeUnit.SECONDS);

            int successfulPurchases =
                (firstResult ? 1 : 0)
                + (secondResult ? 1 : 0);

            // Solamente una compra debe completarse

            assertEquals(1, successfulPurchases);

            // El stock debe ser 10 - 7 = 3

            assertEquals(3, getStock(cap1Id));

            // El segundo producto no debe modificarse

            assertEquals(5, getStock(cap2Id));

            List<Order> orders =
                orderRepository.findByUserId(userId);

            // Solamente debe existir un pedido

            assertEquals(1, orders.size());

            Order order = orders.get(0);

            assertEquals(
                OrderStatus.PENDING,
                order.getStatus()
            );

            assertTrue(order.getInventoryReserved());

            assertEquals(
                7,
                order.getProducts().get(0).getQuantity()
            );

            assertEquals(
                0,
                new BigDecimal("4193.00")
                    .compareTo(order.getTotal())
            );

            System.out.println(
                "[OK] Compras concurrentes controladas"
            );

            System.out.println(
                "[OK] Una compra exitosa y una rechazada"
            );

            System.out.println(
                "[OK] Stock final correcto: 3"
            );

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(
                executor.awaitTermination(
                    35, TimeUnit.SECONDS
                ),
                "Los hilos no finalizaron correctamente"
            );
        }
    }

    // Identificar conflictos esperados de concurrencia

    private boolean isExpectedPurchaseConflict(
            Throwable error) {

        Throwable cause = error;

        while (cause != null) {

            if (cause instanceof InsufficientStockException
                    || cause instanceof
                        OptimisticLockingFailureException) {

                return true;
            }

            if (cause instanceof MongoException mongoError) {

                if (mongoError.getCode() == 112
                        || mongoError.hasErrorLabel(
                            "TransientTransactionError"
                        )) {

                    return true;
                }
            }

            cause = cause.getCause();
        }

        return false;
    }


    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private void createTestCap(
            ObjectId id,
            String name,
            String price,
            int stock) {

        Cap cap = new Cap();

        cap.setId(id);
        cap.setName(name);
        cap.setDescription("Producto temporal");
        cap.setBrand("Test Brand");
        cap.setPrice(new BigDecimal(price));
        cap.setStock(stock);
        cap.setCategoryId(categoryId);
        cap.setImage("/images/test.jpg");
        cap.setActive(true);

        capRepository.insert(cap);
    }

    private OrderDto createOrderDto(
            int quantity1,
            int quantity2) {

        return new OrderDto(
            userId.toHexString(),
            List.of(
                new OrderProductDto(
                    cap1Id.toHexString(),
                    quantity1
                ),
                new OrderProductDto(
                    cap2Id.toHexString(),
                    quantity2
                )
            )
        );
    }

    private int getStock(ObjectId id) {

        return capRepository.findById(id)
            .orElseThrow()
            .getStock();
    }
}
