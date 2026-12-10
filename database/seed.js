// GORRA SHOP
// Script de carga de datos iniciales

(() => {

    const shopDb = db.getSiblingDB("gorra_shop");

    // ==========================================
    // 1. IDENTIFICADORES
    // ==========================================

    function createId(prefix, number) {
        return new ObjectId(
            prefix + number.toString(16).padStart(22, "0")
        );
    }

    const userIds = Array.from(
        { length: 20 },
        (_, i) => createId("01", i + 1)
    );

    const categoryIds = Array.from(
        { length: 20 },
        (_, i) => createId("02", i + 1)
    );

    const capIds = Array.from(
        { length: 20 },
        (_, i) => createId("03", i + 1)
    );

    const orderIds = Array.from(
        { length: 20 },
        (_, i) => createId("04", i + 1)
    );

    // ==========================================
    // 2. CLIENTES
    // ==========================================

    const userNames = [
        "Carlos Ramirez",
        "Andrea Lopez",
        "Miguel Hernandez",
        "Sofia Martinez",
        "Diego Garcia",
        "Valeria Torres",
        "Luis Rodriguez",
        "Camila Sanchez",
        "Fernando Perez",
        "Daniela Flores",
        "Jorge Morales",
        "Mariana Cruz",
        "Alejandro Reyes",
        "Natalia Gomez",
        "Ricardo Mendoza",
        "Paola Castillo",
        "Emiliano Vargas",
        "Regina Romero",
        "Sebastian Ortiz",
        "Isabella Ruiz"
    ];

    const users = userNames.map((name, i) => ({
        _id: userIds[i],
        name: name,
        email: `cliente${i + 1}@example.com`,
        phone: `000000${String(i + 1).padStart(4, "0")}`,
        address: `Calle Ejemplo ${i + 1}, Guanajuato`,
        createdAt: new Date(2026, 8, i + 1),
        role: "USER",
        enabled: false,
        passwordHash: null
    }));

    // ==========================================
    // 3. CATEGORIAS
    // ==========================================

    const categoryData = [
        ["Snapback", "Gorras ajustables con broche"],
        ["Trucker", "Gorras con malla posterior"],
        ["Fitted", "Gorras de talla fija"],
        ["Dad Hat", "Gorras casuales de perfil bajo"],
        ["Streetwear", "Gorras de moda urbana"],
        ["Deportivas", "Gorras para actividades deportivas"],
        ["Vintage", "Disenos de estilo retro"],
        ["Premium", "Gorras de acabados exclusivos"],
        ["Minimalistas", "Disenos simples y elegantes"],
        ["Bordadas", "Gorras con detalles bordados"],
        ["Flat Brim", "Gorras de visera plana"],
        ["Curved Brim", "Gorras de visera curva"],
        ["Outdoor", "Gorras para actividades al aire libre"],
        ["Camuflaje", "Disenos con patrones militares"],
        ["Edicion Limitada", "Colecciones especiales"],
        ["Urban Classic", "Estilo urbano tradicional"],
        ["Racing", "Disenos inspirados en automovilismo"],
        ["Basketball", "Estilo inspirado en baloncesto"],
        ["Baseball", "Estilo inspirado en beisbol"],
        ["Skate", "Gorras inspiradas en skateboarding"]
    ];

    const categories = categoryData.map((item, i) => ({
        _id: categoryIds[i],
        name: item[0],
        description: item[1],
        active: true
    }));

    // ==========================================
    // 4. PRODUCTOS
    // ==========================================

    const capData = [
        ["Black Crown", "Gorra Shop", 599, 25],
        ["Desert Trucker", "Gorra Shop", 449, 18],
        ["Midnight Fitted", "Gorra Shop", 899, 12],
        ["Classic Beige", "Urban Caps", 349, 30],
        ["Purple Street", "Gorra Shop", 699, 15],
        ["Sport Runner", "Urban Caps", 399, 22],
        ["Retro 90s", "Retro Caps", 549, 16],
        ["Golden Crown", "Gorra Shop", 1299, 8],
        ["Essential White", "Urban Caps", 329, 35],
        ["Dragon Embroidery", "Gorra Shop", 799, 14],
        ["Flat Shadow", "Street Caps", 649, 20],
        ["Curve Classic", "Urban Caps", 399, 28],
        ["Mountain Explorer", "Outdoor Caps", 499, 17],
        ["Military Green", "Street Caps", 579, 19],
        ["Limited Purple", "Gorra Shop", 1499, 5],
        ["Urban Legend", "Gorra Shop", 749, 13],
        ["Speed Racing", "Street Caps", 699, 11],
        ["Court Legend", "Urban Caps", 599, 24],
        ["Diamond Baseball", "Retro Caps", 849, 10],
        ["Skate Revolution", "Street Caps", 549, 21]
    ];

    const caps = capData.map((item, i) => ({
    _id: capIds[i],
    name: item[0],
    description:
        `Gorra ${item[0]} de estilo urbano y moderno.`,
    brand: item[1],
    price: NumberDecimal(item[2].toFixed(2)),
    stock: NumberInt(item[3]),
    categoryId: categoryIds[i],
    image: `/images/caps/cap-${i + 1}.jpg`,
    active: true,
    version: NumberLong("0")
}));

    // ==========================================
    // 5. PEDIDOS
    // ==========================================

    const statuses = [
        "PENDING",
        "PAID",
        "SHIPPED",
        "DELIVERED",
        "CANCELLED"
    ];

    const orders = Array.from({ length: 20 }, (_, i) => {

        const firstIndex = i;
        const secondIndex = (i + 5) % 20;

        const firstCap = caps[firstIndex];
        const secondCap = caps[secondIndex];

        const quantity1 = (i % 3) + 1;
        const quantity2 = 1;

        const total =
            capData[firstIndex][2] * quantity1 +
            capData[secondIndex][2] * quantity2;

        return {
            _id: orderIds[i],
            userId: userIds[i],

            date: new Date(
                2026,
                8 + (i % 3),
                (i % 20) + 1
            ),

            status: statuses[i % statuses.length],
            inventoryReserved: false,
            total: NumberDecimal(total.toFixed(2)),

            products: [
                {
                    capId: firstCap._id,
                    name: firstCap.name,
                    quantity: NumberInt(quantity1),
                    price: firstCap.price
                },
                {
                    capId: secondCap._id,
                    name: secondCap.name,
                    quantity: NumberInt(quantity2),
                    price: secondCap.price
                }
            ]
        };
    });

    // ==========================================
    // 6. INSERTAR DATOS SIN DUPLICAR
    // ==========================================

    function seedCollection(name, documents) {

        const operations = documents.map(document => {

            const { _id, ...data } = document;

            return {
                updateOne: {
                    filter: { _id: _id },
                    update: { $setOnInsert: data },
                    upsert: true
                }
            };
        });

        const result = shopDb
            .getCollection(name)
            .bulkWrite(operations);

        print(
            name + ": " +
            result.upsertedCount +
            " documentos nuevos"
        );
    }

    seedCollection("users", users);
    seedCollection("categories", categories);
    seedCollection("caps", caps);
    seedCollection("orders", orders);

    // ==========================================
    // 7. CONFIRMACION
    // ==========================================

    print("-----------------------------------");
    print("GORRA SHOP - Datos iniciales listos");
    print("-----------------------------------");

    let totalDocuments = 0;

    ["users", "categories", "caps", "orders"]
        .forEach(name => {

            const count = shopDb
                .getCollection(name)
                .countDocuments({});

            totalDocuments += count;

            print(name + ": " + count + " documentos");
        });

    print("-----------------------------------");
    print("TOTAL: " + totalDocuments + " documentos");

})();