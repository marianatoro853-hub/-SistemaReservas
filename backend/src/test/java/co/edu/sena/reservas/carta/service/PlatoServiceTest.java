package co.edu.sena.reservas.carta.service;

import co.edu.sena.reservas.carta.dto.PlatoDTO;
import co.edu.sena.reservas.carta.model.Plato;
import co.edu.sena.reservas.carta.repository.PlatoRepository;
import co.edu.sena.reservas.configuracion.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del módulo Carta Gastronómica.
 */
@ExtendWith(MockitoExtension.class)
class PlatoServiceTest {

    @Mock
    private PlatoRepository platoRepository;

    @InjectMocks
    private PlatoService platoService;

    @Test
    @DisplayName("Debe crear plato normalizando campos y estado disponible por defecto")
    void crearPlato() {
        PlatoDTO dto = PlatoDTO.builder()
                .nombre("  Trucha al Ajillo  ")
                .categoria("Platos Fuertes")
                .descripcion("Plato regional")
                .precio(new BigDecimal("29000"))
                .build();

        when(platoRepository.save(any(Plato.class))).thenAnswer(inv -> {
            Plato p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PlatoDTO creado = platoService.create(dto);

        assertEquals(1L, creado.getId());
        assertEquals("Trucha al Ajillo", creado.getNombre());
        assertTrue(creado.getDisponible());
    }

    @Test
    @DisplayName("Debe alternar la disponibilidad de un plato existente")
    void toggleDisponibilidad() {
        Plato plato = Plato.builder().id(5L).nombre("Mousse").categoria("Repostería & Postres")
                .precio(new BigDecimal("12000")).disponible(true).build();

        when(platoRepository.findById(5L)).thenReturn(Optional.of(plato));
        when(platoRepository.save(any(Plato.class))).thenAnswer(inv -> inv.getArgument(0));

        PlatoDTO actualizado = platoService.toggleDisponibilidad(5L);

        assertFalse(actualizado.getDisponible());
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException al eliminar un plato inexistente")
    void eliminarPlatoInexistente() {
        when(platoRepository.existsById(77L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> platoService.delete(77L));
    }
}
