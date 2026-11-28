package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Usuario cliente;
    private Producto alimento;
    private Producto antipulgas;

    @BeforeEach
    void setUp() {
        cliente = Usuario.builder().id(4L).email("user@petsalud.cl").rol(Rol.CLIENTE).build();
        alimento = Producto.builder().id(1L).nombre("Alimento Premium").precio(new BigDecimal("25000.00")).stock(5).build();
        antipulgas = Producto.builder().id(2L).nombre("Antipulgas").precio(new BigDecimal("12000.50")).stock(2).build();
    }

    @Test
    @DisplayName("Realizar venta calcula total, descuenta stock y guarda venta")
    void realizarVenta_exitoso() {
        List<Long> ids = List.of(1L, 2L);
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(alimento, antipulgas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta venta = ventaService.realizarVenta(4L, ids);

        assertNotNull(venta);
        assertEquals(new BigDecimal("37000.50"), venta.getTotal());
        assertEquals(4, alimento.getStock());
        assertEquals(1, antipulgas.getStock());
        assertEquals(cliente, venta.getUsuario());
        assertNotNull(venta.getFecha());
        verify(productoRepository, times(2)).save(any(Producto.class));
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    @DisplayName("Realizar venta falla si un producto no tiene stock")
    void realizarVenta_sinStock() {
        Producto agotado = Producto.builder().id(3L).nombre("Collar").precio(new BigDecimal("5000.00")).stock(0).build();
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(List.of(3L))).thenReturn(List.of(agotado));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(4L, List.of(3L))
        );

        assertTrue(ex.getMessage().contains("no tiene stock disponible"));
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Realizar venta falla si falta algún producto solicitado")
    void realizarVenta_productoInexistente() {
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(List.of(1L, 999L))).thenReturn(List.of(alimento));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(4L, List.of(1L, 999L))
        );

        assertEquals("Algunos productos no fueron encontrados", ex.getMessage());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Realizar venta falla si el usuario no existe")
    void realizarVenta_usuarioNoEncontrado() {
        when(usuarioRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(404L, List.of(1L)));
    }
}
