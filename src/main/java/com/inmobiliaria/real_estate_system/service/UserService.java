package com.inmobiliaria.real_estate_system.service;

import com.inmobiliaria.real_estate_system.dto.request.UserRegisterRequest;
import com.inmobiliaria.real_estate_system.dto.response.UserResponse;
import com.inmobiliaria.real_estate_system.entity.User;
import com.inmobiliaria.real_estate_system.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de usuarios: registro y búsqueda.
 *
 * <p>El registro hashea la contraseña con BCrypt antes de persistir.
 * No se guarda nunca la contraseña en texto plano.</p>
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un usuario nuevo.
     * Valida que username y email no existan.
     * Por defecto, el rol es USER (el admin se siembra por migración).
     */
    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("El username ya está en uso");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("El email ya está en uso");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setEnabled(true);

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    /** Convierte la entidad a su DTO de respuesta (sin password). */
    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
}