package com.petsalud.backendpetsalud.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Acceso sin autenticación a endpoint protegido retorna 401 Unauthorized")
    void endpointProtegido_sinAutenticacion_retorna401() throws Exception {
        mockMvc.perform(get("/api/citas/mascota/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Acceso a ruta /api/admin/** con rol CLIENTE retorna 403 Forbidden")
    @WithMockUser(username = "cliente@petsalud.cl", authorities = {"CLIENTE"})
    void rutaAdmin_conRolCliente_retorna403() throws Exception {
        mockMvc.perform(get("/api/admin/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Acceso a ruta /api/veterinario/** con rol VETERINARIO no es rechazado por seguridad")
    @WithMockUser(username = "vet@petsalud.cl", authorities = {"VETERINARIO"})
    void rutaVeterinario_conRolVeterinario_autorizado() throws Exception {
        mockMvc.perform(get("/api/veterinario/citas"))
                .andExpect(status().isNotFound()); // Pasa filtro de seguridad (no 401/403); ruta no mapeada en Controller
    }

    @Test
    @DisplayName("Acceso a /api/expedientes/mascota/1 con usuario autenticado")
    @WithMockUser(username = "vet@petsalud.cl", authorities = {"VETERINARIO"})
    void expedientes_conAutenticacion_permiteAcceso() throws Exception {
        mockMvc.perform(get("/api/expedientes/mascota/1"))
                .andExpect(status().isOk());
    }
}
