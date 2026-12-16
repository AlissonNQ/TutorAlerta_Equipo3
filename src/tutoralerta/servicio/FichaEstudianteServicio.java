package tutoralerta.servicio;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteServicio {

    public String calcularPorcentajeAsistencia(String cedula, List<Sesion> sesiones) {
        if (cedula == null || cedula.isBlank() || sesiones == null || sesiones.isEmpty()) {
            return "Sin datos";
        }

        List<Sesion> sesionesEstudiante = sesiones.stream()
                .filter(s -> cedula.equals(s.getCedula()))
                .toList();

        if (sesionesEstudiante.isEmpty()) {
            return "Sin datos";
        }

        long presentes = sesionesEstudiante.stream()
                .filter(s -> "PRESENTE".equalsIgnoreCase(s.getEstado()))
                .count();

        double porcentaje = (presentes * 100.0) / sesionesEstudiante.size();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("es", "EC"));
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("0.0", symbols);
        return df.format(porcentaje) + " %";
    }

    public String calcularPromedio(List<Double> notas) {
        if (notas == null || notas.isEmpty()) {
            return "Sin notas";
        }

        double suma = 0.0;
        int validas = 0;
        for (Double nota : notas) {
            if (nota != null && nota >= 0.0) {
                suma += nota;
                validas++;
            }
        }

        if (validas == 0) {
            return "Sin notas";
        }

        double promedio = suma / validas;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("es", "EC"));
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("0.00", symbols);
        return df.format(promedio);
    }

    public List<Nota> obtenerNotasOrdenadasRecientesPrimero(
            String cedula,
            List<Evaluacion> evaluaciones,
            List<Nota> notas
    ) {
        if (cedula == null || cedula.isBlank() || notas == null || notas.isEmpty()) {
            return List.of();
        }

        Map<String, LocalDate> fechaPorEvaluacion = new HashMap<>();
        if (evaluaciones != null) {
            for (Evaluacion ev : evaluaciones) {
                fechaPorEvaluacion.put(ev.getIdEvaluacion(), ev.getFecha());
            }
        }

        return notas.stream()
                .filter(n -> cedula.equals(n.getCedula()) && n.getCalificacion() >= 0.0)
                .sorted(Comparator.comparing(
                        (Nota n) -> fechaPorEvaluacion.getOrDefault(n.getIdEvaluacion(), LocalDate.MIN)
                ).reversed())
                .toList();
    }

    public List<LocalDate> obtenerFaltasOrdenadasRecientesPrimero(String cedula, List<Sesion> sesiones) {
        return sesiones.stream()
                .filter(s -> cedula.equals(s.getCedula()))
                .filter(s -> "AUSENTE".equalsIgnoreCase(s.getEstado()))
                .map(Sesion::getFecha)
                .sorted(Comparator.reverseOrder())
                .toList();
    }
}