package cliente;

import gui.VentanaConexion;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del Cliente de Chat.
 * Lanza la interfaz grafica de conexion en el hilo de Swing (EDT).
 *
 * SwingUtilities.invokeLater garantiza que la GUI se crea
 * en el Event Dispatch Thread, requerimiento de Swing.
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class ClienteChat {

    /**
     * Metodo principal. Inicia la ventana de conexion.
     * @param args argumentos (no utilizados)
     */
    public static void main(String[] args) {
        // Ejecutar la creacion de la GUI en el hilo correcto de Swing
        SwingUtilities.invokeLater(() -> {
            VentanaConexion ventana = new VentanaConexion();
            ventana.setVisible(true);
        });
    }
}
