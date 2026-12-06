package com.gorrashop.gorra_shop.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document(collection = "orders")
public class Order {

    @Id
    private ObjectId id;

    private ObjectId userId;
    private Instant date;
    private OrderStatus status;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal total;

    private List<OrderProduct> products = new ArrayList<>();

    private Boolean inventoryReserved = false;

    public Order() {
    }

    public Order(ObjectId id, ObjectId userId, Instant date,
                 OrderStatus status, BigDecimal total,
                 List<OrderProduct> products) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.status = status;
        this.total = total;
        this.products = products;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public ObjectId getUserId() {
        return userId;
    }

    public void setUserId(ObjectId userId) {
        this.userId = userId;
    }

    public Instant getDate() {
        return date;
    }

    public void setDate(Instant date) {
        this.date = date;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<OrderProduct> getProducts() {
        return products;
    }

    public void setProducts(List<OrderProduct> products) {
        this.products = products;
    }
    public Boolean getInventoryReserved() {
    return inventoryReserved;
    }

    public void setInventoryReserved(Boolean inventoryReserved) {
    this.inventoryReserved = inventoryReserved;
    }
}