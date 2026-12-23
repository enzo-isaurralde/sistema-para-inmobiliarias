# Sistema para Inmobiliarias

Portal web público + panel de administración para gestión inmobiliaria.

> 🚧 **En desarrollo.** La estructura base y la conexión a MySQL están listas. La API y el frontend todavía no.

## Stack

- Java 21
- Spring Boot 4 (versión exacta en `pom.xml`)
- Maven
- Spring Data JPA + HikariCP (`maximum-pool-size=5`)
- MySQL 8
- Flyway (migraciones de esquema)
- Spring Security

## Prerrequisitos

- JDK 21
- MySQL 8 en `localhost:3306`

## Cómo correr el proyecto

1. Clonar el repo:

   ```bash
   git clone https://github.com/enzo-isaurralde/sistema-para-inmobiliarias.git
   cd sistema-para-inmobiliarias
   ```

2. Crear la base de datos:

   ```sql
   CREATE DATABASE real_estate CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. Definir la contraseña de MySQL como variable de entorno (el usuario configurado es `root`):

   ```bash
   export DB_PASSWORD='tu_password'
   ```

4. Levantar la app:

   ```bash
   ./mvnw spring-boot:run
   ```

La app queda en `http://localhost:8080`. Al iniciar, Flyway aplica las migraciones de `src/main/resources/db/migration`.

## Tests

```bash
./mvnw test
```

Necesitan MySQL corriendo y la variable `DB_PASSWORD` definida.

## Estructura del proyecto

```text
com.inmobiliaria.real_estate_system
├── config          # Configuración (CORS, beans)
├── controller
│   ├── portal      # API pública
│   └── admin       # API del panel de administración
├── service         # Lógica de negocio
├── repository      # Spring Data JPA
├── entity          # Entidades JPA
├── dto             # Objetos de transferencia
├── security        # Seguridad
└── common          # Utilidades y respuesta unificada
```

## Modelo de datos (planificado)

```mermaid
erDiagram
    BRAND ||--o{ BUILDING : tiene
    BUILDING ||--o{ HOUSE : contiene
    USER ||--o{ APPOINTMENT : agenda
    HOUSE ||--o{ APPOINTMENT : recibe
```

`brand` es el edificio, `building` la torre y `house` el inmueble.

## API (planificada)

### Portal (público)

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/portal/houses` | Listado paginado con filtros (región, precio, tipo) |
| GET | `/api/portal/houses/{id}` | Detalle de propiedad |
| POST | `/api/portal/appointments` | Agendar visita |

### Panel de administración

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/api/admin/houses` | Publicar propiedad |
| PUT | `/api/admin/houses/{id}/status` | Publicar / despublicar |
| GET | `/api/admin/appointments` | Listar citas |
| PUT | `/api/admin/appointments/{id}/approve` | Aprobar cita |
| GET | `/api/admin/stats/daily` | Estadísticas diarias |

### Formato de respuesta

```json
{
  "code": 200,
  "message": "OK",
  "data": {}
}
```

## Seguridad

Por ahora se usa la configuración por defecto de Spring Security: usuario `user` y una contraseña que se genera en la consola en cada arranque.

Pendiente:

- Crear un usuario administrador
- Autenticación con JWT y roles (`ADMIN`, `AGENT`, `USER`)
- Proteger `/api/admin/**` por rol

## Roadmap

- [x] Proyecto Spring Boot y estructura de paquetes
- [x] Conexión a MySQL local
- [ ] Migraciones Flyway (en curso)
- [ ] Entidades y repositorios
- [ ] API del portal
- [ ] API de administración
- [ ] Seguridad con JWT y roles
- [ ] Carga de imágenes (MinIO o local)
- [ ] Frontend (Vue, a confirmar)
- [ ] Docker y deploy
