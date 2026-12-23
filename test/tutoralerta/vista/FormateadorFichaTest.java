package tutoralerta.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;

/**
 * HU-B4 - CP1: formateo de la Ficha del Estudiante.
 * Fija el contrato de formato con COMA decimal y el respeto del orden
 * cronologico, para que la vista no diverja de FichaEstudianteServicio.
 */
class FormateadorFichaTest {

    private static final String CEDULA = "1718696741";

    @Test // CP1-01: asistencia con coma decimal (87.5 -> "87,5 %")
    void formateaAsistenciaConComaDecimal() {
        assertEquals("87,5 %", FormateadorFicha.formatearPorcentaje(87.5));
        assertEquals("100,0 %", FormateadorFicha.formatearPorcentaje(100.0));
        assertEquals("0,0 %", FormateadorFicha.formatearPorcentaje(0.0));
        assertEquals("66,7 %", FormateadorFicha.formatearPorcentaje(200.0 / 3.0));
    }

    @Test // CP1-02: promedio sobre 20 con coma y 2 decimales
    void formateaPromedioConComaDecimal() {
        assertEquals("14,67", FormateadorFicha.formatearPromedio(44.0 / 3.0));
        assertEquals("15,00", FormateadorFicha.formatearPromedio(15.0));
        assertEquals("0,00", FormateadorFicha.formatearPromedio(0.0));
    }

    @Test // CP1-03: sin datos / sin notas y listas vacias
    void datosVacios() {
        assertEquals("Sin datos", FormateadorFicha.formatearPorcentaje(null));
        assertEquals("Sin notas", FormateadorFicha.formatearPromedio(null));
        assertEquals(List.of(), FormateadorFicha.formatearFaltas(null));
        assertEquals(List.of(), FormateadorFicha.formatearFaltas(List.of()));
        assertEquals(List.of(), FormateadorFicha.formatearNotas(null, List.of()));
        assertEquals(List.of(), FormateadorFicha.formatearNotas(List.of(), List.of()));
    }

    @Test // CP1-04: conserva el orden cronologico SIN re-ordenar por texto
    void respetaOrdenCronologicoDeNotas() {
        List<Evaluacion> evaluaciones = List.of(
                new Evaluacion("EV-001", "Primera", LocalDate.of(2026, 1, 10)),
                new Evaluacion("EV-002", "Segunda", LocalDate.of(2026, 1, 20)),
                new Evaluacion("EV-003", "Tercera", LocalDate.of(2026, 1, 15)));

        // Orden que ya entrega FichaEstudianteServicio: 20/01, 15/01, 10/01
        List<Nota> notasOrdenadas = List.of(
                new Nota("EV-002", CEDULA, 18.0),
                new Nota("EV-003", CEDULA, 9.5),
                new Nota("EV-001", CEDULA, 12.0));

        List<String> resultado = FormateadorFicha.formatearNotas(notasOrdenadas, evaluaciones);

        assertEquals(
                List.of("2026-01-20 - 18,00",
                        "2026-01-15 - 9,50",
                        "2026-01-10 - 12,00"),
                resultado);
        // Regresion: "9,50" NO debe saltar al inicio por orden alfabetico.
        assertTrue(resultado.get(1).contains("9,50"),
                "El 9,50 debe conservar su posicion cronologica (2da).");
    }

    @Test // CP1-05: faltas de mas reciente a mas antigua
    void formateaFaltasEnOrdenDescendente() {
        List<LocalDate> faltas = List.of(
                LocalDate.of(2026, 3, 10),
                LocalDate.of(2026, 3, 5),
                LocalDate.of(2026, 3, 1));

        assertEquals(
                List.of("2026-03-10", "2026-03-05", "2026-03-01"),
                FormateadorFicha.formatearFaltas(faltas));
    }
}