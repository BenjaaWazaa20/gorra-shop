package com.gorrashop.gorra_shop.model;

import java.math.BigDecimal;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

public class OrderProduct {

    private ObjectId capId;
    private String name;
    private Integer quantity;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal price;

    public OrderProduct() {
    }

    public OrderProduct(ObjectId capId, String name,
                        Integer quantity, BigDecimal price) {
        this.capId = capId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public ObjectId getCapId() {
        return capId;
    }

    public void setCapId(ObjectId capId) {
        this.capId = capId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}