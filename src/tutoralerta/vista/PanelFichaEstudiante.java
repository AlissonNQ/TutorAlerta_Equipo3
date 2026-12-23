package tutoralerta.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;

/**
 * HU-B4 - Panel con la Ficha del Estudiante.
 * Recibe los valores NUMERICOS (Double) y las listas YA ordenadas desde
 * FichaEstudianteServicio; el formateo lo delega en FormateadorFicha.
 */
public class PanelFichaEstudiante extends JPanel {

    private final JLabel lblAsistencia;
    private final JLabel lblPromedio;
    private final DefaultListModel<String> modeloNotas;
    private final DefaultListModel<String> modeloFaltas;

    public PanelFichaEstudiante() {
        this.lblAsistencia = new JLabel("Asistencia: Sin datos");
        this.lblPromedio = new JLabel("Promedio: Sin notas");
        this.modeloNotas = new DefaultListModel<>();
        this.modeloFaltas = new DefaultListModel<>();
        construir();
    }

    private void construir() {
        Color fondoCrema = new Color(250, 248, 245);
        Color textoOscuro = new Color(45, 52, 64);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(fondoCrema);

        JPanel resumen = new JPanel(new GridLayout(1, 2, 16, 0));
        resumen.setBackground(fondoCrema);
        lblAsistencia.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblAsistencia.setForeground(textoOscuro);
        lblPromedio.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblPromedio.setForeground(textoOscuro);
        resumen.add(lblAsistencia);
        resumen.add(lblPromedio);
        add(resumen, BorderLayout.NORTH);

        JPanel listas = new JPanel(new GridLayout(1, 2, 12, 0));
        listas.setBackground(fondoCrema);

        JScrollPane scrollNotas = new JScrollPane(new JList<>(modeloNotas));
        scrollNotas.setBorder(BorderFactory.createTitledBorder("Notas (mas reciente primero)"));
        listas.add(scrollNotas);

        JScrollPane scrollFaltas = new JScrollPane(new JList<>(modeloFaltas));
        scrollFaltas.setBorder(BorderFactory.createTitledBorder("Faltas (mas reciente primero)"));
        listas.add(scrollFaltas);

        add(listas, BorderLayout.CENTER);
    }

    /**
     * Carga la ficha. Los valores null se muestran como "Sin datos"/"Sin notas"
     * y las listas null o vacias quedan sin elementos.
     */
    public void cargarFicha(Double asistencia,
                            Double promedio,
                            List<Nota> notas,
                            List<Evaluacion> evaluaciones,
                            List<LocalDate> faltas) {
        lblAsistencia.setText("Asistencia: " + FormateadorFicha.formatearPorcentaje(asistencia));
        lblPromedio.setText("Promedio: " + FormateadorFicha.formatearPromedio(promedio));

        modeloNotas.clear();
        for (String texto : FormateadorFicha.formatearNotas(notas, evaluaciones)) {
            modeloNotas.addElement(texto);
        }

        modeloFaltas.clear();
        for (String texto : FormateadorFicha.formatearFaltas(faltas)) {
            modeloFaltas.addElement(texto);
        }
    }
}