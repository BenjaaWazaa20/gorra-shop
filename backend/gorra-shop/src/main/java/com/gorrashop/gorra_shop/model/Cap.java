package com.gorrashop.gorra_shop.model;

import java.math.BigDecimal;
import org.springframework.data.annotation.Version;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document(collection = "caps")
public class Cap {

    @Id
    private ObjectId id;

    private String name;
    private String description;
    private String brand;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal price;

    private Integer stock;
    private ObjectId categoryId;
    private String image;
    private Boolean active;
    @Version
    private Long version;

    public Cap() {
    }

    public Cap(ObjectId id, String name, String description,
               String brand, BigDecimal price, Integer stock,
               ObjectId categoryId, String image, Boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.brand = brand;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.image = image;
        this.active = active;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public ObjectId getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(ObjectId categoryId) {
        this.categoryId = categoryId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
    public Long getVersion() {
    return version;
    }

    public void setVersion(Long version) {
    this.version = version;
    }
}