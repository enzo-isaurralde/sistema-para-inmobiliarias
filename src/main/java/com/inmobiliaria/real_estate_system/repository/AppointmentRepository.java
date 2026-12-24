package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de citas de visita.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Lista citas de un usuario. */
    List<Appointment> findByUserId(Long userId);

    /** Lista citas de una unidad. */
    List<Appointment> findByHouseId(Long houseId);

    /** Lista citas por estado (PENDING, APPROVED, REJECTED, CANCELLED). */
    Page<Appointment> findByStatus(String status, Pageable pageable);

    /** Lista citas de un usuario por estado. */
    List<Appointment> findByUserIdAndStatus(Long userId, String status);

    /**
     * Trae una cita con usuario y casa cargados (evita N+1 en el panel admin).
     */
    @Query("""
           SELECT a FROM Appointment a
           JOIN FETCH a.user
           JOIN FETCH a.house h
           JOIN FETCH h.building b
           JOIN FETCH b.brand
           WHERE a.id = :id
           """)
    Optional<Appointment> findByIdWithDetails(@Param("id") Long id);

    /**
     * Verifica si ya existe una cita en el mismo horario para la misma casa.
     * Usa COUNT explícito en lugar de query derivada para evitar problemas de flush
     * dentro de transacciones de test.
     */
    @Query("""
           SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
           FROM Appointment a
           WHERE a.house.id = :houseId
             AND a.scheduledAt = :scheduledAt
           """)
    boolean existsByHouseIdAndScheduledAt(@Param("houseId") Long houseId,
                                          @Param("scheduledAt") LocalDateTime scheduledAt);
}