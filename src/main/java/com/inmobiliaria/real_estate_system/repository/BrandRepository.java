package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de emprendimientos/edificios.
 */
@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {

    /** Lista emprendimientos por barrio/región. */
    List<Brand> findByRegionIgnoreCase(String region);

    /** Lista emprendimientos por estado (ACTIVE, INACTIVE, SOLD_OUT). */
    List<Brand> findByStatus(String status);

    /** Lista emprendimientos activos ordenados por nombre. */
    List<Brand> findByStatusOrderByNameAsc(String status);
}