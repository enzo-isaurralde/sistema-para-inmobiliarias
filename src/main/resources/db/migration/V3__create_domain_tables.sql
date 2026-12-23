-- ============================================================
-- V3: Tablas del dominio inmobiliario (Argentina)
-- Relaciones:
--   brand (edificio/emprendimiento) 1-N building (torre)
--   building 1-N house (inmueble/unidad funcional)
--   house 1-N house_image
--   user 1-N appointment N-1 house
-- ============================================================

-- 1. Edificios / Emprendimientos
--    "brand" agrupa un complejo (ej: "Torres de Palermo")
CREATE TABLE brand (
                       id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name            VARCHAR(150) NOT NULL COMMENT 'Nombre comercial del emprendimiento',
                       region          VARCHAR(100) NOT NULL COMMENT 'Barrio o localidad (ej: Palermo, CABA)',
                       address         VARCHAR(255) NOT NULL COMMENT 'Dirección legal del edificio',
                       average_price   DECIMAL(14, 2) COMMENT 'Precio promedio de referencia (informativo)',
                       cover_image     VARCHAR(255) COMMENT 'Nombre del objeto en MinIO/local, no URL completa',
                       status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE, INACTIVE, SOLD_OUT',
                       created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       INDEX idx_brand_region (region),
                       INDEX idx_brand_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Emprendimiento o edificio completo. Agrupa torres.';

-- 2. Torres / Cuerpos dentro de un brand
--    Un edificio puede tener varias torres (ej: Torre Norte, Torre Sur)
CREATE TABLE building (
                          id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                          brand_id        BIGINT NOT NULL,
                          name            VARCHAR(100) NOT NULL COMMENT 'Ej: Torre Norte, Cuerpo A',
                          total_floors    INT COMMENT 'Cantidad de pisos de esta torre',
                          created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          CONSTRAINT fk_building_brand FOREIGN KEY (brand_id)
                              REFERENCES brand (id) ON DELETE CASCADE,
                          INDEX idx_building_brand (brand_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Torre o cuerpo dentro de un emprendimiento.';

-- 3. Inmuebles (unidades funcionales)
--    Campos alineados con lo que exigen portales como Mercado Libre
--    y con la realidad administrativa argentina (expensas, ABL, etc.)
CREATE TABLE house (
                       id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                       building_id     BIGINT NOT NULL,
                       unit_label      VARCHAR(20) COMMENT 'Identificador de unidad (ej: 4B, PB-2)',
                       type            VARCHAR(50) NOT NULL COMMENT 'DEPTO, CASA, PH, LOCAL, COCHERA, BAULERA',
                       area_covered    DECIMAL(10, 2) COMMENT 'Superficie cubierta en m2',
                       area_total      DECIMAL(10, 2) NOT NULL COMMENT 'Superficie total en m2 (cubierta + descubierta)',
                       total_price     DECIMAL(14, 2) NOT NULL COMMENT 'Precio de venta o alquiler',
                       currency        VARCHAR(10) NOT NULL DEFAULT 'USD' COMMENT 'USD, ARS',
                       expenses        DECIMAL(14, 2) COMMENT 'Expensas mensuales estimadas (gasto común)',
                       orientation     VARCHAR(20) COMMENT 'N, S, E, O, NE, NO, SE, SO',
                       floor           INT COMMENT 'Piso de la unidad',
                       bedrooms        INT COMMENT 'Dormitorios',
                       full_bathrooms  INT COMMENT 'Baños completos',
                       parking_lots    INT DEFAULT 0 COMMENT 'Cocheras (0 si no tiene)',
                       storage_units   INT DEFAULT 0 COMMENT 'Bauleras / bodegas',
                       furnished       BOOLEAN DEFAULT FALSE COMMENT 'Amoblado (Sí/No)',
                       pets_allowed    BOOLEAN DEFAULT FALSE COMMENT 'Acepta mascotas (Sí/No)',
                       description     TEXT COMMENT 'Descripción libre para el aviso',
                       published       BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'TRUE = visible en portal público',
                       created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT fk_house_building FOREIGN KEY (building_id)
                           REFERENCES building (id) ON DELETE CASCADE,
                       INDEX idx_house_building (building_id),
                       INDEX idx_house_published (published),
                       INDEX idx_house_type (type),
                       INDEX idx_house_price (total_price),
                       INDEX idx_house_region (building_id, published)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Unidad funcional. Incluye expensas, cocheras y atributos de publicación.';

-- 4. Imágenes del inmueble
--    object_name apunta a MinIO o path local. La URL se arma en el servicio.
CREATE TABLE house_image (
                             id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                             house_id        BIGINT NOT NULL,
                             object_name     VARCHAR(255) NOT NULL COMMENT 'Clave del objeto en MinIO o path relativo local',
                             sort_order      INT NOT NULL DEFAULT 0 COMMENT 'Orden de visualización (0 = portada)',
                             created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             CONSTRAINT fk_house_image_house FOREIGN KEY (house_id)
                                 REFERENCES house (id) ON DELETE CASCADE,
                             INDEX idx_house_image_house (house_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Imágenes asociadas a una unidad.';

-- 5. Citas de visita
--    status: PENDING, APPROVED, REJECTED, CANCELLED
CREATE TABLE appointment (
                             id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                             user_id         BIGINT NOT NULL,
                             house_id        BIGINT NOT NULL,
                             scheduled_at    DATETIME NOT NULL COMMENT 'Fecha y hora de la visita',
                             status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                             notes           VARCHAR(500) COMMENT 'Notas del agente o del solicitante',
                             created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             CONSTRAINT fk_appointment_user FOREIGN KEY (user_id)
                                 REFERENCES users (id) ON DELETE CASCADE,
                             CONSTRAINT fk_appointment_house FOREIGN KEY (house_id)
                                 REFERENCES house (id) ON DELETE CASCADE,
                             INDEX idx_appointment_user (user_id),
                             INDEX idx_appointment_house (house_id),
                             INDEX idx_appointment_status (status),
                             INDEX idx_appointment_scheduled (scheduled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Citas para visitar un inmueble.';