# LEVEL/UP — Backend (API REST)

Backend de la tienda de videojuegos **LEVEL/UP** para la Evaluación Final Transversal de **DSY1104 Desarrollo Fullstack II**.
Lo consume el frontend React: [levelup-react](https://github.com/max-alexander/levelup-react).

**Equipo:** Max Quijada · Bastián Muñoz · Andrés Camilo Cruz

## Tecnologías

| Capa | Herramienta |
|---|---|
| Framework | Spring Boot 3.4 (Java 17) |
| Persistencia | Spring Data JPA + Hibernate |
| Base de datos | H2 en archivo (desarrollo) · MySQL 8 (perfil `mysql`, producción) |
| Seguridad | Spring Security + JWT (jjwt 0.12) + BCrypt |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5 + MockMvc + JaCoCo · colección Postman/Newman |

## Cómo ejecutar

Requisitos: **Java 17+** y **Maven 3.9+** (o el Maven integrado de IntelliJ / VS Code).

```bash
mvn spring-boot:run          # API en http://localhost:8080
mvn test                     # 35 pruebas + reporte de cobertura en target/site/jacoco/index.html
mvn clean package            # genera target/levelup-backend-1.0.0.jar
```

- **Swagger UI:** http://localhost:8080/swagger-ui.html (botón *Authorize* → pegar el `accessToken` del login)
- **Consola H2:** http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/levelup`, usuario `sa`, sin clave)
- Al primer arranque se cargan los datos iniciales (48 juegos, 8 categorías, 2 usuarios, órdenes y reseñas) desde `src/main/resources/seed/seed.json`.

### Con MySQL

```bash
export SPRING_PROFILES_ACTIVE=mysql DB_URL="jdbc:mysql://localhost:3306/levelup?createDatabaseIfNotExist=true" DB_USER=root DB_PASSWORD=tu_clave
mvn spring-boot:run
```

### Variables de entorno

| Variable | Uso | Por defecto |
|---|---|---|
| `PORT` | Puerto HTTP | 8080 |
| `SPRING_PROFILES_ACTIVE` | `mysql` para usar MySQL | (H2) |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión a la BD | H2 local |
| `JWT_SECRET` | Clave Base64 para firmar los JWT (≥ 256 bits) | clave de desarrollo |
| `JWT_ACCESS_MINUTES` / `JWT_REFRESH_DAYS` | Vigencia de los tokens | 15 min / 7 días |
| `CORS_ORIGINS` | Orígenes permitidos del frontend | `http://localhost:5173,http://localhost:4173` |

### Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@game.com | 123456 |
| Cliente | user@game.com | 123456 |

Tarjeta que la pasarela simulada siempre rechaza: `4000 0000 0000 0002`. Cupón: `LEVEL10`.

## Arquitectura

```
controller/   Endpoints REST (@RestController) + anotaciones Swagger
service/      Lógica de negocio (checkout, stock, reglas de roles, validaciones)
repository/   Interfaces Spring Data JPA
model/        Entidades JPA: Category, Game, User, PurchaseOrder (+OrderItem), Review, RefreshToken
dto/          Objetos de entrada/salida con Bean Validation (@NotBlank, @Email, @Min...)
security/     JwtService, JwtAuthFilter, SecurityConfig (reglas por rol y CORS)
exception/    GlobalExceptionHandler: errores JSON uniformes con mensajes en español
config/       DataInitializer (datos semilla) y OpenApiConfig (Swagger)
```

### Modelo de datos

- `categories` 1 — N `games`
- `users` 1 — N `orders` (la orden puede ser de invitado: `user_id` nulo)
- `orders` 1 — N `order_items` (guardan el precio pagado)
- `games` 1 — N `reviews` N — 1 `users` (una reseña por usuario y juego)
- `users` 1 — N `refresh_tokens`

## Seguridad (JWT)

1. `POST /api/auth/login` valida la contraseña (BCrypt) y devuelve un **access token** JWT (15 min, firmado HS384 con el id, correo y rol) y un **refresh token** (7 días, guardado en BD).
2. El frontend envía `Authorization: Bearer <accessToken>` en cada petición. `JwtAuthFilter` verifica firma, emisor y expiración.
3. Cuando el access token vence, el frontend llama a `POST /api/auth/refresh`: se entrega un par nuevo y el refresh anterior queda revocado (**rotación**).
4. `POST /api/auth/logout` revoca el refresh token.
5. Reglas de acceso (`SecurityConfig`): catálogo, categorías y reseñas son públicos para leer; perfil, mis órdenes y publicar reseñas requieren sesión; todo lo que modifica productos, categorías, usuarios y órdenes exige rol **admin** (403 si no).

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Iniciar sesión |
| POST | `/api/auth/register` | Público | Registrar cliente |
| POST | `/api/auth/refresh` | Público | Renovar tokens |
| POST | `/api/auth/logout` | Público | Revocar refresh token |
| GET/PUT | `/api/auth/me` | Sesión | Ver / editar mi perfil |
| GET | `/api/games`, `/api/games/{id}`, `/api/games/critical` | Público | Catálogo |
| POST/PUT/DELETE | `/api/games[/{id}]` | Admin | CRUD de productos |
| GET | `/api/categories[/{id}]` | Público | Categorías |
| POST/PUT/DELETE | `/api/categories[/{id}]` | Admin | CRUD de categorías |
| GET/POST/PUT/DELETE | `/api/users[/{id}]`, `/api/users/{id}/orders` | Admin | CRUD de usuarios e historial |
| POST | `/api/orders/checkout` | Público | Comprar (invitado o con sesión) |
| GET | `/api/orders/mine` | Sesión | Mis compras |
| GET | `/api/orders/{id}` | Dueño / admin / invitado con `?code=` | Ver orden |
| GET, PATCH `/status`, DELETE | `/api/orders[/{id}]` | Admin | Administrar órdenes |
| GET | `/api/reviews?gameId=` | Público | Reseñas |
| POST | `/api/reviews` | Sesión | Publicar reseña |
| DELETE | `/api/reviews/{id}` | Admin | Moderar |

## Pruebas

- `mvn test`: **35 pruebas** (JUnit 5 + MockMvc) sobre H2 en memoria: login, registro, refresh con rotación, permisos 401/403 por rol, CRUD completos, validaciones 400, checkout aprobado/rechazado/sin stock, JWT alterado o expirado. Cobertura JaCoCo: **96,5 % de líneas**, 93,7 % de instrucciones.
- `docs/LEVELUP_API.postman_collection.json`: 29 peticiones con 34 aserciones; evidencia de la ejecución con Newman en `docs/evidencia-postman.txt`.

## Despliegue en AWS

Ver [docs/DESPLIEGUE_AWS.md](docs/DESPLIEGUE_AWS.md): una instancia EC2 (Learner Lab) con Nginx (frontend + proxy `/api`), Spring Boot como servicio `systemd` y MySQL. Script automático en `deploy/setup-ec2.sh`.
