
const database = db.getSiblingDB("gorra_shop");

print("===================================");
print("GORRA SHOP - Migracion de usuarios");
print("===================================");

const totalBefore = database.users.countDocuments({});

// Asignar rol a usuarios que no lo tienen

const roleResult = database.users.updateMany(
    { role: { $exists: false } },
    { $set: { role: "USER" } }
);

print("[OK] Roles agregados: " + roleResult.modifiedCount);

// Deshabilitar cuentas que no tienen estado

const enabledResult = database.users.updateMany(
    { enabled: { $exists: false } },
    { $set: { enabled: false } }
);

print("[OK] Estados agregados: " + enabledResult.modifiedCount);

// Inicializar el campo de contraseña

const passwordResult = database.users.updateMany(
    { passwordHash: { $exists: false } },
    { $set: { passwordHash: null } }
);

print("[OK] Campos passwordHash agregados: "
    + passwordResult.modifiedCount);

// Verificar que no existan cuentas habilitadas sin contraseña

const unsafeResult = database.users.updateMany(
    {
        enabled: true,
        $or: [
            { passwordHash: null },
            { passwordHash: "" }
        ]
    },
    { $set: { enabled: false } }
);

print("[OK] Cuentas inseguras deshabilitadas: "
    + unsafeResult.modifiedCount);

// Verificaciones finales

const totalAfter = database.users.countDocuments({});

const incompleteUsers = database.users.countDocuments({
    $or: [
        { role: { $exists: false } },
        { enabled: { $exists: false } },
        { passwordHash: { $exists: false } }
    ]
});

const invalidRoles = database.users.countDocuments({
    role: { $nin: ["USER", "ADMIN"] }
});

print("===================================");
print("Usuarios antes: " + totalBefore);
print("Usuarios despues: " + totalAfter);
print("Usuarios incompletos: " + incompleteUsers);
print("Roles invalidos: " + invalidRoles);

if (
    totalBefore !== totalAfter ||
    incompleteUsers !== 0 ||
    invalidRoles !== 0
) {
    throw new Error("Error en la migracion de usuarios");
}

print("MIGRACION COMPLETADA CORRECTAMENTE");
print("===================================");
