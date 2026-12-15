package tutoralerta.servicio;

public class ClasificadorRiesgo {

    private static final double LIMITE_ASISTENCIA_RIESGO_ALTO = 70;
    private static final double LIMITE_ASISTENCIA_RIESGO_MEDIO = 80;
    private static final double LIMITE_PROMEDIO_RIESGO_ALTO = 14;
    private static final double LIMITE_PROMEDIO_RIESGO_MEDIO = 16;

    // Los límites de riesgo son estrictos, incluso si se proporciona una tolerancia.
    public String clasificarNivel(double asistencia, double promedio, double toleranciaIgnorada) {
        return clasificarNivel(asistencia, promedio);
    }

    public String clasificarNivel(double asistencia, double promedio) {
        if (asistencia < LIMITE_ASISTENCIA_RIESGO_ALTO || promedio < LIMITE_PROMEDIO_RIESGO_ALTO) {
            return "Alto";
        }
        if (asistencia < LIMITE_ASISTENCIA_RIESGO_MEDIO || promedio < LIMITE_PROMEDIO_RIESGO_MEDIO) {
            return "Medio";
        }
        throw new UnsupportedOperationException("Clasificación pendiente para esta asistencia");
    }
}
