package tutoralerta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;

public class FichaEstudianteTest {

    @Test //CP-01: Cálculo estándar con 1 decimal (7 de 8 sesiones -> 87,5 %)
    public void calculoEstandarAsistenciaConUnDecimal(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 2), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 3), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 4), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 6), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 7), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 8), cedula, "AUSENTE")
        );
        //act
        String resultado = servicio.calcularPorcentajeAsistencia(cedula, sesiones);
        //assert
        assertEquals("87,5 %", resultado);
    }

    @Test //CP-02: Redondeo a 1 decimal (2 de 3 sesiones -> 66,7 %)
    public void redondeoAsistenciaAUnDecimal(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 2), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 3), cedula, "AUSENTE")
        );
        //act
        String resultado = servicio.calcularPorcentajeAsistencia(cedula, sesiones);
        //assert
        assertEquals("66,7 %", resultado);
    }

    @Test //CP-03: Asistencia perfecta (5 de 5 sesiones -> 100,0 %)
    public void asistenciaPerfecta(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 2), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 3), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 4), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), cedula, "PRESENTE")
        );
        //act
        String resultado = servicio.calcularPorcentajeAsistencia(cedula, sesiones);
        //assert
        assertEquals("100,0 %", resultado);
    }

    @Test //CP-04: Asistencia nula (0 de 5 sesiones -> 0,0 %)
    public void asistenciaNula(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 3, 2), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 3, 3), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 3, 4), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), cedula, "AUSENTE")
        );
        //act
        String resultado = servicio.calcularPorcentajeAsistencia(cedula, sesiones);
        //assert
        assertEquals("0,0 %", resultado);
    }

    @Test //CP-05: Sin sesiones registradas (división por cero -> "Sin datos")
    public void sinSesionesRegistradas(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of();
        //act
        String resultado = servicio.calcularPorcentajeAsistencia(cedula, sesiones);
        //assert
        assertEquals("Sin datos", resultado);
    }

    @Test //CP-06: Cálculo estándar sobre 20 con 2 decimales ([14, 16, 15] -> "15,00")
    public void calculoEstandarPromedioSobre20(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Double> notas = List.of(14.0, 16.0, 15.0);
        //act
        String resultado = servicio.calcularPromedio(notas);
        //assert
        assertEquals("15,00", resultado);
    }

    @Test //CP-07: Redondeo a 2 decimales ([14, 15, 15] -> "14,67")
    public void redondeoPromedioADosDecimales(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Double> notas = List.of(14.0, 15.0, 15.0);
        //act
        String resultado = servicio.calcularPromedio(notas);
        //assert
        assertEquals("14,67", resultado);
    }

    @Test //CP-08: Estudiante sin notas (lista vacía -> "Sin notas")
    public void estudianteSinNotas(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        List<Double> notas = List.of();
        //act
        String resultado = servicio.calcularPromedio(notas);
        //assert
        assertEquals("Sin notas", resultado);
    }

    @Test //CP-09: Orden cronológico inverso de notas ([10/01: 12, 20/01: 18, 15/01: 15] -> [18, 15, 12])
    public void ordenCronologicoInversoDeNotas(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Evaluacion> evaluaciones = List.of(
                new Evaluacion("E1", "Eval 1", LocalDate.of(2026, 1, 10)),
                new Evaluacion("E2", "Eval 2", LocalDate.of(2026, 1, 20)),
                new Evaluacion("E3", "Eval 3", LocalDate.of(2026, 1, 15))
        );
        List<Nota> notas = List.of(
                new Nota("E1", cedula, 12.0),
                new Nota("E2", cedula, 18.0),
                new Nota("E3", cedula, 15.0)
        );
        //act
        List<Nota> ordenadas = servicio.obtenerNotasOrdenadasRecientesPrimero(cedula, evaluaciones, notas);
        List<Double> calificaciones = ordenadas.stream().map(Nota::getCalificacion).toList();
        //assert
        assertEquals(List.of(18.0, 15.0, 12.0), calificaciones);
    }

    @Test //CP-10: Filtrado y orden de fechas de inasistencia (["10/03", "05/03"])
    public void filtradoYOrdenFechasInasistencia(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), cedula, "AUSENTE"),
                new Sesion(LocalDate.of(2026, 3, 10), cedula, "AUSENTE")
        );
        //act
        List<LocalDate> faltas = servicio.obtenerFaltasOrdenadasRecientesPrimero(cedula, sesiones);
        //assert
        assertEquals(
                List.of(LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 5)),
                faltas
        );
    }

    @Test //CP-11: Estudiante con asistencia perfecta sin faltas (lista vacía [])
    public void estudianteSinFaltasDevuelveListaVacia(){
        //arrange
        FichaEstudianteServicio servicio = new FichaEstudianteServicio();
        String cedula = "1726562322";
        List<Sesion> sesiones = List.of(
                new Sesion(LocalDate.of(2026, 3, 1), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 5), cedula, "PRESENTE"),
                new Sesion(LocalDate.of(2026, 3, 10), cedula, "PRESENTE")
        );
        //act
        List<LocalDate> faltas = servicio.obtenerFaltasOrdenadasRecientesPrimero(cedula, sesiones);
        //assert
        assertEquals(List.of(), faltas);
    }
}