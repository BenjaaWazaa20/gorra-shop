
package com.gorrashop.gorra_shop;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.InsufficientStockException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.ShoppingCart;
import com.gorrashop.gorra_shop.service.CartService;
import com.gorrashop.gorra_shop.service.CapService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CartServiceIntegrationTests {

    @Autowired
    private CartService cartService;

    @Autowired
    private CapService capService;

    private MockHttpSession session;

    private static final String BLACK_CROWN =
            "030000000000000000000001";

    private static final String DESERT_TRUCKER =
            "030000000000000000000002";

    @BeforeEach
    void setUp() {

        session = new MockHttpSession();
    }

    // PRUEBA 1: CARRITO VACIO

    @Test
    void shouldCreateEmptyCart() {

        ShoppingCart cart = cartService.getCart(session);

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalProducts());
        assertEquals(0, cart.getTotalQuantity());
        assertEquals(0, cart.getTotal().signum());
    }

    // PRUEBA 2: AGREGAR PRODUCTO

    @Test
    void shouldAddProduct() {

        cartService.addProduct(session, BLACK_CROWN, 2);

        ShoppingCart cart = cartService.getCart(session);

        assertEquals(1, cart.getTotalProducts());
        assertEquals(2, cart.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("1198.00")
                        .compareTo(cart.getTotal())
        );
    }

    // PRUEBA 3: ACUMULAR CANTIDADES

    @Test
    void shouldAccumulateProductQuantity() {

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.addProduct(session, BLACK_CROWN, 3);

        ShoppingCart cart = cartService.getCart(session);

        assertEquals(1, cart.getTotalProducts());
        assertEquals(5, cart.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("2995.00")
                        .compareTo(cart.getTotal())
        );
    }

    // PRUEBA 4: AGREGAR DIFERENTES PRODUCTOS

    @Test
    void shouldAddDifferentProducts() {

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.addProduct(session, DESERT_TRUCKER, 1);

        ShoppingCart cart = cartService.getCart(session);

        assertEquals(2, cart.getTotalProducts());
        assertEquals(3, cart.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("1647.00")
                        .compareTo(cart.getTotal())
        );
    }

    // PRUEBA 5: ACTUALIZAR CANTIDAD

    @Test
    void shouldUpdateQuantity() {

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.updateQuantity(session, BLACK_CROWN, 4);

        ShoppingCart cart = cartService.getCart(session);

        assertEquals(4, cart.getTotalQuantity());

        assertEquals(
                0,
                new BigDecimal("2396.00")
                        .compareTo(cart.getTotal())
        );
    }

    // PRUEBA 6: ELIMINAR PRODUCTO

    @Test
    void shouldRemoveProduct() {

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.addProduct(session, DESERT_TRUCKER, 1);

        cartService.removeProduct(session, BLACK_CROWN);

        ShoppingCart cart = cartService.getCart(session);

        assertEquals(1, cart.getTotalProducts());
        assertEquals(1, cart.getTotalQuantity());
        assertNull(cart.getItem(BLACK_CROWN));

        assertEquals(
                0,
                new BigDecimal("449.00")
                        .compareTo(cart.getTotal())
        );
    }

    // PRUEBA 7: VACIAR CARRITO

    @Test
    void shouldClearCart() {

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.addProduct(session, DESERT_TRUCKER, 1);

        cartService.clearCart(session);

        ShoppingCart cart = cartService.getCart(session);

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalQuantity());
        assertEquals(0, cart.getTotal().signum());
    }

    // PRUEBA 8: RECHAZAR CANTIDAD INVALIDA

    @Test
    void shouldRejectInvalidQuantity() {

        assertThrows(
                BadRequestException.class,
                () -> cartService.addProduct(
                        session, BLACK_CROWN, 0
                )
        );

        assertThrows(
                BadRequestException.class,
                () -> cartService.addProduct(
                        session, BLACK_CROWN, -1
                )
        );

        assertTrue(cartService.getCart(session).isEmpty());
    }

    // PRUEBA 9: RECHAZAR STOCK INSUFICIENTE

    @Test
    void shouldRejectInsufficientStock() {

        int stock = capService
                .findById(BLACK_CROWN)
                .getStock();

        assertThrows(
                InsufficientStockException.class,
                () -> cartService.addProduct(
                        session, BLACK_CROWN, stock + 1
                )
        );

        assertTrue(cartService.getCart(session).isEmpty());
    }

    // PRUEBA 10: CONSERVAR CANTIDAD ANTE UN ERROR

    @Test
    void shouldPreserveQuantityWhenStockIsExceeded() {

        int stock = capService
                .findById(BLACK_CROWN)
                .getStock();

        cartService.addProduct(session, BLACK_CROWN, stock);

        assertThrows(
                InsufficientStockException.class,
                () -> cartService.addProduct(
                        session, BLACK_CROWN, 1
                )
        );

        assertEquals(
                stock,
                cartService.getCart(session).getTotalQuantity()
        );
    }

    // PRUEBA 11: SESIONES INDEPENDIENTES

    @Test
    void shouldKeepSessionsIndependent() {

        MockHttpSession secondSession =
                new MockHttpSession();

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.addProduct(
                secondSession, DESERT_TRUCKER, 3
        );

        assertEquals(
                2,
                cartService.getTotalQuantity(session)
        );

        assertEquals(
                3,
                cartService.getTotalQuantity(secondSession)
        );

        assertNull(
                cartService.getCart(secondSession)
                        .getItem(BLACK_CROWN)
        );
    }

    // PRUEBA 12: RECHAZAR IDENTIFICADOR INVALIDO

    @Test
    void shouldRejectInvalidProductId() {

        assertThrows(
                BadRequestException.class,
                () -> cartService.addProduct(
                        session, "id-invalido", 1
                )
        );
    }

    // PRUEBA 13: ACTUALIZAR PRODUCTO NO AGREGADO

    @Test
    void shouldRejectUpdateOfMissingCartItem() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> cartService.updateQuantity(
                        session, BLACK_CROWN, 2
                )
        );
    }

    // PRUEBA 14: NO DESCONTAR INVENTARIO

    @Test
    void shouldNotModifyDatabaseStock() {

        int initialStock = capService
                .findById(BLACK_CROWN)
                .getStock();

        cartService.addProduct(session, BLACK_CROWN, 2);
        cartService.updateQuantity(session, BLACK_CROWN, 3);
        cartService.removeProduct(session, BLACK_CROWN);

        int finalStock = capService
                .findById(BLACK_CROWN)
                .getStock();

        assertEquals(initialStock, finalStock);
    }
}
