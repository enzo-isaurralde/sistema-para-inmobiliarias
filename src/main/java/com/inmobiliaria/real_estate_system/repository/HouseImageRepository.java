package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.HouseImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de imágenes de unidades funcionales.
 */
@Repository
public interface HouseImageRepository extends JpaRepository<HouseImage, Long> {

    /** Lista imágenes de una unidad ordenadas por sortOrder. */
    List<HouseImage> findByHouseIdOrderBySortOrderAsc(Long houseId);

    /** Borra todas las imágenes de una unidad (útil al editar la galería). */
    void deleteByHouseId(Long houseId);
}