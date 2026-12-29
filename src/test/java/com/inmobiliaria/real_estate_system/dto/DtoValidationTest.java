package com.inmobiliaria.real_estate_system.dto;

import com.inmobiliaria.real_estate_system.dto.request.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de validación de DTOs con Jakarta Bean Validation.
 * No levantan el contexto de Spring: son tests unitarios puros.
 */
class DtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    // ---------- BrandRequest ----------

    @Test
    void brandRequest_validoNoTieneErrores() {
        BrandRequest req = new BrandRequest();
        req.setName("Torres de Palermo");
        req.setRegion("Palermo");
        req.setAddress("Av. Santa Fe 1234");
        req.setAveragePrice(new BigDecimal("150000"));
        req.setStatus("ACTIVE");

        Set<ConstraintViolation<BrandRequest>> violations = validator.validate(req);
        assertThat(violations).isEmpty();
    }

    @Test
    void brandRequest_sinNombreEsInvalido() {
        BrandRequest req = new BrandRequest();
        req.setRegion("Palermo");
        req.setAddress("Av. Santa Fe 1234");

        Set<ConstraintViolation<BrandRequest>> violations = validator.validate(req);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("name");
    }

    @Test
    void brandRequest_estadoInvalidoEsRechazado() {
        BrandRequest req = new BrandRequest();
        req.setName("X");
        req.setRegion("Palermo");
        req.setAddress("Calle 1");
        req.setStatus("PENDING"); // no permitido

        Set<ConstraintViolation<BrandRequest>> violations = validator.validate(req);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("status");
    }

    // ---------- HouseRequest ----------

    @Test
    void houseRequest_validoNoTieneErrores() {
        HouseRequest req = new HouseRequest();
        req.setBuildingId(1L);
        req.setType("DEPTO");
        req.setAreaTotal(new BigDecimal("75"));
        req.setTotalPrice(new BigDecimal("120000"));
        req.setCurrency("USD");

        Set<ConstraintViolation<HouseRequest>> violations = validator.validate(req);
        assertThat(violations).isEmpty();
    }

    @Test
    void houseRequest_precioCeroEsInvalido() {
        HouseRequest req = new HouseRequest();
        req.setBuildingId(1L);
        req.setType("DEPTO");
        req.setAreaTotal(new BigDecimal("75"));
        req.setTotalPrice(BigDecimal.ZERO);

        Set<ConstraintViolation<HouseRequest>> violations = validator.validate(req);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("totalPrice");
    }

    // ---------- AppointmentRequest ----------

    @Test
    void appointmentRequest_fechaPasadaEsInvalida() {
        AppointmentRequest req = new AppointmentRequest();
        req.setHouseId(1L);
        req.setScheduledAt(LocalDateTime.now().minusDays(1));

        Set<ConstraintViolation<AppointmentRequest>> violations = validator.validate(req);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("scheduledAt");
    }

    @Test
    void appointmentRequest_fechaFuturaEsValida() {
        AppointmentRequest req = new AppointmentRequest();
        req.setHouseId(1L);
        req.setScheduledAt(LocalDateTime.now().plusDays(2).withNano(0));

        Set<ConstraintViolation<AppointmentRequest>> violations = validator.validate(req);
        assertThat(violations).isEmpty();
    }
}