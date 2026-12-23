package tutoralerta.persistencia;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import tutoralerta.modelo.Estudiante;

public class RepositorioEstudiantes {
    private static final String ARCHIVO = "estudiantes.csv";
    private static final String ENCABEZADO = "cedula;nombres;apellidos;correo;fechaRegistro";

    public List<Estudiante> cargar(){
        List<Estudiante> estudiantes = new ArrayList<>();
        List<String> lineas = GestorCSV.leerLineas(ARCHIVO);
        for (int i=0; i < lineas.size(); i++){
            String[] partes = lineas.get(i).split(";");
            if(partes.length >= 4){
                LocalDate fechaRegistro = null;
                if (partes.length >= 5) {
                    String rawFecha = partes[4].trim();
                    if (!rawFecha.isEmpty()) {
                        try {
                            fechaRegistro = LocalDate.parse(rawFecha);
                        } catch (DateTimeParseException ignored) {
                            // Compatibilidad: si la fecha es inválida, se trata como sin fecha.
                        }
                    }
                }
                Estudiante est = new Estudiante(
                    partes[0].trim(),
                    partes[1].trim(),
                    partes[2].trim(),
                    partes[3].trim(),
                    fechaRegistro
                );
                estudiantes.add(est);
            }
        }
        return estudiantes;
    }

    public void guardar(List<Estudiante> estudiantes){
        List<String> filas = new ArrayList<>();
        for(int i=0; i < estudiantes.size(); i++){
            Estudiante e = estudiantes.get(i);
            String fechaRegistro = e.getFechaRegistro() == null ? "" : e.getFechaRegistro().toString();
            String fila = e.getCedula() + ";" + e.getNombres() + ";" + e.getApellidos() + ";" + e.getCorreo() + ";" + fechaRegistro;
            filas.add(fila);
        }
        GestorCSV.escribirLineas(ARCHIVO, ENCABEZADO, filas);
    }
}
