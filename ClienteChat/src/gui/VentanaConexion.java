package gui;

import cliente.GestorConexion;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana de conexion: primer dialogo que ve el usuario.
 * Solicita IP del servidor, puerto y nombre de usuario.
 *
 * Una vez completados los datos y presionado "Conectar",
 * valida entradas y lanza la ventana principal del chat.
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class VentanaConexion extends JFrame {

    // ─── Componentes de la interfaz ───────────────────────────────────────
    private JTextField campoIP;
    private JTextField campoPuerto;
    private JTextField campoNombre;
    private JButton btnConectar;
    private JLabel etiquetaEstado;

    /**
     * Constructor: configura y muestra la ventana de conexion.
     */
    public VentanaConexion() {
        configurarVentana();
        inicializarComponentes();
    }

    /**
     * Configura propiedades basicas de la ventana.
     */
    private void configurarVentana() {
        setTitle("Chat - Conectar al Servidor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 300);
        setLocationRelativeTo(null);    // Centrar en pantalla
        setResizable(false);
        getContentPane().setBackground(new Color(30, 30, 46));
    }

    /**
     * Crea y organiza todos los componentes de la interfaz.
     */
    private void inicializarComponentes() {
        // ── Panel principal con padding ───────────────────────────────────
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBackground(new Color(30, 30, 46));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // ── Titulo ────────────────────────────────────────────────────────
        JLabel titulo = new JLabel("💬 Chat con Sockets Java", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(new Color(137, 180, 250));
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // ── Panel de formulario ───────────────────────────────────────────
        JPanel panelFormulario = new JPanel(new GridLayout(3, 2, 10, 12));
        panelFormulario.setBackground(new Color(30, 30, 46));

        // Campos del formulario
        campoIP     = crearCampoTexto("localhost");
        campoPuerto = crearCampoTexto("5000");
        campoNombre = crearCampoTexto("");

        panelFormulario.add(crearEtiqueta("IP del Servidor:"));
        panelFormulario.add(campoIP);
        panelFormulario.add(crearEtiqueta("Puerto:"));
        panelFormulario.add(campoPuerto);
        panelFormulario.add(crearEtiqueta("Tu nombre:"));
        panelFormulario.add(campoNombre);

        // ── Panel inferior con boton y estado ─────────────────────────────
        JPanel panelInferior = new JPanel(new BorderLayout(5, 8));
        panelInferior.setBackground(new Color(30, 30, 46));

        btnConectar = new JButton("Conectar");
        estilizarBoton(btnConectar, new Color(137, 180, 250), new Color(30, 30, 46));
        btnConectar.addActionListener(e -> intentarConexion());

        // Permitir conectar con Enter desde el campo nombre
        campoNombre.addActionListener(e -> intentarConexion());

        etiquetaEstado = new JLabel("Ingresa tus datos para conectarte", SwingConstants.CENTER);
        etiquetaEstado.setForeground(new Color(166, 173, 200));
        etiquetaEstado.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        panelInferior.add(btnConectar, BorderLayout.CENTER);
        panelInferior.add(etiquetaEstado, BorderLayout.SOUTH);

        // ── Ensamblar panel principal ─────────────────────────────────────
        panelPrincipal.add(titulo, BorderLayout.NORTH);
        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    /**
     * Valida los campos e intenta establecer la conexion con el servidor.
     * Si la conexion es exitosa, abre la ventana del chat.
     */
    private void intentarConexion() {
        String ip     = campoIP.getText().trim();
        String puertoStr = campoPuerto.getText().trim();
        String nombre = campoNombre.getText().trim();

        // ── Validacion de entradas ────────────────────────────────────────
        if (ip.isEmpty()) {
            mostrarError("La IP del servidor no puede estar vacia.");
            return;
        }
        if (nombre.isEmpty()) {
            mostrarError("Debes ingresar un nombre de usuario.");
            return;
        }
        if (nombre.length() > 20) {
            mostrarError("El nombre no puede superar 20 caracteres.");
            return;
        }

        int puerto;
        try {
            puerto = Integer.parseInt(puertoStr);
            if (puerto < 1024 || puerto > 65535) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrarError("Puerto invalido. Debe ser un numero entre 1024 y 65535.");
            return;
        }

        // ── Intentar conexion ─────────────────────────────────────────────
        btnConectar.setEnabled(false);
        etiquetaEstado.setText("Conectando a " + ip + ":" + puerto + "...");
        etiquetaEstado.setForeground(new Color(250, 219, 100));

        // Conectar en hilo separado para no bloquear la GUI
        final String ipFinal     = ip;
        final int    puertoFinal = puerto;
        final String nombreFinal = nombre;

        new Thread(() -> {
            try {
                GestorConexion gestor = new GestorConexion(ipFinal, puertoFinal, nombreFinal);
                gestor.conectar();

                // Si la conexion fue exitosa, abrir la ventana del chat en el EDT
                SwingUtilities.invokeLater(() -> {
                    VentanaChat ventanaChat = new VentanaChat(gestor, nombreFinal);
                    ventanaChat.setVisible(true);
                    dispose(); // Cerrar esta ventana
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    mostrarError("No se pudo conectar: " + ex.getMessage());
                    btnConectar.setEnabled(true);
                });
            }
        }).start();
    }

    // ─── Helpers de UI ───────────────────────────────────────────────────

    private JTextField crearCampoTexto(String valorInicial) {
        JTextField campo = new JTextField(valorInicial);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBackground(new Color(49, 50, 68));
        campo.setForeground(new Color(205, 214, 244));
        campo.setCaretColor(Color.WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 91, 112), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return campo;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(166, 173, 200));
        return lbl;
    }

    private void estilizarBoton(JButton btn, Color fondo, Color texto) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void mostrarError(String mensaje) {
        etiquetaEstado.setText(mensaje);
        etiquetaEstado.setForeground(new Color(243, 139, 168)); // Rojo suave
    }
}
