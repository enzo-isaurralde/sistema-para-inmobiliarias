# Sistema para Inmobiliarias

Portal web público + panel de administración para gestión inmobiliaria.

## Stack

- **Java 21**
- **Spring Boot 4** (versión exacta en `pom.xml`)
- **Maven**
- **Spring Data JPA**
- **MySQL 8** (base local: `real_estate`)
- **Flyway** (migraciones de esquema)
- **HikariCP** (`maximum-pool-size=5`)
- **Spring Security** *(temporalmente deshabilitado — ver sección Seguridad)*

## Prerequisitos

- JDK 21
- Maven 3.9+
- MySQL 8 corriendo en `localhost:3306`
- Una base `real_estate` creada

```sql
CREATE DATABASE real_estate CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
