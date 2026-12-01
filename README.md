# IncidenciasSpring

API REST para registrar y gestionar incidencias del centro (averías en un aula, problemas con equipos…) con autenticación **JWT** y permisos por rol, más un frontend básico en HTML y JavaScript.

## Funcionalidades
- Registro público (siempre con `ROLE_USER`, contraseña cifrada con BCrypt) y login que devuelve un JWT.
- Crear incidencias (el autor se obtiene del token) y consultarlas.
- Un `USER` solo ve sus propias incidencias, en el listado y por id. `TECNICO` y `ADMIN` ven todas.
- `TECNICO` y `ADMIN` cambian el estado (`ABIERTA`, `EN_PROCESO`, `RESUELTA`). Solo `ADMIN` elimina.
- Solo `ADMIN` consulta usuarios y modifica sus roles (se valida en el backend que el rol exista).

## Requisitos
- JDK 21
- MySQL en ejecución (la base de datos `incidencias` se crea sola)
- Navegador y, opcionalmente, Postman; Python 3 para servir el frontend

## Instalación y configuración
1. `git clone <url-del-repositorio>` y entrar en la carpeta.
2. En `src/main/resources/application.properties` ajusta `spring.datasource.username` y `spring.datasource.password`.
3. `jwt.secret` es la clave de firma del token (mínimo 32 caracteres). Al ser fija, un token válido sigue funcionando tras reiniciar la aplicación.

## Ejecución
**Backend:** `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) → `http://localhost:8080`

**Frontend:** `cd frontend && python3 -m http.server 5500` y abrir `http://localhost:5500`. La URL de la API se cambia en `frontend/js/config.js`.

**Primer administrador:** registra un usuario y, en MySQL:
```sql
UPDATE usuario SET roles = 'ROLE_ADMIN' WHERE email = 'admin@test.com';
```
Después, con ese usuario, usa la sección de administración (o `PATCH /usuarios/{id}/roles`) para asignar `ROLE_TECNICO`. El usuario debe volver a iniciar sesión para obtener un token con el nuevo rol.

## Endpoints y permisos
| Método | Ruta | Descripción | Permisos | Respuestas |
|---|---|---|---|---|
| POST | `/auth/register` | Registrar cuenta (`ROLE_USER`) | Público | 201, 400, 409 |
| POST | `/auth/login` | Obtener JWT | Público | 200, 400, 401 |
| POST | `/incidencias` | Crear incidencia (autor = usuario del token) | Autenticado | 201, 400 |
| GET | `/incidencias` | Listar: USER las suyas; TECNICO/ADMIN todas | Autenticado | 200 |
| GET | `/incidencias/{id}` | Consultar una | USER solo si es suya; TECNICO/ADMIN cualquiera | 200, 403, 404 |
| PATCH | `/incidencias/{id}/estado` | Cambiar estado | TECNICO, ADMIN | 200, 400, 403, 404 |
| DELETE | `/incidencias/{id}` | Eliminar | ADMIN | 204, 403, 404 |
| GET | `/usuarios` | Listar usuarios | ADMIN | 200, 403 |
| PATCH | `/usuarios/{id}/roles` | Cambiar rol (`{"rol":"ROLE_TECNICO"}`) | ADMIN | 200, 400, 403, 404 |
| GET | `/usuarios/miperfil` | Datos del usuario autenticado | Autenticado | 200 |

Sin token o con token inválido/caducado, las rutas protegidas devuelven **401**. Con token válido pero sin el rol necesario, **403**.

## Estructura
```
src/main/java/es/iesjuanbosco/matriculasspring/
  config/ controller/ DTO/ entity/ exception/ repository/ service/
frontend/ (index.html, css/, js/)
```

## Uso de inteligencia artificial
- **Herramienta:** Claude (Anthropic).
- **Tipo:** chat (asistente conversacional), no una herramienta integrada en el IDE.
- **Uso:** apoyo para repasar la arquitectura del proyecto del curso y para generar una base de código (backend, frontend y documentación) que he revisado y adaptado.

### Prompts utilizados
Prompts reales de la conversación con la IA, reproducidos tal cual:

1. > Hola, ahorra tokens/creditos cuando sea posible y no afecte a tu funcionamiento o para hacer determinadas tareas de otra forma que lleguen al mismo resultado pero gastando menos tokens.
2. > Crea  un frontend para mi aplicación, que sea compatible y permita hacer todo tipo de consultas (proyecto adjunto en .zip)
3. > Crea un ReadME y un AGENTS.md para mi proyecto que contenga lo siguiente: (texto copiado de los requisitos)
4. > Ayúdame a crear un pequeño guion de tests para hacer en Postman para copiar y pegar y comprobar que efectivamente mi aplicación funciona.


## Problemas encontrados y decisiones técnicas
**Problemas encontrados**
- Cambiar el rol en MySQL y no ver efecto: hay que volver a hacer login, porque el token conserva los roles antiguos.
- Comparar mal el autor: usar == en vez de .equals() con los emails.
- Bucle infinito en el JSON y StackOverflowError: falta @JsonIgnore en la lista del lado "uno".
- mappedBy mal escrito: debe ser el nombre del campo, no de la clase.

**Decisiones técnicas y motivos**
- *Autor desde el token:* `authentication.getName()` (email del subject del JWT). El JSON no tiene campo autor, así que el cliente no puede suplantar a otro usuario.
- *Acceso a incidencias ajenas:* la comprobación está en el service (`IncidenciaService.findById`), comparando el autor con el email autenticado. Devuelve 403 si es ajena y no eres TECNICO/ADMIN, y 404 si no existe.
- *DTOs en lugar de entidades:* `Usuario` tiene la contraseña cifrada; los DTOs evitan exponerla y desacoplan la API de la base de datos.

