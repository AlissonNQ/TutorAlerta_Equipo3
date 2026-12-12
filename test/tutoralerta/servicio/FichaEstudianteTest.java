package tutoralerta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;

class FichaEstudianteTest {

    @Test
    void porcentajeAsistenciaYCasosSinDatos() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 11, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 2), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 3), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 4), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 5), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 6), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 7), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 11, 8), cedula, "AUSENTE")
        );

        assertEquals("87,5 %", servicio.calcularPorcentajeAsistencia(cedula, sesiones));
        assertEquals("Sin datos", servicio.calcularPorcentajeAsistencia(cedula, List.of()));
    }

    @Test
    void promedioSobre20YCasoSinNotas() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Double> notas = List.of(14.0, 16.0, 15.0);

        assertEquals("15,00", servicio.calcularPromedio(notas));
        assertEquals("Sin notas", servicio.calcularPromedio(List.of()));
    }

    @Test
    void ordenamientoNotasYFaltasRecientesPrimero() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";

        List<Evaluacion> evaluaciones = List.of(
                new Evaluacion("E1", "Eval 1", LocalDate.of(2026, 10, 1)),
                new Evaluacion("E2", "Eval 2", LocalDate.of(2026, 11, 15)),
                new Evaluacion("E3", "Eval 3", LocalDate.of(2026, 10, 20))
        );
        List<Nota> notas = List.of(
                new Nota("E1", cedula, 14.0),
                new Nota("E2", cedula, 18.0),
                new Nota("E3", cedula, 16.0)
        );

        List<Nota> notasOrdenadas = servicio.obtenerNotasOrdenadasRecientesPrimero(cedula, evaluaciones, notas);
        assertEquals(List.of("E2", "E3", "E1"), notasOrdenadas.stream().map(Nota::getIdEvaluacion).toList());

        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 9, 10), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 11, 2), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 10, 5), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 10, 12), cedula, "AUSENTE")
        );

        List<LocalDate> faltasOrdenadas = servicio.obtenerFaltasOrdenadasRecientesPrimero(cedula, sesiones);
        assertEquals(
                List.of(
                        LocalDate.of(2026, 11, 2),
                        LocalDate.of(2026, 10, 12),
                        LocalDate.of(2026, 9, 10)
                ),
                faltasOrdenadas
        );
    }
}