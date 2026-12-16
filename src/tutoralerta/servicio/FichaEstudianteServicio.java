package tutoralerta.servicio;

import java.util.List;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteServicio {

    public String calcularPorcentajeAsistencia(String cedula, List<Sesion> sesiones) {
        List<Sesion> sesionesEstudiante = sesiones.stream()
                .filter(s -> cedula.equals(s.getCedula()))
                .toList();

        long presentes = sesionesEstudiante.stream()
                .filter(s -> "PRESENTE".equalsIgnoreCase(s.getEstado()))
                .count();

        double porcentaje = (presentes * 100.0) / sesionesEstudiante.size();
        return String.valueOf(porcentaje).replace('.', ',') + " %";
    }
}