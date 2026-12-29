package com.inmobiliaria.real_estate_system.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test unitario de {@link JwtService}.
 * No levanta Spring: instancia el servicio con una clave fija.
 */
class JwtServiceTest {

    private static final String SECRET =
            "clave-secreta-de-prueba-con-mas-de-32-caracteres-para-HS256";
    private static final long EXP_MS = 60_000; // 1 minuto

    private final JwtService jwtService = new JwtService(SECRET, EXP_MS);

    @Test
    void generaYExtraeUsernameYRole() {
        String token = jwtService.generateToken("enzo", "ADMIN");

        assertThat(jwtService.extractUsername(token)).isEqualTo("enzo");
        assertThat(jwtService.extractRole(token)).isEqualTo("ADMIN");
        assertThat(jwtService.isValid(token)).isTrue();
    }

    @Test
    void tokenConFirmaInvalidaNoEsValido() {
        String token = jwtService.generateToken("enzo", "ADMIN");
        // Modifico un carácter del token para romper la firma
        String tokenRoto = token.substring(0, token.length() - 1) + "X";

        assertThat(jwtService.isValid(tokenRoto)).isFalse();
    }

    @Test
    void tokenVencidoNoEsValido() {
        // Genero con expiración negativa: ya nace vencido
        JwtService expired = new JwtService(SECRET, -1_000);
        String token = expired.generateToken("enzo", "ADMIN");

        assertThat(expired.isValid(token)).isFalse();
    }
}