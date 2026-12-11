
package com.gorrashop.gorra_shop.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gorrashop.gorra_shop.dto.OrderDto;
import com.gorrashop.gorra_shop.dto.OrderProductDto;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.InsufficientStockException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.OrderProduct;
import com.gorrashop.gorra_shop.model.OrderStatus;

import com.gorrashop.gorra_shop.repository.CapRepository;
import com.gorrashop.gorra_shop.repository.CategoryRepository;
import com.gorrashop.gorra_shop.repository.OrderRepository;
import com.gorrashop.gorra_shop.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CapRepository capRepository;
    private final CategoryRepository categoryRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            CapRepository capRepository,
            CategoryRepository categoryRepository) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.capRepository = capRepository;
        this.categoryRepository = categoryRepository;
    }

    // ==========================================
    // 1. CONSULTAR TODOS LOS PEDIDOS
    // ==========================================

    public List<Order> findAll() {

        return orderRepository.findAllByOrderByDateDesc();
    }

    // ==========================================
    // 2. CONSULTAR PEDIDO POR ID
    // ==========================================

    public Order findById(String id) {

        ObjectId objectId = parseObjectId(id);

        return orderRepository.findById(objectId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Pedido no encontrado: " + id
                )
            );
    }

    // ==========================================
    // 3. CONSULTAR PEDIDOS POR CLIENTE
    // ==========================================

    public List<Order> findByUser(String userId) {

        ObjectId objectId = parseObjectId(userId);

        validateUser(objectId);

        return orderRepository.findByUserId(objectId);
    }

    // ==========================================
    // 4. CONSULTAR PEDIDOS POR ESTADO
    // ==========================================

    public List<Order> findByStatus(OrderStatus status) {

        if (status == null) {

            throw new BadRequestException(
                "Debes proporcionar un estado"
            );
        }

        return orderRepository.findByStatus(status);
    }

    // ==========================================
    // 5. CONSULTAR PEDIDOS POR FECHAS
    // ==========================================

    public List<Order> findByDateRange(
            Instant startDate,
            Instant endDate) {

        if (startDate == null || endDate == null) {

            throw new BadRequestException(
                "Debes proporcionar ambas fechas"
            );
        }

        if (!startDate.isBefore(endDate)) {

            throw new BadRequestException(
                "La fecha inicial debe ser anterior "
                    + "a la fecha final"
            );
        }

        return orderRepository.findByDateBetween(
            startDate,
            endDate
        );
    }

    // ==========================================
    // 6. CREAR PEDIDO DESDE API REST
    // ==========================================

    @Transactional
    public Order create(OrderDto dto) {

        return createInternal(dto, null);
    }

    // ==========================================
    // 7. CREAR PEDIDO VALIDANDO PRECIOS
    // ==========================================

    @Transactional
    public Order createWithExpectedPrices(
            OrderDto dto,
            Map<ObjectId, BigDecimal> expectedPrices) {

        if (expectedPrices == null
                || expectedPrices.isEmpty()) {

            throw new BadRequestException(
                "Los precios esperados son obligatorios"
            );
        }

        return createInternal(
            dto,
            Map.copyOf(expectedPrices)
        );
    }

    // ==========================================
    // 8. LOGICA INTERNA DE CREACION
    // ==========================================

    private Order createInternal(
            OrderDto dto,
            Map<ObjectId, BigDecimal> expectedPrices) {

        if (dto == null) {

            throw new BadRequestException(
                "Los datos del pedido son obligatorios"
            );
        }

        ObjectId userId = parseObjectId(dto.userId());

        validateUser(userId);

        Map<ObjectId, Integer> quantities =
            groupProducts(dto.products());

        List<OrderProduct> products =
            new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<ObjectId, Integer> entry
                : quantities.entrySet()) {

            ObjectId capId = entry.getKey();

            int quantity = entry.getValue();

            Cap cap = findCap(capId);

            validateAvailableCap(cap, quantity);

            // Obtener precio real desde MongoDB

            BigDecimal price = cap.getPrice();

            // Validar precio aceptado por el cliente

            if (expectedPrices != null) {

                BigDecimal expectedPrice =
                    expectedPrices.get(capId);

                if (expectedPrice == null) {

                    throw new BadRequestException(
                        "No se encontro el precio esperado de: "
                            + cap.getName()
                    );
                }

                if (price.compareTo(expectedPrice) != 0) {

                    throw new ConflictException(
                        "El precio de " + cap.getName()
                            + " ha cambiado de $"
                            + expectedPrice.toPlainString()
                            + " a $"
                            + price.toPlainString()
                            + ". Revisa tu carrito antes de confirmar."
                    );
                }
            }

            // Calcular subtotal

            BigDecimal subtotal = price.multiply(
                BigDecimal.valueOf(quantity)
            );

            total = total.add(subtotal);

            // Crear documento embebido

            OrderProduct product = new OrderProduct();

            product.setCapId(cap.getId());
            product.setName(cap.getName());
            product.setQuantity(quantity);
            product.setPrice(price);

            products.add(product);

            // Descontar existencias

            cap.setStock(
                cap.getStock() - quantity
            );

            // @Version protege contra escrituras obsoletas

            capRepository.save(cap);
        }

        // Crear pedido

        Order order = new Order();

        order.setUserId(userId);
        order.setDate(Instant.now());
        order.setStatus(OrderStatus.PENDING);
        order.setProducts(products);
        order.setTotal(total);
        order.setInventoryReserved(true);

        return orderRepository.save(order);
    }

    // ==========================================
    // 9. CAMBIAR ESTADO DEL PEDIDO
    // ==========================================

    @Transactional
    public Order changeStatus(
            String id,
            OrderStatus newStatus) {

        if (newStatus == null) {

            throw new BadRequestException(
                "El nuevo estado es obligatorio"
            );
        }

        Order order = findById(id);

        OrderStatus currentStatus = order.getStatus();

        // Evitar operaciones repetidas

        if (currentStatus == newStatus) {

            return order;
        }

        if (newStatus == OrderStatus.CANCELLED) {

            return cancelOrder(order);
        }

        boolean validTransition = switch (currentStatus) {

            case PENDING ->
                newStatus == OrderStatus.PAID;

            case PAID ->
                newStatus == OrderStatus.SHIPPED;

            case SHIPPED ->
                newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {

            throw new ConflictException(
                "No se puede cambiar el pedido de "
                    + currentStatus
                    + " a "
                    + newStatus
            );
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }

    // ==========================================
    // 10. CANCELAR PEDIDO
    // ==========================================

    @Transactional
    public Order cancel(String id) {

        Order order = findById(id);

        return cancelOrder(order);
    }

    // ==========================================
    // 11. LOGICA INTERNA DE CANCELACION
    // ==========================================

    private Order cancelOrder(Order order) {

        OrderStatus status = order.getStatus();

        // No devolver inventario dos veces

        if (status == OrderStatus.CANCELLED) {

            return order;
        }

        if (status != OrderStatus.PENDING
                && status != OrderStatus.PAID) {

            throw new ConflictException(
                "Solo se pueden cancelar pedidos "
                    + "pendientes o pagados"
            );
        }

        // Devolver stock solamente si fue descontado

        if (Boolean.TRUE.equals(
                order.getInventoryReserved())) {

            for (OrderProduct product
                    : order.getProducts()) {

                Cap cap = findCap(product.getCapId());

                int restoredStock;

                try {

                    restoredStock = Math.addExact(
                        cap.getStock(),
                        product.getQuantity()
                    );

                } catch (ArithmeticException ex) {

                    throw new ConflictException(
                        "El inventario supera el limite permitido"
                    );
                }

                cap.setStock(restoredStock);

                capRepository.save(cap);
            }
        }

        order.setInventoryReserved(false);

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }

    // ==========================================
    // 12. AGRUPAR PRODUCTOS REPETIDOS
    // ==========================================

    private Map<ObjectId, Integer> groupProducts(
            List<OrderProductDto> products) {

        if (products == null || products.isEmpty()) {

            throw new BadRequestException(
                "El pedido debe contener productos"
            );
        }

        Map<ObjectId, Integer> quantities =
            new LinkedHashMap<>();

        for (OrderProductDto product : products) {

            if (product == null
                    || product.quantity() == null
                    || product.quantity() <= 0) {

                throw new BadRequestException(
                    "La cantidad debe ser mayor que cero"
                );
            }

            ObjectId capId = parseObjectId(
                product.capId()
            );

            try {

                quantities.merge(
                    capId,
                    product.quantity(),
                    Math::addExact
                );

            } catch (ArithmeticException ex) {

                throw new BadRequestException(
                    "La cantidad solicitada es demasiado grande"
                );
            }
        }

        return quantities;
    }

    // ==========================================
    // 13. VALIDAR CLIENTE
    // ==========================================

    private void validateUser(ObjectId userId) {

        if (!userRepository.existsById(userId)) {

            throw new ResourceNotFoundException(
                "Cliente no encontrado: "
                    + userId.toHexString()
            );
        }
    }

    // ==========================================
    // 14. BUSCAR GORRA
    // ==========================================

    private Cap findCap(ObjectId capId) {

        return capRepository.findById(capId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Gorra no encontrada: "
                        + capId.toHexString()
                )
            );
    }

    // ==========================================
    // 15. VALIDAR DISPONIBILIDAD
    // ==========================================

    private void validateAvailableCap(
            Cap cap,
            int quantity) {

        if (!Boolean.TRUE.equals(cap.getActive())) {

            throw new ConflictException(
                "La gorra no esta disponible: "
                    + cap.getName()
            );
        }

        Category category = categoryRepository
            .findById(cap.getCategoryId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Categoria no encontrada"
                )
            );

        if (!Boolean.TRUE.equals(
                category.getActive())) {

            throw new ConflictException(
                "La categoria de la gorra esta inactiva: "
                    + cap.getName()
            );
        }

        if (cap.getStock() < quantity) {

            throw new InsufficientStockException(
                cap.getName(),
                quantity,
                cap.getStock()
            );
        }

        if (cap.getPrice() == null
                || cap.getPrice().signum() <= 0) {

            throw new ConflictException(
                "La gorra tiene un precio invalido: "
                    + cap.getName()
            );
        }
    }

    // ==========================================
    // 16. VALIDAR OBJECTID
    // ==========================================

    private ObjectId parseObjectId(String id) {

        if (id == null || !ObjectId.isValid(id)) {

            throw new BadRequestException(
                "El identificador no es valido"
            );
        }

        return new ObjectId(id);
    }
}
