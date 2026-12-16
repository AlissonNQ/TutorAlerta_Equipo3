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
        double suma = 0.0;
        for (Double nota : notas) {
            if (nota != null) {
                suma += nota;
            }
        }
        double promedio = suma / notas.size();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("es", "EC"));
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("0.00", symbols);
        return df.format(promedio);
    }
}