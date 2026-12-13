# AGENTS.md — IncidenciasSpring

API REST para registrar y gestionar incidencias del centro educativo, con autenticación JWT y permisos por rol.

## Tecnologías
- Java 21, Spring Boot 4, Spring MVC, Spring Data JPA (Hibernate), PostgreSQL
- Spring Security con OAuth2 Resource Server (validación de JWT) y BCrypt
- JJWT para generar el token (HS256), Lombok, Bean Validation (`jakarta.validation`)
- Maven 3.9+ o Docker
- Frontend: HTML, CSS y JavaScript puro (`src/main/resources/static/`), sin frameworks

## Arquitectura y convenciones
- Paquete base: `es.iesjuanbosco.matriculasspring`
- Capas: `controller → service → repository → entity`. Cada capa solo usa la inferior; el controller nunca usa un repository.
- Paquetes: `entity`, `repository`, `DTO`, `service`, `controller`, `exception`, `config`.
- Inyección de dependencias por constructor (`@RequiredArgsConstructor` y campos `private final`).
- Nunca devolver entidades que contengan datos sensibles (`Usuario` lleva la contraseña): usar DTOs `Request` (con validaciones) y `Response`.
- Los services no conocen HTTP (sin `ResponseEntity`); devuelven `Optional`/`boolean` o lanzan excepciones propias.
- Los errores se traducen a HTTP en `GlobalExceptionHandler` (`@RestControllerAdvice`).
- Códigos: 200, 201, 204, 400 (validación), 401 (sin autenticar), 403 (sin permiso), 404, 409.
- Rutas en plural y minúsculas (`/incidencias`); el verbo lo indica el método HTTP.
- Roles con prefijo `ROLE_` (`ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`). Reglas generales en `SecurityConfig`; permisos por operación con `@PreAuthorize`.
- El usuario que hace la petición se obtiene siempre de la autenticación (`Authentication`), nunca de datos enviados por el cliente.
- La clave de firma JWT se configura en `JWT_SECRET`, referenciada por `jwt.secret`.
- Comentarios en español.

## Comandos
- Arrancar: `mvn spring-boot:run` (puerto 8080, requiere PostgreSQL)
- Frontend y API: abrir `http://localhost:8080` tras arrancar Spring Boot.
