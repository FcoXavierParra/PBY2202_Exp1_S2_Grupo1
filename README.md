# MiniMarket Plus — Backend con Spring Security + JWT

Actividad formativa Semana 2 — Desarrollo Backend II (PBY2202).
Implementa autenticación y autorización **stateless** con **JSON Web Tokens (JWT)** sobre el backend base del minimarket.

## Stack
- Java 17 · Spring Boot 3.4.1
- Spring Security · Spring Data JPA · H2 (en memoria)
- jjwt 0.12.6 (firma HS256)

## Cómo ejecutar
```bash
./mvnw spring-boot:run
```
La aplicación queda en `http://localhost:8080`. La consola H2 está en `/h2-console`.

## Usuarios de prueba (sembrados al arrancar)
Contraseña para todos: `password123`

| Usuario    | Rol            |
|------------|----------------|
| `gerente`  | ROLE_GERENTE   |
| `empleado1`| ROLE_EMPLEADO  |
| `cliente1` | ROLE_CLIENTE   |

## Endpoints de autenticación (públicos)
- `POST /api/auth/register` — registra un usuario (cifra la contraseña con BCrypt).
- `POST /api/auth/login` — valida credenciales y devuelve un JWT.

Ejemplo de login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"gerente","password":"password123"}'
```
Usar el token devuelto en las peticiones protegidas:
```
Authorization: Bearer <token>
```

## Autorización por roles
| Recurso | CLIENTE | EMPLEADO | GERENTE |
|---|:---:|:---:|:---:|
| `/api/productos`, `/api/categorias` (GET) | ✓ | ✓ | ✓ |
| `/api/productos`, `/api/categorias` (POST/PUT) | ✗ | ✓ | ✓ |
| `/api/productos`, `/api/categorias` (DELETE) | ✗ | ✗ | ✓ |
| `/api/inventario/**` | ✗ | ✓ | ✓ |
| `/api/carrito/**` | ✓ | ✓ | ✓ |
| `/api/ventas`, `/api/detalle-ventas` (POST) | ✓ | ✓ | ✓ |
| `/api/usuarios/**` | ✗ | ✗ | ✓ |

## Componentes de seguridad
- `security/util/JwtUtil` — genera y valida tokens (HS256, claims `sub`/`roles`/`iat`/`exp`).
- `security/filter/JwtAuthenticationFilter` — `OncePerRequestFilter` que valida el token y autentica al usuario.
- `security/config/SecurityConfig` — STATELESS, filtro JWT y reglas de autorización por rol.
- `controller/AuthController` — registro y login.
- `config/DataInitializer` — roles y usuarios de prueba.

## Pruebas con Postman
La carpeta [`postman/`](postman/) incluye la colección `MiniMarket_JWT.postman_collection.json`.
Impórtala en Postman, ejecuta primero los **Login** (guardan el token en variables de colección) y luego el resto de peticiones. Incluye casos positivos y negativos con tests automáticos (Runner).

## Configuración JWT
En `application.properties`:
```
jwt.secret=${JWT_SECRET:...}   # en producción usar variable de entorno
jwt.expiration=3600000          # 1 hora
```
