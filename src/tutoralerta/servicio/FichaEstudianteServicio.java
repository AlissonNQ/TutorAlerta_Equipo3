package tutoralerta.servicio;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteServicio {

    public String calcularPorcentajeAsistencia(String cedula, List<Sesion> sesiones) {
        List<Sesion> sesionesEstudiante = sesiones.stream()
                .filter(s -> cedula.equals(s.getCedula()))
                .toList();

        long presentes = sesionesEstudiante.stream()
                .filter(s -> "PRESENTE".equalsIgnoreCase(s.getEstado()))
                .count();

        if (presentes == 0) {
            return "Sin datos";
        }

        double porcentaje = (presentes == sesionesEstudiante.size())
                ? 100.0
                : (presentes * 100.0) / sesionesEstudiante.size();

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("es", "EC"));
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("0.0", symbols);
        return df.format(porcentaje) + " %";
    }
}