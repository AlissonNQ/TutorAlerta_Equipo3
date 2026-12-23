package tutoralerta.persistencia;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tutoralerta.modelo.Sesion;

public class RepositorioSesiones {
    private static final String ARCHIVO = "sesiones.csv";
    private static final String ENCABEZADO = "fecha;cedula;estado";

    public List<Sesion> cargar() {
        List<Sesion> sesiones = new ArrayList<>();
        List<String> lineas = GestorCSV.leerLineas(ARCHIVO);
        for (int i = 0; i < lineas.size(); i++) {
            String[] partes = lineas.get(i).split(";");
            if (partes.length >= 3) {
                try {
                    LocalDate fecha = LocalDate.parse(partes[0].trim());
                    String cedula = partes[1].trim();
                    String estado = normalizarEstadoLectura(partes[2].trim());
                    if (!cedula.isEmpty() && estado != null) {
                        sesiones.add(new Sesion(fecha, cedula, estado));
                    }
                } catch (DateTimeParseException ignored) {
                }
            }
        }
        return sesiones;
    }

    public List<Sesion> cargarPorFecha(LocalDate fecha) {
        List<Sesion> resultado = new ArrayList<>();
        if (fecha == null) {
            return resultado;
        }
        List<Sesion> todas = cargar();
        for (int i = 0; i < todas.size(); i++) {
            Sesion s = todas.get(i);
            if (fecha.equals(s.getFecha())) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    public Map<String, String> obtenerEstadosPorFecha(LocalDate fecha) {
        Map<String, String> estados = new LinkedHashMap<>();
        List<Sesion> sesionesFecha = cargarPorFecha(fecha);
        for (int i = 0; i < sesionesFecha.size(); i++) {
            Sesion s = sesionesFecha.get(i);
            String cedula = s.getCedula() == null ? "" : s.getCedula().trim();
            String estado = normalizarEstadoLectura(s.getEstado());
            if (!cedula.isEmpty() && estado != null) {
                // Si hay duplicados en el CSV, se conserva el Ãºltimo registro vÃ¡lido.
                estados.put(cedula, estado);
            }
        }
        return estados;
    }

    public void guardar(List<Sesion> sesiones) {
        List<String> filas = new ArrayList<>();
        for (int i = 0; i < sesiones.size(); i++) {
            Sesion s = sesiones.get(i);
            if (s == null || s.getFecha() == null) {
                continue;
            }
            String cedula = s.getCedula() == null ? "" : s.getCedula().trim();
            // Al guardar, solo estados vÃ¡lidos de la app.
            String estado = normalizarEstado(s.getEstado());
            if (cedula.isEmpty() || estado == null) {
                continue;
            }
            String fila = s.getFecha().toString() + ";" + cedula + ";" + estado;
            filas.add(fila);
        }
        GestorCSV.escribirLineas(ARCHIVO, ENCABEZADO, filas);
    }

    /**
     * Reemplaza la asistencia de una fecha especÃ­fica.
     * - Elimina registros previos de esa fecha.
     * - Deduplica por (fecha, cÃ©dula) conservando el Ãºltimo estado recibido.
     * - Conserva intactos los registros de otras fechas.
     */
    public void guardarPorFecha(LocalDate fecha, List<Sesion> sesionesDeFecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser null.");
        }
        if (sesionesDeFecha == null) {
            sesionesDeFecha = new ArrayList<>();
        }

        // Deduplica por (fecha, cÃ©dula) conservando el Ãºltimo estado recibido.
        // Solo se aceptan estados vÃ¡lidos de la UI (PRESENTE/AUSENTE; FALTA se mapea a AUSENTE).
        LinkedHashMap<String, Sesion> deduplicadas = new LinkedHashMap<>();
        for (int i = 0; i < sesionesDeFecha.size(); i++) {
            Sesion s = sesionesDeFecha.get(i);
            if (s == null) {
                continue;
            }
            String cedula = s.getCedula() == null ? "" : s.getCedula().trim();
            String estado = normalizarEstado(s.getEstado());
            if (cedula.isEmpty() || estado == null) {
                continue;
            }
            deduplicadas.put(cedula, new Sesion(fecha, cedula, estado));
        }

        // Si no hay nada vÃ¡lido que guardar para esta fecha, no borrar la fecha existente.
        // Esto evita sobrescribir con datos vacÃ­os por error.
        if (deduplicadas.isEmpty()) {
            return;
        }

        List<Sesion> todas = cargar();
        List<Sesion> resultado = new ArrayList<>();
        for (int i = 0; i < todas.size(); i++) {
            Sesion s = todas.get(i);
            if (!fecha.equals(s.getFecha())) {
                resultado.add(s);
            }
        }

        resultado.addAll(deduplicadas.values());
        guardar(resultado);
    }

    private String normalizarEstado(String estado) {
        if (estado == null) {
            return null;
        }
        String limpio = estado.trim().toUpperCase();
        if ("PRESENTE".equals(limpio)) {
            return "PRESENTE";
        }
        if ("AUSENTE".equals(limpio) || "FALTA".equals(limpio)) {
            return "AUSENTE";
        }
        // Para guardado: solo se aceptan estados vÃ¡lidos.
        return null;
    }

    private String normalizarEstadoLectura(String estado) {
        if (estado == null) {
            return null;
        }
        String limpio = estado.trim().toUpperCase();
        if ("PRESENTE".equals(limpio)) {
            return "PRESENTE";
        }
        if ("AUSENTE".equals(limpio) || "FALTA".equals(limpio)) {
            return "AUSENTE";
        }
        // Compatibilidad con datos histÃ³ricos (p.ej. JUSTIFICADA): se conserva en lectura.
        return limpio.isEmpty() ? null : limpio;
    }
}

