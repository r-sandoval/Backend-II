package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeguridadRolesTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    void autenticarUsuario_CredencialesValidasYRolVeterinario_Exito() {
        String hash = passwordEncoder.encode("VetPass123");
        Usuario vet = Usuario.builder()
                .id(1L)
                .nombre("Dra. Ana")
                .email("ana@petsalud.cl")
                .password(hash)
                .rol(Rol.VETERINARIO)
                .build();
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.of(vet));

        UserDetails details = usuarioDetailsService.loadUserByUsername("ana@petsalud.cl");

        assertEquals("ana@petsalud.cl", details.getUsername());
        assertTrue(passwordEncoder.matches("VetPass123", details.getPassword()));
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("VETERINARIO")));
    }

    @Test
    void autenticarUsuario_PasswordIncorrecto_RechazaCredencial() {
        String hash = passwordEncoder.encode("ClaveCorrecta");
        Usuario cliente = Usuario.builder()
                .id(2L)
                .email("cliente@petsalud.cl")
                .password(hash)
                .rol(Rol.CLIENTE)
                .build();

        UsuarioDetails details = new UsuarioDetails(cliente);

        assertFalse(passwordEncoder.matches("ClaveIncorrecta", details.getPassword()));
    }

    @Test
    void autenticarUsuario_EmailInexistente_LanzaUsernameNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@petsalud.cl")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> usuarioDetailsService.loadUserByUsername("noexiste@petsalud.cl"));
    }

    @Test
    void autorizacion_RolClienteNoPoseeAutoridadAdminNiVeterinario() {
        Usuario cliente = Usuario.builder()
                .id(3L)
                .email("cliente@petsalud.cl")
                .password("hash")
                .rol(Rol.CLIENTE)
                .build();

        UsuarioDetails details = new UsuarioDetails(cliente);

        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("CLIENTE")));
        assertFalse(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN")));
        assertFalse(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("VETERINARIO")));
    }
}
