package tutoralerta.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import tutoralerta.modelo.Evaluacion;
import tutoralerta.modelo.Nota;
import tutoralerta.modelo.Sesion;
import tutoralerta.persistencia.RepositorioEvaluaciones;
import tutoralerta.persistencia.RepositorioNotas;
import tutoralerta.persistencia.RepositorioSesiones;
import tutoralerta.servicio.FichaEstudianteServicio;

public class VentanaPrincipal extends JFrame {

    private JTabbedPane pestanas;
    private PanelEstudiantes panelEstudiantes;
    private PanelAsistencia panelAsistencia;
    private PanelNotas panelNotas;
    private PanelClasificacionRiesgo panelClasificacionRiesgo;

    public VentanaPrincipal() {

        Color fondoBannerPastel = new Color(218, 232, 248);
        Color bordeSuave = new Color(188, 202, 232);
        Color textoPrincipal = new Color(45, 52, 64);
        Color textoSecundario = new Color(85, 96, 112);

        setTitle("TutorAlerta - Sistema de Alerta Temprana de Riesgo Académico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Encabezado
        JPanel encabezado = new JPanel(new BorderLayout(12, 0));
        encabezado.setBackground(fondoBannerPastel);
        encabezado.setPreferredSize(new Dimension(0, 64));
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, bordeSuave),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        ImageIcon iconoLogo = cargarLogoEscalonado("dist/logo_epn.png", 38, 38);
        if (iconoLogo != null) {
            JLabel lblLogo = new JLabel(iconoLogo);
            encabezado.add(lblLogo, BorderLayout.WEST);
        }

        JPanel panelTextos = new JPanel();
        panelTextos.setLayout(new BoxLayout(panelTextos, BoxLayout.Y_AXIS));
        panelTextos.setBackground(fondoBannerPastel);

        JLabel lblUniversidad = new JLabel("Escuela Politécnica Nacional");
        lblUniversidad.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblUniversidad.setForeground(textoPrincipal);

        JLabel lblSubtitulo = new JLabel("TutorAlerta · Sistema de Alerta Temprana de Riesgo Académico · Equipo 3");
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitulo.setForeground(textoSecundario);

        panelTextos.add(lblUniversidad);
        panelTextos.add(Box.createVerticalStrut(2));
        panelTextos.add(lblSubtitulo);

        encabezado.add(panelTextos, BorderLayout.CENTER);
        add(encabezado, BorderLayout.NORTH);

        pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));

        // Módulo 1: Estudiantes
        panelEstudiantes = new PanelEstudiantes();
        pestanas.addTab("1. Estudiantes", panelEstudiantes);

        // Módulo 2: Asistencia
        panelAsistencia = new PanelAsistencia();
        pestanas.addTab("2. Asistencia", panelAsistencia);

        // Módulo 3: Notas
        panelNotas = new PanelNotas();
        pestanas.addTab("3. Notas", panelNotas);

        // Módulo 4: Clasificación de Riesgo (HU-05)
        panelClasificacionRiesgo = new PanelClasificacionRiesgo();
        pestanas.addTab("4. Clasificación de Riesgo", panelClasificacionRiesgo);

        // Sincronizar clasificación al registrar o editar estudiantes
        panelEstudiantes.setOnEstudiantesCambiados(() -> panelClasificacionRiesgo.refrescarTabla());

        // HU-B4: abrir la Ficha del estudiante seleccionado
        panelEstudiantes.setOnVerFicha(this::abrirFichaEstudiante);

        // Sincronizar datos al cambiar de pestaña
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedComponent() == panelNotas) {
                panelNotas.recargarDatos();
            } else if (pestanas.getSelectedComponent() == panelClasificacionRiesgo) {
                panelClasificacionRiesgo.refrescarTabla();
            } else if (pestanas.getSelectedComponent() == panelAsistencia) {
                panelAsistencia.recargarLista();
            }
        });

        add(pestanas, BorderLayout.CENTER);
    }

    /**
     * HU-B4: carga los datos del estudiante seleccionado desde el servicio
     * (sin conversiones String -> Double) y abre la ficha en un dialogo modal.
     */
    private void abrirFichaEstudiante() {
        String cedula = panelEstudiantes.getCedulaSeleccionada();
        if (!NavegacionFicha.puedeAbrirFicha(cedula)) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un estudiante de la tabla para ver su ficha.",
                    "Estudiante requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            FichaEstudianteServicio ficha = new FichaEstudianteServicio();
            List<Sesion> sesiones = new RepositorioSesiones().cargar();
            List<Evaluacion> evaluaciones = new RepositorioEvaluaciones().cargar();
            List<Nota> notas = new RepositorioNotas().cargar();

            Double asistencia = ficha.calcularPorcentajeAsistenciaNumerico(cedula, sesiones);
            Double promedio = ficha.calcularPromedioDeEstudiante(cedula, notas);
            List<Nota> notasEstudiante =
                    ficha.obtenerNotasOrdenadasRecientesPrimero(cedula, evaluaciones, notas);
            List<LocalDate> faltas =
                    ficha.obtenerFaltasOrdenadasRecientesPrimero(cedula, sesiones);

            PanelFichaEstudiante panelFicha = new PanelFichaEstudiante();
            panelFicha.cargarFicha(asistencia, promedio, notasEstudiante, evaluaciones, faltas);
            NavegacionFicha.abrirDialogo(this, cedula, panelFicha);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la ficha del estudiante: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ImageIcon cargarLogoEscalonado(String rutaArchivo, int ancho, int alto) {
        try {
            File archivo = new File(rutaArchivo);
            if (!archivo.exists()) {
                return null;
            }
            BufferedImage imagenOriginal = ImageIO.read(archivo);
            if (imagenOriginal == null) {
                return null;
            }
            Image imagenEscalada = imagenOriginal.getScaledInstance(
                    ancho, alto, Image.SCALE_SMOOTH
            );
            return new ImageIcon(imagenEscalada);
        } catch (Exception e) {
            return null;
        }
    }
}