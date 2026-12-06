package co.edu.sena.reservas.reservas.service;

import co.edu.sena.reservas.catalogo.dto.MesaDTO;
import co.edu.sena.reservas.catalogo.dto.TurnoDTO;
import co.edu.sena.reservas.catalogo.model.Mesa;
import co.edu.sena.reservas.catalogo.model.Turno;
import co.edu.sena.reservas.catalogo.repository.MesaRepository;
import co.edu.sena.reservas.catalogo.repository.TurnoRepository;
import co.edu.sena.reservas.catalogo.service.MesaService;
import co.edu.sena.reservas.catalogo.service.TurnoService;
import co.edu.sena.reservas.configuracion.exception.ReservaException;
import co.edu.sena.reservas.configuracion.exception.ResourceNotFoundException;
import co.edu.sena.reservas.reservas.dto.ReservaRequestDTO;
import co.edu.sena.reservas.reservas.dto.ReservaResponseDTO;
import co.edu.sena.reservas.reservas.model.EstadoReserva;
import co.edu.sena.reservas.reservas.model.Reserva;
import co.edu.sena.reservas.reservas.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del módulo de Reservas (reglas de negocio e integración entre repositorios y servicios).
 */
@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private MesaRepository mesaRepository;
    @Mock
    private TurnoRepository turnoRepository;
    @Mock
    private MesaService mesaService;
    @Mock
    private TurnoService turnoService;

    @InjectMocks
    private ReservaService reservaService;

    private Mesa mesa;
    private Turno turno;
    private LocalDate fechaValida;

    @BeforeEach
    void setUp() {
        fechaValida = LocalDate.now(ZoneId.of("America/Bogota")).plusDays(1);
        mesa = Mesa.builder().id(3L).numero(3).capacidad(4).ubicacion("Salón Principal").build();
        turno = Turno.builder().id(2L).nombre("Almuerzo Degustación")
                .horaInicio(LocalTime.of(12, 0)).horaFin(LocalTime.of(15, 0)).build();
    }

    @Test
    @DisplayName("Debe crear reserva válida cuando mesa, turno y cupo cumplen las reglas")
    void crearReservaExitosa() {
        ReservaRequestDTO request = ReservaRequestDTO.builder()
                .clienteNombre("Mariana Toro")
                .clienteTelefono("3001234567")
                .clienteEmail("mariana@sena.edu.co")
                .fecha(fechaValida)
                .turnoId(2L)
                .mesaId(3L)
                .comensales(4)
                .tipoConsumo("En Sitio")
                .preferenciaDietaria("Estándar (Sin restricciones)")
                .menuSeleccionado("Solomillo de Cerdo en Glaseado de Café Especial")
                .build();

        when(mesaRepository.findById(3L)).thenReturn(Optional.of(mesa));
        when(turnoRepository.findById(2L)).thenReturn(Optional.of(turno));
        when(reservaRepository.existsByFechaAndTurnoIdAndMesaIdAndEstadoNot(
                fechaValida, 2L, 3L, EstadoReserva.CANCELADA)).thenReturn(false);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> {
            Reserva r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });
        when(mesaService.mapToDTO(mesa)).thenReturn(
                MesaDTO.builder().id(3L).numero(3).capacidad(4).ubicacion("Salón Principal").build());
        when(turnoService.mapToDTO(turno)).thenReturn(
                TurnoDTO.builder().id(2L).nombre("Almuerzo Degustación").build());

        ReservaResponseDTO response = reservaService.crearReserva(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(EstadoReserva.CONFIRMADA, response.getEstado());
        assertEquals("Mariana Toro", response.getClienteNombre());
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    @DisplayName("Debe rechazar reservas en fechas pasadas")
    void rechazarFechaPasada() {
        ReservaRequestDTO request = ReservaRequestDTO.builder()
                .clienteNombre("Mariana Toro")
                .clienteTelefono("3001234567")
                .fecha(LocalDate.now(ZoneId.of("America/Bogota")).minusDays(1))
                .turnoId(2L)
                .mesaId(3L)
                .comensales(2)
                .build();

        assertThrows(ReservaException.class, () -> reservaService.crearReserva(request));
        verifyNoInteractions(reservaRepository);
    }

    @Test
    @DisplayName("Debe rechazar reserva cuando comensales supera la capacidad de la mesa")
    void rechazarCapacidadExcedida() {
        ReservaRequestDTO request = ReservaRequestDTO.builder()
                .clienteNombre("Carlos Gómez")
                .clienteTelefono("3109876543")
                .fecha(fechaValida)
                .turnoId(2L)
                .mesaId(3L)
                .comensales(8)
                .build();

        when(mesaRepository.findById(3L)).thenReturn(Optional.of(mesa));
        when(turnoRepository.findById(2L)).thenReturn(Optional.of(turno));

        assertThrows(ReservaException.class, () -> reservaService.crearReserva(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe rechazar reserva cuando la mesa ya está ocupada en fecha y turno")
    void rechazarMesaOcupada() {
        ReservaRequestDTO request = ReservaRequestDTO.builder()
                .clienteNombre("Carlos Gómez")
                .clienteTelefono("3109876543")
                .fecha(fechaValida)
                .turnoId(2L)
                .mesaId(3L)
                .comensales(2)
                .build();

        when(mesaRepository.findById(3L)).thenReturn(Optional.of(mesa));
        when(turnoRepository.findById(2L)).thenReturn(Optional.of(turno));
        when(reservaRepository.existsByFechaAndTurnoIdAndMesaIdAndEstadoNot(
                fechaValida, 2L, 3L, EstadoReserva.CANCELADA)).thenReturn(true);

        assertThrows(ReservaException.class, () -> reservaService.crearReserva(request));
    }

    @Test
    @DisplayName("Debe cancelar una reserva confirmada y lanzar error si ya estaba cancelada")
    void cancelarReservaYValidarEstado() {
        Reserva reserva = Reserva.builder().id(10L).mesa(mesa).turno(turno)
                .estado(EstadoReserva.CONFIRMADA).build();

        when(reservaRepository.findById(10L)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservaResponseDTO cancelada = reservaService.cancelarReserva(10L);
        assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado());

        assertThrows(ReservaException.class, () -> reservaService.cancelarReserva(10L));
    }

    @Test
    @DisplayName("Debe lanzar ResourceNotFoundException si la reserva a completar no existe")
    void completarReservaInexistente() {
        when(reservaRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> reservaService.completarReserva(999L));
    }

    @Test
    @DisplayName("Debe devolver IDs únicos de mesas ocupadas")
    void obtenerMesasOcupadas() {
        Reserva r1 = Reserva.builder().id(1L).mesa(mesa).turno(turno).estado(EstadoReserva.CONFIRMADA).build();
        when(reservaRepository.findByFechaAndTurnoIdAndEstadoNot(fechaValida, 2L, EstadoReserva.CANCELADA))
                .thenReturn(List.of(r1));

        List<Long> ocupadas = reservaService.obtenerMesasOcupadas(fechaValida, 2L);
        assertEquals(List.of(3L), ocupadas);
    }
}
