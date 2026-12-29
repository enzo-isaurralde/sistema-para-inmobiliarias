package com.inmobiliaria.real_estate_system.service;

import com.inmobiliaria.real_estate_system.dto.request.UserLoginRequest;
import com.inmobiliaria.real_estate_system.dto.request.UserRegisterRequest;
import com.inmobiliaria.real_estate_system.dto.response.AuthResponse;
import com.inmobiliaria.real_estate_system.entity.User;
import com.inmobiliaria.real_estate_system.repository.UserRepository;
import com.inmobiliaria.real_estate_system.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación: registro y login.
 * Devuelve el JWT + datos básicos del usuario.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       UserService userService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    /** Login: valida credenciales y devuelve JWT. */
    @Transactional(readOnly = true)
    public AuthResponse login(UserLoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Credenciales inválidas");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new IllegalArgumentException("Usuario deshabilitado");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new AuthResponse(token, userService.toResponse(user));
    }

    /** Registro: delega en UserService y devuelve JWT. */
    @Transactional
    public AuthResponse register(UserRegisterRequest request) {
        var created = userService.register(request);
        String token = jwtService.generateToken(created.username(), created.role());
        return new AuthResponse(token, created);
    }
}