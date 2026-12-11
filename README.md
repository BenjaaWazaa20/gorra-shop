# 🧢 GORRA SHOP

## Proyecto Final — Base de Datos IV

GORRA SHOP es una aplicación web de comercio electrónico orientada a la venta de gorras. Permite consultar productos, registrar clientes, gestionar un carrito, generar pedidos y administrar el catálogo mediante una interfaz responsiva.

## Objetivo

Implementar un sistema web con arquitectura MVC, base de datos NoSQL, operaciones CRUD, consultas personalizadas, referencias, documentos embebidos, índices y reportes estadísticos.

## Tecnologías

| Tecnología | Versión o función |
|---|---|
| Java | JDK 25 |
| Spring Boot | 4.2.0 |
| Spring Data MongoDB | Persistencia |
| Spring Security | Autenticación y autorización |
| MongoDB | 8.0 |
| Thymeleaf | Plantillas HTML |
| Bootstrap | 5 |
| Docker Compose | Infraestructura local |
| Maven Wrapper | Compilación |

## Funcionalidades

**Cliente:** catálogo, búsqueda por nombre o marca, filtros por categoría y precio, ordenamiento, detalle de productos, carrito, registro, inicio de sesión, cuenta personal y confirmación de pedidos con validación de precios y existencias.

**Administrador:** panel protegido por roles, CRUD web de gorras y categorías, gestión de existencias, reportes y API REST de usuarios, categorías, gorras y pedidos.

## Arquitectura

El backend se organiza en capas Model, Repository, Service, Controller, DTO, Config y Exception. Las vistas Thymeleaf utilizan fragmentos reutilizables y recursos estáticos CSS, JavaScript e imágenes.

## Base de datos

Base de datos: `gorra_shop`.

| Colección | Descripción | Documentos iniciales |
|---|---|---:|
| `users` | Usuarios | 20 |
| `categories` | Categorías | 20 |
| `caps` | Gorras | 20 |
| `orders` | Pedidos | 20 |
| **Total** | | **80** |

### Referencias y documentos embebidos

- `caps.categoryId` referencia `categories._id`.
- `orders.userId` referencia `users._id`.
- `orders.products.capId` referencia `caps._id`.
- Cada pedido contiene un arreglo embebido `products` con identificador, nombre, cantidad y precio de cada producto.
- Los identificadores utilizan ObjectId y los importes Decimal128.

### Índices personalizados

| Colección | Índice | Campos |
|---|---|---|
| users | idx_users_email | email (único) |
| categories | idx_categories_name | name (único) |
| caps | idx_caps_category_price | categoryId, price |
| orders | idx_orders_status | status |

## Consultas personalizadas

`CapRepository` implementa tres consultas nativas de MongoDB mediante `@Query`, conectadas al catálogo web:

1. Rango de precios (`$gte`, `$lte`).
2. Categoría y rango de precios.
3. Nombre o marca (`$or`, `$regex`).

## Reportes estadísticos

El panel utiliza Aggregation Pipeline mediante MongoTemplate:

1. Resumen de ventas.
2. Productos más vendidos.
3. Ventas por categoría.
4. Ventas mensuales.
5. Mejores clientes.
6. Resumen de inventario.
7. Productos con stock bajo.
8. Estado de pedidos.

## Seguridad

Autenticación con Spring Security, hash BCrypt, roles USER y ADMIN, protección CSRF, validación de formularios y protección de rutas administrativas. No se incluyen contraseñas administrativas predeterminadas.

## Instalación y ejecución

Requisitos: Java JDK 25, Docker Desktop en ejecución, Git y conexión a Internet. Los comandos siguientes están destinados a Windows PowerShell y a una instalación nueva.

### 1. Clonar el repositorio

```powershell
git clone https://github.com/BenjaaWazaa20/gorra-shop.git
cd gorra-shop
```

### 2. Iniciar MongoDB

```powershell
docker compose up -d
docker ps
```

### 3. Inicializar el Replica Set

```powershell
docker exec gorra-shop-mongodb mongosh --eval "rs.initiate({_id:'rs0',members:[{_id:0,host:'localhost:27017'}]})"
```

Esperar unos segundos y verificar que el resultado sea `true`:

```powershell
docker exec gorra-shop-mongodb mongosh --eval "db.hello().isWritablePrimary"
```

Si el Replica Set ya está inicializado, omitir `rs.initiate()`.

### 4. Cargar los datos iniciales

Desde la raíz del repositorio:

```powershell
docker cp database/init.js gorra-shop-mongodb:/tmp/init.js
docker cp database/seed.js gorra-shop-mongodb:/tmp/seed.js
docker cp database/verify.js gorra-shop-mongodb:/tmp/verify.js
docker exec gorra-shop-mongodb mongosh --file /tmp/init.js
docker exec gorra-shop-mongodb mongosh --file /tmp/seed.js
docker exec gorra-shop-mongodb mongosh --file /tmp/verify.js
```

La verificación de cantidades originales debe realizarse antes de registrar nuevos usuarios o pedidos. Los scripts `migration-001.js` y `migration-002.js` se conservan para actualizar instalaciones anteriores.

### 5. Compilar

```powershell
cd backend/gorra-shop
.\mvnw.cmd clean compile
```

### 6. Configurar la cuenta administrativa

```powershell
$env:GORRA_ADMIN_EMAIL = "admin@gorrashop.com"
$password = Read-Host "Contrasena del administrador" -AsSecureString
$env:GORRA_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $password).Password
```

Elegir una contraseña de al menos 12 caracteres y máximo 72 bytes. La cuenta se crea al iniciar la aplicación si el correo no existe previamente.

### 7. Ejecutar

Desde la misma terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

Abrir [http://localhost:8080](http://localhost:8080). Para acceder al panel administrativo, iniciar sesión con la cuenta creada. Los clientes pueden registrarse desde la interfaz web.

Después de detener la aplicación, se pueden retirar las variables de entorno sin eliminar la cuenta almacenada:

```powershell
Remove-Item Env:GORRA_ADMIN_EMAIL -ErrorAction SilentlyContinue
Remove-Item Env:GORRA_ADMIN_PASSWORD -ErrorAction SilentlyContinue
Remove-Variable password -ErrorAction SilentlyContinue
```

## Rutas principales

| Ruta | Función |
|---|---|
| `/` | Inicio |
| `/catalog` | Catálogo |
| `/cart` | Carrito |
| `/login` | Inicio de sesión |
| `/register` | Registro |
| `/account` | Cuenta personal |
| `/checkout` | Confirmación de pedido |
| `/admin` | Panel administrativo |
| `/admin/caps` | CRUD de gorras |
| `/admin/categories` | CRUD de categorías |
| `/admin/reports` | Reportes |

La API REST está protegida por el rol ADMIN: `/api/users`, `/api/categories`, `/api/caps`, `/api/orders` y `/api/reports`.

## Scripts de base de datos

| Archivo | Función |
|---|---|
| `init.js` | Colecciones e índices |
| `seed.js` | Datos iniciales |
| `verify.js` | Verificación de datos e integridad |
| `migration-001.js` | Actualización de estructura |
| `migration-002.js` | Actualización de atributos de seguridad |

## Pruebas

Una ejecución anterior de la suite automatizada obtuvo 99 pruebas sin fallos ni errores. Las funcionalidades posteriores se comprobaron mediante compilación y pruebas manuales de compra, CRUD, filtros, seguridad y reportes. La suite completa no se ha vuelto a ejecutar después de las últimas modificaciones. Las pruebas dependientes de los datos originales requieren una base de prueba preparada con esos registros.

## Alcance y limitaciones

Proyecto académico para desarrollo local. Los pedidos actualizan existencias, pero no realizan cobros reales. El CRUD web administrativo se concentra en gorras y categorías; usuarios y pedidos disponen de operaciones REST. Los pedidos se cancelan en lugar de eliminarse físicamente. MongoDB utiliza un Replica Set de un solo nodo. La instalación completa desde un clon nuevo no se ha verificado de extremo a extremo.

## Repositorio

[GORRA SHOP en GitHub](https://github.com/BenjaaWazaa20/gorra-shop)

---

**GORRA SHOP — TU ESTILO. TUS REGLAS.**
