package tutoralerta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;

/**
 * HU-B4 - CP1: valores NUMERICOS de la Ficha del Estudiante.
 * Cubre el defecto C1: la vista recibe Double directamente desde el
 * servicio, sin pasar por "String -> Double -> String".
 */
class FichaEstudianteNumericoTest {

    private static final String CEDULA = "1718696741";

    @Test // CP1-06: asistencia numerica real (7 de 8 -> 87.5)
    void asistenciaNumericaSinConversionDeTexto() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 2), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 3), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 4), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 6), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 7), CEDULA, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 8), CEDULA, "AUSENTE"));

        Double asistencia = servicio.calcularPorcentajeAsistenciaNumerico(CEDULA, sesiones);
        assertNotNull(asistencia, "Debe devolver un numero, no un texto.");
        assertEquals(87.5, asistencia, 1e-9);
    }

    @Test // CP1-07: sin sesiones -> null (nunca 0.0 falso)
    void asistenciaNumericaSinDatos() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        assertNull(servicio.calcularPorcentajeAsistenciaNumerico(CEDULA, List.of()));
        assertNull(servicio.calcularPorcentajeAsistenciaNumerico(CEDULA, null));
        assertNull(servicio.calcularPorcentajeAsistenciaNumerico(null, List.of()));
        assertNull(servicio.calcularPorcentajeAsistenciaNumerico("9999999999",
                List.of(new Sesion(LocalDate.of(2026, 3, 1), CEDULA, "PRESENTE"))));
    }

    @Test // CP1-08: promedio real filtrando por cedula (regresion del defecto C1)
    void promedioDeEstudianteConNotasReales() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Nota> notas = List.of(
                new Nota("EV-001", CEDULA, 14.0),
                new Nota("EV-002", CEDULA, 16.0),
                new Nota("EV-003", CEDULA, 15.0),
                new Nota("EV-001", "9999999999", 20.0)); // de OTRO estudiante: no suma

        Double promedio = servicio.calcularPromedioDeEstudiante(CEDULA, notas);
        assertNotNull(promedio,
                "Un estudiante con notas debe tener promedio (el defecto C1 devolvia vacio).");
        assertEquals(15.0, promedio, 1e-9);
    }

    @Test // CP1-09: sin notas -> null (no 0.0)
    void promedioDeEstudianteSinNotas() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        assertNull(servicio.calcularPromedioDeEstudiante(CEDULA, List.of()));
        assertNull(servicio.calcularPromedioDeEstudiante(CEDULA, null));
        assertNull(servicio.calcularPromedioDeEstudiante(null,
                List.of(new Nota("EV-001", CEDULA, 10.0))));
        assertNull(servicio.calcularPromedioDeEstudiante("9999999999",
                List.of(new Nota("EV-001", CEDULA, 10.0))));
    }
}