package pe.edu.certus.servicio.error;

import java.time.Instant;
import java.util.List;

/**
 * Formato único de todas las respuestas de error de la API.
 *
 * @param status   código HTTP
 * @param error    título del error (traducido)
 * @param mensaje  explicación para el usuario (traducida)
 * @param detalles errores de validación de cada campo (traducidos)
 * @param ruta     ruta solicitada
 * @param fecha    momento del error (UTC)
 */
public record ErrorRespuesta(int status, String error, String mensaje, List<String> detalles, String ruta,
        Instant fecha) {
}
