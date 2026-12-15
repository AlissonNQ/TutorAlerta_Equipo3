package tutoralerta.servicio;

public class ClasificadorRiesgo {

    private static final double LIMITE_ASISTENCIA_RIESGO_ALTO = 70;
    private static final double LIMITE_ASISTENCIA_RIESGO_MEDIO = 80;

    // Los límites de riesgo son estrictos, incluso si se proporciona una tolerancia.
    public String clasificarNivel(double asistencia, double promedio, double toleranciaIgnorada) {
        return clasificarNivel(asistencia, promedio);
    }

    public String clasificarNivel(double asistencia, double promedio) {
        if (asistencia < LIMITE_ASISTENCIA_RIESGO_ALTO || promedio < 14) {
            return "Alto";
        }
        if (asistencia < LIMITE_ASISTENCIA_RIESGO_MEDIO || promedio < 16) {
            return "Medio";
        }
        throw new UnsupportedOperationException("Clasificación pendiente para esta asistencia");
    }
}
