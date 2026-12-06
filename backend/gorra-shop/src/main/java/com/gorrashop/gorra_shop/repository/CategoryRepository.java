package com.gorrashop.gorra_shop.repository;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.gorrashop.gorra_shop.model.Category;

@Repository
public interface CategoryRepository
        extends MongoRepository<Category, ObjectId> {

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    List<Category> findByActiveTrue();

    List<Category> findByNameContainingIgnoreCase(String name);

}