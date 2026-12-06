
package com.gorrashop.gorra_shop;

import org.bson.Document;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.MongoTransactionManager;

import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MongoTransactionTests {

    private final String COLLECTION =
    "transaction_test_" +
    UUID.randomUUID().toString().replace("-", "");

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private MongoTransactionManager transactionManager;

    @BeforeEach
    void setUp() {

        assertFalse(
            mongoTemplate.collectionExists(COLLECTION),
            "La coleccion temporal ya existe"
        );

        mongoTemplate.createCollection(COLLECTION);
    }

    @AfterEach
    void cleanUp() {

        if (mongoTemplate.collectionExists(COLLECTION)) {

            mongoTemplate.dropCollection(COLLECTION);
        }
    }

    // Verificar confirmacion de una transaccion
    @Test
    void verifyCommit() {

        TransactionTemplate transactionTemplate =
            new TransactionTemplate(transactionManager);

        transactionTemplate.executeWithoutResult(status -> {

            mongoTemplate.insert(
                new Document("name", "Commit test"),
                COLLECTION
            );
        });

        long count = mongoTemplate
            .getCollection(COLLECTION)
            .countDocuments();

        assertEquals(1L, count);

        System.out.println(
            "[OK] Transaccion COMMIT exitosa"
        );
    }

    // Verificar reversion de una transaccion
    @Test
    void verifyRollback() {

        TransactionTemplate transactionTemplate =
            new TransactionTemplate(transactionManager);

        transactionTemplate.executeWithoutResult(status -> {

            mongoTemplate.insert(
                new Document("name", "Rollback test"),
                COLLECTION
            );

            status.setRollbackOnly();
        });

        long count = mongoTemplate
            .getCollection(COLLECTION)
            .countDocuments();

        assertEquals(0L, count);

        System.out.println(
            "[OK] Transaccion ROLLBACK exitosa"
        );
    }

    // Verificar rollback cuando ocurre una excepcion
    @Test
    void verifyRollbackOnException() {

        TransactionTemplate transactionTemplate =
            new TransactionTemplate(transactionManager);

        assertThrows(
            IllegalStateException.class,
            () -> transactionTemplate.executeWithoutResult(
                status -> {

                    mongoTemplate.insert(
                        new Document("name", "Product A"),
                        COLLECTION
                    );

                    mongoTemplate.insert(
                        new Document("name", "Product B"),
                        COLLECTION
                    );

                    throw new IllegalStateException(
                        "Error de prueba"
                    );
                }
            )
        );

        long count = mongoTemplate
            .getCollection(COLLECTION)
            .countDocuments();

        assertEquals(0L, count);

        System.out.println(
            "[OK] Rollback automatico por excepcion"
        );
    }
}
