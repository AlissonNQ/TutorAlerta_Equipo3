package tutoralerta.servicio;

import java.time.LocalDate;
import java.util.List;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteTestRunner {

    public static void main(String[] args) {
        testPorcentajeAsistencia();
        testPromedioSobre20();
        testOrdenamientoNotasYFaltas();
        System.out.println("OK - Todos los tests pasaron");
    }

    static void testPorcentajeAsistencia() {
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

        assert "87,5 %".equals(servicio.calcularPorcentajeAsistencia(cedula, sesiones))
                : "Fallo CP1: porcentaje asistencia";
        assert "Sin datos".equals(servicio.calcularPorcentajeAsistencia(cedula, List.of()))
                : "Fallo CP2: sin sesiones";
    }

    static void testPromedioSobre20() {
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Double> notas = List.of(14.0, 16.0, 15.0);

        assert "15,00".equals(servicio.calcularPromedio(notas))
                : "Fallo CP3: promedio sobre 20";
        assert "Sin notas".equals(servicio.calcularPromedio(List.of()))
                : "Fallo CP4: sin notas";
    }

    static void testOrdenamientoNotasYFaltas() {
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
        assert List.of("E2", "E3", "E1").equals(notasOrdenadas.stream().map(Nota::getIdEvaluacion).toList())
                : "Fallo CP5: ordenamiento de notas";

        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 9, 10), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 11, 2), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 10, 5), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 10, 12), cedula, "AUSENTE")
        );

        List<LocalDate> faltasOrdenadas = servicio.obtenerFaltasOrdenadasRecientesPrimero(cedula, sesiones);
        assert List.of(
                LocalDate.of(2026, 11, 2),
                LocalDate.of(2026, 10, 12),
                LocalDate.of(2026, 9, 10)
        ).equals(faltasOrdenadas)
                : "Fallo CP6: ordenamiento de faltas";
    }
}