package gui;

import cliente.GestorConexion;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal del chat.
 * Muestra el area de mensajes, el campo de texto para escribir
 * y el boton de enviar. Tambien muestra la lista de usuarios.
 *
 * Recibe mensajes del servidor a traves del GestorConexion,
 * que llama a agregarMensaje() desde su hilo de escucha.
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class VentanaChat extends JFrame {

    // ─── Referencias a componentes ────────────────────────────────────────
    private JTextPane areaChat;
    private JTextField campoMensaje;
    private JButton btnEnviar;
    private JButton btnSalir;
    private JLabel etiquetaEstado;
    private StyledDocument documento;

    /** Gestor que maneja la conexion y el hilo de escucha */
    private final GestorConexion gestor;

    /** Nombre del usuario local */
    private final String nombreUsuario;

    // ─── Colores del tema ─────────────────────────────────────────────────
    private static final Color COLOR_FONDO        = new Color(30, 30, 46);
    private static final Color COLOR_PANEL        = new Color(49, 50, 68);
    private static final Color COLOR_TEXTO        = new Color(205, 214, 244);
    private static final Color COLOR_ACENTO       = new Color(137, 180, 250);
    private static final Color COLOR_SISTEMA      = new Color(166, 173, 200);
    private static final Color COLOR_YO           = new Color(166, 227, 161);
    private static final Color COLOR_OTRO         = new Color(205, 214, 244);
    private static final Color COLOR_ERROR        = new Color(243, 139, 168);

    /**
     * Constructor: crea la ventana del chat.
     *
     * @param gestor       gestor de la conexion ya establecida
     * @param nombreUsuario nombre del usuario local
     */
    public VentanaChat(GestorConexion gestor, String nombreUsuario) {
        this.gestor = gestor;
        this.nombreUsuario = nombreUsuario;

        // El gestor necesita una referencia a esta ventana para mostrar mensajes
        gestor.setVentanaChat(this);

        configurarVentana();
        inicializarComponentes();

        // Iniciar el hilo que escucha mensajes del servidor
        gestor.iniciarEscucha();
    }

    /**
     * Configura las propiedades basicas de la ventana.
     */
    private void configurarVentana() {
        setTitle("Chat - " + nombreUsuario + " | Conectado");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(750, 550);
        setMinimumSize(new Dimension(500, 400));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);

        // Al cerrar la ventana, salir limpiamente
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salirDelChat();
            }
        });
    }

    /**
     * Construye todos los componentes de la interfaz.
     */
    private void inicializarComponentes() {
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // ── Barra superior ────────────────────────────────────────────────
        add(crearPanelSuperior(), BorderLayout.NORTH);

        // ── Area de chat (centro) ─────────────────────────────────────────
        areaChat = new JTextPane();
        areaChat.setEditable(false);
        areaChat.setBackground(COLOR_PANEL);
        areaChat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        documento = areaChat.getStyledDocument();

        JScrollPane scrollChat = new JScrollPane(areaChat);
        scrollChat.setBorder(BorderFactory.createLineBorder(new Color(88, 91, 112)));
        scrollChat.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scrollChat, BorderLayout.CENTER);

        // ── Panel inferior: campo de texto + botones ──────────────────────
        add(crearPanelInferior(), BorderLayout.SOUTH);
    }

    /**
     * Crea el panel superior con titulo y etiqueta de estado.
     */
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JLabel titulo = new JLabel("💬 Chat en tiempo real", SwingConstants.LEFT);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_ACENTO);

        etiquetaEstado = new JLabel("✅ Conectado como: " + nombreUsuario, SwingConstants.RIGHT);
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaEstado.setForeground(COLOR_SISTEMA);

        panel.add(titulo, BorderLayout.WEST);
        panel.add(etiquetaEstado, BorderLayout.EAST);
        return panel;
    }

    /**
     * Crea el panel inferior con campo de mensaje y botones.
     */
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(8, 6));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // Campo de texto para escribir mensajes
        campoMensaje = new JTextField();
        campoMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campoMensaje.setBackground(COLOR_PANEL);
        campoMensaje.setForeground(COLOR_TEXTO);
        campoMensaje.setCaretColor(Color.WHITE);
        campoMensaje.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        campoMensaje.setToolTipText("Escribe tu mensaje aqui. Enter para enviar.");
        // Enter envia el mensaje
        campoMensaje.addActionListener(e -> enviarMensaje());

        // Boton Enviar
        btnEnviar = crearBoton("Enviar ➤", COLOR_ACENTO, new Color(30, 30, 46));
        btnEnviar.addActionListener(e -> enviarMensaje());

        // Boton Salir
        btnSalir = crearBoton("Salir", COLOR_ERROR, new Color(30, 30, 46));
        btnSalir.addActionListener(e -> salirDelChat());

        // Panel de botones
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 6, 0));
        panelBotones.setBackground(COLOR_FONDO);
        panelBotones.add(btnEnviar);
        panelBotones.add(btnSalir);

        panel.add(campoMensaje, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.EAST);
        return panel;
    }

    /**
     * Toma el texto del campo, lo envia al servidor y limpia el campo.
     * No envia mensajes vacios.
     */
    private void enviarMensaje() {
        String texto = campoMensaje.getText().trim();
        if (texto.isEmpty()) return;

        gestor.enviarMensaje(texto);
        campoMensaje.setText("");
        campoMensaje.requestFocus();
    }

    /**
     * Envia el comando "salir", deshabilita controles y cierra la ventana.
     */
    private void salirDelChat() {
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas salir del chat?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            gestor.enviarMensaje("salir");
            gestor.desconectar();
            System.exit(0);
        }
    }

    /**
     * Agrega un mensaje al area de chat con el color correspondiente.
     * Este metodo se llama desde el hilo de escucha, por lo que
     * usa SwingUtilities.invokeLater para actualizar la GUI de forma segura.
     *
     * @param mensaje texto a mostrar en el chat
     */
    public void agregarMensaje(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Determinar el color segun el tipo de mensaje
                Color color;
                if (mensaje.startsWith("[SISTEMA]") || mensaje.startsWith("BIENVENIDO")) {
                    color = COLOR_SISTEMA;
                } else if (mensaje.startsWith("[" + nombreUsuario + "]")) {
                    color = COLOR_YO; // Mis propios mensajes en verde
                } else if (mensaje.startsWith("[ERROR]")) {
                    color = COLOR_ERROR;
                } else {
                    color = COLOR_OTRO;
                }

                // Crear estilo con el color
                Style estilo = documento.addStyle("estilo_" + System.currentTimeMillis(), null);
                StyleConstants.setForeground(estilo, color);
                StyleConstants.setFontFamily(estilo, "Segoe UI");
                StyleConstants.setFontSize(estilo, 13);

                // Agregar el texto al documento
                documento.insertString(documento.getLength(), mensaje + "\n", estilo);

                // Auto-scroll al final
                areaChat.setCaretPosition(documento.getLength());

            } catch (BadLocationException e) {
                System.err.println("Error al insertar mensaje en el chat: " + e.getMessage());
            }
        });
    }

    /**
     * Actualiza la etiqueta de estado (por ejemplo al desconectarse).
     * @param estado texto del nuevo estado
     */
    public void actualizarEstado(String estado) {
        SwingUtilities.invokeLater(() -> etiquetaEstado.setText(estado));
    }

    // ─── Helper ──────────────────────────────────────────────────────────

    private JButton crearBoton(String texto, Color fondo, Color colorTexto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(fondo);
        btn.setForeground(colorTexto);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
