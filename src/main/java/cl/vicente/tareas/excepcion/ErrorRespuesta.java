package cl.vicente.tareas.excepcion;

import java.time.Instant;
import java.util.List;

/** Formato único de error para toda la API. */
public record ErrorRespuesta(Instant fecha, int estado, String error, String mensaje, List<String> detalles) {

    public static ErrorRespuesta de(int estado, String error, String mensaje, List<String> detalles) {
        return new ErrorRespuesta(Instant.now(), estado, error, mensaje, detalles);
    }
}
