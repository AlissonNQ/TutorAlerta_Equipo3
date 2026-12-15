package tutoralerta.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class ClasificadorRiesgoTest {
    
    @Test //CP-01: Riesgo Alto por asistencia (< 70 %)
    public void riesgoAltoPorAsistenciaMenorA70(){
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(69.9,18.0);
        //assert
        assertEquals("Alto", nivel);
    }

    @Test //CP-02: Riesgo Alto por promedio en frontera inferior (< 12.0)
    public void riesgoAltoPorPromedioMenorA14(){
        //arrange
        ClasificadorRiesgo clasificador = new ClasificadorRiesgo();
        //act
        String nivel = clasificador.clasificarNivel(85.0, 13.0);
        //assert
        assertEquals("Alto", nivel);
    }

}
