
// GORRA SHOP
// Migracion 001
// Control de versiones e inventario de pedidos

(() => {

    const shopDb = db.getSiblingDB("gorra_shop");

    print("-----------------------------------");
    print("GORRA SHOP - Migracion 001");
    print("-----------------------------------");

    // 1. Agregar version a las gorras existentes

    const capsResult = shopDb.caps.updateMany(
        {
            version: { $exists: false }
        },
        {
            $set: {
                version: NumberLong("0")
            }
        }
    );

    print(
        "Gorras actualizadas: " +
        capsResult.modifiedCount
    );

    // 2. Identificar los pedidos existentes

    const ordersResult = shopDb.orders.updateMany(
        {
            inventoryReserved: { $exists: false }
        },
        {
            $set: {
                inventoryReserved: false
            }
        }
    );

    print(
        "Pedidos actualizados: " +
        ordersResult.modifiedCount
    );

    // 3. Verificar los nuevos atributos

    const capsWithoutVersion =
        shopDb.caps.countDocuments({
            version: { $exists: false }
        });

    const ordersWithoutInventoryReserved =
        shopDb.orders.countDocuments({
            inventoryReserved: { $exists: false }
        });

    print("-----------------------------------");

    print(
        "Gorras sin version: " +
        capsWithoutVersion
    );

    print(
        "Pedidos sin inventoryReserved: " +
        ordersWithoutInventoryReserved
    );

    if (
        capsWithoutVersion !== 0 ||
        ordersWithoutInventoryReserved !== 0
    ) {
        throw new Error(
            "La migracion no se completo correctamente"
        );
    }

    print("-----------------------------------");
    print("[OK] Migracion 001 completada");
    print("-----------------------------------");

})();
