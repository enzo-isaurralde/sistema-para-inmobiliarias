package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.House;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de unidades funcionales (inmuebles).
 *
 * <p>Nota de diseño: las consultas de detalle traen el padre ({@code building -> brand})
 * pero NO las colecciones hijas ({@code images}, {@code appointments}). Esas se consultan
 * aparte con su repositorio para evitar {@code MultipleBagFetchException} y problemas de
 * caché de primer nivel en tests con {@code @Transactional}.</p>
 */
@Repository
public interface HouseRepository extends JpaRepository<House, Long> {

    /** Lista unidades de una torre. */
    List<House> findByBuildingId(Long buildingId);

    /** Lista unidades publicadas (visibles en el portal público). */
    Page<House> findByPublishedTrue(Pageable pageable);

    /** Lista unidades de una torre publicadas. */
    List<House> findByBuildingIdAndPublishedTrue(Long buildingId);

    /**
     * Detalle de una unidad con su torre y brand cargados en una sola consulta.
     * Las imágenes se cargan aparte con {@code HouseImageRepository.findByHouseIdOrderBySortOrderAsc}.
     */
    @Query("""
           SELECT h FROM House h
           JOIN FETCH h.building b
           JOIN FETCH b.brand
           WHERE h.id = :id
           """)
    Optional<House> findByIdWithDetails(@Param("id") Long id);

    /**
     * Filtro por región y rango de precio (versión inicial).
     * Cuando la 2.3 sume filtros dinámicos complejos, esto se puede mover a Specification.
     */
    @Query("""
           SELECT h FROM House h
           JOIN h.building b
           JOIN b.brand br
           WHERE h.published = true
             AND br.region = :region
             AND h.totalPrice BETWEEN :minPrice AND :maxPrice
           """)
    Page<House> findPublishedByRegionAndPriceRange(
            @Param("region") String region,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
}