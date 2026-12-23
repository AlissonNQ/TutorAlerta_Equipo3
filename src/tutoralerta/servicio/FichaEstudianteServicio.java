package tutoralerta.servicio;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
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
        Double porcentaje = calcularPorcentajeAsistenciaNumerico(cedula, sesiones);
        if (porcentaje == null) {
            return "Sin datos";
        }
        return formatearDecimal(porcentaje, "0.0") + " %";
    }
    
public String calcularPromedio(List<Double> notas) {
        Double promedio = calcularPromedioNumerico(notas);
        if (promedio == null) {
            return "Sin notas";
        }
        return formatearDecimal(promedio, "0.00");
    }

// =====================================================================
    //  HU-B4 - Valores numericos para la Ficha del Estudiante.
    //  Unica fuente de verdad del calculo: las versiones en String de arriba
    //  delegan aqui, por lo que la vista y el panel de Riesgo muestran lo
    //  mismo. La vista recibe Double directamente (sin String -> Double).
    // =====================================================================

    /** @return porcentaje de asistencia de 0 a 100, o null si no hay datos. */
    public Double calcularPorcentajeAsistenciaNumerico(String cedula, List<Sesion> sesiones) {
        if (cedula == null || cedula.isBlank() || sesiones == null || sesiones.isEmpty()) {
            return null;
        }
        long total = 0;
        long presentes = 0;
        for (int i = 0; i < sesiones.size(); i++) {
            Sesion s = sesiones.get(i);
            if (s == null || !cedula.equals(s.getCedula())) {
                continue;
            }
            total++;
            if ("PRESENTE".equalsIgnoreCase(s.getEstado())) {
                presentes++;
            }
        }
        if (total == 0) {
            return null;
        }
        return (presentes * 100.0) / total;
    }

    /** @return promedio sobre 20, o null si no hay notas validas. */
    public Double calcularPromedioNumerico(List<Double> notas) {
        if (notas == null || notas.isEmpty()) {
            return null;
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
            return null;
        }
        return suma / validas;
    }

    /**
     * Promedio de UN estudiante filtrando por cedula.
     * Centraliza la logica que en PanelClasificacionRiesgo estaba rota (C1).
     */
    public Double calcularPromedioDeEstudiante(String cedula, List<Nota> notas) {
        if (cedula == null || cedula.isBlank() || notas == null || notas.isEmpty()) {
            return null;
        }
        List<Double> calificaciones = new ArrayList<>();
        for (int i = 0; i < notas.size(); i++) {
            Nota n = notas.get(i);
            if (n != null && cedula.equals(n.getCedula()) && n.getCalificacion() >= 0.0) {
                calificaciones.add(n.getCalificacion());
            }
        }
        return calcularPromedioNumerico(calificaciones);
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