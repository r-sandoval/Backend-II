package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class BackendpetsaludApplicationTests {

    @MockBean private CitaRepository citaRepository;
    @MockBean private ProductoRepository productoRepository;
    @MockBean private ExpedienteMedicoRepository expedienteMedicoRepository;
    @MockBean private MascotaRepository mascotaRepository;
    @MockBean private UsuarioRepository usuarioRepository;
    @MockBean private RecompensaRepository recompensaRepository;
    @MockBean private NotificacionRepository notificacionRepository;
    @MockBean private VentaRepository ventaRepository;

    @Test
    void contextLoads() {
    }
}
