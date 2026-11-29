package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CitaController.class,
        ExpedienteMedicoController.class,
        MascotaController.class,
        ProductoController.class,
        UsuarioController.class
})
@Import(SecurityConfig.class)
class SeguridadEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private UsuarioDetailsService usuarioDetailsService;
    @MockBean private CitaService citaService;
    @MockBean private ExpedienteMedicoService expedienteMedicoService;
    @MockBean private MascotaService mascotaService;
    @MockBean private ProductoService productoService;
    @MockBean private UsuarioService usuarioService;

    @Test
    void endpointProtegido_SinAutenticar_Retorna401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = {"CLIENTE"})
    void endpointAutenticado_ConRolCliente_Retorna200() throws Exception {
        when(productoService.listarProductos()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk());
    }
}
