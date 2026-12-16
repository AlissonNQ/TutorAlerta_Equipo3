package tutoralerta.servicio;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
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
}