package vista;

import controlador.ControladorPartida;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import modelo.*;

public class VistaGUI extends JFrame implements VistaJuego {

    private static final String PANTALLA_INICIO = "INICIO";
    private static final String PANTALLA_PELEA = "PELEA";

    private final ControladorPartida controlador;
    private final CardLayout cardLayout;
    private final JPanel contenedorPrincipal;

    private JTextField txtJugador1;
    private JComboBox<String> cmbMazo1;
    private JButton btnArmar1;
    private JTextField txtJugador2;
    private JComboBox<String> cmbMazo2;
    private JButton btnArmar2;

    private TipoEnergia zonaPersonalizada1;
    private List<String> nombresPersonalizados1;

    private TipoEnergia zonaPersonalizada2;
    private List<String> nombresPersonalizados2;

    private JLayeredPane lienzo;
    private int anchoPantalla;
    private int altoPantalla;
    private int cardW;
    private int cardH;
    private int handCardW;
    private int handCardH;
    private int handY;

    private JLabel lblFondo;
    private ImageIcon iconoReversoRival;
    private final TipoEnergia[] tiposEnergiaCache = TipoEnergia.values();
    private final ImageIcon[] iconosEnergiaCache = new ImageIcon[TipoEnergia.values().length];
    private JLabel lblInfoIzquierda;
    private JLabel lblInfoDerecha;
    private JTextArea txtRegistro;

    private JLabel lblMazoRival;
    private JLabel lblMazoAliado;

    private JButton activo, banco1, banco2;
    private JPanel pnlEstadoActivo, pnlEstadoBanco1, pnlEstadoBanco2;

    private JButton activoRival, banco1Rival, banco2Rival;
    private JPanel pnlEstadoActivoRival, pnlEstadoBanco1Rival, pnlEstadoBanco2Rival;

    private JButton btnTerminarTurno, btnAdjuntarEnergia, btnRendirse, btnGuardarPartida;

    private JPanel panelOpcionesActivo;
    private JButton btnAtacar, btnRetirar, btnEvolucionar;

    private JPanel panelZoomCarta;
    private JLabel lblTituloZoom;
    private JLabel lblImagenZoom;
    private JTextArea txtDetalleZoom;
    private JButton btnJugarCarta, btnCerrarZoom;
    private int zoomImgW;
    private int zoomImgH;
    private int zoomW;
    private int zoomH;

    private final List<JButton> manoAliada = new ArrayList<>();
    private final List<JButton> manoRival = new ArrayList<>();

    private Carta cartaZoomSeleccionada;
    private boolean esperandoObjetivoEnergia = false;
    private boolean peleaInicializada = false;

    public VistaGUI() {
        this.controlador = new ControladorPartida(this);
        this.cardLayout = new CardLayout();
        this.contenedorPrincipal = new JPanel(cardLayout);

        setTitle("Pokémon TCG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 300);
        setLocationRelativeTo(null);

        contenedorPrincipal.add(crearPanelInicio(), PANTALLA_INICIO);
        add(contenedorPrincipal);
        cardLayout.show(contenedorPrincipal, PANTALLA_INICIO);
    }

    @Override
    public void iniciar() {
        setVisible(true);
    }

    private JPanel crearPanelInicio() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] mazos = controlador.getNombresMazos().toArray(new String[0]);

        panel.add(new JLabel("Nombre Jugador 1:"));
        txtJugador1 = new JTextField();
        panel.add(txtJugador1);

        panel.add(new JLabel("Mazo Jugador 1:"));
        JPanel panelMazo1 = new JPanel(new BorderLayout(5, 0));
        cmbMazo1 = new JComboBox<>(mazos);
        btnArmar1 = new JButton("Armar mazo");
        btnArmar1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirCreadorMazo(1);
            }
        });
        panelMazo1.add(cmbMazo1, BorderLayout.CENTER);
        panelMazo1.add(btnArmar1, BorderLayout.EAST);
        panel.add(panelMazo1);

        panel.add(new JLabel("Nombre Jugador 2:"));
        txtJugador2 = new JTextField();
        panel.add(txtJugador2);

        panel.add(new JLabel("Mazo Jugador 2:"));
        JPanel panelMazo2 = new JPanel(new BorderLayout(5, 0));
        cmbMazo2 = new JComboBox<>(mazos);
        btnArmar2 = new JButton("Armar mazo");
        btnArmar2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirCreadorMazo(2);
            }
        });
        panelMazo2.add(cmbMazo2, BorderLayout.CENTER);
        panelMazo2.add(btnArmar2, BorderLayout.EAST);
        panel.add(panelMazo2);

        JButton btnCargarPartida = new JButton("Cargar Partida");
        btnCargarPartida.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarPartidaDesdeInicio();
            }
        });
        panel.add(btnCargarPartida);

        JButton btnIniciar = new JButton("Iniciar Partida");
        btnIniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarPartidaDesdeFormulario();
            }
        });
        panel.add(btnIniciar);

        return panel;
    }

    private void cargarPartidaDesdeInicio() {
        List<String> guardadas = controlador.getPartidasGuardadas();
        String archivo;

        if (!guardadas.isEmpty()) {
            JComboBox<String> combo = new JComboBox<>(guardadas.toArray(new String[0]));
            combo.setEditable(true);
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    new Object[] { "Selecciona una partida guardada (o escribe un nombre):", combo },
                    "Cargar Partida",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (resp != JOptionPane.OK_OPTION) {
                return;
            }
            Object sel = combo.getEditor().getItem();
            archivo = (sel != null) ? sel.toString().trim() : "";
        } else {
            archivo = pedirNombreArchivo(this, "No se encontraron partidas guardadas. Escribe el nombre del archivo:");
            if (archivo == null) {
                return;
            }
        }

        if (archivo.isEmpty()) {
            mostrarError("Debes elegir o escribir el nombre del archivo.");
            return;
        }

        inicializarPantallaPeleaSiHaceFalta();
        if (controlador.cargarPartida(archivo)) {
            setTitle("Batalla Pokémon TCG");
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setResizable(true);
            cardLayout.show(contenedorPrincipal, PANTALLA_PELEA);
            actualizar();
        }
    }

    private String pedirNombreArchivo(java.awt.Component padre, String mensaje) {
        JTextField campo = new JTextField();
        int resp = JOptionPane.showConfirmDialog(
                padre,
                new Object[] { mensaje, campo },
                "Archivo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (resp != JOptionPane.OK_OPTION) {
            return null;
        }
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            mostrarError("Debes escribir el nombre del archivo.");
            return null;
        }
        return texto;
    }

    private void abrirCreadorMazo(final int numJugador) {
        List<String> cartasPrevias = (numJugador == 1) ? nombresPersonalizados1 : nombresPersonalizados2;
        TipoEnergia zonaPrevia = (numJugador == 1) ? zonaPersonalizada1 : zonaPersonalizada2;
        String accionTitulo = (cartasPrevias != null) ? "Editar" : "Armar";
        String titulo = accionTitulo + " Mazo - Jugador " + numJugador;

        final JDialog dialogo = new JDialog(this, titulo, true);
        dialogo.setSize(760, 500);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        panelNorte.add(new JLabel("Zona de Energía:"));
        TipoEnergia[] zonas = {
            TipoEnergia.Fuego, TipoEnergia.Agua, TipoEnergia.Electrico, TipoEnergia.Psiquico,
            TipoEnergia.Planta, TipoEnergia.Lucha, TipoEnergia.Metal, TipoEnergia.Siniestro
        };
        final JComboBox<TipoEnergia> cmbZona = new JComboBox<>(zonas);
        if (zonaPrevia != null) {
            cmbZona.setSelectedItem(zonaPrevia);
        }
        panelNorte.add(cmbZona);

        final JLabel lblEstado = new JLabel("Cartas: 0/20 | Básicos: 0/6");
        lblEstado.setFont(Estilo.fuente(13f));
        panelNorte.add(lblEstado);
        dialogo.add(panelNorte, BorderLayout.NORTH);

        DefaultListModel<String> modeloDisponibles = new DefaultListModel<>();
        for (String nombre : controlador.getNombresCartasDisponibles()) {
            modeloDisponibles.addElement(nombre);
        }
        final JList<String> listaDisponibles = new JList<>(modeloDisponibles);
        listaDisponibles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollIzq = new JScrollPane(listaDisponibles);
        scrollIzq.setBorder(BorderFactory.createTitledBorder("Cartas disponibles"));
        scrollIzq.setPreferredSize(new Dimension(220, 0));

        final DefaultListModel<String> modeloElegidas = new DefaultListModel<>();
        if (cartasPrevias != null) {
            for (String nombre : cartasPrevias) {
                modeloElegidas.addElement(nombre);
            }
        }
        final JList<String> listaElegidas = new JList<>(modeloElegidas);
        listaElegidas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollDer = new JScrollPane(listaElegidas);
        scrollDer.setBorder(BorderFactory.createTitledBorder("Tu mazo (20 cartas)"));
        scrollDer.setPreferredSize(new Dimension(220, 0));

        JPanel panelCentro = new JPanel(new BorderLayout(8, 12));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(20, 5, 10, 5));

        JPanel panelBotonesCentro = new JPanel(new GridLayout(3, 1, 6, 6));
        JButton btnAgregar = new JButton("Agregar >>");
        JButton btnQuitar = new JButton("<< Quitar");
        JButton btnVaciar = new JButton("Vaciar todo");
        panelBotonesCentro.add(btnAgregar);
        panelBotonesCentro.add(btnQuitar);
        panelBotonesCentro.add(btnVaciar);

        final JTextArea txtInfoCarta = new JTextArea("Selecciona una carta para ver sus detalles.");
        txtInfoCarta.setEditable(false);
        txtInfoCarta.setLineWrap(true);
        txtInfoCarta.setWrapStyleWord(true);
        txtInfoCarta.setOpaque(false);
        txtInfoCarta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtInfoCarta.setBorder(BorderFactory.createTitledBorder("Detalle de la carta"));

        final Runnable actualizarContador = new Runnable() {
            @Override
            public void run() {
                int total = modeloElegidas.size();
                int basicos = 0;
                for (int i = 0; i < total; i++) {
                    if (controlador.esCartaPokemonBasico(modeloElegidas.getElementAt(i))) {
                        basicos++;
                    }
                }
                lblEstado.setText("Cartas: " + total + "/20 | Básicos: " + basicos + "/6");
            }
        };
        actualizarContador.run();

        listaDisponibles.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                String sel = listaDisponibles.getSelectedValue();
                if (sel != null) {
                    String info = controlador.obtenerInformacionCarta(sel);
                    if (info != null) {
                        txtInfoCarta.setText(info);
                    }
                }
            }
        });

        btnAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String seleccionada = listaDisponibles.getSelectedValue();
                if (seleccionada == null) {
                    return;
                }
                if (modeloElegidas.size() >= 20) {
                    mostrarError("El mazo ya tiene el máximo de 20 cartas.");
                    return;
                }
                int copias = 0;
                for (int i = 0; i < modeloElegidas.size(); i++) {
                    if (modeloElegidas.getElementAt(i).equalsIgnoreCase(seleccionada)) {
                        copias++;
                    }
                }
                if (copias >= 2) {
                    mostrarError("Solo puedes incluir máximo 2 copias de " + seleccionada + ".");
                    return;
                }
                modeloElegidas.addElement(seleccionada);
                actualizarContador.run();
            }
        });

        btnQuitar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int idx = listaElegidas.getSelectedIndex();
                if (idx >= 0) {
                    modeloElegidas.remove(idx);
                    actualizarContador.run();
                }
            }
        });

        btnVaciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modeloElegidas.clear();
                actualizarContador.run();
            }
        });

        panelCentro.add(panelBotonesCentro, BorderLayout.NORTH);
        panelCentro.add(txtInfoCarta, BorderLayout.CENTER);

        JPanel panelListas = new JPanel(new BorderLayout(8, 8));
        panelListas.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        panelListas.add(scrollIzq, BorderLayout.WEST);
        panelListas.add(panelCentro, BorderLayout.CENTER);
        panelListas.add(scrollDer, BorderLayout.EAST);
        dialogo.add(panelListas, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton btnCargarMazo = new JButton("Cargar mazo");
        JButton btnGuardarMazo = new JButton("Guardar mazo");
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnGuardar = new JButton("Usar Mazo");

        btnCargarMazo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<String> mazosGuardados = controlador.getMazosGuardados();
                if (mazosGuardados.isEmpty()) {
                    mostrarError("No se encontraron mazos guardados.");
                    return;
                }
                JComboBox<String> comboMazos = new JComboBox<>(mazosGuardados.toArray(new String[0]));
                int resp = JOptionPane.showConfirmDialog(
                        dialogo,
                        new Object[] { "Selecciona un mazo guardado:", comboMazos },
                        "Cargar mazo",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);
                if (resp != JOptionPane.OK_OPTION) {
                    return;
                }
                Object sel = comboMazos.getSelectedItem();
                if (sel == null) {
                    return;
                }
                List<String> cargadas = controlador.cargarMazo(sel.toString());
                if (cargadas != null) {
                    modeloElegidas.clear();
                    for (String c : cargadas) {
                        modeloElegidas.addElement(c);
                    }
                    actualizarContador.run();
                }
            }
        });

        btnGuardarMazo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<String> nombres = new ArrayList<>();
                for (int i = 0; i < modeloElegidas.size(); i++) {
                    nombres.add(modeloElegidas.getElementAt(i));
                }
                String archivo = pedirNombreArchivo(dialogo, "Nombre del archivo para guardar el mazo:");
                if (archivo == null) {
                    return;
                }
                controlador.guardarMazo(nombres, archivo);
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialogo.dispose();
            }
        });

        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<String> nombres = new ArrayList<>();
                for (int i = 0; i < modeloElegidas.size(); i++) {
                    nombres.add(modeloElegidas.getElementAt(i));
                }
                if (!controlador.esMazoValido(nombres)) {
                    JOptionPane.showMessageDialog(dialogo,
                            "El mazo no es válido.\nDebe tener exactamente 20 cartas, máximo 2 copias de cada una y mínimo 6 Pokémon básicos.",
                            "Mazo inválido",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                TipoEnergia zonaElegida = (TipoEnergia) cmbZona.getSelectedItem();
                if (numJugador == 1) {
                    zonaPersonalizada1 = zonaElegida;
                    nombresPersonalizados1 = nombres;
                    btnArmar1.setText("Editar mazo");
                    seleccionarOpcionPersonalizada(cmbMazo1);
                } else {
                    zonaPersonalizada2 = zonaElegida;
                    nombresPersonalizados2 = nombres;
                    btnArmar2.setText("Editar mazo");
                    seleccionarOpcionPersonalizada(cmbMazo2);
                }
                dialogo.dispose();
            }
        });

        panelSur.add(btnCargarMazo);
        panelSur.add(btnGuardarMazo);
        panelSur.add(btnCancelar);
        panelSur.add(btnGuardar);
        dialogo.add(panelSur, BorderLayout.SOUTH);

        dialogo.setVisible(true);
    }

    private void seleccionarOpcionPersonalizada(JComboBox<String> combo) {
        boolean existe = false;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if ("Personalizado".equals(combo.getItemAt(i))) {
                existe = true;
                break;
            }
        }
        if (!existe) {
            combo.addItem("Personalizado");
        }
        combo.setSelectedItem("Personalizado");
    }

    private void iniciarPartidaDesdeFormulario() {
        String nombre1 = txtJugador1.getText().trim();
        String nombre2 = txtJugador2.getText().trim();
        String selMazo1 = (String) cmbMazo1.getSelectedItem();
        String selMazo2 = (String) cmbMazo2.getSelectedItem();

        String error = controlador.iniciarPartida(
                nombre1, selMazo1, nombresPersonalizados1, zonaPersonalizada1,
                nombre2, selMazo2, nombresPersonalizados2, zonaPersonalizada2);
        if (error != null) {
            mostrarError(error);
            return;
        }

        inicializarPantallaPeleaSiHaceFalta();
        setTitle("Batalla Pokémon TCG");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
        cardLayout.show(contenedorPrincipal, PANTALLA_PELEA);

        prepararActivosIniciales();
        actualizar();
    }

    private void inicializarPantallaPeleaSiHaceFalta() {
        if (peleaInicializada) {
            return;
        }
        peleaInicializada = true;

        Rectangle limites = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        this.anchoPantalla = Math.max(1280, limites.width);
        this.altoPantalla = Math.max(768, limites.height);

        lienzo = new JLayeredPane();
        lienzo.setLayout(null);
        lienzo.setOpaque(true);
        lienzo.setBackground(Color.decode("#888888"));

        cargarMiniIconosEnergia();
        inicializarFondoYReverso();
        inicializarInfoYRegistro();
        inicializarTablero();
        inicializarMazosVisuales();
        inicializarBotonesFijos();
        inicializarPanelActivo();
        inicializarPanelZoom();

        lienzo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                limpiarPanelesEmergentes();
                actualizarResaltadoEnergia();
                actualizarIconoEnergiaDisponible(controlador.getJugadorActual());
            }
        });

        contenedorPrincipal.add(lienzo, PANTALLA_PELEA);
    }

    private void limpiarPanelesEmergentes() {
        if (panelOpcionesActivo != null) {
            panelOpcionesActivo.setVisible(false);
        }
        if (panelZoomCarta != null) {
            panelZoomCarta.setVisible(false);
            cartaZoomSeleccionada = null;
        }
        esperandoObjetivoEnergia = false;
    }

    private void cargarMiniIconosEnergia() {
        for (int i = 0; i < tiposEnergiaCache.length; i++) {
            ImageIcon mini = Estilo.cargarIcono("media/" + tiposEnergiaCache[i].name() + ".png", 14, 14);
            if (mini != null) {
                iconosEnergiaCache[i] = mini;
            }
        }
    }

    private ImageIcon obtenerMiniIcono(TipoEnergia tipo) {
        for (int i = 0; i < tiposEnergiaCache.length; i++) {
            if (tiposEnergiaCache[i] == tipo) {
                return iconosEnergiaCache[i];
            }
        }
        return null;
    }

    private void inicializarFondoYReverso() {
        Random rng = new Random();

        lblFondo = new JLabel();
        lblFondo.setBounds(0, 0, anchoPantalla, altoPantalla);

        String[] posiblesFondos = { "fondo1.png", "fondo2.png", "fondo3.png" };
        List<ImageIcon> fondosDisponibles = new ArrayList<>();
        for (String nombre : posiblesFondos) {
            ImageIcon icono = Estilo.cargarIcono("media/" + nombre, anchoPantalla, altoPantalla);
            if (icono != null) {
                fondosDisponibles.add(icono);
            }
        }
        if (!fondosDisponibles.isEmpty()) {
            lblFondo.setIcon(fondosDisponibles.get(rng.nextInt(fondosDisponibles.size())));
        }
        lienzo.add(lblFondo, JLayeredPane.FRAME_CONTENT_LAYER);

        String[] posiblesReversos = { "reverso.jpg", "reverso1.jpg", "reverso2.jpg" };
        List<ImageIcon> reversosDisponibles = new ArrayList<>();
        for (String nombre : posiblesReversos) {
            ImageIcon icono = Estilo.cargarIcono("media/" + nombre, 68, 96);
            if (icono != null) {
                reversosDisponibles.add(icono);
            }
        }
        if (!reversosDisponibles.isEmpty()) {
            iconoReversoRival = reversosDisponibles.get(rng.nextInt(reversosDisponibles.size()));
        }
    }

    private void inicializarInfoYRegistro() {
        int anchoBarra = (int) (anchoPantalla * 0.31);

        lblInfoIzquierda = new JLabel("", SwingConstants.CENTER);
        lblInfoIzquierda.setFont(Estilo.fuente(13f));
        lblInfoIzquierda.setOpaque(true);
        lblInfoIzquierda.setBackground(Estilo.ACCION);
        lblInfoIzquierda.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));
        lblInfoIzquierda.setBounds(20, 12, anchoBarra, 38);
        lienzo.add(lblInfoIzquierda, JLayeredPane.DEFAULT_LAYER);

        lblInfoDerecha = new JLabel("", SwingConstants.CENTER);
        lblInfoDerecha.setFont(Estilo.fuente(13f));
        lblInfoDerecha.setOpaque(true);
        lblInfoDerecha.setBackground(Estilo.ACCION);
        lblInfoDerecha.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));
        lblInfoDerecha.setBounds(anchoPantalla - anchoBarra - 20, 12, anchoBarra, 38);
        lienzo.add(lblInfoDerecha, JLayeredPane.DEFAULT_LAYER);

        txtRegistro = new JTextArea();
        txtRegistro.setEditable(false);
        txtRegistro.setLineWrap(true);
        txtRegistro.setWrapStyleWord(true);
        txtRegistro.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JScrollPane scrollRegistro = new JScrollPane(txtRegistro);
        scrollRegistro.setBorder(BorderFactory.createTitledBorder("Registro de Batalla"));
        scrollRegistro.setBackground(Estilo.ACCION);
        scrollRegistro.setBounds(20, 62, (int) (anchoPantalla * 0.22), (int) (altoPantalla * 0.26));
        lienzo.add(scrollRegistro, JLayeredPane.DEFAULT_LAYER);
    }

    private void inicializarTablero() {
        handCardH = (int) (altoPantalla * 0.155);
        handCardW = (int) (handCardH * 0.72);
        handY = altoPantalla - handCardH - 35;

        int altoEtiqueta = 44;
        int rivalBancoY = 66;
        int espacioDisponible = handY - rivalBancoY - (altoEtiqueta * 2) - 24;
        cardH = (int) (espacioDisponible / 2.32);
        cardW = (int) (cardH * 0.72);

        int centroX = anchoPantalla / 2;

        banco1Rival = crearBotonSlot("Banca", false);
        banco2Rival = crearBotonSlot("Banca", false);
        activoRival = crearBotonSlot("Activo", false);

        int rivalActivoY = rivalBancoY + (int) (cardH * 0.16);

        banco1Rival.setBounds(centroX - (int) (cardW * 1.82), rivalBancoY, cardW, cardH);
        banco2Rival.setBounds(centroX + (int) (cardW * 0.82), rivalBancoY, cardW, cardH);
        activoRival.setBounds(centroX - (cardW / 2), rivalActivoY, cardW, cardH);

        pnlEstadoBanco1Rival = crearPanelEstado(banco1Rival, altoEtiqueta);
        pnlEstadoBanco2Rival = crearPanelEstado(banco2Rival, altoEtiqueta);
        pnlEstadoActivoRival = crearPanelEstado(activoRival, altoEtiqueta);

        activoRival.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarZoomPokemonEnJuego(controlador.getRival().getCampo().getActivo(), true);
            }
        });

        banco1Rival.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<PokemonEnJuego> bancoR = controlador.getRival().getCampo().getBanco();
                if (!bancoR.isEmpty()) {
                    mostrarZoomPokemonEnJuego(bancoR.get(0), true);
                }
            }
        });

        banco2Rival.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<PokemonEnJuego> bancoR = controlador.getRival().getCampo().getBanco();
                if (bancoR.size() > 1) {
                    mostrarZoomPokemonEnJuego(bancoR.get(1), true);
                }
            }
        });

        activo = crearBotonSlot("Activo", true);
        banco1 = crearBotonSlot("Banca", true);
        banco2 = crearBotonSlot("Banca", true);

        int aliadoBancoY = handY - cardH - altoEtiqueta - 12;
        int aliadoActivoY = aliadoBancoY - (int) (cardH * 0.16);

        activo.setBounds(centroX - (cardW / 2), aliadoActivoY, cardW, cardH);
        banco1.setBounds(centroX - (int) (cardW * 1.82), aliadoBancoY, cardW, cardH);
        banco2.setBounds(centroX + (int) (cardW * 0.82), aliadoBancoY, cardW, cardH);

        pnlEstadoActivo = crearPanelEstado(activo, altoEtiqueta);
        pnlEstadoBanco1 = crearPanelEstado(banco1, altoEtiqueta);
        pnlEstadoBanco2 = crearPanelEstado(banco2, altoEtiqueta);

        activo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PokemonEnJuego pActivo = controlador.getJugadorActual().getCampo().getActivo();
                if (pActivo == null) {
                    return;
                }
                if (esperandoObjetivoEnergia) {
                    esperandoObjetivoEnergia = false;
                    actualizarResaltadoEnergia();
                    controlador.adjuntarEnergia(pActivo);
                    return;
                }
                panelZoomCarta.setVisible(false);
                cartaZoomSeleccionada = null;
                actualizarEstadoBotones();
                panelOpcionesActivo.setVisible(!panelOpcionesActivo.isVisible());
                lienzo.moveToFront(panelOpcionesActivo);
            }
        });

        banco1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                manejarClicBancoAliado(0);
            }
        });

        banco2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                manejarClicBancoAliado(1);
            }
        });

        lienzo.add(banco1Rival, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(banco2Rival, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(activoRival, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(pnlEstadoBanco1Rival, JLayeredPane.PALETTE_LAYER);
        lienzo.add(pnlEstadoBanco2Rival, JLayeredPane.PALETTE_LAYER);
        lienzo.add(pnlEstadoActivoRival, JLayeredPane.PALETTE_LAYER);

        lienzo.add(activo, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(banco1, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(banco2, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(pnlEstadoActivo, JLayeredPane.PALETTE_LAYER);
        lienzo.add(pnlEstadoBanco1, JLayeredPane.PALETTE_LAYER);
        lienzo.add(pnlEstadoBanco2, JLayeredPane.PALETTE_LAYER);
    }

    private void inicializarMazosVisuales() {
        int mazoW = 68;
        int mazoH = 96;
        int mazoX = 28;

        lblMazoRival = crearEtiquetaMazo(mazoX, 62 + (int) (altoPantalla * 0.26) + 14, mazoW, mazoH);
        lblMazoAliado = crearEtiquetaMazo(mazoX, handY - 12, mazoW, mazoH);

        lienzo.add(lblMazoRival, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(lblMazoAliado, JLayeredPane.DEFAULT_LAYER);
    }

    private JLabel crearEtiquetaMazo(int x, int y, int w, int h) {
        JLabel lbl = new JLabel("", SwingConstants.CENTER);
        lbl.setBounds(x, y, w, h);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(30, 30, 30, 200));
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbl.setHorizontalTextPosition(SwingConstants.CENTER);
        lbl.setVerticalTextPosition(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));
        if (iconoReversoRival != null) {
            lbl.setIcon(iconoReversoRival);
        }
        return lbl;
    }

    private JButton crearBotonSlot(String texto, boolean esAliado) {
        JButton btn = Estilo.crearCartaTablero(texto, esAliado);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel crearPanelEstado(JButton cartaBoton, int altoPanel) {
        JPanel panel = new JPanel(new BorderLayout(0, 1));
        panel.setOpaque(true);
        panel.setBackground(new Color(24, 24, 24, 235));
        panel.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1));
        panel.setBounds(
                cartaBoton.getX() - 8,
                cartaBoton.getY() + cartaBoton.getHeight() + 2,
                cartaBoton.getWidth() + 16,
                altoPanel);
        panel.setVisible(false);
        return panel;
    }

    private void manejarClicBancoAliado(int indiceBanco) {
        List<PokemonEnJuego> banco = controlador.getJugadorActual().getCampo().getBanco();
        if (indiceBanco >= banco.size()) {
            return;
        }
        PokemonEnJuego seleccionado = banco.get(indiceBanco);
        if (esperandoObjetivoEnergia) {
            esperandoObjetivoEnergia = false;
            actualizarResaltadoEnergia();
            controlador.adjuntarEnergia(seleccionado);
        } else {
            mostrarZoomPokemonEnJuego(seleccionado, false);
        }
    }

    private void mostrarZoomPokemonEnJuego(PokemonEnJuego p, boolean esRival) {
        if (p == null) {
            return;
        }
        panelOpcionesActivo.setVisible(false);
        cartaZoomSeleccionada = null;

        String sufijo = esRival ? " (Rival)" : " (Tu Banca)";
        lblTituloZoom.setText(p.getCarta().getNombre() + sufijo);
        ImageIcon iconoZoom = Estilo.cargarIcono(p.getCarta().getRutaImagen(), zoomImgW - 4, zoomImgH - 4);
        lblImagenZoom.setIcon(iconoZoom);
        lblImagenZoom.setText(iconoZoom == null ? p.getCarta().getNombre() : "");
        txtDetalleZoom.setText(formatearDetalleEnJuego(p));

        btnJugarCarta.setVisible(false);
        btnCerrarZoom.setBounds((zoomW - 140) / 2, zoomH - 48, 140, 38);

        panelZoomCarta.setVisible(true);
        lienzo.moveToFront(panelZoomCarta);
    }

    private void inicializarBotonesFijos() {
        int btnW = (int) (anchoPantalla * 0.16);
        int btnX = anchoPantalla - btnW - 35;

        btnRendirse = Estilo.crearBotonAccion("Rendirse");
        btnRendirse.setBackground(Color.decode("#EF9A9A"));
        btnRendirse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRendirse.setBounds(btnX, 64, btnW, 40);

        btnGuardarPartida = Estilo.crearBotonAccion("Guardar Partida");
        btnGuardarPartida.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGuardarPartida.setBounds(btnX, 110, btnW, 40);

        btnTerminarTurno = Estilo.crearBotonAccion("Terminar Turno");
        btnTerminarTurno.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTerminarTurno.setBounds(btnX, 156, btnW, 40);

        btnAdjuntarEnergia = Estilo.crearBotonAccion("Adjuntar Energía");
        btnAdjuntarEnergia.setBackground(Estilo.CARTA_ALIADA);
        btnAdjuntarEnergia.setIconTextGap(10);
        btnAdjuntarEnergia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdjuntarEnergia.setBounds(btnX, handY - 56, btnW, 46);

        btnAdjuntarEnergia.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelOpcionesActivo.setVisible(false);
                panelZoomCarta.setVisible(false);
                cartaZoomSeleccionada = null;

                Jugador actual = controlador.getJugadorActual();
                if (actual.getEnergiaDisponible() == null) {
                    mostrarMensaje("Ya usaste la energía de zona de este turno.");
                    return;
                }
                esperandoObjetivoEnergia = !esperandoObjetivoEnergia;
                actualizarResaltadoEnergia();
                if (esperandoObjetivoEnergia) {
                    btnAdjuntarEnergia.setText("Elige tu Pokémon...");
                } else {
                    actualizarIconoEnergiaDisponible(actual);
                }
            }
        });

        btnRendirse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionRendirse();
            }
        });

        btnGuardarPartida.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String archivo = pedirNombreArchivo(VistaGUI.this, "Nombre del archivo para guardar la partida:");
                if (archivo == null) {
                    return;
                }
                if (controlador.guardarPartida(archivo)) {
                    String[] opciones = { "Continuar jugando", "Salir del juego" };
                    int resp = JOptionPane.showOptionDialog(
                            VistaGUI.this,
                            "La partida se guardó correctamente. ¿Deseas continuar jugando o salir del juego?",
                            "Partida guardada",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            opciones,
                            opciones[0]);
                    if (resp == 1) {
                        System.exit(0);
                    }
                }
            }
        });

        btnTerminarTurno.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pasarTurnoConAviso();
            }
        });

        lienzo.add(btnRendirse, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(btnGuardarPartida, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(btnTerminarTurno, JLayeredPane.DEFAULT_LAYER);
        lienzo.add(btnAdjuntarEnergia, JLayeredPane.DEFAULT_LAYER);
    }

    private void actualizarEstadoBotones() {
        if (!peleaInicializada || !controlador.hayPartida()) {
            return;
        }
        Jugador actual = controlador.getJugadorActual();
        Campo campoPropio = actual.getCampo();
        boolean tieneActivo = campoPropio.getActivo() != null;
        boolean tieneBanco = !campoPropio.getBanco().isEmpty();
        boolean tieneEvoluciones = !controlador.getEvolucionesEnMano(actual).isEmpty()
                && !controlador.getPokemonEnCampo(actual).isEmpty();
        boolean puedeAtacar = tieneActivo && controlador.getTurno() > 1;

        btnAtacar.setEnabled(puedeAtacar);
        if (!tieneActivo) {
            btnAtacar.setToolTipText("Necesitas un Pokémon Activo para atacar.");
        } else if (controlador.getTurno() <= 1) {
            btnAtacar.setToolTipText("No se puede atacar en el Turno 1.");
        } else {
            btnAtacar.setToolTipText("Elegir ataque y golpear al rival.");
        }

        btnRetirar.setEnabled(tieneActivo && tieneBanco);
        btnRetirar.setToolTipText(tieneBanco
                ? "Cambiar tu Pokémon Activo por uno de la banca."
                : "No tienes Pokémon en la banca para retirar.");

        btnEvolucionar.setEnabled(tieneEvoluciones);
        btnEvolucionar.setToolTipText(tieneEvoluciones
                ? "Evolucionar un Pokémon en campo con una carta de tu mano."
                : "No tienes cartas de evolución disponibles.");
    }

    private void actualizarResaltadoEnergia() {
        Campo campo = controlador.getJugadorActual().getCampo();
        List<PokemonEnJuego> banco = campo.getBanco();

        if (esperandoObjetivoEnergia) {
            javax.swing.border.Border bordeObjetivo = BorderFactory.createLineBorder(Color.decode("#00E676"), 4);
            if (campo.getActivo() != null) {
                activo.setBorder(bordeObjetivo);
            }
            if (!banco.isEmpty()) {
                banco1.setBorder(bordeObjetivo);
            }
            if (banco.size() > 1) {
                banco2.setBorder(bordeObjetivo);
            }
        } else {
            javax.swing.border.Border bordeNormal = BorderFactory.createLineBorder(Estilo.BORDE, 2);
            activo.setBorder(bordeNormal);
            banco1.setBorder(bordeNormal);
            banco2.setBorder(bordeNormal);
        }
    }

    private void actualizarIconoEnergiaDisponible(Jugador actual) {
        TipoEnergia disponible = actual.getEnergiaDisponible();
        if (disponible != null) {
            ImageIcon icono = Estilo.cargarIcono("media/" + disponible.name() + ".png", 28, 28);
            btnAdjuntarEnergia.setEnabled(true);
            btnAdjuntarEnergia.setIcon(icono);
            btnAdjuntarEnergia.setBackground(Estilo.CARTA_ALIADA);
            if (!esperandoObjetivoEnergia) {
                btnAdjuntarEnergia.setText("Adjuntar Energía");
            }
        } else {
            btnAdjuntarEnergia.setEnabled(false);
            btnAdjuntarEnergia.setIcon(null);
            btnAdjuntarEnergia.setBackground(Color.LIGHT_GRAY);
            btnAdjuntarEnergia.setText("Energía Usada");
        }
    }

    private void destellarImpactoRival() {
        if (activoRival == null) {
            return;
        }
        activoRival.setBorder(BorderFactory.createLineBorder(Color.RED, 5));
        Timer timer = new Timer(320, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activoRival.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void inicializarPanelActivo() {
        panelOpcionesActivo = new JPanel();
        panelOpcionesActivo.setLayout(new GridLayout(3, 1, 10, 12));
        panelOpcionesActivo.setBackground(Estilo.PANEL_CONTEXTUAL);
        panelOpcionesActivo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panelOpcionesActivo.setBounds(112, (int) (altoPantalla * 0.36), (int) (anchoPantalla * 0.18), 210);
        panelOpcionesActivo.setVisible(false);

        btnAtacar = Estilo.crearBotonAccion("Atacar");
        btnRetirar = Estilo.crearBotonAccion("Retirar Pokémon");
        btnEvolucionar = Estilo.crearBotonAccion("Evolucionar");

        btnAtacar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRetirar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEvolucionar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnAtacar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelOpcionesActivo.setVisible(false);
                accionAtacar();
            }
        });

        btnRetirar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelOpcionesActivo.setVisible(false);
                accionRetirar();
            }
        });

        btnEvolucionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelOpcionesActivo.setVisible(false);
                accionEvolucionarDesdeTablero();
            }
        });

        panelOpcionesActivo.add(btnAtacar);
        panelOpcionesActivo.add(btnRetirar);
        panelOpcionesActivo.add(btnEvolucionar);

        lienzo.add(panelOpcionesActivo, JLayeredPane.POPUP_LAYER);
    }

    private void inicializarPanelZoom() {
        int centroX = anchoPantalla / 2;
        int bordeDerechoBanca = centroX + (int) (cardW * 1.82);
        int margen = 18;

        int zoomX = bordeDerechoBanca + margen;
        zoomW = anchoPantalla - zoomX - 20;
        zoomH = Math.max(300, (int) (altoPantalla * 0.39));
        int zoomY = 205;

        panelZoomCarta = new JPanel();
        panelZoomCarta.setLayout(null);
        panelZoomCarta.setBackground(Color.decode("#FFF59D"));
        panelZoomCarta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 3));
        panelZoomCarta.setBounds(zoomX, zoomY, zoomW, zoomH);
        panelZoomCarta.setVisible(false);

        lblTituloZoom = new JLabel("Carta Seleccionada", SwingConstants.CENTER);
        lblTituloZoom.setFont(Estilo.fuente(14f));
        lblTituloZoom.setBounds(8, 6, zoomW - 16, 24);

        zoomImgH = zoomH - 94;
        zoomImgW = (int) (zoomImgH * 0.72);

        lblImagenZoom = new JLabel("", SwingConstants.CENTER);
        lblImagenZoom.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1));
        lblImagenZoom.setBounds(12, 34, zoomImgW, zoomImgH);

        txtDetalleZoom = new JTextArea();
        txtDetalleZoom.setEditable(false);
        txtDetalleZoom.setLineWrap(true);
        txtDetalleZoom.setWrapStyleWord(true);
        txtDetalleZoom.setOpaque(false);
        txtDetalleZoom.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JScrollPane scrollDetalle = new JScrollPane(txtDetalleZoom);
        scrollDetalle.setOpaque(false);
        scrollDetalle.getViewport().setOpaque(false);
        scrollDetalle.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        scrollDetalle.setBounds(12 + zoomImgW + 8, 34, zoomW - zoomImgW - 30, zoomImgH);

        int mitadBtnW = (zoomW - 36) / 2;
        btnJugarCarta = Estilo.crearBotonAccion("Jugar Carta");
        btnJugarCarta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnJugarCarta.setBounds(12, zoomH - 48, mitadBtnW, 38);
        btnJugarCarta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelZoomCarta.setVisible(false);
                accionJugarCartaDeMano();
                cartaZoomSeleccionada = null;
            }
        });

        btnCerrarZoom = Estilo.crearBotonAccion("Cerrar");
        btnCerrarZoom.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCerrarZoom.setBounds(12 + mitadBtnW + 12, zoomH - 48, mitadBtnW, 38);
        btnCerrarZoom.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panelZoomCarta.setVisible(false);
                cartaZoomSeleccionada = null;
            }
        });

        panelZoomCarta.add(lblTituloZoom);
        panelZoomCarta.add(lblImagenZoom);
        panelZoomCarta.add(scrollDetalle);
        panelZoomCarta.add(btnJugarCarta);
        panelZoomCarta.add(btnCerrarZoom);

        lienzo.add(panelZoomCarta, JLayeredPane.MODAL_LAYER);
    }

    private void prepararActivosIniciales() {
        JOptionPane.showMessageDialog(this,
                "Se lanzó la moneda: " + controlador.getJugadorActual().getNombre() + " empieza la partida.",
                "Sorteo inicial",
                JOptionPane.INFORMATION_MESSAGE);

        elegirActivoInicialPara(controlador.getJugadorActual());
        elegirActivoInicialPara(controlador.getRival());
        controlador.iniciarPrimerTurno();
    }

    private void elegirActivoInicialPara(Jugador j) {
        List<Pokemon> basicos = controlador.getPokemonBasicosEnMano(j);
        while (j.getCampo().getActivo() == null) {
            Pokemon elegido = elegirActivoInicial(j, basicos);
            if (elegido != null) {
                controlador.colocarActivoInicial(j, elegido);
            }
        }
    }

    private Pokemon elegirActivoInicial(Jugador jugador, List<Pokemon> basicos) {
        if (basicos == null || basicos.isEmpty()) {
            return null;
        }
        String[] nombres = new String[basicos.size()];
        for (int i = 0; i < basicos.size(); i++) {
            nombres[i] = basicos.get(i).getNombre() + " (" + basicos.get(i).getPsMaximos() + " PS)";
        }
        int sel = JOptionPane.showOptionDialog(
                this,
                jugador.getNombre() + ", elige tu Pokémon Básico Activo inicial:",
                "Preparación - " + jugador.getNombre(),
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                nombres,
                nombres[0]);
        if (sel >= 0 && sel < basicos.size()) {
            return basicos.get(sel);
        }
        return null;
    }

    private int elegirReemplazoKO(Jugador jugador, List<PokemonEnJuego> banco) {
        if (banco == null || banco.isEmpty()) {
            return -1;
        }
        String[] opciones = new String[banco.size()];
        for (int i = 0; i < banco.size(); i++) {
            opciones[i] = banco.get(i).getCarta().getNombre() + " (" + banco.get(i).getPsActuales() + " PS)";
        }
        return JOptionPane.showOptionDialog(
                this,
                jugador.getNombre() + ", tu Pokémon Activo fue derrotado. Elige un reemplazo de la banca:",
                "Reemplazo obligatorio",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                opciones,
                opciones[0]);
    }

    private PokemonEnJuego elegirObjetivo(String titulo, List<PokemonEnJuego> opciones, boolean puedeCancelar) {
        if (opciones == null || opciones.isEmpty()) {
            return null;
        }
        String[] etiquetas = new String[opciones.size()];
        for (int i = 0; i < opciones.size(); i++) {
            etiquetas[i] = opciones.get(i).getCarta().getNombre() + " (" + opciones.get(i).getPsActuales() + " PS)";
        }
        int sel = JOptionPane.showOptionDialog(
                this,
                titulo,
                "Seleccionar objetivo",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                etiquetas,
                etiquetas[0]);
        if (sel >= 0 && sel < opciones.size()) {
            return opciones.get(sel);
        }
        return null;
    }

    private Ataque elegirAtaque(PokemonEnJuego activo, List<Ataque> ataques) {
        if (ataques == null || ataques.isEmpty()) {
            return null;
        }
        String[] opciones = new String[ataques.size()];
        for (int i = 0; i < ataques.size(); i++) {
            Ataque a = ataques.get(i);
            opciones[i] = a.getNombre() + " (" + a.getCosto() + " " + a.getTipoEnergia() + " - " + a.getDano() + " daño)";
        }
        int sel = JOptionPane.showOptionDialog(
                this,
                "Elige el ataque de " + activo.getCarta().getNombre() + ":",
                "Atacar",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
        if (sel >= 0 && sel < ataques.size()) {
            return ataques.get(sel);
        }
        return null;
    }

    private PokemonEvolucion elegirEvolucion(List<PokemonEvolucion> evoluciones) {
        if (evoluciones == null || evoluciones.isEmpty()) {
            return null;
        }
        String[] nombresEvo = new String[evoluciones.size()];
        for (int i = 0; i < evoluciones.size(); i++) {
            PokemonEvolucion e = evoluciones.get(i);
            nombresEvo[i] = e.getNombre() + " (de " + e.getEvolucionaDe() + ")";
        }
        int sel = JOptionPane.showOptionDialog(
                this,
                "Elige la carta de evolución de tu mano:",
                "Evolucionar",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                nombresEvo,
                nombresEvo[0]);
        if (sel >= 0 && sel < evoluciones.size()) {
            return evoluciones.get(sel);
        }
        return null;
    }

    private int elegirIndiceBanco(String titulo, List<PokemonEnJuego> banco, boolean puedeCancelar) {
        if (banco == null || banco.isEmpty()) {
            return -1;
        }
        String[] opciones = new String[banco.size()];
        for (int i = 0; i < banco.size(); i++) {
            opciones[i] = banco.get(i).getCarta().getNombre() + " (" + banco.get(i).getPsActuales() + " PS)";
        }
        return JOptionPane.showOptionDialog(
                this,
                titulo,
                "Seleccionar de la banca",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
    }

    private void accionJugarCartaDeMano() {
        if (cartaZoomSeleccionada == null) {
            return;
        }

        if (cartaZoomSeleccionada instanceof Pokemon p && p.esBasico()) {
            controlador.colocarEnBanco(p);
            return;
        }

        if (cartaZoomSeleccionada instanceof PokemonEvolucion evo) {
            PokemonEnJuego objetivo = elegirPokemonPropioDialogo(
                    "¿Qué Pokémon deseas evolucionar a " + evo.getNombre() + "?");
            if (objetivo != null) {
                controlador.evolucionar(evo, objetivo);
            }
            return;
        }

        if (cartaZoomSeleccionada instanceof Entrenador entrenador) {
            PokemonEnJuego objetivo = null;
            List<PokemonEnJuego> posibles =
                    controlador.getObjetivosPosibles(entrenador, controlador.getJugadorActual());
            if (!posibles.isEmpty()) {
                objetivo = elegirObjetivo(
                        "Elige el Pokémon objetivo para " + entrenador.getNombre() + ":",
                        posibles,
                        true);
                if (objetivo == null) {
                    return;
                }
            }
            controlador.jugarEntrenador(entrenador, objetivo);
        }
    }

    private void accionAtacar() {
        PokemonEnJuego pActivo = controlador.getJugadorActual().getCampo().getActivo();
        if (pActivo == null) {
            return;
        }
        Ataque elegido = elegirAtaque(pActivo, pActivo.getCarta().getAtaques());
        if (elegido != null) {
            Jugador jugadorAntes = controlador.getJugadorActual();
            int registroAntes = controlador.getRegistro().size();
            controlador.atacar(elegido);
            if (controlador.getGanador() != null) {
                return;
            }
            boolean huboAvance = controlador.getJugadorActual() != jugadorAntes
                    || controlador.getRegistro().size() > registroAntes;
            if (huboAvance) {
                destellarImpactoRival();
                if (controlador.getJugadorActual() == jugadorAntes
                        && controlador.getJugadorQueDebeReemplazar() == null) {
                    pasarTurnoConAviso();
                }
            }
        }
    }

    private void pasarTurnoConAviso() {
        limpiarPanelesEmergentes();
        actualizarResaltadoEnergia();

        Jugador jugadorAntes = controlador.getJugadorActual();
        controlador.terminarTurno();

        if (controlador.getGanador() == null && controlador.getJugadorActual() != jugadorAntes) {
            mostrarMensaje("Turno de " + controlador.getJugadorActual().getNombre());
        }
    }

    private void accionRetirar() {
        List<PokemonEnJuego> banco = controlador.getJugadorActual().getCampo().getBanco();
        if (banco.isEmpty()) {
            mostrarMensaje("No tienes Pokémon en la banca para intercambiar.");
            return;
        }
        int sel = elegirIndiceBanco(
                "¿Qué Pokémon de la banca pasará a ser Activo?",
                banco,
                true);
        if (sel >= 0) {
            controlador.retirar(sel);
        }
    }

    private void accionRendirse() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas rendirte? Esto terminará la partida.",
                "Confirmar Rendición",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            controlador.rendirse();
        }
    }

    private void accionEvolucionarDesdeTablero() {
        List<PokemonEvolucion> evolucionesEnMano =
                controlador.getEvolucionesEnMano(controlador.getJugadorActual());
        if (evolucionesEnMano.isEmpty()) {
            mostrarMensaje("No tienes cartas de evolución en tu mano.");
            return;
        }
        PokemonEvolucion elegida = elegirEvolucion(evolucionesEnMano);
        if (elegida == null) {
            return;
        }
        PokemonEnJuego objetivo = elegirPokemonPropioDialogo(
                "¿Qué Pokémon deseas evolucionar a " + elegida.getNombre() + "?");
        if (objetivo != null) {
            controlador.evolucionar(elegida, objetivo);
        }
    }

    private PokemonEnJuego elegirPokemonPropioDialogo(String mensaje) {
        List<PokemonEnJuego> propios = controlador.getPokemonEnCampo(controlador.getJugadorActual());
        if (propios.isEmpty()) {
            return null;
        }
        return elegirObjetivo(mensaje, propios, true);
    }

    @Override
    public void actualizar() {
        if (!peleaInicializada || !controlador.hayPartida()) {
            return;
        }

        limpiarPanelesEmergentes();

        Jugador actual = controlador.getJugadorActual();
        Jugador rival = controlador.getRival();

        Jugador debeReemplazar = controlador.getJugadorQueDebeReemplazar();
        if (debeReemplazar != null && controlador.getGanador() == null) {
            pedirReemplazoKO(debeReemplazar);
        }

        String estadoEnergia = (actual.getEnergiaDisponible() != null) ? " (Disponible)" : " (Usada)";
        String zonaTexto = actual.getTipoZona() + estadoEnergia;

        lblInfoIzquierda.setBorder(BorderFactory.createLineBorder(Color.decode("#00E676"), 2));
        lblInfoIzquierda.setText(
                "Turno " + controlador.getTurno() + "  |  " + actual.getNombre() + "  |  Zona: " + zonaTexto);
        lblInfoDerecha.setText(
                "Premios: " + actual.getPuntosPremio() + "/" + controlador.getPuntosParaGanar()
                + "  |  Premios Rival: " + rival.getPuntosPremio() + "/" + controlador.getPuntosParaGanar());

        int cartasRival = rival.getMazo().cantidadCartas();
        int cartasPropias = actual.getMazo().cantidadCartas();
        lblMazoRival.setText("<html><center><span style='background-color:rgba(0,0,0,0.65); padding:2px 6px;'>" + cartasRival + "</span></center></html>");
        lblMazoRival.setToolTipText("Mazo de " + rival.getNombre() + ": " + cartasRival + " cartas");
        lblMazoAliado.setText("<html><center><span style='background-color:rgba(0,0,0,0.65); padding:2px 6px;'>" + cartasPropias + "</span></center></html>");
        lblMazoAliado.setToolTipText("Tu mazo: " + cartasPropias + " cartas");

        actualizarIconoEnergiaDisponible(actual);
        actualizarResaltadoEnergia();
        actualizarEstadoBotones();

        Campo campoRival = rival.getCampo();
        actualizarSlotPokemon(activoRival, pnlEstadoActivoRival, campoRival.getActivo(), "Activo Rival");
        List<PokemonEnJuego> bancoR = campoRival.getBanco();
        PokemonEnJuego r1 = !bancoR.isEmpty() ? bancoR.get(0) : null;
        PokemonEnJuego r2 = bancoR.size() > 1 ? bancoR.get(1) : null;
        actualizarSlotPokemon(banco1Rival, pnlEstadoBanco1Rival, r1, "Banca Rival");
        actualizarSlotPokemon(banco2Rival, pnlEstadoBanco2Rival, r2, "Banca Rival");

        Campo campoPropio = actual.getCampo();
        actualizarSlotPokemon(activo, pnlEstadoActivo, campoPropio.getActivo(), "Activo");
        List<PokemonEnJuego> bancoP = campoPropio.getBanco();
        PokemonEnJuego p1 = !bancoP.isEmpty() ? bancoP.get(0) : null;
        PokemonEnJuego p2 = bancoP.size() > 1 ? bancoP.get(1) : null;
        actualizarSlotPokemon(banco1, pnlEstadoBanco1, p1, "Banca");
        actualizarSlotPokemon(banco2, pnlEstadoBanco2, p2, "Banca");

        for (JButton b : manoAliada) {
            lienzo.remove(b);
        }
        for (JButton b : manoRival) {
            lienzo.remove(b);
        }
        manoAliada.clear();
        manoRival.clear();

        for (Carta c : actual.getMano()) {
            agregarCartaManoAliada(c);
        }
        for (int i = 0; i < rival.getMano().size(); i++) {
            agregarCartaManoRival();
        }

        StringBuilder sb = new StringBuilder();
        for (String evento : controlador.getRegistro()) {
            sb.append("• ").append(evento).append("\n");
        }
        txtRegistro.setText(sb.toString());
        txtRegistro.setCaretPosition(txtRegistro.getDocument().getLength());

        lienzo.revalidate();
        lienzo.repaint();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void mostrarError(String error) {
        JOptionPane.showMessageDialog(this, error, "Acción no válida", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void anunciarGanador() {
        String[] opciones = { "Jugar otra", "Salir" };
        int resp = JOptionPane.showOptionDialog(
                this,
                "¡" + controlador.getGanador().getNombre() + " ha ganado el duelo!\nMotivo: " + controlador.getMotivoVictoria(),
                "Fin de la Partida",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (resp == 0) {
            VistaGUI nuevaVista = new VistaGUI();
            nuevaVista.iniciar();
            dispose();
        } else {
            System.exit(0);
        }
    }

    private void actualizarSlotPokemon(JButton boton, JPanel panelAbajo, PokemonEnJuego p, String textoVacio) {
        if (p == null) {
            boton.setIcon(null);
            boton.setText("<html><center>" + textoVacio + "<br><small>(Vacío)</small></center></html>");
            boton.setToolTipText(textoVacio + " vacío");
            panelAbajo.removeAll();
            panelAbajo.setVisible(false);
            return;
        }
        Pokemon carta = p.getCarta();
        boton.setToolTipText(carta.getNombre() + " — PS: " + p.getPsActuales() + "/" + carta.getPsMaximos());
        ImageIcon icono = Estilo.cargarIcono(carta.getRutaImagen(), cardW - 4, cardH - 4);
        if (icono != null) {
            boton.setIcon(icono);
            boton.setText("");
        } else {
            boton.setIcon(null);
            boton.setText(carta.getNombre());
        }

        panelAbajo.removeAll();

        JPanel bloqueVida = new JPanel(new BorderLayout(0, 1));
        bloqueVida.setOpaque(false);

        int psAct = p.getPsActuales();
        int psMax = carta.getPsMaximos();

        JLabel lblPs = new JLabel("PS: " + psAct + "/" + psMax, SwingConstants.CENTER);
        lblPs.setForeground(Color.WHITE);
        lblPs.setFont(new Font("SansSerif", Font.BOLD, 10));
        bloqueVida.add(lblPs, BorderLayout.NORTH);

        JProgressBar barraVida = new JProgressBar(0, psMax);
        barraVida.setValue(psAct);
        barraVida.setPreferredSize(new Dimension(panelAbajo.getWidth() - 10, 6));
        barraVida.setBackground(new Color(60, 60, 60));
        barraVida.setBorderPainted(false);

        double ratio = (psMax > 0) ? ((double) psAct / psMax) : 0;
        if (ratio > 0.5) {
            barraVida.setForeground(Color.decode("#00E676"));
        } else if (ratio > 0.25) {
            barraVida.setForeground(Color.decode("#FFD600"));
        } else {
            barraVida.setForeground(Color.decode("#FF1744"));
        }
        bloqueVida.add(barraVida, BorderLayout.SOUTH);

        panelAbajo.add(bloqueVida, BorderLayout.NORTH);

        JPanel filaEnergias = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 1));
        filaEnergias.setOpaque(false);

        Map<TipoEnergia, Integer> energias = p.getEnergias();
        if (energias.isEmpty()) {
            JLabel lblSin = new JLabel("Sin energías");
            lblSin.setForeground(Color.LIGHT_GRAY);
            lblSin.setFont(new Font("SansSerif", Font.PLAIN, 9));
            filaEnergias.add(lblSin);
        } else {
            for (Map.Entry<TipoEnergia, Integer> entry : energias.entrySet()) {
                TipoEnergia e = entry.getKey();
                int cantidad = entry.getValue();
                for (int i = 0; i < cantidad; i++) {
                    ImageIcon mini = obtenerMiniIcono(e);
                    if (mini != null) {
                        JLabel lblIcono = new JLabel(mini);
                        lblIcono.setToolTipText(e.name());
                        filaEnergias.add(lblIcono);
                    } else {
                        JLabel lblTxt = new JLabel(e.name().substring(0, 1));
                        lblTxt.setForeground(Color.YELLOW);
                        lblTxt.setFont(new Font("SansSerif", Font.BOLD, 10));
                        filaEnergias.add(lblTxt);
                    }
                }
            }
        }

        panelAbajo.add(filaEnergias, BorderLayout.CENTER);
        panelAbajo.revalidate();
        panelAbajo.repaint();
        panelAbajo.setVisible(true);
    }

    private String formatearDetalleEnJuego(PokemonEnJuego p) {
        StringBuilder sb = new StringBuilder();
        sb.append(p.getCarta().obtenerInformacion()).append("\n");
        sb.append("PS actuales: ").append(p.getPsActuales()).append("/").append(p.getCarta().getPsMaximos()).append("\n");
        Map<TipoEnergia, Integer> energias = p.getEnergias();
        if (energias.isEmpty()) {
            sb.append("Energías adjuntas: ninguna");
        } else {
            StringBuilder sbEnergias = new StringBuilder();
            for (Map.Entry<TipoEnergia, Integer> entry : energias.entrySet()) {
                sbEnergias.append(entry.getKey()).append(" x").append(entry.getValue()).append(", ");
            }
            sbEnergias.setLength(sbEnergias.length() - 2);
            sb.append("Energías adjuntas: ").append(sbEnergias);
        }
        return sb.toString();
    }

    private void agregarCartaManoAliada(final Carta c) {
        final JButton carta = new JButton();
        carta.setMargin(new Insets(0, 0, 0, 0));
        carta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ImageIcon icono = Estilo.cargarIcono(c.getRutaImagen(), handCardW - 4, handCardH - 4);
        if (icono != null) {
            carta.setIcon(icono);
        } else {
            carta.setText("<html><div style='width:85px; text-align:center;'>" + c.getNombre() + "</div></html>");
        }
        carta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));
        carta.setBackground(Color.decode("#FFEB3B"));
        carta.setFocusPainted(false);

        carta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                carta.setLocation(carta.getX(), handY - 35);
                lienzo.moveToFront(carta);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                carta.setLocation(carta.getX(), handY);
                reordenarCapasManoAliada();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                panelOpcionesActivo.setVisible(false);
                cartaZoomSeleccionada = c;
                lblTituloZoom.setText(c.getNombre());
                ImageIcon iconoZoom = Estilo.cargarIcono(c.getRutaImagen(), zoomImgW - 4, zoomImgH - 4);
                lblImagenZoom.setIcon(iconoZoom);
                lblImagenZoom.setText(iconoZoom == null ? c.getNombre() : "");
                txtDetalleZoom.setText(c.obtenerInformacion());

                int mitadBtnW = (zoomW - 36) / 2;
                btnJugarCarta.setBounds(12, zoomH - 48, mitadBtnW, 38);
                btnCerrarZoom.setBounds(12 + mitadBtnW + 12, zoomH - 48, mitadBtnW, 38);
                btnJugarCarta.setVisible(true);

                if (c instanceof Pokemon p && p.esBasico()) {
                    btnJugarCarta.setText("Colocar en Banca");
                } else if (c instanceof PokemonEvolucion) {
                    btnJugarCarta.setText("Evolucionar");
                } else {
                    btnJugarCarta.setText("Jugar Entrenador");
                }

                panelZoomCarta.setVisible(true);
                lienzo.moveToFront(panelZoomCarta);
            }
        });

        manoAliada.add(carta);
        lienzo.add(carta, JLayeredPane.PALETTE_LAYER);
        actualizarPosicionesManoAliada();
    }

    private void actualizarPosicionesManoAliada() {
        int solapamiento;
        if (manoAliada.size() <= 7) {
            solapamiento = (int) (handCardW * 0.92);
        } else {
            solapamiento = (int) (handCardW * 0.68);
        }
        int anchoTotal = (manoAliada.size() - 1) * solapamiento + handCardW;
        int inicioX = (anchoPantalla - anchoTotal) / 2;

        for (int i = 0; i < manoAliada.size(); i++) {
            JButton c = manoAliada.get(i);
            c.setBounds(inicioX + (i * solapamiento), handY, handCardW, handCardH);
        }
        reordenarCapasManoAliada();
    }

    private void reordenarCapasManoAliada() {
        for (int i = 0; i < manoAliada.size(); i++) {
            lienzo.setLayer(manoAliada.get(i), JLayeredPane.PALETTE_LAYER + i);
        }
    }

    private void agregarCartaManoRival() {
        int anchoCarta = 72;
        int altoCarta = 100;

        JButton cartaRival = new JButton();
        cartaRival.setMargin(new Insets(0, 0, 0, 0));
        if (iconoReversoRival != null) {
            cartaRival.setIcon(iconoReversoRival);
            cartaRival.setDisabledIcon(iconoReversoRival);
        } else {
            cartaRival.setText("RIVAL");
            cartaRival.setVerticalAlignment(SwingConstants.BOTTOM);
        }
        cartaRival.setBackground(Color.decode("#F48FB1"));
        cartaRival.setEnabled(false);
        cartaRival.setBorder(BorderFactory.createLineBorder(Estilo.BORDE, 2));

        manoRival.add(cartaRival);
        lienzo.add(cartaRival, JLayeredPane.PALETTE_LAYER);

        int solapamiento = 44;
        int anchoTotal = (manoRival.size() - 1) * solapamiento + anchoCarta;
        int inicioX = (anchoPantalla - anchoTotal) / 2;

        for (int i = 0; i < manoRival.size(); i++) {
            manoRival.get(i).setBounds(inicioX + (i * solapamiento), -46, anchoCarta, altoCarta);
        }
    }

    private void pedirReemplazoKO(Jugador j) {
        List<PokemonEnJuego> banco = j.getCampo().getBanco();
        while (j.necesitaReemplazo()) {
            int sel = elegirReemplazoKO(j, banco);
            if (sel >= 0 && sel < banco.size()) {
                controlador.reemplazarActivo(sel);
            }
        }
    }
}