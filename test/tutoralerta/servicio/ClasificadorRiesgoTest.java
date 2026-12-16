package tutoralerta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

public class ClasificadorRiesgoTest {
    
    @Test //CP-01: Riesgo Alto por asistencia (< 70 %)
    public void riesgoAltoPorAsistenciaMenorA70(){
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(69.90,18.00, 0.01);
        //assert
        assertEquals("Alto", nivel);
    }

    @Test //CP-02: Riesgo Alto por promedio en frontera inferior (< 12.0)
    public void riesgoAltoPorPromedioMenorA14(){
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(85.00, 13.00, 0.01);
        //assert
        assertEquals("Alto", nivel);
    }

    @Test //CP-03: Riesgo Alto cuando ambos valores son críticos
    public void riesgoAltoCuandoAmbosValoresSonCriticos(){
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String resultado = clasificador.clasificarNivel(65.00, 12.50, 0.01);
        //assert
        assertEquals("Alto", resultado);
    }

    @Test // CP-04: Valor límite superior de Alto (70% pasa a Medio) 
    public void riesgoMedioEnLimiteSuperiorAsistencia70() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(70.00, 17.00, 0.01);
        //assert
        assertEquals("Medio", nivel);
    }

    @Test // CP-05: Valor límite superior de Alto en promedio (14 pasa a Medio) 
    public void riesgoMedioEnLimiteSuperiorPromedio14() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(85.00, 14.00, 0.01);
        //assert
        assertEquals("Medio", nivel);
    }

    @Test // CP-06: Riesgo Medio por asistencia (<80%) 
    public void riesgoMedioPorAsistenciaMenorA80() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(75.00, 18.00, 0.01);
        //assert
        assertEquals("Medio", nivel);
    }

    @Test // CP-07: Riesgo Medio por promedio (<16) 
    public void riesgoMedioPorPromedioMenorA16() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(90.00, 15.99, 0.01);
        //assert
        assertEquals("Medio", nivel);
    }

    @Test // CP-08: Valor límite superior de Medio (80% pasa a Bajo)
    public void riesgoBajoEnLimiteSuperiorAsistencia80() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(80.00, 17.00, 0.01);
        //assert
        assertEquals("Bajo", nivel);
    }

    @Test // CP-09: Valor límite superior de Medio en promedio (16 pasa a Bajo) 
    public void riesgoBajoEnLimiteSuperiorPromedio16() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(90.00, 16.00, 0.01);
        //assert
        assertEquals("Bajo", nivel);
    }

    @Test // CP-10: Clasificación solo por asistencia (estudiante sin notas) 
    public void clasificacionSoloPorAsistenciaSinNotas() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(68.00, null, 0.01);
        //assert
        assertEquals("Alto", nivel);
    }

    @Test // CP-11: Clasificación solo por promedio (sin sesiones registradas)
    public void clasificacionSoloPorPromedioSinSesiones() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(null, 15.50, 0.01);
        //assert
        assertEquals("Medio", nivel);
    }

    @Test // CP-12: Sin sesiones ni notas registradas
    public void clasificacionSinSesionesNiNotas() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(null, null, 0.01);
        //assert
        assertEquals("Bajo", nivel);
    }

    @Test // CP-13: Filtrado y orden de la lista de riesgo Alto > Medio, excluye Bajo, ordena por apellido
    public void filtradoYOrdenDeListaDeRiesgo() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        List<RegistroRiesgo> entradas = List.of(
                new RegistroRiesgo("Zapata", 60.0, 15.0),
                new RegistroRiesgo("Alva", 65.0, 16.0),
                new RegistroRiesgo("Meza", 75.0, 17.0),
                new RegistroRiesgo("Baez", 78.0, 16.0),
                new RegistroRiesgo("Cruz", 95.0, 18.0)
        );
        List<String> esperados = List.of(
                "Alva (Alto)",
                "Zapata (Alto)",
                "Baez (Medio)",
                "Meza (Medio)"
        );
        //assert
        assertEquals(esperados, clasificador.obtenerListaRiesgo(entradas, 0.01));
    }

    @Test // CP-14: Lista de riesgo vacía cuando todos están en riesgo Bajo
    public void listaDeRiesgoVaciaCuandoTodosEstanEnBajo() {
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        List<RegistroRiesgo> entradas = List.of(
                new RegistroRiesgo("Cruz", 95.0, 18.0),
                new RegistroRiesgo("Díaz", 80.0, 16.0)
        );
        //assert
        assertEquals(List.of(), clasificador.obtenerListaRiesgo(entradas, 0.01));
    }

}
