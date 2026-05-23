package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidad de logging para el servidor de chat.
 * Proporciona metodos estaticos para imprimir mensajes con
 * marca de tiempo, nivel de severidad y formato uniforme.
 *
 * Niveles disponibles:
 * - INFO:    informacion general del sistema
 * - WARNING: situaciones inesperadas pero manejables
 * - ERROR:   errores que requieren atencion
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class Logger {

    /** Formato de fecha y hora para los logs */
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Constructor privado: clase de utilidad, no instanciable
    private Logger() {}

    /**
     * Obtiene la marca de tiempo actual formateada.
     * @return timestamp como String
     */
    private static String timestamp() {
        return LocalDateTime.now().format(FORMATO);
    }

    /**
     * Imprime un mensaje de nivel INFO.
     * @param mensaje contenido del log
     */
    public static void info(String mensaje) {
        System.out.println("[" + timestamp() + "] [INFO]    " + mensaje);
    }

    /**
     * Imprime un mensaje de nivel WARNING.
     * @param mensaje contenido del log
     */
    public static void warning(String mensaje) {
        System.out.println("[" + timestamp() + "] [WARNING] " + mensaje);
    }

    /**
     * Imprime un mensaje de nivel ERROR en la salida de error estandar.
     * @param mensaje contenido del log
     */
    public static void error(String mensaje) {
        System.err.println("[" + timestamp() + "] [ERROR]   " + mensaje);
    }
}
