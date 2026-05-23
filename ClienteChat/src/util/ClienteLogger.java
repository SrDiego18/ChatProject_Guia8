package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilidad de logging para el cliente de chat.
 * Funciona igual que el Logger del servidor pero con prefijo [CLIENTE].
 *
 * @author Taller de Programacion
 * @version 1.0
 */
public class ClienteLogger {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private ClienteLogger() {}

    private static String ts() {
        return LocalDateTime.now().format(FORMATO);
    }

    public static void info(String msg) {
        System.out.println("[" + ts() + "] [CLIENTE-INFO]    " + msg);
    }

    public static void warning(String msg) {
        System.out.println("[" + ts() + "] [CLIENTE-WARNING] " + msg);
    }

    public static void error(String msg) {
        System.err.println("[" + ts() + "] [CLIENTE-ERROR]   " + msg);
    }
}
