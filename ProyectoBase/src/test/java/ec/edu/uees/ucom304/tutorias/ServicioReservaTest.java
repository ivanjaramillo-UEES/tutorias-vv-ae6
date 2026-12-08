package ec.edu.uees.ucom304.tutorias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ServicioReservaTest {
    private InMemoryReservaRepository reservaRepository;
    private InMemoryDisponibilidadRepository disponibilidadRepository;
    private ServicioReserva servicio;

    @BeforeEach
    void setUp() {
        reservaRepository = new InMemoryReservaRepository();
        disponibilidadRepository =
            new InMemoryDisponibilidadRepository();
        servicio = new ServicioReserva(
            reservaRepository, disponibilidadRepository);
    }

    @Test
    void debeReservarCuandoHorarioEstaDisponible() {
        // Arrange
        disponibilidadRepository.save(
            new Disponibilidad("H1", true));

        // Act
        Reserva reserva = servicio.reservar("E1", "H1");

        // Assert
        assertAll(
            () -> assertEquals(
                EstadoReserva.ACTIVA, reserva.getEstado()),
            () -> assertEquals("E1", reserva.getEstudianteId()),
            () -> assertFalse(disponibilidadRepository
                .findById("H1").orElseThrow().isDisponible())
        );
    }

    @Test
    void debeRechazarReservaSiHorarioEstaOcupado() {
        // Arrange
        disponibilidadRepository.save(
            new Disponibilidad("H1", false));

        // Act y Assert
        assertThrows(HorarioNoDisponibleException.class,
            () -> servicio.reservar("E2", "H1"));
    }

    @Test
    void debeRechazarReservaSiHorarioNoExiste() {
        // Arrange
        String horarioId = "H999";

        // Act
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> servicio.reservar("E1", horarioId));

        // Assert
        assertEquals(
            "Horario inexistente: H999", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void debeRechazarEstudianteVacio(String estudianteId) {
        // Arrange
        disponibilidadRepository.save(
            new Disponibilidad("H1", true));

        // Act y Assert
        assertThrows(IllegalArgumentException.class,
            () -> servicio.reservar(estudianteId, "H1"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void debeRechazarHorarioVacio(String horarioId) {
        // Arrange
        String estudianteId = "E1";

        // Act y Assert
        assertThrows(IllegalArgumentException.class,
            () -> servicio.reservar(estudianteId, horarioId));
    }

    @Test
    void debeRechazarEstudianteNulo() {
        // Arrange
        disponibilidadRepository.save(
            new Disponibilidad("H1", true));

        // Act y Assert
        assertThrows(IllegalArgumentException.class,
            () -> servicio.reservar(null, "H1"));
    }

    @Test
    void debeRechazarHorarioNulo() {
        // Arrange
        String estudianteId = "E1";

        // Act y Assert
        assertThrows(IllegalArgumentException.class,
            () -> servicio.reservar(estudianteId, null));
    }
}