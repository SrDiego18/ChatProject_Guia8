package servidor;

import modelo.ClienteConectado;
import util.Logger;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Clase principal del Servidor de Chat.
 * Escucha conexiones entrantes en un puerto configurable,
 * acepta multiples clientes y lanza un hilo por cada uno.
 *
 * Arquitectura: ServidorChat → acepta conexiones → lanza ClienteConectado (Thread)
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class ServidorChat {

    /** Puerto por defecto en el que escucha el servidor */
    private static final int PUERTO_DEFAULT = 5000;

    /** Conjunto de clientes actualmente conectados (thread-safe) */
    private static final Set<ClienteConectado> clientesConectados =
            Collections.synchronizedSet(new HashSet<>());

    /**
     * Metodo principal. Inicia el ServerSocket y entra en bucle
     * aceptando conexiones de clientes.
     *
     * @param args argumentos de la linea de comandos (args[0] = puerto opcional)
     */
    public static void main(String[] args) {
        int puerto = parsearPuerto(args);

        Logger.info("=== SERVIDOR DE CHAT INICIANDO ===");
        Logger.info("Puerto configurado: " + puerto);
        Logger.info("Esperando conexiones de clientes...");

        // Try-with-resources garantiza que el ServerSocket se cierra correctamente
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {

            Logger.info("Servidor activo en puerto " + puerto + ". Esperando clientes...");

            // Bucle principal: acepta conexiones indefinidamente
            while (true) {
                try {
                    // accept() bloquea hasta que llega una conexion
                    Socket socketCliente = serverSocket.accept();

                    Logger.info("Nueva conexion desde: " + socketCliente.getInetAddress().getHostAddress()
                            + ":" + socketCliente.getPort());

                    // Crear objeto que representa al cliente y lanzar su hilo
                    ClienteConectado cliente = new ClienteConectado(socketCliente, clientesConectados);
                    clientesConectados.add(cliente);
                    cliente.start(); // Inicia el Thread del cliente

                } catch (IOException e) {
                    // Un error al aceptar un cliente NO debe detener el servidor
                    Logger.error("Error aceptando conexion de cliente: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            // Este error si es critico: no se pudo crear el ServerSocket
            Logger.error("Error CRITICO al iniciar el servidor: " + e.getMessage());
            Logger.error("Verifique que el puerto " + puerto + " no este en uso.");
        }
    }

    /**
     * Parsea el puerto desde los argumentos de la linea de comandos.
     * Si no se proporciona o es invalido, usa el puerto por defecto.
     *
     * @param args argumentos del main
     * @return puerto a utilizar
     */
    private static int parsearPuerto(String[] args) {
        if (args.length > 0) {
            try {
                int puerto = Integer.parseInt(args[0]);
                if (puerto >= 1024 && puerto <= 65535) {
                    return puerto;
                } else {
                    Logger.warning("Puerto fuera de rango (1024-65535). Usando " + PUERTO_DEFAULT);
                }
            } catch (NumberFormatException e) {
                Logger.warning("Puerto invalido. Usando " + PUERTO_DEFAULT);
            }
        }
        return PUERTO_DEFAULT;
    }
}
