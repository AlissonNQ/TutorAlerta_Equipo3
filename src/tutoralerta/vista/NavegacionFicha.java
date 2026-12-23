package tutoralerta.vista;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;

/**
 * HU-B4 - Apertura de la Ficha del Estudiante.
 * Contiene la logica pura y testeable (validacion y seleccion) separada de
 * la creacion del JDialog, para poder probarla sin entorno grafico.
 */
public final class NavegacionFicha {

    private NavegacionFicha() {
    }

    /** @return true solo si hay una cedula no vacia. */
    public static boolean puedeAbrirFicha(String cedula) {
        return cedula != null && !cedula.isBlank();
    }

    /**
     * Lee la cedula de la columna 0 de la fila seleccionada.
     * Usa JTable.getValueAt (no el modelo) para respetar un eventual
     * ordenamiento de la vista.
     *
     * @return la cedula, o null si no hay tabla, no hay seleccion o la celda esta vacia.
     */
    public static String cedulaSeleccionada(JTable tabla) {
        if (tabla == null) {
            return null;
        }
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        Object valor = tabla.getValueAt(fila, 0);
        if (valor == null) {
            return null;
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? null : texto;
    }

    /** Abre la ficha en un JDialog modal. Si la cedula no es valida, avisa y no abre nada. */
    public static void abrirDialogo(JFrame owner, String cedula, PanelFichaEstudiante panel) {
        if (!puedeAbrirFicha(cedula) || panel == null) {
            JOptionPane.showMessageDialog(owner,
                    "Seleccione un estudiante valido.",
                    "Estudiante requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JDialog dialog = new JDialog(owner, "Ficha del estudiante - " + cedula, true);
        dialog.setContentPane(panel);
        dialog.setSize(640, 420);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}