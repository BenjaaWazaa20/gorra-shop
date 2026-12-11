
package com.gorrashop.gorra_shop.repository;

import java.math.BigDecimal;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.gorrashop.gorra_shop.model.Cap;

@Repository
public interface CapRepository
        extends MongoRepository<Cap, ObjectId> {

    List<Cap> findByActiveTrue();

    List<Cap> findByCategoryId(ObjectId categoryId);

    List<Cap> findByCategoryIdAndActiveTrue(
            ObjectId categoryId);

    List<Cap> findByNameContainingIgnoreCase(
            String name);

    List<Cap> findByBrandIgnoreCase(String brand);

    // CONSULTA PERSONALIZADA 1
    // Filtrar productos por rango de precios

    @Query("{ 'price': { '$gte': ?0, '$lte': ?1 } }")
    List<Cap> findByPriceGreaterThanEqualAndPriceLessThanEqual(
            BigDecimal minPrice,
            BigDecimal maxPrice);

    // CONSULTA PERSONALIZADA 2
    // Filtrar productos por categoria y precios

    @Query("{ 'categoryId': ?0, 'price': { '$gte': ?1, '$lte': ?2 } }")
    List<Cap> findByCategoryIdAndPriceGreaterThanEqualAndPriceLessThanEqual(
            ObjectId categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice);

    // CONSULTA PERSONALIZADA 3
    // Buscar productos por nombre o marca

    @Query("""
        {
            'active': true,
            '$or': [
                {
                    'name': {
                        '$regex': ?0,
                        '$options': 'i'
                    }
                },
                {
                    'brand': {
                        '$regex': ?0,
                        '$options': 'i'
                    }
                }
            ]
        }
        """)
    List<Cap> searchByNameOrBrand(String search);

    List<Cap> findByStockLessThanEqual(Integer stock);

    List<Cap> findByActiveTrueOrderByPriceAsc();

    List<Cap> findByActiveTrueOrderByPriceDesc();

    boolean existsByCategoryId(ObjectId categoryId);
}
