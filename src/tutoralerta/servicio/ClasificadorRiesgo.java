package tutoralerta.servicio;

public class ClasificadorRiesgo {

    // Los límites de riesgo son estrictos, incluso si se proporciona una tolerancia.
    public String clasificarNivel(double asistencia, double promedio, double toleranciaIgnorada) {
        return clasificarNivel(asistencia, promedio);
    }

    public String clasificarNivel(double asistencia, double promedio) {
        if (asistencia < 70 || promedio < 14) {
            return "Alto";
        }
        if (asistencia < 80 || promedio < 16) {
            return "Medio";
        }
        throw new UnsupportedOperationException("Clasificación pendiente para esta asistencia");
    }
}
