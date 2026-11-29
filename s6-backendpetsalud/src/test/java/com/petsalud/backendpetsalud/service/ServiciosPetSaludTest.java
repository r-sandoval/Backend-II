package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiciosPetSaludTest {

    @Mock private CitaRepository citaRepository;
    @Mock private ExpedienteMedicoRepository expedienteMedicoRepository;
    @Mock private MascotaRepository mascotaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private VentaRepository ventaRepository;
    @Mock private ProductoRepository productoRepository;

    @InjectMocks private CitaServiceImpl citaService;
    @InjectMocks private ExpedienteMedicoServiceImpl expedienteMedicoService;
    @InjectMocks private MascotaServiceImpl mascotaService;
    @InjectMocks private VentaServiceImpl ventaService;
    @InjectMocks private ProductoServiceImpl productoService;
    @InjectMocks private UsuarioServiceImpl usuarioService;

    private Mascota mascota;
    private Usuario veterinario;
    private Usuario propietario;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder().id(1L).nombre("Cliente Uno").build();
        veterinario = Usuario.builder().id(2L).nombre("Vet Uno").build();
        mascota = Mascota.builder().id(10L).nombre("Max").especie("Perro").propietario(propietario).build();
    }

    @Test
    void agendarCita_DatosValidos_RetornaCitaAgendada() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 11, 0);
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.agendarCita(10L, 2L, fecha, "Control");

        assertNotNull(resultado);
        assertEquals("Agendada", resultado.getEstado());
        assertEquals("Control", resultado.getMotivo());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void agendarCita_MascotaInexistente_LanzaExcepcion() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 2L, LocalDateTime.now().plusDays(1), "Control"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void actualizarEstadoCita_CitaExistente_ActualizaEstado() {
        Cita cita = Cita.builder().id(5L).estado("Agendada").build();
        when(citaRepository.findById(5L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita actualizada = citaService.actualizarEstadoCita(5L, "Completada");

        assertEquals("Completada", actualizada.getEstado());
    }

    @Test
    void agregarRegistroExpediente_DatosValidos_GuardaConFechaYVeterinario() {
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .descripcion("Revisión")
                .diagnostico("Otitis")
                .tratamiento("Antibiótico")
                .build();
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class))).thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico guardado = expedienteMedicoService.agregarRegistro(10L, 2L, registro);

        assertNotNull(guardado.getFecha());
        assertEquals("Otitis", guardado.getDiagnostico());
        assertEquals(veterinario, guardado.getVeterinario());
        assertEquals(mascota, guardado.getMascota());
    }

    @Test
    void agregarRegistroExpediente_VeterinarioInexistente_LanzaExcepcion() {
        ExpedienteMedico registro = ExpedienteMedico.builder().diagnostico("Otitis").build();
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(10L, 99L, registro));
    }

    @Test
    void registrarMascota_PropietarioExiste_AsignaPropietarioYGuarda() {
        Mascota nueva = Mascota.builder().nombre("Luna").especie("Gato").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota guardada = mascotaService.registrarMascota(nueva, 1L);

        assertEquals(propietario, guardada.getPropietario());
        assertEquals("Luna", guardada.getNombre());
    }

    @Test
    void actualizarMascota_IdNoExiste_LanzaExcepcion() {
        Mascota cambios = Mascota.builder().nombre("Luna").build();
        when(mascotaRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(77L, cambios));
    }

    @Test
    void realizarVenta_ConStockSuficiente_CalculaTotalYDescuentaStock() {
        Producto p1 = Producto.builder().id(1L).nombre("Alimento").precio(new BigDecimal("10000")).stock(5).build();
        Producto p2 = Producto.builder().id(2L).nombre("Collar").precio(new BigDecimal("5000")).stock(3).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(productoRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(p1, p2));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta venta = ventaService.realizarVenta(1L, List.of(1L, 2L));

        assertEquals(new BigDecimal("15000"), venta.getTotal());
        assertEquals(4, p1.getStock());
        assertEquals(2, p2.getStock());
        assertEquals(propietario, venta.getUsuario());
    }

    @Test
    void realizarVenta_SinStock_LanzaExcepcion() {
        Producto sinStock = Producto.builder().id(1L).nombre("Vacuna").precio(new BigDecimal("8000")).stock(0).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(productoRepository.findAllById(List.of(1L))).thenReturn(List.of(sinStock));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(1L)));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void agendarCita_VeterinarioInexistente_LanzaExcepcion() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(10L, 99L, LocalDateTime.now().plusDays(1), "Control"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void actualizarEstadoCita_CitaInexistente_LanzaExcepcion() {
        when(citaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(999L, "Cancelada"));
    }

    @Test
    void listarCitasPorMascota_RetornaCitasAsociadas() {
        Cita cita = Cita.builder().id(1L).mascota(mascota).veterinario(veterinario).estado("Agendada").build();
        when(citaRepository.findByMascotaId(10L)).thenReturn(List.of(cita));

        List<Cita> resultado = citaService.listarCitasPorMascota(10L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getMascota().getId());
    }

    @Test
    void agregarRegistroExpediente_MascotaInexistente_LanzaExcepcion() {
        ExpedienteMedico registro = ExpedienteMedico.builder().diagnostico("Control").build();
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(99L, 2L, registro));
    }

    @Test
    void listarRegistrosPorMascota_RetornaHistorialDeLaMascota() {
        ExpedienteMedico reg = ExpedienteMedico.builder().id(1L).mascota(mascota).diagnostico("Vacuna").build();
        when(expedienteMedicoRepository.findByMascotaId(10L)).thenReturn(List.of(reg));

        List<ExpedienteMedico> historial = expedienteMedicoService.listarRegistrosPorMascota(10L);

        assertEquals(1, historial.size());
        assertEquals("Vacuna", historial.get(0).getDiagnostico());
    }

    @Test
    void registrarMascota_PropietarioNoExiste_LanzaExcepcion() {
        Mascota nueva = Mascota.builder().nombre("Toby").especie("Perro").build();
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(nueva, 99L));
    }

    @Test
    void listarMascotasPorPropietario_RetornaMascotasAsignadas() {
        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(List.of(mascota));

        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(1L);

        assertEquals(1, mascotas.size());
        assertEquals("Max", mascotas.get(0).getNombre());
    }

    @Test
    void realizarVenta_UsuarioInexistente_LanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(99L, List.of(1L)));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVenta_ProductoNoEncontrado_LanzaExcepcion() {
        Producto p1 = Producto.builder().id(1L).nombre("Alimento").precio(new BigDecimal("10000")).stock(5).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(productoRepository.findAllById(List.of(1L, 99L))).thenReturn(List.of(p1));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(1L, 99L)));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void agregarProducto_Nuevo_GuardaProducto() {
        Producto nuevo = Producto.builder().id(5L).nombre("Antipulgas").precio(new BigDecimal("12000")).stock(10).build();
        when(productoRepository.findByNombre("Antipulgas")).thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.agregarProducto(nuevo);

        assertEquals("Antipulgas", guardado.getNombre());
        assertEquals(10, guardado.getStock());
    }

    @Test
    void agregarProducto_Duplicado_LanzaExcepcion() {
        Producto existente = Producto.builder().id(5L).nombre("Antipulgas").build();
        when(productoRepository.findByNombre("Antipulgas")).thenReturn(Optional.of(existente));

        assertThrows(IllegalArgumentException.class, () -> productoService.agregarProducto(existente));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void registrarUsuario_EmailNuevo_GuardaUsuario() {
        Usuario nuevo = Usuario.builder().id(8L).email("nuevo@petsalud.cl").rol(Rol.CLIENTE).build();
        when(usuarioRepository.findByEmail("nuevo@petsalud.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarUsuario(nuevo);

        assertEquals("nuevo@petsalud.cl", guardado.getEmail());
        assertEquals(Rol.CLIENTE, guardado.getRol());
    }

    @Test
    void registrarUsuario_EmailRepetido_LanzaExcepcion() {
        Usuario existente = Usuario.builder().id(8L).email("dup@petsalud.cl").build();
        when(usuarioRepository.findByEmail("dup@petsalud.cl")).thenReturn(Optional.of(existente));

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(existente));
        verify(usuarioRepository, never()).save(any());
    }
}
