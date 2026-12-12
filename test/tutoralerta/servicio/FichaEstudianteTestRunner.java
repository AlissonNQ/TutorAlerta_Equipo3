package tutoralerta.servicio;

import java.time.LocalDate;
import java.util.List;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteTestRunner {

    public static void main(String[] args) {
        testPorcentajeAsistencia();
        System.out.println("OK - Tests de asistencia pasaron");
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
}