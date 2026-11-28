package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceImplTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteMedicoService;

    private Mascota mascota;
    private Usuario veterinario;

    @BeforeEach
    void setUp() {
        mascota = Mascota.builder().id(2L).nombre("Milo").especie("Gato").build();
        veterinario = Usuario.builder().id(20L).email("dra@petsalud.cl").rol(Rol.VETERINARIO).build();
    }

    @Test
    @DisplayName("Agregar registro médico asignando mascota, veterinario y fecha")
    void agregarRegistro_exitoso() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Control general")
                .diagnostico("Saludable")
                .tratamiento("Ninguno")
                .build();

        when(mascotaRepository.findById(2L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(20L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class))).thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico guardado = expedienteMedicoService.agregarRegistro(2L, 20L, registro);

        assertNotNull(guardado);
        assertEquals(mascota, guardado.getMascota());
        assertEquals(veterinario, guardado.getVeterinario());
        assertNotNull(guardado.getFecha());
        assertEquals("Saludable", guardado.getDiagnostico());
        verify(expedienteMedicoRepository, times(1)).save(registro);
    }

    @Test
    @DisplayName("Agregar registro falla si la mascota no existe")
    void agregarRegistro_mascotaNoEncontrada() {
        when(mascotaRepository.findById(77L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(77L, 20L, new ExpedienteMedico())
        );

        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(expedienteMedicoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar registro falla si el veterinario no existe")
    void agregarRegistro_veterinarioNoEncontrado() {
        when(mascotaRepository.findById(2L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(77L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(2L, 77L, new ExpedienteMedico())
        );

        assertEquals("Veterinario no encontrado", ex.getMessage());
    }

    @Test
    @DisplayName("Listar registros médicos por mascota y consultar inexistente")
    void listarYBuscarRegistro() {
        ExpedienteMedico exp = ExpedienteMedico.builder().id(1L).mascota(mascota).build();
        when(expedienteMedicoRepository.findByMascotaId(2L)).thenReturn(List.of(exp));
        when(expedienteMedicoRepository.findById(999L)).thenReturn(Optional.empty());

        assertEquals(1, expedienteMedicoService.listarRegistrosPorMascota(2L).size());
        assertTrue(expedienteMedicoService.obtenerRegistroPorId(999L).isEmpty());
    }
}
