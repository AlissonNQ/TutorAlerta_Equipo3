package tutoralerta.vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import org.junit.jupiter.api.Test;

/**
 * HU-B4 - CP2: seleccion del estudiante y validacion de apertura de la ficha.
 * Prueba en entorno headless (sin crear ventanas): solo logica pura.
 */
class NavegacionFichaTest {

    @Test // CP2-01: solo se abre la ficha con una cedula real
    void rechazaCedulaVaciaONula() {
        assertFalse(NavegacionFicha.puedeAbrirFicha(null));
        assertFalse(NavegacionFicha.puedeAbrirFicha(""));
        assertFalse(NavegacionFicha.puedeAbrirFicha("   "));
        assertTrue(NavegacionFicha.puedeAbrirFicha("1720000001"));
    }

    @Test // CP2-02: cedula tomada de la fila seleccionada de la tabla
    void obtieneCedulaDeLaFilaSeleccionada() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[][]{}, new Object[]{"Cedula", "Apellidos"});
        modelo.addRow(new Object[]{"1718696741", "Almeida Paredes"});
        modelo.addRow(new Object[]{"1723456789", "Castillo Mena"});
        JTable tabla = new JTable(modelo);

        assertNull(NavegacionFicha.cedulaSeleccionada(null));
        assertNull(NavegacionFicha.cedulaSeleccionada(tabla)); // nada seleccionado

        tabla.setRowSelectionInterval(1, 1);
        assertEquals("1723456789", NavegacionFicha.cedulaSeleccionada(tabla));
    }
}