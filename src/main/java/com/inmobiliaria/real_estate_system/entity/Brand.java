package com.inmobiliaria.real_estate_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Emprendimiento o edificio completo (ej: "Torres de Palermo").
 * Agrupa una o más torres ({@link Building}).
 *
 * <p>Mapea contra la tabla {@code brand} creada en V3.</p>
 */
@Entity
@Table(name = "brand")
@Getter
@Setter
@NoArgsConstructor
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre comercial del emprendimiento. */
    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    /** Barrio o localidad (ej: "Palermo", "CABA"). */
    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String region;

    /** Dirección legal del edificio. */
    @NotBlank
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String address;

    /** Precio promedio de referencia (informativo). */
    @Column(name = "average_price", precision = 14, scale = 2)
    private BigDecimal averagePrice;

    /** Clave del objeto en MinIO o path local, no URL completa. */
    @Size(max = 255)
    @Column(name = "cover_image", length = 255)
    private String coverImage;

    /** Estado del emprendimiento: ACTIVE, INACTIVE, SOLD_OUT. */
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Torres asociadas. Cascada total porque una torre no existe sin su brand. */
    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Building> buildings = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) this.status = "ACTIVE";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}