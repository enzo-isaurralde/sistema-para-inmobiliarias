package com.inmobiliaria.real_estate_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Unidad funcional (inmueble). Mapea contra la tabla {@code house} creada en V3.
 *
 * <p>Incluye atributos de publicación argentinos: expensas, cocheras,
 * bauleras, mascotas y amoblado.</p>
 */
@Entity
@Table(name = "house")
@Getter
@Setter
@NoArgsConstructor
public class House {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Torre a la que pertenece la unidad. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    /** Identificador de unidad (ej: "4B", "PB-2"). */
    @Size(max = 20)
    @Column(name = "unit_label", length = 20)
    private String unitLabel;

    /** Tipo: DEPTO, CASA, PH, LOCAL, COCHERA, BAULERA. */
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String type;

    /** Superficie cubierta en m2 (opcional). */
    @Column(name = "area_covered", precision = 10, scale = 2)
    private BigDecimal areaCovered;

    /** Superficie total en m2 (cubierta + descubierta). */
    @NotNull
    @PositiveOrZero
    @Column(name = "area_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal areaTotal;

    /** Precio de venta o alquiler. */
    @NotNull
    @PositiveOrZero
    @Column(name = "total_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPrice;

    /** Moneda: USD o ARS. */
    @Size(max = 10)
    @Column(nullable = false, length = 10)
    private String currency = "USD";

    /** Expensas mensuales estimadas (gasto común). */
    @Column(precision = 14, scale = 2)
    private BigDecimal expenses;

    /** Orientación: N, S, E, O, NE, NO, SE, SO. */
    @Size(max = 20)
    @Column(length = 20)
    private String orientation;

    /** Piso de la unidad. */
    private Integer floor;

    /** Dormitorios. */
    private Integer bedrooms;

    /** Baños completos. */
    @Column(name = "full_bathrooms")
    private Integer fullBathrooms;

    /** Cocheras (0 si no tiene). */
    @Column(name = "parking_lots")
    private Integer parkingLots = 0;

    /** Bauleras / bodegas. */
    @Column(name = "storage_units")
    private Integer storageUnits = 0;

    /** Amoblado (Sí/No). */
    @Column(nullable = false)
    private Boolean furnished = false;

    /** Acepta mascotas (Sí/No). */
    @Column(name = "pets_allowed", nullable = false)
    private Boolean petsAllowed = false;

    /** Descripción libre para el aviso. */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** TRUE = visible en portal público. */
    @Column(nullable = false)
    private Boolean published = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Imágenes asociadas. */
    @OneToMany(mappedBy = "house", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<HouseImage> images = new ArrayList<>();

    /** Citas de visita sobre esta unidad. */
    @OneToMany(mappedBy = "house", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.currency == null) this.currency = "USD";
        if (this.parkingLots == null) this.parkingLots = 0;
        if (this.storageUnits == null) this.storageUnits = 0;
        if (this.furnished == null) this.furnished = false;
        if (this.petsAllowed == null) this.petsAllowed = false;
        if (this.published == null) this.published = false;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}