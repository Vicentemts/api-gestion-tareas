# API de Gestión de Tareas

API REST hecha con **Java 17 y Spring Boot 3** para administrar tareas personales. Cada usuario se registra, inicia sesión y recibe un **token JWT**; con ese token puede crear, listar, editar y eliminar **solo sus propias tareas**.

Es un proyecto de portafolio pensado para mostrar las bases de un backend real: autenticación, validación, manejo de errores, base de datos, tests y Docker.

## Qué incluye

- Registro y login con contraseñas encriptadas (BCrypt) y tokens JWT.
- CRUD de tareas (título, descripción, estado, fecha límite) con filtro por estado.
- Cada usuario solo accede a sus tareas (otro usuario recibe `404`).
- Validación de datos de entrada (`@Valid`) con mensajes en español.
- Manejo global de errores: todas las respuestas de error tienen el mismo formato JSON.
- Documentación interactiva con **Swagger UI** (OpenAPI).
- Base de datos **H2** en memoria por defecto, o **PostgreSQL** con Docker Compose.
- Tests unitarios (JUnit 5 + Mockito) y de integración (`@SpringBootTest` + MockMvc).
- `Dockerfile` multi-etapa y `docker-compose.yml`.

## Tecnologías

Java 17 · Spring Boot 3.5 · Spring Web · Spring Security · Spring Data JPA (Hibernate) · Bean Validation · JJWT · springdoc-openapi · H2 · PostgreSQL · Maven · JUnit 5 · Mockito · Docker

## Cómo ejecutarlo

### Opción 1: local (solo necesitas Java 17)

```bash
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`. Usa H2 en memoria, así que los datos se pierden al detenerla.

### Opción 2: con Docker (API + PostgreSQL)

```bash
docker compose up --build
```

### Documentación (Swagger UI)

Abre <http://localhost:8080/swagger-ui.html>. Pasos: `POST /api/auth/registro` → copia el `token` → botón **Authorize** → pega el token → prueba los endpoints de tareas.

### Tests

```bash
./mvnw test
```

## Endpoints

| Método | Ruta | Descripción | Requiere token |
|--------|------|-------------|:--------------:|
| POST | `/api/auth/registro` | Crea un usuario y devuelve un token | No |
| POST | `/api/auth/login` | Inicia sesión y devuelve un token | No |
| GET | `/api/tareas?estado=PENDIENTE` | Lista mis tareas (filtro opcional) | Sí |
| GET | `/api/tareas/{id}` | Obtiene una tarea | Sí |
| POST | `/api/tareas` | Crea una tarea | Sí |
| PUT | `/api/tareas/{id}` | Actualiza una tarea | Sí |
| DELETE | `/api/tareas/{id}` | Elimina una tarea | Sí |

Estados posibles: `PENDIENTE`, `EN_PROGRESO`, `COMPLETADA`.

## Ejemplo de uso

```bash
# 1. Registrarse
curl -X POST localhost:8080/api/auth/registro \
  -H 'Content-Type: application/json' \
  -d '{"email":"vicente@correo.cl","password":"clave12345"}'
# {"token":"eyJhbGciOiJIUzM4NCJ9...","tipo":"Bearer"}

# 2. Crear una tarea (usa el token recibido)
curl -X POST localhost:8080/api/tareas \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"titulo":"Estudiar Spring Boot","descripcion":"Repasar JWT","fechaLimite":"2026-12-20"}'
# {"id":1,"titulo":"Estudiar Spring Boot","descripcion":"Repasar JWT","estado":"PENDIENTE","fechaLimite":"2026-12-20"}
```

Ejemplo de error de validación (`400`):

```json
{
  "fecha": "2026-12-04T17:21:31.668375326Z",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Datos de entrada inválidos",
  "detalles": ["titulo: El título es obligatorio"]
}
```

## Estructura

```
src/main/java/cl/vicente/tareas
├── config/        # SecurityConfig, OpenApiConfig
├── controlador/   # Endpoints REST (AuthController, TareaController)
├── dto/           # Objetos de entrada/salida (records) con validaciones
├── excepcion/     # Excepciones propias y GlobalExceptionHandler
├── modelo/        # Entidades JPA (Usuario, Tarea)
├── repositorio/   # Interfaces Spring Data JPA
├── seguridad/     # JwtService y JwtAuthFilter
└── servicio/      # Lógica de negocio
```

## Configuración

| Variable | Descripción | Por defecto |
|----------|-------------|-------------|
| `JWT_SECRET` | Clave para firmar los tokens (mín. 32 caracteres) | clave de desarrollo |
| `SPRING_PROFILES_ACTIVE` | `postgres` para usar PostgreSQL | H2 en memoria |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | ver `application-postgres.yml` |

> Antes de desplegar en serio, cambia `JWT_SECRET`.

## Licencia

[MIT](LICENSE)
