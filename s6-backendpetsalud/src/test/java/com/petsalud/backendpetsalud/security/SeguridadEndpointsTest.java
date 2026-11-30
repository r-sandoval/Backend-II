package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CitaController.class,
        ExpedienteMedicoController.class,
        MascotaController.class,
        NotificacionController.class,
        ProductoController.class,
        RecompensaController.class,
        UsuarioController.class,
        VentaController.class
})
@Import(SecurityConfig.class)
class SeguridadEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private UsuarioDetailsService usuarioDetailsService;
    @MockBean private CitaService citaService;
    @MockBean private ExpedienteMedicoService expedienteMedicoService;
    @MockBean private MascotaService mascotaService;
    @MockBean private NotificacionService notificacionService;
    @MockBean private ProductoService productoService;
    @MockBean private RecompensaService recompensaService;
    @MockBean private UsuarioService usuarioService;
    @MockBean private VentaService ventaService;

    @Test
    void endpointProtegido_SinAutenticar_Retorna401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void productos_ClienteAutenticadoPuedeConsultar() throws Exception {
        when(productoService.listarProductos()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void productos_ClienteNoPuedeCrear_Retorna403() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Antipulgas\",\"precio\":12000,\"stock\":4}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@petsalud.cl", authorities = "ADMIN")
    void productos_AdministradorPuedeCrear() throws Exception {
        Producto producto = Producto.builder().id(1L).nombre("Antipulgas")
                .precio(new BigDecimal("12000")).stock(4).build();
        when(productoService.agregarProducto(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(post("/api/productos")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Antipulgas\",\"precio\":12000,\"stock\":4}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void expedientes_ClienteNoPuedeConsultarInformacionMedica_Retorna403() throws Exception {
        mockMvc.perform(get("/api/expedientes/mascota/10"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "vet@petsalud.cl", authorities = "VETERINARIO")
    void expedientes_VeterinarioPuedeConsultarInformacionMedica() throws Exception {
        when(expedienteMedicoService.listarRegistrosPorMascota(10L)).thenReturn(List.of());

        mockMvc.perform(get("/api/expedientes/mascota/10"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void citas_ClienteNoPuedeConsultarAgendaDeVeterinario_Retorna403() throws Exception {
        mockMvc.perform(get("/api/citas/veterinario/2"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "vet@petsalud.cl", authorities = "VETERINARIO")
    void citas_VeterinarioPuedeConsultarSuAgenda() throws Exception {
        when(citaService.listarCitasPorVeterinario(2L)).thenReturn(List.of());

        mockMvc.perform(get("/api/citas/veterinario/2"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void usuarios_ClienteNoPuedeListarUsuarios_Retorna403() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@petsalud.cl", authorities = "ADMIN")
    void usuarios_AdministradorPuedeListar() throws Exception {
        when(usuarioService.listarUsuarios()).thenReturn(List.of());

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    void registroUsuario_EsPublico() throws Exception {
        Usuario usuario = Usuario.builder().email("nuevo@petsalud.cl").password("hash").build();
        when(usuarioService.registrarUsuario(any(Usuario.class))).thenReturn(usuario);

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nuevo@petsalud.cl\",\"password\":\"Clave123\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void productoInexistente_ClienteRecibe404() throws Exception {
        when(productoService.obtenerProductoPorId(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/productos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin@petsalud.cl", authorities = "ADMIN")
    void controladores_AdministradorPuedeEjecutarOperacionesPrincipales() throws Exception {
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 11, 0);
        Cita cita = Cita.builder().id(5L).fechaHora(fecha).estado("Agendada").build();
        ExpedienteMedico expediente = ExpedienteMedico.builder().id(6L).diagnostico("Control").build();
        Mascota mascota = Mascota.builder().id(10L).nombre("Max").build();
        Producto producto = Producto.builder().id(1L).nombre("Alimento")
                .precio(new BigDecimal("1000")).stock(5).build();
        Notificacion notificacion = Notificacion.builder().id(3L).mensaje("Recordatorio").build();
        Recompensa recompensa = Recompensa.builder().id(8L).puntos(10).build();
        Usuario usuario = Usuario.builder().id(1L).email("cliente@petsalud.cl").build();
        Venta venta = Venta.builder().id(9L).total(new BigDecimal("1000")).build();

        when(citaService.agendarCita(anyLong(), anyLong(), any(LocalDateTime.class), anyString())).thenReturn(cita);
        when(citaService.obtenerCitaPorId(5L)).thenReturn(Optional.of(cita));
        when(citaService.actualizarEstadoCita(5L, "Completada")).thenReturn(cita);
        when(citaService.listarCitasPorMascota(10L)).thenReturn(List.of(cita));
        when(citaService.listarCitasPorVeterinario(2L)).thenReturn(List.of(cita));
        when(citaService.listarCitasEntreFechas(fecha, fecha.plusDays(1))).thenReturn(List.of(cita));
        when(expedienteMedicoService.agregarRegistro(eq(10L), eq(2L), any(ExpedienteMedico.class)))
                .thenReturn(expediente);
        when(expedienteMedicoService.obtenerRegistroPorId(6L)).thenReturn(Optional.of(expediente));
        when(expedienteMedicoService.listarRegistrosPorMascota(10L)).thenReturn(List.of(expediente));
        when(mascotaService.registrarMascota(any(Mascota.class), eq(1L))).thenReturn(mascota);
        when(mascotaService.obtenerMascotaPorId(10L)).thenReturn(Optional.of(mascota));
        when(mascotaService.actualizarMascota(eq(10L), any(Mascota.class))).thenReturn(mascota);
        when(mascotaService.listarMascotasPorPropietario(1L)).thenReturn(List.of(mascota));
        when(productoService.agregarProducto(any(Producto.class))).thenReturn(producto);
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(producto));
        when(productoService.actualizarProducto(eq(1L), any(Producto.class))).thenReturn(producto);
        when(productoService.listarProductosPorCategoria("Alimentos")).thenReturn(List.of(producto));
        when(productoService.listarProductosConStockBajo(5)).thenReturn(List.of(producto));
        when(usuarioService.obtenerUsuarioPorId(1L)).thenReturn(Optional.of(usuario));
        when(usuarioService.actualizarUsuario(eq(1L), any(Usuario.class))).thenReturn(usuario);
        when(usuarioService.listarUsuarios()).thenReturn(List.of(usuario));
        when(ventaService.realizarVenta(eq(1L), any())).thenReturn(venta);
        when(ventaService.obtenerVentaPorId(9L)).thenReturn(Optional.of(venta));
        when(ventaService.listarVentasPorUsuario(1L)).thenReturn(List.of(venta));
        when(ventaService.listarTodasLasVentas()).thenReturn(List.of(venta));
        when(notificacionService.enviarNotificacion(eq(1L), any(Notificacion.class))).thenReturn(notificacion);
        when(notificacionService.obtenerNotificacionPorId(3L)).thenReturn(Optional.of(notificacion));
        when(notificacionService.listarNotificacionesPorUsuario(1L)).thenReturn(List.of(notificacion));
        when(notificacionService.listarNotificacionesNoLeidas(1L)).thenReturn(List.of(notificacion));
        when(recompensaService.agregarRecompensa(eq(1L), any(Recompensa.class))).thenReturn(recompensa);
        when(recompensaService.obtenerRecompensaPorId(8L)).thenReturn(Optional.of(recompensa));
        when(recompensaService.listarRecompensasPorUsuario(1L)).thenReturn(List.of(recompensa));

        mockMvc.perform(post("/api/citas").with(csrf())
                        .param("mascotaId", "10").param("veterinarioId", "2")
                        .param("fechaHora", fecha.toString()).param("motivo", "Control"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/citas/5")).andExpect(status().isOk());
        mockMvc.perform(put("/api/citas/5/estado").with(csrf()).param("estado", "Completada"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/citas/5").with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/citas/mascota/10")).andExpect(status().isOk());
        mockMvc.perform(get("/api/citas/veterinario/2")).andExpect(status().isOk());
        mockMvc.perform(get("/api/citas/entre-fechas").param("inicio", fecha.toString())
                        .param("fin", fecha.plusDays(1).toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/expedientes").with(csrf())
                        .param("mascotaId", "10").param("veterinarioId", "2")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"diagnostico\":\"Control\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/expedientes/6")).andExpect(status().isOk());
        mockMvc.perform(get("/api/expedientes/mascota/10")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/expedientes/6").with(csrf())).andExpect(status().isNoContent());

        mockMvc.perform(post("/api/mascotas/propietario/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Max\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/mascotas/10")).andExpect(status().isOk());
        mockMvc.perform(put("/api/mascotas/10").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Max\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/mascotas/10").with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/mascotas/propietario/1")).andExpect(status().isOk());

        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Alimento\",\"precio\":1000,\"stock\":5}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/productos/1")).andExpect(status().isOk());
        mockMvc.perform(put("/api/productos/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Alimento\",\"precio\":1000,\"stock\":5}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/productos/1").with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/productos/categoria").param("categoria", "Alimentos"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/productos/stock-bajo").param("cantidad", "5"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/usuarios/1")).andExpect(status().isOk());
        mockMvc.perform(put("/api/usuarios/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Ana\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/usuarios/1").with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isOk());

        mockMvc.perform(post("/api/ventas").with(csrf()).param("usuarioId", "1")
                        .contentType(MediaType.APPLICATION_JSON).content("[1]"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas/9")).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas/usuario/1")).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas")).andExpect(status().isOk());

        mockMvc.perform(post("/api/notificaciones/usuario/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"mensaje\":\"Recordatorio\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/notificaciones/3")).andExpect(status().isOk());
        mockMvc.perform(get("/api/notificaciones/usuario/1")).andExpect(status().isOk());
        mockMvc.perform(get("/api/notificaciones/usuario/1/no-leidas")).andExpect(status().isOk());
        mockMvc.perform(put("/api/notificaciones/3/leida").with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/notificaciones/3").with(csrf())).andExpect(status().isNoContent());

        mockMvc.perform(post("/api/recompensas/usuario/1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"puntos\":10}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/recompensas/8")).andExpect(status().isOk());
        mockMvc.perform(get("/api/recompensas/usuario/1")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/recompensas/8").with(csrf())).andExpect(status().isNoContent());
    }
}
