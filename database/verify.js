// GORRA SHOP
// Script de verificacion de datos iniciales

(() => {

    const shopDb = db.getSiblingDB("gorra_shop");

    let errors = 0;

    function check(description, condition) {

        if (condition) {
            print("[OK] " + description);
        } else {
            print("[ERROR] " + description);
            errors++;
        }
    }

    print("===================================");
    print("GORRA SHOP - Verificacion de datos");
    print("===================================");

    // ==========================================
    // 1. VERIFICAR CANTIDAD DE DOCUMENTOS
    // ==========================================

    const collectionsToVerify = [
        "users",
        "categories",
        "caps",
        "orders"
    ];

    collectionsToVerify.forEach(name => {

        const count = shopDb
            .getCollection(name)
            .countDocuments({});

        check(
            name + ": " + count + " documentos",
            count === 20
        );
    });

    // ==========================================
    // 2. VERIFICAR REFERENCIAS DE CATEGORIAS
    // ==========================================

    let invalidCategories = 0;

    shopDb.caps.find().forEach(cap => {

        const category = shopDb.categories.findOne({
            _id: cap.categoryId
        });

        if (!category) {
            invalidCategories++;
        }
    });

    check(
        "Productos con categorias validas",
        invalidCategories === 0
    );

    // ==========================================
    // 3. VERIFICAR REFERENCIAS DE CLIENTES
    // ==========================================

    let invalidUsers = 0;

    shopDb.orders.find().forEach(order => {

        const user = shopDb.users.findOne({
            _id: order.userId
        });

        if (!user) {
            invalidUsers++;
        }
    });

    check(
        "Pedidos con clientes validos",
        invalidUsers === 0
    );

    // ==========================================
    // 4. VERIFICAR DOCUMENTOS EMBEBIDOS
    // ==========================================

    let invalidProducts = 0;
    let invalidEmbedded = 0;
    let embeddedCount = 0;

    shopDb.orders.find().forEach(order => {

        if (
            !Array.isArray(order.products) ||
            order.products.length === 0
        ) {
            invalidEmbedded++;
            return;
        }

        order.products.forEach(product => {

            embeddedCount++;

            const cap = shopDb.caps.findOne({
                _id: product.capId
            });

            if (!cap) {
                invalidProducts++;
            }
        });
    });

    check(
        "Pedidos con documentos embebidos",
        invalidEmbedded === 0
    );

    check(
        "Referencias de productos validas",
        invalidProducts === 0
    );

    print(
        "Documentos embebidos encontrados: " +
        embeddedCount
    );

    // ==========================================
    // 5. VERIFICAR TOTALES DE PEDIDOS
    // ==========================================

    const invalidTotals = shopDb.orders.aggregate([
        {
            $project: {
                total: 1,
                calculatedTotal: {
                    $sum: {
                        $map: {
                            input: "$products",
                            as: "product",
                            in: {
                                $multiply: [
                                    "$$product.price",
                                    "$$product.quantity"
                                ]
                            }
                        }
                    }
                }
            }
        },
        {
            $match: {
                $expr: {
                    $ne: [
                        "$total",
                        "$calculatedTotal"
                    ]
                }
            }
        },
        {
            $count: "invalid"
        }
    ]).toArray();

    check(
        "Totales de pedidos correctos",
        invalidTotals.length === 0
    );

    // ==========================================
    // 6. VERIFICAR INDICES
    // ==========================================

    const expectedIndexes = {
        users: "idx_users_email",
        categories: "idx_categories_name",
        caps: "idx_caps_category_price",
        orders: "idx_orders_status"
    };

    Object.entries(expectedIndexes)
        .forEach(([collection, index]) => {

            const exists = shopDb
                .getCollection(collection)
                .getIndexes()
                .some(item => item.name === index);

            check(
                "Indice " + index,
                exists
            );
        });

    // ==========================================
    // 7. RESULTADO FINAL
    // ==========================================

    print("===================================");
    print("Errores encontrados: " + errors);

    if (errors === 0) {
        print("TODAS LAS VERIFICACIONES CORRECTAS");
    } else {
        print("SE ENCONTRARON INCONSISTENCIAS");
    }

    print("===================================");

    if (errors > 0) {
        quit(1);
    }

})();