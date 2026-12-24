package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de integración de los repositorios JPA.
 * Usan la base real_estate_test (perfil "test") y Flyway aplica V2/V3 al arrancar.
 * Cada test corre en su propia transacción y se revierte al final (rollback automático).
 *
 * <p>Nota: los tests que verifican {@code existsBy...} o {@code JOIN FETCH} sobre
 * colecciones usan {@code saveAndFlush} y/o {@code entityManager.clear()} para
 * evitar leer entidades cacheadas en el persistence context.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoriesIntegrationTest {

    @Autowired private BrandRepository brandRepository;
    @Autowired private BuildingRepository buildingRepository;
    @Autowired private HouseRepository houseRepository;
    @Autowired private HouseImageRepository houseImageRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Brand brand;
    private Building building;
    private House house;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("enzo_test_" + System.nanoTime());
        user.setEmail("enzo_" + System.nanoTime() + "@test.com");
        user.setPassword("hashed_pass");
        user = userRepository.save(user);

        brand = new Brand();
        brand.setName("Torres de Palermo");
        brand.setRegion("Palermo");
        brand.setAddress("Av. Santa Fe 1234");
        brand.setAveragePrice(new BigDecimal("150000.00"));
        brand = brandRepository.save(brand);

        building = new Building();
        building.setBrand(brand);
        building.setName("Torre Norte");
        building.setTotalFloors(20);
        building = buildingRepository.save(building);

        house = new House();
        house.setBuilding(building);
        house.setUnitLabel("4B");
        house.setType("DEPTO");
        house.setAreaCovered(new BigDecimal("65.00"));
        house.setAreaTotal(new BigDecimal("75.00"));
        house.setTotalPrice(new BigDecimal("120000.00"));
        house.setCurrency("USD");
        house.setExpenses(new BigDecimal("50000.00"));
        house.setBedrooms(2);
        house.setFullBathrooms(1);
        house.setPublished(true);
        house = houseRepository.save(house);
    }

    // ---------- BRAND ----------

    @Test
    void brand_seGuardaYSeRecuperaPorRegion() {
        var resultado = brandRepository.findByRegionIgnoreCase("palermo");
        assertThat(resultado).extracting(Brand::getName).contains("Torres de Palermo");
    }

    @Test
    void brand_seListaPorEstadoActivo() {
        var activos = brandRepository.findByStatusOrderByNameAsc("ACTIVE");
        assertThat(activos).extracting(Brand::getId).contains(brand.getId());
    }

    // ---------- BUILDING ----------

    @Test
    void building_seListaPorBrand() {
        var torres = buildingRepository.findByBrandId(brand.getId());
        assertThat(torres).hasSize(1);
        assertThat(torres.get(0).getName()).isEqualTo("Torre Norte");
    }

    @Test
    void building_findByIdWithBrand_cargaElBrand() {
        var opt = buildingRepository.findByIdWithBrand(building.getId());
        assertThat(opt).isPresent();
        assertThat(opt.get().getBrand().getName()).isEqualTo("Torres de Palermo");
    }

    // ---------- HOUSE ----------

    @Test
    void house_seListaPorTorre() {
        var unidades = houseRepository.findByBuildingId(building.getId());
        assertThat(unidades).hasSize(1);
        assertThat(unidades.get(0).getUnitLabel()).isEqualTo("4B");
    }

    @Test
    void house_findByIdWithDetails_cargaBuildingBrand() {
        HouseImage img = new HouseImage();
        img.setHouse(house);
        img.setObjectName("casas/4b/portada.jpg");
        img.setSortOrder(0);
        houseImageRepository.saveAndFlush(img);

        var opt = houseRepository.findByIdWithDetails(house.getId());
        assertThat(opt).isPresent();
        var h = opt.get();
        assertThat(h.getBuilding().getBrand().getName()).isEqualTo("Torres de Palermo");

        // Las imágenes se consultan aparte (ver nota en HouseRepository)
        var imagenes = houseImageRepository.findByHouseIdOrderBySortOrderAsc(house.getId());
        assertThat(imagenes).hasSize(1);
    }

    @Test
    void house_filtraPublicadasPorRegionYPrecio() {
        Page<House> page = houseRepository.findPublishedByRegionAndPriceRange(
                "Palermo",
                new BigDecimal("100000.00"),
                new BigDecimal("130000.00"),
                PageRequest.of(0, 10)
        );
        assertThat(page.getContent()).extracting(House::getId).contains(house.getId());
    }

    // ---------- HOUSE IMAGE ----------

    @Test
    void houseImage_seListaOrdenadaPorSortOrder() {
        HouseImage i1 = new HouseImage();
        i1.setHouse(house);
        i1.setObjectName("img2.jpg");
        i1.setSortOrder(2);
        houseImageRepository.save(i1);

        HouseImage i0 = new HouseImage();
        i0.setHouse(house);
        i0.setObjectName("img1.jpg");
        i0.setSortOrder(0);
        houseImageRepository.save(i0);

        var imagenes = houseImageRepository.findByHouseIdOrderBySortOrderAsc(house.getId());
        assertThat(imagenes).extracting(HouseImage::getSortOrder).containsExactly(0, 2);
    }

    // ---------- APPOINTMENT ----------

    @Test
    void appointment_seGuardaYSeListaPorEstado() {
        Appointment ap = new Appointment();
        ap.setUser(user);
        ap.setHouse(house);
        ap.setScheduledAt(LocalDateTime.now().plusDays(1));
        ap.setStatus("PENDING");
        appointmentRepository.save(ap);

        Page<Appointment> page = appointmentRepository.findByStatus("PENDING", PageRequest.of(0, 10));
        assertThat(page.getContent()).extracting(Appointment::getId).isNotEmpty();
    }

    @Test
    void appointment_detectaDobleReservaMismoHorario() {
        LocalDateTime cuando = LocalDateTime.now().plusDays(2).withNano(0);

        Appointment ap = new Appointment();
        ap.setUser(user);
        ap.setHouse(house);
        ap.setScheduledAt(cuando);
        ap.setStatus("PENDING");
        appointmentRepository.saveAndFlush(ap);

        assertThat(appointmentRepository.existsByHouseIdAndScheduledAt(house.getId(), cuando)).isTrue();
    }
    // ---------- USER ----------

    @Test
    void user_seBuscaPorUsernameYEmail() {
        assertThat(userRepository.findByUsername(user.getUsername())).isPresent();
        assertThat(userRepository.findByEmail(user.getEmail())).isPresent();
    }
}