package com.gorrashop.gorra_shop.repository;

import java.time.Instant;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.gorrashop.gorra_shop.model.Order;
import com.gorrashop.gorra_shop.model.OrderStatus;

@Repository
public interface OrderRepository
        extends MongoRepository<Order, ObjectId> {

    List<Order> findByUserId(ObjectId userId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByUserIdAndStatus(
            ObjectId userId,
            OrderStatus status);

    List<Order> findByDateBetween(
            Instant startDate,
            Instant endDate);

    List<Order> findAllByOrderByDateDesc();

    List<Order> findByProductsCapId(ObjectId capId);

    boolean existsByUserId(ObjectId userId);

    boolean existsByProductsCapId(ObjectId capId);

    long countByStatus(OrderStatus status);

}