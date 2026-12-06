package co.edu.sena.reservas.catalogo.service;

import co.edu.sena.reservas.catalogo.dto.MesaDTO;
import co.edu.sena.reservas.catalogo.dto.TurnoDTO;
import co.edu.sena.reservas.catalogo.model.Mesa;
import co.edu.sena.reservas.catalogo.model.Turno;
import co.edu.sena.reservas.catalogo.repository.MesaRepository;
import co.edu.sena.reservas.catalogo.repository.TurnoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del módulo Catálogo (Mesas y Turnos).
 */
@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock
    private MesaRepository mesaRepository;

    @Mock
    private TurnoRepository turnoRepository;

    @InjectMocks
    private MesaService mesaService;

    @InjectMocks
    private TurnoService turnoService;

    @Test
    @DisplayName("MesaService debe listar mesas ordenadas por número y mapearlas a DTO")
    void listarMesas() {
        Mesa m1 = Mesa.builder().id(1L).numero(1).capacidad(2).ubicacion("Terraza Panorámica").build();
        Mesa m2 = Mesa.builder().id(2L).numero(2).capacidad(4).ubicacion("Salón Principal").build();
        when(mesaRepository.findAllByOrderByNumeroAsc()).thenReturn(List.of(m1, m2));

        List<MesaDTO> resultado = mesaService.findAll();

        assertEquals(2, resultado.size());
        assertEquals(1, resultado.get(0).getNumero());
        assertEquals("Salón Principal", resultado.get(1).getUbicacion());
    }

    @Test
    @DisplayName("TurnoService debe listar turnos ordenados por hora de inicio")
    void listarTurnos() {
        Turno t1 = Turno.builder().id(1L).nombre("Desayuno Gourmet")
                .horaInicio(LocalTime.of(7, 0)).horaFin(LocalTime.of(10, 0)).build();
        Turno t2 = Turno.builder().id(2L).nombre("Almuerzo Degustación")
                .horaInicio(LocalTime.of(12, 0)).horaFin(LocalTime.of(15, 0)).build();
        when(turnoRepository.findAllByOrderByHoraInicioAsc()).thenReturn(List.of(t1, t2));

        List<TurnoDTO> resultado = turnoService.findAll();

        assertEquals(2, resultado.size());
        assertEquals("Desayuno Gourmet", resultado.get(0).getNombre());
        assertEquals(LocalTime.of(12, 0), resultado.get(1).getHoraInicio());
    }
}
