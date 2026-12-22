package tutoralerta.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import tutoralerta.modelo.Estudiante;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;
import tutoralerta.persistencia.RepositorioEvaluaciones;
import tutoralerta.persistencia.RepositorioNotas;
import tutoralerta.persistencia.RepositorioSesiones;
import tutoralerta.servicio.ClasificadorRiesgo;
import tutoralerta.servicio.FichaEstudianteServicio;
import tutoralerta.servicio.RegistroRiesgo;
import tutoralerta.servicio.ServicioEstudiantes;

public class PanelClasificacionRiesgo extends JPanel {

    private final ServicioEstudiantes servicioEstudiantes;
    private final ClasificadorRiesgo clasificadorRiesgo;
    private final FichaEstudianteServicio fichaServicio;
    private final RepositorioSesiones repositorioSesiones;
    private final RepositorioEvaluaciones repositorioEvaluaciones;
    private final RepositorioNotas repositorioNotas;

    private JComboBox<String> cmbFiltroNivel;
    private JButton btnActualizar;
    private JLabel lblResumen;
    private JTable tablaRiesgo;
    private DefaultTableModel modeloTabla;

    public PanelClasificacionRiesgo() {
        this(
                new ServicioEstudiantes(),
                new ClasificadorRiesgo(),
                new FichaEstudianteServicio(),
                new RepositorioSesiones(),
                new RepositorioEvaluaciones(),
                new RepositorioNotas()
        );
    }

    public PanelClasificacionRiesgo(
            ServicioEstudiantes servicioEstudiantes,
            ClasificadorRiesgo clasificadorRiesgo,
            FichaEstudianteServicio fichaServicio,
            RepositorioSesiones repositorioSesiones,
            RepositorioEvaluaciones repositorioEvaluaciones,
            RepositorioNotas repositorioNotas
    ) {
        this.servicioEstudiantes = servicioEstudiantes;
        this.clasificadorRiesgo = clasificadorRiesgo;
        this.fichaServicio = fichaServicio;
        this.repositorioSesiones = repositorioSesiones;
        this.repositorioEvaluaciones = repositorioEvaluaciones;
        this.repositorioNotas = repositorioNotas;
        inicializarComponentes();
        refrescarTabla();
    }

    private void inicializarComponentes() {
        Color fondoCrema = new Color(250, 248, 245);
        Color azulMarino = new Color(15, 23, 42, 255);
        Color lavandaPastel = new Color(220, 216, 242);
        Color rojoOscuro = new Color(139, 24, 36);
        Color textoOscuro = new Color(45, 52, 64);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(fondoCrema);

        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));
        panelSuperior.setBackground(fondoCrema);

        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelTitulo.setBackground(fondoCrema);
        JLabel lblTitulo = new JLabel("Clasificación de Riesgo Académico");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(textoOscuro);
        panelTitulo.add(lblTitulo);
        panelSuperior.add(panelTitulo);

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panelControles.setBackground(fondoCrema);

        panelControles.add(new JLabel("Filtrar por nivel:"));
        cmbFiltroNivel = new JComboBox<>(new String[]{
                "Todos", "Alto", "Medio", "Bajo"
        });
        panelControles.add(cmbFiltroNivel);

        btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(azulMarino);
        btnActualizar.setForeground(Color.WHITE);
        panelControles.add(btnActualizar);

        lblResumen = new JLabel("Total: 0 | Alto: 0 | Medio: 0 | Bajo: 0");
        lblResumen.setForeground(textoOscuro);
        panelControles.add(lblResumen);

        panelSuperior.add(panelControles);
        add(panelSuperior, BorderLayout.NORTH);

        String[] columnas = {
                "Cédula", "Estudiante", "Asistencia", "Promedio", "Nivel de Riesgo", "Motivo"
        };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaRiesgo = new JTable(modeloTabla);
        tablaRiesgo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaRiesgo.getTableHeader().setReorderingAllowed(false);
        tablaRiesgo.setRowHeight(22);
        tablaRiesgo.setSelectionBackground(lavandaPastel);
        tablaRiesgo.setSelectionForeground(textoOscuro);
        tablaRiesgo.getTableHeader().setBackground(rojoOscuro);
        tablaRiesgo.getTableHeader().setForeground(Color.WHITE);

        tablaRiesgo.getColumnModel().getColumn(0).setPreferredWidth(95);
        tablaRiesgo.getColumnModel().getColumn(1).setPreferredWidth(170);
        tablaRiesgo.getColumnModel().getColumn(2).setPreferredWidth(95);
        tablaRiesgo.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaRiesgo.getColumnModel().getColumn(4).setPreferredWidth(115);
        tablaRiesgo.getColumnModel().getColumn(5).setPreferredWidth(220);

        JScrollPane scrollTabla = new JScrollPane(tablaRiesgo);
        scrollTabla.setBackground(fondoCrema);
        scrollTabla.getViewport().setBackground(Color.WHITE);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Resultados de Evaluación"));

        add(scrollTabla, BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> refrescarTabla());
        cmbFiltroNivel.addActionListener(e -> refrescarTabla());
    }

    public void refrescarTabla() {
        modeloTabla.setRowCount(0);

        String filtroSeleccionado = (String) cmbFiltroNivel.getSelectedItem();
        if (filtroSeleccionado == null) {
            filtroSeleccionado = "Todos";
        }

        List<Estudiante> estudiantes = servicioEstudiantes.listar();
        List<Sesion> sesiones = repositorioSesiones.cargar();
        List<Evaluacion> evaluaciones = repositorioEvaluaciones.cargar();
        List<Nota> notas = repositorioNotas.cargar();

        int total = 0;
        int altos = 0;
        int medios = 0;
        int bajos = 0;

        for (int i = 0; i < estudiantes.size(); i++) {
            Estudiante est = estudiantes.get(i);
            String cedula = est.getCedula();

            String asistenciaTexto = fichaServicio.calcularPorcentajeAsistencia(cedula, sesiones);
            Double asistenciaNum = parsearDecimalConComa(asistenciaTexto.replace("%", ""));

            List<Nota> notasEstudiante = fichaServicio.obtenerNotasOrdenadasRecientesPrimero(
                    cedula, evaluaciones, notas
            );
            List<Double> calificaciones = new ArrayList<>();
            for (int j = 0; j < notasEstudiante.size(); j++) {
                Double.valueOf(notasEstudiante.get(j).getCalificacion());
            }

            String promedioTexto = fichaServicio.calcularPromedio(calificaciones);
            Double promedioNum = parsearDecimalConComa(promedioTexto);

            RegistroRiesgo registro = new RegistroRiesgo(est.getApellidos(), asistenciaNum, promedioNum);
            String nivel = clasificadorRiesgo.clasificarNivel(registro.asistencia(), registro.promedio());

            total = total + 1;
            if ("Alto".equalsIgnoreCase(nivel)) {
                altos = altos + 1;
            } else if ("Medio".equalsIgnoreCase(nivel)) {
                medios = medios + 1;
            } else {
                bajos = bajos + 1;
            }

            boolean coincideFiltro = "Todos".equalsIgnoreCase(filtroSeleccionado)
                    || filtroSeleccionado.equalsIgnoreCase(nivel);

            if (coincideFiltro) {
                String nombreCompleto = est.getApellidos() + " " + est.getNombres();
                Object[] fila = new Object[]{
                        cedula,
                        nombreCompleto,
                        asistenciaTexto,
                        promedioTexto,
                        nivel,
                        construirMotivo(asistenciaNum, promedioNum)
                };
                modeloTabla.addRow(fila);
            }
        }

        lblResumen.setText("Total: " + total
                + " | Alto: " + altos
                + " | Medio: " + medios
                + " | Bajo: " + bajos);
    }

    private Double parsearDecimalConComa(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        if (limpio.isEmpty() || "Sin datos".equalsIgnoreCase(limpio) || "Sin notas".equalsIgnoreCase(limpio)) {
            return null;
        }
        try {
            return Double.parseDouble(limpio.replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String construirMotivo(Double asistencia, Double promedio) {
        if (asistencia == null && promedio == null) {
            return "Sin registros de asistencia ni notas";
        }
        if (asistencia != null && asistencia < 70) {
            return "Asistencia menor a 70%";
        }
        if (promedio != null && promedio < 14) {
            return "Promedio menor a 14";
        }
        if (asistencia != null && asistencia < 80) {
            return "Asistencia menor a 80%";
        }
        if (promedio != null && promedio < 16) {
            return "Promedio menor a 16";
        }
        return "Dentro de parámetros esperados";
    }
}