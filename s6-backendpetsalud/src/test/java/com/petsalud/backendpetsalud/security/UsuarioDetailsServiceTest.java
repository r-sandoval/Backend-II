package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    @Test
    @DisplayName("Cargar usuario existente retorna UsuarioDetails con su rol como authority")
    void loadUserByUsername_exitoso() {
        Usuario vet = Usuario.builder()
                .id(1L)
                .email("vet@petsalud.cl")
                .password("$2a$10$hashDeEjemplo")
                .rol(Rol.VETERINARIO)
                .build();

        when(usuarioRepository.findByEmail("vet@petsalud.cl")).thenReturn(Optional.of(vet));

        UserDetails details = usuarioDetailsService.loadUserByUsername("vet@petsalud.cl");

        assertNotNull(details);
        assertEquals("vet@petsalud.cl", details.getUsername());
        assertEquals("$2a$10$hashDeEjemplo", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("VETERINARIO")));
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
        assertTrue(details.isEnabled());
    }

    @Test
    @DisplayName("Cargar usuario inexistente lanza UsernameNotFoundException")
    void loadUserByUsername_noEncontrado() {
        when(usuarioRepository.findByEmail("noexiste@petsalud.cl")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("noexiste@petsalud.cl")
        );

        assertTrue(ex.getMessage().contains("noexiste@petsalud.cl"));
    }
}
