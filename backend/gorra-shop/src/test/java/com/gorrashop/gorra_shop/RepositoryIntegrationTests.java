package com.gorrashop.gorra_shop;

import java.math.BigDecimal;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.OrderStatus;
import com.gorrashop.gorra_shop.repository.CapRepository;
import com.gorrashop.gorra_shop.repository.CategoryRepository;
import com.gorrashop.gorra_shop.repository.OrderRepository;
import com.gorrashop.gorra_shop.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RepositoryIntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CapRepository capRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void verifyDocumentCounts() {

        assertEquals(20L, userRepository.count());
        assertEquals(20L, categoryRepository.count());
        assertEquals(20L, capRepository.count());
        assertEquals(20L, orderRepository.count());

        System.out.println("[OK] 80 documentos encontrados");
    }

    @Test
    void verifyUserByEmail() {

        assertTrue(
            userRepository
                .findByEmail("cliente1@example.com")
                .isPresent()
        );

        System.out.println("[OK] Consulta de clientes");
    }

    @Test
    void verifyActiveCategories() {

        assertEquals(
            20,
            categoryRepository.findByActiveTrue().size()
        );

        System.out.println("[OK] Consulta de categorias");
    }

    @Test
    void verifyCapPrice() {

        ObjectId capId = new ObjectId(
            "030000000000000000000001"
        );

        Cap cap = capRepository.findById(capId)
            .orElseThrow();

        assertEquals("Black Crown", cap.getName());

        assertEquals(
            0,
            cap.getPrice().compareTo(
                new BigDecimal("599.00")
            )
        );

        System.out.println("[OK] Precio Decimal128");
    }

    @Test
    void verifyPriceRange() {

        var caps = capRepository
            .findByPriceGreaterThanEqualAndPriceLessThanEqual(
                new BigDecimal("300.00"),
                new BigDecimal("500.00")
            );

        assertEquals(6, caps.size());

        System.out.println("[OK] Filtro por precio");
    }

    @Test
    void verifyPendingOrders() {

        assertEquals(
            4,
            orderRepository
                .countByStatus(OrderStatus.PENDING)
        );

        System.out.println("[OK] Filtro de pedidos");
    }

    @Test
    void verifyEmbeddedProducts() {

        ObjectId orderId = new ObjectId(
            "040000000000000000000001"
        );

        Order order = orderRepository.findById(orderId)
            .orElseThrow();

        assertEquals(2, order.getProducts().size());

        assertEquals(
            "Black Crown",
            order.getProducts().get(0).getName()
        );

        assertEquals(
            0,
            order.getTotal().compareTo(
                new BigDecimal("998.00")
            )
        );

        System.out.println("[OK] Documentos embebidos");
    }

    @Test
    void verifyOrdersByProduct() {

        ObjectId capId = new ObjectId(
            "030000000000000000000001"
        );

        assertEquals(
            2,
            orderRepository
                .findByProductsCapId(capId).size()
        );

        System.out.println("[OK] Consulta de productos embebidos");
    }
}