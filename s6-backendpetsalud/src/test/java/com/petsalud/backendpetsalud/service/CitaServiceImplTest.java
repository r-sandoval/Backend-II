package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascota;
    private Usuario veterinario;

    @BeforeEach
    void setUp() {
        veterinario = Usuario.builder()
                .id(10L)
                .email("vet@petsalud.cl")
                .rol(Rol.VETERINARIO)
                .build();

        mascota = Mascota.builder()
                .id(1L)
                .nombre("Luna")
                .especie("Perro")
                .build();
    }

    @Test
    @DisplayName("Agendar cita exitosamente con estado Agendada")
    void agendarCita_exitoso() {
        LocalDateTime fecha = LocalDateTime.now().plusDays(1);
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> {
            Cita c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });

        Cita creada = citaService.agendarCita(1L, 10L, fecha, "Control anual");

        assertNotNull(creada);
        assertEquals("Agendada", creada.getEstado());
        assertEquals("Control anual", creada.getMotivo());
        assertEquals(mascota, creada.getMascota());
        assertEquals(veterinario, creada.getVeterinario());
        verify(citaRepository, times(1)).save(any(Cita.class));
    }

    @Test
    @DisplayName("Agendar cita falla cuando la mascota no existe")
    void agendarCita_mascotaNoEncontrada() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 10L, LocalDateTime.now().plusDays(1), "Vacuna")
        );

        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agendar cita falla cuando el veterinario no existe")
    void agendarCita_veterinarioNoEncontrado() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(1L, 99L, LocalDateTime.now().plusDays(1), "Vacuna")
        );

        assertEquals("Veterinario no encontrado", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar estado de cita existente")
    void actualizarEstadoCita_exitoso() {
        Cita existente = Cita.builder().id(5L).estado("Agendada").mascota(mascota).veterinario(veterinario).build();
        when(citaRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita actualizada = citaService.actualizarEstadoCita(5L, "Completada");

        assertEquals("Completada", actualizada.getEstado());
        verify(citaRepository).save(existente);
    }

    @Test
    @DisplayName("Actualizar estado falla si la cita no existe")
    void actualizarEstadoCita_noEncontrada() {
        when(citaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> citaService.actualizarEstadoCita(404L, "Cancelada"));
    }

    @Test
    @DisplayName("Listar citas por mascota")
    void listarCitasPorMascota_exitoso() {
        when(citaRepository.findByMascotaId(1L)).thenReturn(List.of(Cita.builder().id(1L).mascota(mascota).build()));

        List<Cita> lista = citaService.listarCitasPorMascota(1L);

        assertEquals(1, lista.size());
        verify(citaRepository).findByMascotaId(1L);
    }
}
