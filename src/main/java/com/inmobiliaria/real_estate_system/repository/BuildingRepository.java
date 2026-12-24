package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de torres/cuerpos dentro de un emprendimiento.
 */
@Repository
public interface BuildingRepository extends JpaRepository<Building, Long> {

    /** Lista torres de un emprendimiento. */
    List<Building> findByBrandId(Long brandId);

    /**
     * Trae una torre con su brand cargado en una sola consulta (evita N+1).
     */
    @Query("SELECT b FROM Building b JOIN FETCH b.brand WHERE b.id = :id")
    Optional<Building> findByIdWithBrand(@Param("id") Long id);
}