package com.inmobiliaria.real_estate_system.repository;

import com.inmobiliaria.real_estate_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de usuarios.
 * La tabla se llama {@code users} (en V2) porque {@code user} es palabra reservada en MySQL.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Busca un usuario por username (útil para login cuando reactivemos Security). */
    Optional<User> findByUsername(String username);

    /** Busca un usuario por email (útil para registro y recuperación). */
    Optional<User> findByEmail(String email);

    /** Verifica si ya existe un username antes de registrar. */
    boolean existsByUsername(String username);

    /** Verifica si ya existe un email antes de registrar. */
    boolean existsByEmail(String email);
}