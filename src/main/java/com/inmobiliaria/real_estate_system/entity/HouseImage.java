package com.inmobiliaria.real_estate_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Imagen asociada a una unidad funcional.
 * {@code objectName} apunta a MinIO o a un path relativo local; nunca guardamos la URL completa.
 *
 * <p>Mapea contra la tabla {@code house_image} creada en V3.</p>
 */
@Entity
@Table(name = "house_image")
@Getter
@Setter
@NoArgsConstructor
public class HouseImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Inmueble al que pertenece la imagen. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "house_id", nullable = false)
    private House house;

    /** Clave del objeto en MinIO o path relativo local. */
    @NotBlank
    @Size(max = 255)
    @Column(name = "object_name", nullable = false, length = 255)
    private String objectName;

    /** Orden de visualización (0 = portada). */
    @NotNull
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.sortOrder == null) this.sortOrder = 0;
    }
}