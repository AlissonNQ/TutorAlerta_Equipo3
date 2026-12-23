package tutoralerta.vista;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;

/**
 * HU-B4 - Formateo de la Ficha del Estudiante (vista).
 *
 * Usa DecimalFormat con separador decimal ',' (es-EC), EXACTAMENTE igual que
 * FichaEstudianteServicio, para que la vista jamas muestre "87.5 %" en lugar
 * de "87,5 %" (defecto de la version anterior que usaba String.format con el
 * Locale por defecto de la JVM).
 *
 * IMPORTANTE: las listas llegan ya ordenadas de mas reciente a mas antigua
 * desde FichaEstudianteServicio; aqui SOLO se formatea y se conserva el orden.
 * Nunca se re-ordena por texto: un "9,50" no debe pasar antes que un "18,00".
 */
public final class FormateadorFicha {

    private static final Locale LOCALE_EC = Locale.of("es", "EC");
    private static final String SIN_DATOS = "Sin datos";
    private static final String SIN_NOTAS = "Sin notas";

    private FormateadorFicha() {
    }

    /** @return "87,5 %" o "Sin datos" si el valor es null. */
    public static String formatearPorcentaje(Double porcentaje) {
        if (porcentaje == null) {
            return SIN_DATOS;
        }
        return formatearDecimal(porcentaje, "0.0") + " %";
    }

    /** @return "14,67" (2 decimales) o "Sin notas" si el valor es null. */
    public static String formatearPromedio(Double promedio) {
        if (promedio == null) {
            return SIN_NOTAS;
        }
        return formatearDecimal(promedio, "0.00");
    }

    /**
     * Convierte las notas YA ordenadas por fecha en texto visible.
     * Conserva el orden recibido; no re-ordena.
     */
    public static List<String> formatearNotas(List<Nota> notasOrdenadas, List<Evaluacion> evaluaciones) {
        if (notasOrdenadas == null || notasOrdenadas.isEmpty()) {
            return List.of();
        }

        Map<String, LocalDate> fechaPorEvaluacion = new HashMap<>();
        if (evaluaciones != null) {
            for (Evaluacion ev : evaluaciones) {
                fechaPorEvaluacion.put(ev.getIdEvaluacion(), ev.getFecha());
            }
        }

        List<String> resultado = new ArrayList<>();
        for (Nota nota : notasOrdenadas) {
            LocalDate fecha = fechaPorEvaluacion.get(nota.getIdEvaluacion());
            String fechaTexto = (fecha == null) ? "Sin fecha" : fecha.toString();
            resultado.add(fechaTexto + " - " + formatearDecimal(nota.getCalificacion(), "0.00"));
        }
        return resultado;
    }

    /** Convierte las faltas YA ordenadas (mas reciente primero) en texto. */
    public static List<String> formatearFaltas(List<LocalDate> faltasOrdenadas) {
        if (faltasOrdenadas == null || faltasOrdenadas.isEmpty()) {
            return List.of();
        }
        List<String> resultado = new ArrayList<>();
        for (LocalDate fecha : faltasOrdenadas) {
            if (fecha != null) {
                resultado.add(fecha.toString());
            }
        }
        return resultado;
    }

    private static String formatearDecimal(double valor, String patron) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_EC);
        symbols.setDecimalSeparator(',');
        return new DecimalFormat(patron, symbols).format(valor);
    }
}