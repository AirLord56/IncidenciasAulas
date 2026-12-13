# Despliegue de IncidenciasAulas en Render

Copia adaptada a PostgreSQL y a un único servicio web Docker. No contiene datos migrados ni credenciales.

## 1. GitHub
Sube el contenido de esta carpeta a un repositorio, dejando `Dockerfile` y `pom.xml` en la raíz.
Si antes subiste claves o contraseñas a GitHub, cámbialas: borrar una línea no borra el historial.

## 2. PostgreSQL
En https://dashboard.render.com/ crea un servicio Postgres, plan Free si está disponible.
Usa la región elegida también para el servicio web. Anota Hostname interno, Port, Database, Username y Password.
No necesitas publicar el acceso externo para que el backend funcione. Restringe el acceso externo a tu IP si necesitas un cliente SQL; ciérralo después.

## 3. Web Service
En Render, New > Web Service. Conecta el repositorio y selecciona Docker, rama main (o la rama real), la misma región y plan Free.
Deja Root Directory vacío si el Dockerfile está en la raíz. Dockerfile Path: `./Dockerfile`.
En Environment Variables, añade:

| Nombre | Valor |
|---|---|
| DB_URL | jdbc:postgresql://HOST_INTERNO:5432/NOMBRE_BASE |
| DB_USERNAME | Username de Postgres |
| DB_PASSWORD | Password de Postgres |
| JWT_SECRET | Nueva clave aleatoria, por ejemplo 64 caracteres hexadecimales |

El puerto lo asigna Render (normalmente 10000). No es necesario añadir PORT manualmente.
Genera una clave JWT con `openssl rand -hex 32`, o con Python: `python -c "import secrets; print(secrets.token_hex(32))"`.
Usa el hostname interno real, no copies la URL `postgresql://` directamente al campo JDBC.
En el apartado de salud puedes usar `/` como Health Check Path.
Pulsa Deploy y revisa los logs. Hibernate creará las tablas en la base de datos vacía.

## 4. Prueba
Abre la URL HTTPS asignada por Render. Registra una cuenta ficticia, inicia sesión y crea una incidencia de prueba.
Recarga la página y comprueba que la incidencia sigue almacenada.
Para mostrar roles privilegiados, sigue el apartado de primer administrador del README con un cliente PostgreSQL autorizado.
Si pruebas con datos personales, usa exclusivamente datos ficticios.

## 5. Vídeo
Muestra la URL pública, el login, la creación y consulta de una incidencia, y el panel de Render.
Muestra los nombres de las variables de entorno con sus valores secretos ocultos.
Comprueba que el enlace del vídeo funciona para el profesor antes de entregar.

Documentación oficial: https://render.com/docs/web-services y https://render.com/docs/postgresql-creating-connecting

## Cambios frente al proyecto original
- Driver PostgreSQL y variables de entorno para conexión y JWT.
- Frontend trasladado a `src/main/resources/static`; peticiones con URL relativa.
- Acceso público solo a los recursos estáticos y auth; API protegida. Los detalles de usuarios requieren ADMIN.
- Se elimina CORS global abierto, innecesario al compartir origen.
- Dockerfile multi-etapa con Java 21 y Maven, ejecución como usuario no root.
- Se omiten `target/` y los scripts Maven Wrapper incompletos del ZIP original (no incluía `.mvn/`); Docker usa Maven directamente.

La copia requiere compilar y verificar en tu entorno o Render. No se ha ejecutado un despliegue real.
