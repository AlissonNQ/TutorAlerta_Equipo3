package tutoralerta.servicio;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ClasificadorRiesgo {

    private static final double LIMITE_ASISTENCIA_RIESGO_ALTO = 70;
    private static final double LIMITE_ASISTENCIA_RIESGO_MEDIO = 80;
    private static final double LIMITE_PROMEDIO_RIESGO_ALTO = 14;
    private static final double LIMITE_PROMEDIO_RIESGO_MEDIO = 16;

    // Los límites de riesgo son estrictos, incluso si se proporciona una tolerancia.
    public String clasificarNivel(Double asistencia, Double promedio, double toleranciaIgnorada) {
        return clasificarNivel(asistencia, promedio);
    }

    /**
     * Clasifica según el mayor riesgo indicado por la asistencia y el promedio.
     * Con al menos 80 % de asistencia, un promedio de 15,99 indica riesgo medio
     * y uno de 16 exactos ya indica riesgo bajo.
     *
     * @param asistencia porcentaje de asistencia de 0 a 100 o null si no hay sesiones
     * @param promedio promedio de notas sobre 20 o null si no hay notas
     * @return "Alto", "Medio" o "Bajo"
     */
    public String clasificarNivel(Double asistencia, Double promedio) {
        if (estaPorDebajo(asistencia, LIMITE_ASISTENCIA_RIESGO_ALTO)
                || estaPorDebajo(promedio, LIMITE_PROMEDIO_RIESGO_ALTO)) {
            return "Alto";
        }
        if (estaPorDebajo(asistencia, LIMITE_ASISTENCIA_RIESGO_MEDIO)
                || estaPorDebajo(promedio, LIMITE_PROMEDIO_RIESGO_MEDIO)) {
            return "Medio";
        }
        return "Bajo";
    }

    public List<String> obtenerListaRiesgo(List<RegistroRiesgo> entradas, double tolerancia) {
        record Clasificado(String apellido, String nivel) {
            boolean requiereTutoria() {
                return "Alto".equals(nivel) || "Medio".equals(nivel);
            }
        }

        Collator ordenApellidos = Collator.getInstance(Locale.forLanguageTag("es-EC"));
        return entradas.stream()
                .map(r -> new Clasificado(r.apellido(),
                        clasificarNivel(r.asistencia(), r.promedio(), tolerancia)))
                .filter(Clasificado::requiereTutoria)
                .sorted(Comparator.comparingInt((Clasificado c) -> "Alto".equals(c.nivel()) ? 0 : 1)
                        .thenComparing(Clasificado::apellido, ordenApellidos))
                .map(c -> c.apellido() + " (" + c.nivel() + ")")
                .toList();
    }

    private static boolean estaPorDebajo(Double valor, double limite) {
        return valor != null && valor < limite;
    }
}
