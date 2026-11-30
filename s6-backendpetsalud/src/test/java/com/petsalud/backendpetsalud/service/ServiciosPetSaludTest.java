package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    @Mock private NotificacionRepository notificacionRepository;
    @Mock private RecompensaRepository recompensaRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private CitaServiceImpl citaService;
    @InjectMocks private ExpedienteMedicoServiceImpl expedienteMedicoService;
    @InjectMocks private MascotaServiceImpl mascotaService;
    @InjectMocks private VentaServiceImpl ventaService;
    @InjectMocks private ProductoServiceImpl productoService;
    @InjectMocks private UsuarioServiceImpl usuarioService;
    @InjectMocks private NotificacionServiceImpl notificacionService;
    @InjectMocks private RecompensaServiceImpl recompensaService;

    private Mascota mascota;
    private Usuario veterinario;
    private Usuario propietario;

    @BeforeEach
    void setUp() {
        propietario = Usuario.builder().id(1L).nombre("Cliente Uno").rol(Rol.CLIENTE).build();
        veterinario = Usuario.builder().id(2L).nombre("Vet Uno").rol(Rol.VETERINARIO).build();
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
        assertEquals(fecha, resultado.getFechaHora());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        verify(citaRepository).existsByVeterinarioIdAndFechaHoraAndEstado(2L, fecha, "Agendada");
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
    void agendarCita_HorarioOcupado_LanzaExcepcionSinGuardar() {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 11, 0);
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstado(2L, fecha, "Agendada"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(10L, 2L, fecha, "Control"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCita_UsuarioNoEsVeterinario_LanzaExcepcion() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));

        assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(10L, 1L, LocalDateTime.now().plusDays(1), "Control"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCita_FechaNula_LanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> citaService.agendarCita(10L, 2L, null, "Control"));
        verifyNoInteractions(mascotaRepository, usuarioRepository, citaRepository);
    }

    @Test
    void actualizarEstadoCita_EstadoNoPermitido_LanzaExcepcionSinBuscarCita() {
        assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(5L, "En espera"));
        assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(5L, null));
        verifyNoInteractions(citaRepository);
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
        assertEquals(0, sinStock.getStock());
        verify(productoRepository, never()).save(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVenta_UnProductoSinStock_NoModificaStockDeOtrosProductos() {
        Producto disponible = Producto.builder().id(1L).nombre("Alimento")
                .precio(new BigDecimal("10000")).stock(5).build();
        Producto agotado = Producto.builder().id(2L).nombre("Vacuna")
                .precio(new BigDecimal("8000")).stock(0).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(productoRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(disponible, agotado));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(1L, 2L)));

        assertEquals(5, disponible.getStock());
        assertEquals(0, agotado.getStock());
        verify(productoRepository, never()).save(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVenta_ProductoSinPrecio_NoModificaInventario() {
        Producto sinPrecio = Producto.builder().id(1L).nombre("Producto sin precio").stock(2).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(productoRepository.findAllById(List.of(1L))).thenReturn(List.of(sinPrecio));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(1L)));

        assertEquals(2, sinPrecio.getStock());
        verify(productoRepository, never()).save(any());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void realizarVenta_SinProductos_LanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(1L, List.of()));
        verifyNoInteractions(usuarioRepository, productoRepository, ventaRepository);
    }

    @Test
    void ventaService_ConsultaPorIdUsuarioYListaCompleta() {
        Venta venta = Venta.builder().id(9L).usuario(propietario)
                .total(new BigDecimal("1000")).build();
        when(ventaRepository.findById(9L)).thenReturn(Optional.of(venta));
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(venta));
        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        assertEquals(Optional.of(venta), ventaService.obtenerVentaPorId(9L));
        assertEquals(List.of(venta), ventaService.listarVentasPorUsuario(1L));
        assertEquals(List.of(venta), ventaService.listarTodasLasVentas());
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
        assertEquals(5, p1.getStock());
        verify(productoRepository, never()).save(any());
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
        Usuario nuevo = Usuario.builder().id(8L).email("nuevo@petsalud.cl")
                .password("clave-segura").rol(Rol.CLIENTE).build();
        when(usuarioRepository.findByEmail("nuevo@petsalud.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("clave-segura")).thenReturn("bcrypt-hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = usuarioService.registrarUsuario(nuevo);

        assertEquals("nuevo@petsalud.cl", guardado.getEmail());
        assertEquals(Rol.CLIENTE, guardado.getRol());
        assertEquals("bcrypt-hash", guardado.getPassword());
        verify(passwordEncoder).encode("clave-segura");
    }

    @Test
    void registrarUsuario_EmailRepetido_LanzaExcepcion() {
        Usuario existente = Usuario.builder().id(8L).email("dup@petsalud.cl").password("clave").build();
        when(usuarioRepository.findByEmail("dup@petsalud.cl")).thenReturn(Optional.of(existente));

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(existente));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrarUsuario_SinPassword_LanzaExcepcion() {
        Usuario nuevo = Usuario.builder().email("nuevo@petsalud.cl").rol(Rol.CLIENTE).build();

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(nuevo));
        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }

    @Test
    void productoService_ConsultaActualizaEliminaYFiltra() {
        Producto producto = Producto.builder().id(1L).nombre("Alimento").stock(3)
                .precio(new BigDecimal("1000")).categoria("Alimentos").build();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        when(productoRepository.findByCategoria("Alimentos")).thenReturn(List.of(producto));
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(Optional.of(producto), productoService.obtenerProductoPorId(1L));
        Producto cambios = Producto.builder().nombre("Nuevo").descripcion("Descripción")
                .precio(new BigDecimal("1200")).stock(8).categoria("Accesorios").build();
        Producto actualizado = productoService.actualizarProducto(1L, cambios);
        assertEquals("Nuevo", actualizado.getNombre());
        assertEquals(8, actualizado.getStock());
        assertEquals(List.of(producto), productoService.listarProductos());
        assertEquals(List.of(producto), productoService.listarProductosPorCategoria("Alimentos"));
        assertEquals(List.of(producto), productoService.listarProductosConStockBajo(5));

        productoService.eliminarProducto(1L);
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void productoService_ActualizarInexistente_LanzaExcepcion() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        Producto cambios = Producto.builder().nombre("Nuevo").build();

        assertThrows(IllegalArgumentException.class, () -> productoService.actualizarProducto(99L, cambios));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void usuarioService_ConsultaActualizaEliminaYLista() {
        Usuario existente = Usuario.builder().id(1L).email("cliente@petsalud.cl")
                .password("hash").nombre("Ana").rol(Rol.CLIENTE).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByEmail("cliente@petsalud.cl")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findAll()).thenReturn(List.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(Optional.of(existente), usuarioService.obtenerUsuarioPorId(1L));
        assertEquals(Optional.of(existente), usuarioService.obtenerUsuarioPorEmail("cliente@petsalud.cl"));
        Usuario cambios = Usuario.builder().nombre("Ana María").apellido("Pérez")
                .telefono("123").direccion("Centro").password("no-debe-usarse").build();
        Usuario actualizado = usuarioService.actualizarUsuario(1L, cambios);
        assertEquals("Ana María", actualizado.getNombre());
        assertEquals("hash", actualizado.getPassword());
        assertEquals(List.of(existente), usuarioService.listarUsuarios());

        usuarioService.eliminarUsuario(1L);
        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void usuarioService_ActualizarInexistente_LanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizarUsuario(99L, Usuario.builder().nombre("N").build()));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void notificacionService_CreaListaMarcaLeidaYElimina() {
        Notificacion notificacion = Notificacion.builder().mensaje("Recordatorio").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(notificacionRepository.findById(4L)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.findByUsuarioId(1L)).thenReturn(List.of(notificacion));
        when(notificacionRepository.findByLeidaFalseAndUsuarioId(1L)).thenReturn(List.of(notificacion));

        Notificacion guardada = notificacionService.enviarNotificacion(1L, notificacion);
        assertEquals(propietario, guardada.getUsuario());
        assertFalse(guardada.getLeida());
        assertNotNull(guardada.getFecha());
        assertEquals(Optional.of(notificacion), notificacionService.obtenerNotificacionPorId(4L));
        assertEquals(List.of(notificacion), notificacionService.listarNotificacionesPorUsuario(1L));
        assertEquals(List.of(notificacion), notificacionService.listarNotificacionesNoLeidas(1L));

        notificacionService.marcarComoLeida(4L);
        assertTrue(notificacion.getLeida());
        verify(notificacionRepository, times(2)).save(notificacion);
        notificacionService.eliminarNotificacion(4L);
        verify(notificacionRepository).deleteById(4L);
    }

    @Test
    void notificacionService_UsuarioInexistente_NoGuarda() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> notificacionService.enviarNotificacion(
                99L, Notificacion.builder().mensaje("Recordatorio").build()));
        verify(notificacionRepository, never()).save(any());
    }

    @Test
    void notificacionService_MarcarInexistente_NoGuarda() {
        when(notificacionRepository.findById(99L)).thenReturn(Optional.empty());

        notificacionService.marcarComoLeida(99L);

        verify(notificacionRepository, never()).save(any());
    }

    @Test
    void recompensaService_CreaConsultaListaYElimina() {
        Recompensa recompensa = Recompensa.builder().puntos(25).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(recompensaRepository.save(any(Recompensa.class))).thenAnswer(inv -> inv.getArgument(0));
        when(recompensaRepository.findById(8L)).thenReturn(Optional.of(recompensa));
        when(recompensaRepository.findByUsuarioId(1L)).thenReturn(List.of(recompensa));

        Recompensa guardada = recompensaService.agregarRecompensa(1L, recompensa);
        assertEquals(propietario, guardada.getUsuario());
        assertNotNull(guardada.getFecha());
        assertEquals(Optional.of(recompensa), recompensaService.obtenerRecompensaPorId(8L));
        assertEquals(List.of(recompensa), recompensaService.listarRecompensasPorUsuario(1L));

        recompensaService.eliminarRecompensa(8L);
        verify(recompensaRepository).deleteById(8L);
    }

    @Test
    void recompensaService_UsuarioInexistente_LanzaExcepcionSinGuardar() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> recompensaService.agregarRecompensa(
                99L, Recompensa.builder().puntos(5).build()));
        verify(recompensaRepository, never()).save(any());
    }

    @Test
    void citaService_ConsultasYCancelacion_DeleganAlRepositorio() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime fin = inicio.plusDays(2);
        Cita cita = Cita.builder().id(5L).mascota(mascota).veterinario(veterinario)
                .fechaHora(inicio).estado("Agendada").build();
        when(citaRepository.findById(5L)).thenReturn(Optional.of(cita));
        when(citaRepository.findByVeterinarioId(2L)).thenReturn(List.of(cita));
        when(citaRepository.findByFechaHoraBetween(inicio, fin)).thenReturn(List.of(cita));

        assertEquals(Optional.of(cita), citaService.obtenerCitaPorId(5L));
        assertEquals(List.of(cita), citaService.listarCitasPorVeterinario(2L));
        assertEquals(List.of(cita), citaService.listarCitasEntreFechas(inicio, fin));

        citaService.cancelarCita(5L);
        verify(citaRepository).deleteById(5L);
    }

    @Test
    void expedienteService_ConsultaYEliminacion_DeleganAlRepositorio() {
        ExpedienteMedico registro = ExpedienteMedico.builder().id(7L).diagnostico("Control").build();
        when(expedienteMedicoRepository.findById(7L)).thenReturn(Optional.of(registro));

        assertEquals(Optional.of(registro), expedienteMedicoService.obtenerRegistroPorId(7L));
        expedienteMedicoService.eliminarRegistro(7L);
        verify(expedienteMedicoRepository).deleteById(7L);
    }

    @Test
    void mascotaService_ConsultaActualizaYElimina() {
        when(mascotaRepository.findById(10L)).thenReturn(Optional.of(mascota));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(Optional.of(mascota), mascotaService.obtenerMascotaPorId(10L));
        Mascota cambios = Mascota.builder().nombre("Max II").especie("Perro").raza("Mestizo")
                .sexo("M").build();
        Mascota actualizada = mascotaService.actualizarMascota(10L, cambios);
        assertEquals("Max II", actualizada.getNombre());
        assertEquals("Mestizo", actualizada.getRaza());

        mascotaService.eliminarMascota(10L);
        verify(mascotaRepository).deleteById(10L);
    }
}
