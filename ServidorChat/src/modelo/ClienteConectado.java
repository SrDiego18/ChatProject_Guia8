package modelo;

import util.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;

/**
 * Representa a un cliente conectado en el servidor.
 * Extiende Thread: cada cliente tiene su propio hilo de atencion.
 *
 * Responsabilidades:
 * - Leer mensajes del cliente via BufferedReader (Stream de entrada)
 * - Reenviar mensajes a todos los demas clientes (broadcast)
 * - Detectar desconexion del cliente y limpiar recursos
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class ClienteConectado extends Thread {

    /** Socket de comunicacion con este cliente */
    private final Socket socket;

    /** Stream de lectura: recibe mensajes del cliente */
    private BufferedReader entrada;

    /** Stream de escritura: envia mensajes al cliente */
    private PrintWriter salida;

    /** Nombre de usuario de este cliente */
    private String nombreUsuario;

    /** Referencia al conjunto global de clientes (para broadcast) */
    private final Set<ClienteConectado> todosLosClientes;

    /**
     * Constructor del cliente conectado.
     *
     * @param socket          socket de la conexion con este cliente
     * @param todosLosClientes conjunto compartido de todos los clientes activos
     */
    public ClienteConectado(Socket socket, Set<ClienteConectado> todosLosClientes) {
        this.socket = socket;
        this.todosLosClientes = todosLosClientes;
    }

    /**
     * Metodo principal del hilo. Se ejecuta cuando se llama a cliente.start().
     * Gestiona todo el ciclo de vida de la conexion con el cliente.
     */
    @Override
    public void run() {
        try {
            // ── Paso 1: Abrir streams de entrada y salida ──────────────────
            // InputStreamReader convierte bytes en caracteres
            // BufferedReader agrupa caracteres en lineas (readLine())
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // PrintWriter con autoFlush=true: envia cada println() inmediatamente
            salida = new PrintWriter(socket.getOutputStream(), true);

            // ── Paso 2: Solicitar y validar nombre de usuario ──────────────
            salida.println("BIENVENIDO: Ingresa tu nombre de usuario:");
            nombreUsuario = leerNombreUsuario();

            if (nombreUsuario == null) {
                Logger.warning("Cliente desconectado antes de ingresar nombre.");
                return;
            }

            Logger.info("Usuario '" + nombreUsuario + "' conectado desde "
                    + socket.getInetAddress().getHostAddress());

            // Notificar a todos que el usuario entro al chat
            difundir("[SISTEMA] " + nombreUsuario + " se ha unido al chat.", null);
            salida.println("[SISTEMA] Bienvenido al chat, " + nombreUsuario
                    + "! Escribe 'salir' para desconectarte.");

            // ── Paso 3: Bucle de lectura de mensajes ───────────────────────
            String mensajeRecibido;
            while ((mensajeRecibido = entrada.readLine()) != null) {
                // Verificar si el cliente quiere salir
                if (mensajeRecibido.equalsIgnoreCase("salir")) {
                    salida.println("[SISTEMA] Has salido del chat. ¡Hasta luego!");
                    break; // Sale del bucle → cierra la conexion
                }

                Logger.info("[" + nombreUsuario + "]: " + mensajeRecibido);

                // Formatear y difundir el mensaje a todos los clientes
                String mensajeFormateado = "[" + nombreUsuario + "]: " + mensajeRecibido;
                difundir(mensajeFormateado, this);
            }

        } catch (IOException e) {
            // Ocurre cuando el cliente se desconecta abruptamente (cierra ventana, etc.)
            if (nombreUsuario != null) {
                Logger.warning("Conexion interrumpida con '" + nombreUsuario + "': " + e.getMessage());
            }
        } finally {
            // ── Paso 4: Limpiar recursos (siempre se ejecuta) ─────────────
            desconectar();
        }
    }

    /**
     * Lee y valida el nombre de usuario del cliente.
     * Reintenta hasta 3 veces si el nombre esta vacio o ya esta en uso.
     *
     * @return nombre valido, o null si el cliente se desconecta
     * @throws IOException si hay error de comunicacion
     */
    private String leerNombreUsuario() throws IOException {
        for (int intento = 0; intento < 3; intento++) {
            String nombre = entrada.readLine();
            if (nombre == null) return null; // Cliente desconectado

            nombre = nombre.trim();
            if (!nombre.isEmpty() && !nombreEnUso(nombre)) {
                return nombre;
            }
            if (nombre.isEmpty()) {
                salida.println("[ERROR] El nombre no puede estar vacio. Intenta de nuevo:");
            } else {
                salida.println("[ERROR] El nombre '" + nombre + "' ya esta en uso. Intenta otro:");
            }
        }
        salida.println("[SISTEMA] Demasiados intentos. Conexion cerrada.");
        return null;
    }

    /**
     * Verifica si un nombre de usuario ya esta siendo usado por otro cliente.
     *
     * @param nombre nombre a verificar
     * @return true si ya existe, false si esta disponible
     */
    private boolean nombreEnUso(String nombre) {
        synchronized (todosLosClientes) {
            for (ClienteConectado c : todosLosClientes) {
                if (nombre.equalsIgnoreCase(c.nombreUsuario)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Envia un mensaje a todos los clientes conectados (broadcast).
     * El parametro 'remitente' se usa para opcionalmente excluir al emisor.
     *
     * @param mensaje   mensaje a difundir
     * @param remitente cliente que envio el mensaje (puede ser null para mensajes del sistema)
     */
    public void difundir(String mensaje, ClienteConectado remitente) {
        synchronized (todosLosClientes) {
            for (ClienteConectado cliente : todosLosClientes) {
                // Enviar a todos, incluyendo al remitente para confirmacion visual
                cliente.enviarMensaje(mensaje);
            }
        }
    }

    /**
     * Envia un mensaje a este cliente especificamente.
     *
     * @param mensaje mensaje a enviar
     */
    public void enviarMensaje(String mensaje) {
        if (salida != null) {
            salida.println(mensaje);
        }
    }

    /**
     * Desconecta al cliente: cierra streams, socket y lo elimina del conjunto.
     * Se llama siempre en el bloque finally para garantizar la limpieza.
     */
    private void desconectar() {
        // Remover del conjunto de clientes activos
        todosLosClientes.remove(this);

        // Notificar a los demas que este usuario salio
        if (nombreUsuario != null) {
            Logger.info("Usuario '" + nombreUsuario + "' desconectado.");
            difundir("[SISTEMA] " + nombreUsuario + " ha salido del chat.", null);
        }

        // Cerrar recursos
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            Logger.error("Error cerrando recursos del cliente: " + e.getMessage());
        }
    }

    /**
     * Retorna el nombre de usuario de este cliente.
     * Util para identificar al cliente desde otros hilos.
     *
     * @return nombre de usuario
     */
    public String getNombreUsuario() {
        return nombreUsuario;
    }
}
