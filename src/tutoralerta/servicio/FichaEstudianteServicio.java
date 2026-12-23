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

    private static final Locale LOCALE_EC = Locale.of("es", "EC");

    private String formatearDecimal(double valor, String patron) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_EC);
        symbols.setDecimalSeparator(',');
        return new DecimalFormat(patron, symbols).format(valor);
    }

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
        return formatearDecimal(porcentaje, "0.0") + " %";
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

        return formatearDecimal(suma / validas, "0.00");
    }

    // =====================================================================
    //  HU-B4 - Valores numericos para la Ficha del Estudiante.
    //  STUB DEL PASO "ROJO": devuelven null hasta feat(HU-B4-CP1).
    //  Permiten que la vista reciba Double directamente y evitan la
    //  conversion fragil String -> Double -> String (defecto C1).
    // =====================================================================

    /** @return porcentaje de asistencia de 0 a 100, o null si no hay datos. */
    public Double calcularPorcentajeAsistenciaNumerico(String cedula, List<Sesion> sesiones) {
        return null;
    }

    /** @return promedio sobre 20, o null si no hay notas validas. */
    public Double calcularPromedioNumerico(List<Double> notas) {
        return null;
    }

    /** @return promedio del estudiante, o null si no tiene notas. */
    public Double calcularPromedioDeEstudiante(String cedula, List<Nota> notas) {
        return null;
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
        if (cedula == null || cedula.isBlank() || sesiones == null || sesiones.isEmpty()) {
            return List.of();
        }

        return sesiones.stream()
                .filter(s -> cedula.equals(s.getCedula()))
                .filter(s -> "AUSENTE".equalsIgnoreCase(s.getEstado()))
                .map(Sesion::getFecha)
                .sorted(Comparator.reverseOrder())
                .toList();
    }
}