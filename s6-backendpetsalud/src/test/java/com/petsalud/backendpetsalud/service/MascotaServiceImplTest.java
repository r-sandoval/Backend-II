package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceImplTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario propietario;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder()
                .id(3L)
                .email("cliente@petsalud.cl")
                .rol(Rol.CLIENTE)
                .build();
    }

    @Test
    @DisplayName("Registrar mascota asignándola a un propietario existente")
    void registrarMascota_exitoso() {
        Mascota mascota = Mascota.builder()
                .nombre("Toby")
                .especie("Perro")
                .raza("Beagle")
                .sexo("Macho")
                .fechaNacimiento(LocalDate.of(2022, 5, 10))
                .build();

        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota registrada = mascotaService.registrarMascota(mascota, 3L);

        assertNotNull(registrada);
        assertEquals(propietario, registrada.getPropietario());
        assertEquals("Toby", registrada.getNombre());
        verify(mascotaRepository).save(mascota);
    }

    @Test
    @DisplayName("Registrar mascota falla si el propietario no existe")
    void registrarMascota_propietarioNoEncontrado() {
        when(usuarioRepository.findById(88L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(new Mascota(), 88L)
        );

        assertEquals("Propietario no encontrado", ex.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar datos de mascota existente")
    void actualizarMascota_exitoso() {
        Mascota actual = Mascota.builder().id(1L).nombre("Viejo").especie("Perro").build();
        Mascota cambios = Mascota.builder()
                .nombre("Rocky")
                .especie("Perro")
                .raza("Pastor")
                .sexo("Macho")
                .fechaNacimiento(LocalDate.of(2021, 1, 15))
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota resultado = mascotaService.actualizarMascota(1L, cambios);

        assertEquals("Rocky", resultado.getNombre());
        assertEquals("Pastor", resultado.getRaza());
        verify(mascotaRepository).save(actual);
    }

    @Test
    @DisplayName("Actualizar mascota inexistente lanza excepción")
    void actualizarMascota_noEncontrada() {
        when(mascotaRepository.findById(500L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> mascotaService.actualizarMascota(500L, new Mascota()));
    }

    @Test
    @DisplayName("Listar mascotas por propietario")
    void listarMascotasPorPropietario_exitoso() {
        when(mascotaRepository.findByPropietarioId(3L)).thenReturn(List.of(Mascota.builder().id(1L).propietario(propietario).build()));

        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(3L);

        assertEquals(1, mascotas.size());
    }
}
