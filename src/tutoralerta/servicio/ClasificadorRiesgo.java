package tutoralerta.servicio;

public class ClasificadorRiesgo {

    public String clasificarNivel(double asistencia, double promedio) {
        if (asistencia < 70) {
            return "Alto";
        }
        throw new UnsupportedOperationException("Clasificación pendiente para esta asistencia");
    }
}
