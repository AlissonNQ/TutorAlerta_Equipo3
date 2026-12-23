package tutoralerta.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tutoralerta.modelo.Sesion;

public class RepositorioSesionesTest {

    @TempDir
    Path tempDir;

    private RepositorioSesiones nuevoRepo() {
        System.setProperty("tutoralerta.datos.dir", tempDir.toString());
        return new RepositorioSesiones();
    }

    @Test
    void guardarAusenteLuegoCambiarFechaYVolverMantieneEstado() {
        RepositorioSesiones repo = nuevoRepo();
        LocalDate fechaA = LocalDate.of(2026, 3, 10);
        LocalDate fechaB = LocalDate.of(2026, 3, 11);
        String cedula = "1718696741";

        List<Sesion> asistenciaA = new ArrayList<>();
        asistenciaA.add(new Sesion(fechaA, cedula, "AUSENTE"));
        asistenciaA.add(new Sesion(fechaA, "1723456789", "PRESENTE"));
        repo.guardarPorFecha(fechaA, asistenciaA);

        // Cambiar a fecha B y guardar otro estado distinto
        List<Sesion> asistenciaB = new ArrayList<>();
        asistenciaB.add(new Sesion(fechaB, cedula, "PRESENTE"));
        repo.guardarPorFecha(fechaB, asistenciaB);

        // Volver a fecha A: debe conservar AUSENTE
        Map<String, String> estadosA = repo.obtenerEstadosPorFecha(fechaA);
        assertEquals("AUSENTE", estadosA.get(cedula));
        assertEquals("PRESENTE", estadosA.get("1723456789"));
    }

    @Test
    void guardarMismaFechaReemplazaSinDuplicar() throws IOException {
        RepositorioSesiones repo = nuevoRepo();
        LocalDate fecha = LocalDate.of(2026, 4, 1);
        String cedula = "1718696741";

        List<Sesion> primera = new ArrayList<>();
        primera.add(new Sesion(fecha, cedula, "PRESENTE"));
        repo.guardarPorFecha(fecha, primera);

        // Guardar de nuevo la misma fecha con cambio de estado (simula re-edición)
        List<Sesion> segunda = new ArrayList<>();
        segunda.add(new Sesion(fecha, cedula, "AUSENTE"));
        // incluye un duplicado en la misma carga; debe conservar el último válido
        segunda.add(new Sesion(fecha, cedula, "AUSENTE"));
        repo.guardarPorFecha(fecha, segunda);

        List<Sesion> guardadas = repo.cargarPorFecha(fecha);
        assertEquals(1, guardadas.size());
        assertEquals("AUSENTE", guardadas.get(0).getEstado());

        // Verificar que el CSV no tenga filas duplicadas para la fecha+cedula
        Path csv = tempDir.resolve("sesiones.csv");
        List<String> lineas = Files.readAllLines(csv);
        long ocurrencias = lineas.stream()
                .filter(l -> l.startsWith("2026-04-01;1718696741;"))
                .count();
        assertEquals(1, ocurrencias);
    }

    @Test
    void noSobrescribeConDatosVacios() {
        RepositorioSesiones repo = nuevoRepo();
        LocalDate fecha = LocalDate.of(2026, 5, 1);
        String cedula = "1718696741";

        List<Sesion> asistencia = new ArrayList<>();
        asistencia.add(new Sesion(fecha, cedula, "AUSENTE"));
        repo.guardarPorFecha(fecha, asistencia);

        // Intento de guardar datos vacíos/no válidos para la misma fecha: no debe borrar lo existente
        List<Sesion> vacio = new ArrayList<>();
        vacio.add(new Sesion(fecha, "", "PRESENTE"));
        vacio.add(new Sesion(fecha, cedula, "INVALIDO"));
        repo.guardarPorFecha(fecha, vacio);

        Map<String, String> estados = repo.obtenerEstadosPorFecha(fecha);
        assertEquals("AUSENTE", estados.get(cedula));
    }

    @Test
    void conservaRegistrosDeOtrasFechas() {
        RepositorioSesiones repo = nuevoRepo();
        LocalDate fechaA = LocalDate.of(2026, 6, 1);
        LocalDate fechaB = LocalDate.of(2026, 6, 2);

        List<Sesion> a = new ArrayList<>();
        a.add(new Sesion(fechaA, "111", "AUSENTE"));
        repo.guardarPorFecha(fechaA, a);

        List<Sesion> b = new ArrayList<>();
        b.add(new Sesion(fechaB, "222", "PRESENTE"));
        repo.guardarPorFecha(fechaB, b);

        // Reemplazar fecha A no debe tocar fecha B
        List<Sesion> a2 = new ArrayList<>();
        a2.add(new Sesion(fechaA, "111", "PRESENTE"));
        repo.guardarPorFecha(fechaA, a2);

        assertEquals("PRESENTE", repo.obtenerEstadosPorFecha(fechaA).get("111"));
        assertEquals("PRESENTE", repo.obtenerEstadosPorFecha(fechaB).get("222"));

        // total 2 registros (uno por fecha)
        List<Sesion> todas = repo.cargar();
        todas.sort(Comparator.comparing(Sesion::getFecha).thenComparing(Sesion::getCedula));
        assertEquals(2, todas.size());
    }
}
