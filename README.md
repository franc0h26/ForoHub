# ForoHub API

API REST robusta y escalable desarrollada con Spring Boot para la gestión completa de un sistema de foros de discusión.

## Características

- **Gestión de Usuarios**: Registro, login, actualización de perfil, eliminación de cuenta
- **Gestión de Cursos**: CRUD completo (solo administradores)
- **Gestión de Tópicos**: Crear, listar, actualizar, eliminar, cambiar estado (ABIERTO/CERRADO)
- **Gestión de Respuestas**: Responder a tópicos, marcar como solución
- **Autenticación JWT**: Sistema de tokens seguro con Spring Security
- **Control de Roles**: USER, MODERATOR, ADMIN con permisos diferenciados
- **Paginación y Filtros**: Búsqueda avanzada de tópicos
- **Documentación API**: Swagger/OpenAPI integrado
- **Base de Datos**: H2 con migraciones Flyway

## Tecnologías

- Java 17
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- JWT (JSON Web Tokens)
- Flyway
- H2 Database
- Swagger/OpenAPI
- Lombok

## Requisitos

- Java 17+
- Maven 3.8+

## Configuración

### application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:forohub
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true

jwt:
  secret: tu-secreto-aqui
  expiration: 86400000
```

## Instalación

```bash
# Clonar el repositorio
git clone <repositorio-url>
cd forohub

# Compilar el proyecto
mvn clean install

# Ejecutar
mvn spring-boot:run
```

## Endpoints de la API

### Autenticación

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/register` | Registrar nuevo usuario |
| POST | `/api/auth/login` | Iniciar sesión |

### Usuarios

| Método | Endpoint | Descripción | Permiso |
|--------|----------|-------------|---------|
| GET | `/api/users` | Listar usuarios | ADMIN/MODERATOR |
| GET | `/api/users/{id}` | Obtener usuario por ID | USER |
| GET | `/api/users/me` | Obtener perfil actual | USER |
| PUT | `/api/users/{id}` | Actualizar usuario | USER (propio) |
| DELETE | `/api/users/{id}` | Eliminar cuenta | USER (propio) |

### Cursos

| Método | Endpoint | Descripción | Permiso |
|--------|----------|-------------|---------|
| GET | `/api/courses` | Listar cursos | Público |
| GET | `/api/courses/{id}` | Obtener curso | USER |
| GET | `/api/courses/category/{category}` | Cursos por categoría | USER |
| POST | `/api/courses` | Crear curso | ADMIN |
| PUT | `/api/courses/{id}` | Actualizar curso | ADMIN |
| DELETE | `/api/courses/{id}` | Eliminar curso | ADMIN |

### Tópicos

| Método | Endpoint | Descripción | Permiso |
|--------|----------|-------------|---------|
| GET | `/api/topics` | Listar tópicos | USER |
| GET | `/api/topics/{id}` | Obtener tópico | USER |
| GET | `/api/topics/course/{courseId}` | Tópicos por curso | USER |
| GET | `/api/topics/author/{authorId}` | Tópicos por autor | USER |
| GET | `/api/topics/status/{status}` | Tópicos por estado | USER |
| GET | `/api/topics/search?q=` | Buscar tópicos | USER |
| POST | `/api/topics` | Crear tópico | USER |
| PUT | `/api/topics/{id}` | Actualizar tópico | Autor/Moderator |
| PATCH | `/api/topics/{id}/status` | Cambiar estado | Autor/Moderator |
| DELETE | `/api/topics/{id}` | Eliminar tópico | Autor/Moderator |

### Respuestas

| Método | Endpoint | Descripción | Permiso |
|--------|----------|-------------|---------|
| GET | `/api/replies/topic/{topicId}` | Respuestas de tópico | USER |
| GET | `/api/replies/author/{authorId}` | Respuestas por autor | USER |
| GET | `/api/replies/{id}` | Obtener respuesta | USER |
| POST | `/api/replies` | Crear respuesta | USER |
| PUT | `/api/replies/{id}` | Actualizar respuesta | Autor/Moderator |
| PATCH | `/api/replies/{id}/solution` | Marcar solución | Autor tópico/Moderator |
| DELETE | `/api/replies/{id}` | Eliminar respuesta | Autor/Moderator |

## Autenticación

### Registro
```json
POST /api/auth/register
{
  "username": "usuario",
  "email": "correo@ejemplo.com",
  "password": "contraseña123"
}
```

### Login
```json
POST /api/auth/login
{
  "username": "usuario",
  "password": "contraseña123"
}
```

### Uso del Token
Incluir en el header:
```
Authorization: Bearer <token_jwt>
```

## Roles y Permisos

| Rol | Permisos |
|-----|----------|
| USER | Crear tópicos/respuestas, gestionar propio contenido, marcar solución en propios |
| MODERATOR | Gestionar cualquier contenido, marcar cualquier solución |
| ADMIN | Gestionar cursos, gestionar usuarios, moderación total |

## Documentación Swagger

Acceder a: `http://localhost:8080/swagger-ui.html`

## Base de Datos

La aplicación usa H2 en memoria. Para acceder a la consola:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:forohub`
- Username: `sa`
- Password: (vacío)

## Estructura del Proyecto

```
src/main/java/com/forohub/
├── config/           # Configuración de seguridad y OpenAPI
├── controller/       # Controladores REST
├── dto/             # Objetos de transferencia de datos
├── entity/          # Entidades JPA
├── exception/       # Manejo de excepciones
├── repository/      # Repositorios JPA
├── security/        # Configuración JWT
└── service/         # Lógica de negocio
```

## Licencia

MIT License
