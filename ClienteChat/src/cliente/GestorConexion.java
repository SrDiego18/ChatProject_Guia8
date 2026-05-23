package cliente;

import gui.VentanaChat;
import util.ClienteLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * Gestor de la conexion del cliente con el servidor.
 *
 * Responsabilidades:
 * 1. Establecer la conexion TCP con el servidor (conectar)
 * 2. Enviar el nombre de usuario al servidor
 * 3. Lanzar un hilo que escucha mensajes entrantes (iniciarEscucha)
 * 4. Proveer metodo para enviar mensajes al servidor (enviarMensaje)
 * 5. Cerrar limpiamente la conexion (desconectar)
 *
 * Separa la logica de red de la interfaz grafica:
 * la GUI llama a GestorConexion, nunca maneja sockets directamente.
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class GestorConexion {

    /** Direccion IP del servidor */
    private final String ip;

    /** Puerto del servidor */
    private final int puerto;

    /** Nombre de usuario del cliente */
    private final String nombreUsuario;

    /** Socket de la conexion con el servidor */
    private Socket socket;

    /** Stream de lectura: recibe mensajes del servidor */
    private BufferedReader entrada;

    /** Stream de escritura: envia mensajes al servidor */
    private PrintWriter salida;

    /** Referencia a la ventana del chat (para mostrar mensajes) */
    private VentanaChat ventanaChat;

    /** Hilo de escucha de mensajes del servidor */
    private Thread hiloEscucha;

    /** Indica si la conexion esta activa */
    private volatile boolean conectado = false;

    /**
     * Constructor.
     *
     * @param ip           IP del servidor
     * @param puerto       puerto del servidor
     * @param nombreUsuario nombre de usuario del cliente
     */
    public GestorConexion(String ip, int puerto, String nombreUsuario) {
        this.ip           = ip;
        this.puerto       = puerto;
        this.nombreUsuario = nombreUsuario;
    }

    /**
     * Establece la conexion TCP con el servidor y abre los streams.
     * Tambien envía el nombre de usuario al servidor.
     *
     * @throws UnknownHostException si la IP no se puede resolver
     * @throws IOException          si hay error de red
     */
    public void conectar() throws IOException {
        ClienteLogger.info("Conectando a " + ip + ":" + puerto + "...");

        // Crear el Socket: esto establece la conexion TCP
        socket = new Socket(ip, puerto);

        // Abrir streams de comunicacion
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        salida  = new PrintWriter(socket.getOutputStream(), true);

        conectado = true;
        ClienteLogger.info("Conexion establecida con el servidor.");

        // El servidor espera primero el mensaje de bienvenida
        // Luego pedira el nombre: leer el prompt y responder
        String prompt = entrada.readLine(); // "BIENVENIDO: Ingresa tu nombre de usuario:"
        ClienteLogger.info("Servidor dice: " + prompt);
        salida.println(nombreUsuario);     // Enviar el nombre

        // Leer la respuesta del servidor (puede ser bienvenida o error)
        String respuesta = entrada.readLine();
        ClienteLogger.info("Servidor responde: " + respuesta);

        // Si el servidor rechaza el nombre, lanzar excepcion
        if (respuesta != null && respuesta.startsWith("[ERROR]")) {
            desconectar();
            throw new IOException("Servidor rechazo la conexion: " + respuesta);
        }
    }

    /**
     * Inicia el hilo daemon que escucha mensajes del servidor.
     * Se ejecuta en segundo plano sin bloquear la GUI.
     *
     * Es un hilo daemon: se detiene automaticamente cuando la JVM termina.
     */
    public void iniciarEscucha() {
        hiloEscucha = new Thread(() -> {
            ClienteLogger.info("Hilo de escucha iniciado.");
            try {
                String mensajeRecibido;
                // Bucle que lee mensajes indefinidamente hasta que se cierre la conexion
                while (conectado && (mensajeRecibido = entrada.readLine()) != null) {
                    final String msg = mensajeRecibido;
                    // Mostrar el mensaje en la ventana del chat
                    if (ventanaChat != null) {
                        ventanaChat.agregarMensaje(msg);
                    } else {
                        // Si aun no hay ventana (no deberia ocurrir), imprimir en consola
                        ClienteLogger.info("MSG: " + msg);
                    }
                }
            } catch (IOException e) {
                if (conectado) {
                    ClienteLogger.error("Conexion perdida con el servidor: " + e.getMessage());
                    if (ventanaChat != null) {
                        ventanaChat.agregarMensaje("[ERROR] Conexion perdida con el servidor.");
                        ventanaChat.actualizarEstado("❌ Desconectado");
                    }
                }
            } finally {
                conectado = false;
                ClienteLogger.info("Hilo de escucha finalizado.");
            }
        });

        hiloEscucha.setDaemon(true); // Hilo daemon: no impide que la JVM termine
        hiloEscucha.setName("HiloEscuchaServidor");
        hiloEscucha.start();
    }

    /**
     * Envia un mensaje al servidor a traves del stream de salida.
     * Si no hay conexion activa, lo ignora silenciosamente.
     *
     * @param mensaje texto a enviar
     */
    public void enviarMensaje(String mensaje) {
        if (salida != null && conectado) {
            salida.println(mensaje);
            ClienteLogger.info("Enviado: " + mensaje);
        } else {
            ClienteLogger.warning("No hay conexion activa para enviar mensaje.");
        }
    }

    /**
     * Cierra la conexion limpiamente: cierra streams y socket.
     */
    public void desconectar() {
        conectado = false;
        try {
            if (entrada != null) entrada.close();
            if (salida  != null) salida.close();
            if (socket  != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            ClienteLogger.error("Error al cerrar la conexion: " + e.getMessage());
        }
        ClienteLogger.info("Desconectado del servidor.");
    }

    /**
     * Asigna la ventana del chat para que el gestor pueda mostrar mensajes.
     * Se llama desde el constructor de VentanaChat.
     *
     * @param ventanaChat ventana principal del chat
     */
    public void setVentanaChat(VentanaChat ventanaChat) {
        this.ventanaChat = ventanaChat;
    }

    /** @return true si la conexion esta activa */
    public boolean isConectado() {
        return conectado;
    }
}
