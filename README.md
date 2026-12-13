# LB9 - API REST de Gestión de Estudiantes con JWT

Laboratorio 9 del curso **IS-488 Arquitectura de Software** (UNSCH).

API REST para administrar estudiantes (registrar, consultar, actualizar y eliminar), construida con Spring Boot y protegida con **autenticación JWT** y **autorización por roles**.

## Tecnologías

- Java 17+
- Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security)
- JJWT 0.12.6 (generación y validación de tokens)
- H2 Database (en memoria)
- Springdoc OpenAPI / Swagger UI
- Maven

## Autenticaciones implementadas

| N.° | Autenticación | Clases principales |
|-----|---------------|--------------------|
| 1 | Registro e inicio de sesión con contraseñas cifradas (BCrypt) | `AuthController`, `AuthService`, `Usuario`, `UsuarioDetailsService` |
| 2 | Emisión de tokens JWT firmados (HS384, 1 hora de validez) | `JwtService` |
| 3 | Validación del token `Bearer` en cada petición | `JwtAuthenticationFilter`, `SecurityErrorHandlers` |
| 4 | Autorización por roles ADMIN / USER | `SecurityConfig`, `Rol` |
| 5 | Esquema `bearerAuth` en Swagger UI | `OpenApiConfig` |

## Estructura del proyecto

```
src/main/java/pe/edu/unsch/apiestudiantes/
├── config/        DataInitializer, OpenApiConfig
├── controller/    AuthController, EstudianteController
├── dto/           LoginRequest, RegisterRequest, AuthResponse
├── exception/     GlobalExceptionHandler, RecursoNoEncontradoException
├── model/         Estudiante, Usuario, Rol
├── repository/    EstudianteRepository, UsuarioRepository
├── security/      JwtService, JwtAuthenticationFilter, SecurityConfig,
│                  SecurityErrorHandlers, UsuarioDetailsService
└── service/       AuthService, EstudianteService
```

## Cómo ejecutar

1. Clonar el repositorio y abrirlo en IntelliJ IDEA (o cualquier IDE con soporte Maven).
2. Ejecutar la clase `ApiEstudiantesApplication`, o desde la terminal:

   ```bash
   ./mvnw spring-boot:run
   ```

3. La API queda disponible en `http://localhost:8080`.

### Usuarios de prueba

Se crean automáticamente al iniciar la aplicación:

| Usuario | Contraseña | Rol | Permisos |
|---------|------------|-----|----------|
| admin | admin123 | ADMIN | Consultar, registrar, actualizar y eliminar |
| usuario | user123 | USER | Solo consultar |

## Endpoints

### Autenticación (públicos)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/v1/auth/login` | Inicia sesión y devuelve el token JWT |
| POST | `/api/v1/auth/register` | Registra una cuenta nueva con rol USER |

### Estudiantes (requieren token)

| Método | Endpoint | Rol requerido | Código |
|--------|----------|---------------|--------|
| GET | `/api/v1/estudiantes` | USER o ADMIN | 200 |
| GET | `/api/v1/estudiantes/{id}` | USER o ADMIN | 200 / 404 |
| POST | `/api/v1/estudiantes` | ADMIN | 201 |
| PUT | `/api/v1/estudiantes/{id}` | ADMIN | 200 |
| DELETE | `/api/v1/estudiantes/{id}` | ADMIN | 204 |

Sin token o con un token inválido la API responde **401**; con un rol sin permiso responde **403**.

## Uso del token

1. Iniciar sesión:

   ```http
   POST /api/v1/auth/login
   Content-Type: application/json

   { "username": "admin", "password": "admin123" }
   ```

2. Copiar el valor de `token` de la respuesta y enviarlo en cada petición:

   ```http
   GET /api/v1/estudiantes
   Authorization: Bearer <token>
   ```

## Pruebas

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`. Ejecutar el login, pulsar **Authorize** y pegar el token.
- **Postman:** importar `API-Estudiantes-JWT.postman_collection.json`. Las peticiones de login guardan el token automáticamente en las variables `token_admin` y `token_user`.
- **Consola H2:** `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:estudiantesdb`, usuario `sa`, sin contraseña).

## Configuración

En `application.properties`:

```properties
jwt.secret=${JWT_SECRET:<clave de ejemplo>}
jwt.expiration-ms=3600000
```

En producción, la clave debe definirse con la variable de entorno `JWT_SECRET`.

## Autor

Cuadros Reyes Edson Jorge — Escuela Profesional de Ingeniería de Sistemas, UNSCH.
