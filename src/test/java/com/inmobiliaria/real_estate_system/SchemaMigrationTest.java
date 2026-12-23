package com.inmobiliaria.real_estate_system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test de integración que valida que Flyway aplicó las migraciones
 * y que las tablas base existen en el esquema actual.
 *
 * Corre contra la base configurada en application.properties.
 * Si querés aislar los tests de tu base local, ver nota al pie.
 */
@SpringBootTest
@ActiveProfiles("test")
class SchemaMigrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Verifica que la tabla de usuarios exista (creada en V2).
     */
    @Test
    void deberiaExistirTablaUsers() {
        Integer count = contarTabla("users");
        assertThat(count)
                .as("La tabla 'users' debe existir tras aplicar V2")
                .isEqualTo(1);
    }

    /**
     * Verifica que las tablas del dominio inmobiliario existan (creadas en V3).
     */
    @Test
    void deberianExistirTablasDelDominio() {
        String[] tablas = {"brand", "building", "house", "house_image", "appointment"};
        for (String tabla : tablas) {
            Integer count = contarTabla(tabla);
            assertThat(count)
                    .as("La tabla '%s' debe existir tras aplicar V3", tabla)
                    .isEqualTo(1);
        }
    }

    /**
     * Verifica que la FK de appointment -> house esté creada.
     * Esto valida que la migración V3 no se aplicó a medias.
     */
    @Test
    void deberiaExistirForeignKeyAppointmentHouse() {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE table_schema = DATABASE()
                  AND table_name = 'appointment'
                  AND constraint_name = 'fk_appointment_house'
                """,
                Integer.class
        );
        assertThat(count)
                .as("La FK fk_appointment_house debe existir")
                .isEqualTo(1);
    }

    /**
     * Helper: cuenta si una tabla existe en el esquema actual.
     */
    private Integer contarTabla(String tabla) {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
                  AND table_name = ?
                """,
                Integer.class,
                tabla
        );
    }
}