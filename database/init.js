// GORRA SHOP
// Script de inicializacion de MongoDB

db = db.getSiblingDB("gorra_shop");

// ==========================================
// 1. CREACION DE COLECCIONES
// ==========================================

const gorraShopCollections = [
    "users",
    "categories",
    "caps",
    "orders"
];

gorraShopCollections.forEach(function (name) {
    if (!db.getCollectionNames().includes(name)) {
        db.createCollection(name);
        print("Coleccion creada: " + name);
    } else {
        print("La coleccion ya existe: " + name);
    }
});

// ==========================================
// 2. CREACION DE INDICES
// ==========================================

db.users.createIndex(
    { email: 1 },
    { unique: true, name: "idx_users_email" }
);

db.categories.createIndex(
    { name: 1 },
    { unique: true, name: "idx_categories_name" }
);

db.caps.createIndex(
    { categoryId: 1, price: 1 },
    { name: "idx_caps_category_price" }
);

db.orders.createIndex(
    { status: 1 },
    { name: "idx_orders_status" }
);

// ==========================================
// 3. CONFIRMACION
// ==========================================

print("-----------------------------------");
print("GORRA SHOP - Base de datos lista");
print("-----------------------------------");

printjson(db.getCollectionNames());