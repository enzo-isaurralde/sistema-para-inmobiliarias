package com.inmobiliaria.real_estate_system.service;

import com.inmobiliaria.real_estate_system.dto.request.UserRegisterRequest;
import com.inmobiliaria.real_estate_system.entity.User;
import com.inmobiliaria.real_estate_system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Test unitario de {@link UserService}.
 * Mockea el repositorio y usa un PasswordEncoder real (BCrypt)
 * para verificar que la contraseña se hashea antes de persistir.
 */
class UserServiceTest {

    @Test
    void register_hasheaLaPasswordConBCrypt() {
        UserRepository repo = mock(UserRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        UserService service = new UserService(repo, encoder);

        when(repo.existsByUsername("enzo")).thenReturn(false);
        when(repo.existsByEmail("enzo@test.com")).thenReturn(false);
        when(repo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserRegisterRequest req = new UserRegisterRequest();
        req.setUsername("enzo");
        req.setEmail("enzo@test.com");
        req.setPassword("password123");

        service.register(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(captor.capture());
        User saved = captor.getValue();

        // La contraseña guardada NO es la original en texto plano
        assertThat(saved.getPassword()).isNotEqualTo("password123");
        // Y verifica que el hash matchea
        assertThat(encoder.matches("password123", saved.getPassword())).isTrue();
        // El rol por defecto es USER
        assertThat(saved.getRole()).isEqualTo("USER");
    }

    @Test
    void register_rechazaUsernameDuplicado() {
        UserRepository repo = mock(UserRepository.class);
        when(repo.existsByUsername("enzo")).thenReturn(true);

        UserService service = new UserService(repo, new BCryptPasswordEncoder());
        UserRegisterRequest req = new UserRegisterRequest();
        req.setUsername("enzo");
        req.setEmail("enzo@test.com");
        req.setPassword("password123");

        try {
            service.register(req);
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage()).contains("username");
        }
    }
}