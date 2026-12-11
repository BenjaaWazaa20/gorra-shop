

\# 🧢 GORRA SHOP



\## Proyecto Final — Base de Datos IV



GORRA SHOP es una aplicación web de comercio electrónico

orientada a la venta de gorras, desarrollada con Java,

Spring Boot y MongoDB.



El sistema permite consultar productos, realizar búsquedas,

administrar un carrito de compras, registrar clientes,

generar pedidos y administrar el catálogo mediante una

interfaz web responsiva.



\## Objetivo



Desarrollar un sistema web funcional que implemente una

base de datos NoSQL, operaciones CRUD, consultas

personalizadas, documentos embebidos, referencias,

índices y reportes mediante agregaciones de MongoDB.



\## Tecnologías utilizadas



| Tecnología | Versión |

|---|---|

| Java JDK | 25 |

| Spring Boot | 4.2.0 |

| Spring Data MongoDB | Incluido en Spring Boot |

| Spring Security | Incluido en Spring Boot |

| MongoDB | 8.0 |

| Thymeleaf | Motor de plantillas |

| Bootstrap | 5 |

| Docker | Docker Compose |

| Maven | Maven Wrapper |

| Git y GitHub | Control de versiones |



\## Funcionalidades



\### Cliente



\- Página principal.

\- Catálogo de productos.

\- Búsqueda por nombre o marca.

\- Filtros por categoría y precio.

\- Ordenamiento de productos por precio.

\- Detalle de productos.

\- Carrito de compras.

\- Registro e inicio de sesión.

\- Consulta de información personal.

\- Confirmación de pedidos.

\- Validación de precios y existencias.



\### Administrador



\- Panel administrativo protegido por roles.

\- CRUD completo de gorras desde la interfaz web.

\- CRUD completo de categorías desde la interfaz web.

\- Administración del catálogo y existencias.

\- Reportes estadísticos de ventas e inventario.

\- API REST para usuarios, categorías, productos y pedidos.



\## Arquitectura



El sistema utiliza una arquitectura MVC organizada

en las siguientes capas:



\- Model: entidades y documentos MongoDB.

\- Repository: acceso a la base de datos.

\- Service: lógica de negocio.

\- Controller: controladores MVC y REST.

\- DTO: transferencia y validación de datos.

\- Config: configuración y seguridad.

\- Exception: manejo de excepciones.

\- Templates: vistas Thymeleaf.

\- Static: estilos, imágenes y JavaScript.



\## Base de datos



Nombre de la base de datos: `gorra\_shop`.



\### Colecciones



| Colección | Descripción | Registros iniciales |

|---|---|---:|

| users | Usuarios y clientes | 20 |

| categories | Categorías de productos | 20 |

| caps | Gorras y existencias | 20 |

| orders | Pedidos de clientes | 20 |



Total inicial: 80 documentos.



\### Referencias



\- caps.categoryId referencia categories.\_id.

\- orders.userId referencia users.\_id.

\- orders.products.capId referencia caps.\_id.



\### Documentos embebidos



La colección orders contiene un arreglo products

con los productos de cada pedido.



Ejemplo:



```json

{

&#x20; "status": "PENDING",

&#x20; "total": 998,

&#x20; "products": \[

&#x20;   {

&#x20;     "name": "Black Crown",

&#x20;     "quantity": 1,

&#x20;     "price": 599

&#x20;   },

&#x20;   {

&#x20;     "name": "Sport Runner",

&#x20;     "quantity": 1,

&#x20;     "price": 399

&#x20;   }

&#x20; ]

}

```



Ejemplo simplificado; los documentos reales incluyen

identificadores ObjectId y valores monetarios Decimal128.



\### Índices personalizados



| Colección | Índice | Campos |

|---|---|---|

| users | idx\_users\_email | email (único) |

| categories | idx\_categories\_name | name (único) |

| caps | idx\_caps\_category\_price | categoryId, price |

| orders | idx\_orders\_status | status |



\## Consultas personalizadas



El repositorio CapRepository implementa tres consultas

mediante la anotación @Query y sintaxis nativa de MongoDB:



1\. Búsqueda por rango de precios mediante $gte y $lte.

2\. Búsqueda por categoría y rango de precios.

3\. Búsqueda por nombre o marca mediante $or y $regex.



Las tres consultas están conectadas con los filtros

de la interfaz web del catálogo.



\## Reportes estadísticos



Los reportes utilizan Aggregation Pipeline de MongoDB

mediante MongoTemplate.



El panel administrativo presenta ocho reportes:



1\. Resumen de ventas.

2\. Productos más vendidos.

3\. Ventas por categoría.

4\. Ventas mensuales.

5\. Mejores clientes.

6\. Resumen de inventario.

7\. Productos con stock bajo.

8\. Estado de pedidos.



Se utilizan operadores como $match, $group, $sum,

$avg, $lookup, $unwind, $sort, $project y $limit.



\## Seguridad



\- Autenticación mediante Spring Security.

\- Contraseñas cifradas mediante hash BCrypt.

\- Roles USER y ADMIN.

\- Protección de rutas administrativas.

\- Protección CSRF.

\- Validación de formularios.

\- Administración de sesiones.

\- Restricciones de eliminación de documentos relacionados.



\## Requisitos de instalación



\- Java JDK 25.

\- Docker Desktop en ejecución.

\- Git.

\- Conexión a Internet para descargar dependencias.



Los siguientes comandos están preparados para

Windows PowerShell.



\## Instalación y ejecución



\### 1. Clonar el repositorio



```powershell

git clone https://github.com/BenjaaWazaa20/gorra-shop.git

cd gorra-shop

```



\### 2. Iniciar MongoDB



```powershell

docker compose up -d

```



Comprobar que el contenedor esté ejecutándose:



```powershell

docker ps

```



\### 3. Configurar el Replica Set



En una instalación nueva, ejecutar:



```powershell

docker exec gorra-shop-mongodb mongosh --eval 'rs.initiate({\_id:"rs0",members:\[{\_id:0,host:"localhost:27017"}]})'

```



Esperar unos segundos y verificar:



```powershell

docker exec gorra-shop-mongodb mongosh --eval "rs.status().myState"

```



El resultado esperado es 1, correspondiente al

estado PRIMARY.



Si el Replica Set ya está inicializado, no es necesario

volver a ejecutar rs.initiate().



\### 4. Copiar los scripts de MongoDB



Desde la raíz del proyecto:



```powershell

docker cp .\\database\\init.js gorra-shop-mongodb:/tmp/init.js

docker cp .\\database\\seed.js gorra-shop-mongodb:/tmp/seed.js

docker cp .\\database\\verify.js gorra-shop-mongodb:/tmp/verify.js

docker cp .\\database\\migration-001.js gorra-shop-mongodb:/tmp/migration-001.js

docker cp .\\database\\migration-002.js gorra-shop-mongodb:/tmp/migration-002.js

```



\### 5. Inicializar la base de datos



```powershell

docker exec gorra-shop-mongodb mongosh --file /tmp/init.js

docker exec gorra-shop-mongodb mongosh --file /tmp/seed.js

docker exec gorra-shop-mongodb mongosh --file /tmp/migration-001.js

docker exec gorra-shop-mongodb mongosh --file /tmp/migration-002.js

```



\### 6. Verificar los datos iniciales



```powershell

docker exec gorra-shop-mongodb mongosh --file /tmp/verify.js

```



El script verifica las colecciones, los registros

iniciales, las referencias, los documentos embebidos,

los totales de pedidos y los índices.



Debe ejecutarse antes de registrar nuevos usuarios

o generar nuevos pedidos, ya que comprueba las

cantidades originales de los datos de prueba.



\### 7. Compilar el proyecto



```powershell

cd backend/gorra-shop

.\\mvnw.cmd clean compile

```



\### 8. Crear una cuenta administrativa



Configurar las siguientes variables de entorno:



```powershell

$env:GORRA\_ADMIN\_EMAIL = "admin@gorrashop.com"

$password = Read-Host "Contrasena del administrador" -AsSecureString

$env:GORRA\_ADMIN\_PASSWORD = \[System.Net.NetworkCredential]::new("", $password).Password

```



La contraseña debe tener al menos 12 caracteres

y no superar los 72 bytes.



El sistema creará automáticamente la cuenta

administrativa durante el arranque, siempre que

el correo indicado no exista previamente.



No se incluyen contraseñas administrativas

predeterminadas en el repositorio.



\### 9. Ejecutar la aplicación



Desde la misma terminal:



```powershell

.\\mvnw.cmd spring-boot:run

```



Abrir en el navegador:



http://localhost:8080



Una vez creada la cuenta administrativa, las variables

de entorno pueden retirarse al detener la aplicación:



```powershell

Remove-Item Env:GORRA\_ADMIN\_EMAIL -ErrorAction SilentlyContinue

Remove-Item Env:GORRA\_ADMIN\_PASSWORD -ErrorAction SilentlyContinue

Remove-Variable password -ErrorAction SilentlyContinue

```



La cuenta permanece almacenada en MongoDB.



\## Rutas principales



| Ruta | Descripción |

|---|---|

| / | Página principal |

| /catalog | Catálogo |

| /cart | Carrito de compras |

| /login | Inicio de sesión |

| /register | Registro de clientes |

| /account | Cuenta personal |

| /checkout | Confirmación de pedido |

| /admin | Panel administrativo |

| /admin/caps | CRUD de gorras |

| /admin/categories | CRUD de categorías |

| /admin/reports | Reportes estadísticos |



\## API REST



Las rutas de la API están protegidas mediante

el rol ADMIN.



\- /api/users

\- /api/categories

\- /api/caps

\- /api/orders

\- /api/reports



\## Scripts de base de datos



| Archivo | Función |

|---|---|

| init.js | Creación de colecciones e índices |

| seed.js | Carga de datos iniciales |

| verify.js | Verificación de datos e integridad |

| migration-001.js | Actualización de estructura de datos |

| migration-002.js | Actualización de atributos de seguridad |



\## Pruebas



El proyecto incluye pruebas automatizadas de

repositorios, servicios, validaciones, seguridad,

autenticación, carrito, pedidos y reportes.



Se obtuvo una ejecución previa de 99 pruebas

automatizadas sin errores ni fallos.



Las funcionalidades incorporadas posteriormente

fueron comprobadas mediante compilación y pruebas

funcionales manuales, incluyendo:



\- Registro e inicio de sesión.

\- Carrito y confirmación de pedidos.

\- Validación de existencias y precios.

\- CRUD web de gorras y categorías.

\- Consultas personalizadas.

\- Acceso administrativo.

\- Reportes estadísticos.



La suite automatizada completa no se ha vuelto a

ejecutar después de las últimas modificaciones.



Las pruebas que dependen de los datos iniciales

deben ejecutarse sobre una base de datos de prueba

preparada con los registros originales.



\## Alcance y limitaciones



GORRA SHOP es un proyecto académico.



El proceso de compra genera pedidos y actualiza

existencias, pero no realiza cobros bancarios reales.



El CRUD administrativo web se concentra en gorras

y categorías. Los usuarios y pedidos cuentan con

operaciones mediante la API REST.



Los pedidos se cancelan en lugar de eliminarse

físicamente para conservar su información histórica.



MongoDB está configurado para desarrollo local

mediante un Replica Set de un solo nodo.



\## Repositorio



https://github.com/BenjaaWazaa20/gorra-shop



\---



GORRA SHOP — TU ESTILO. TUS REGLAS.



