package pe.edu.certus.servicio.error;

import java.util.List;
import jakarta.ws.rs.core.Response;

/**
 * Excepción de negocio con un código HTTP y mensajes traducibles.
 *
 * <p>No guarda textos fijos: guarda claves de i18n, que se traducen al idioma
 * del cliente cuando se construye la respuesta.</p>
 */
public class ApiException extends RuntimeException {

    private final Response.Status status;
    private final MensajeClave mensaje;
    private final List<MensajeClave> detalles;

    public ApiException(Response.Status status, MensajeClave mensaje, List<MensajeClave> detalles) {
        super(mensaje.clave());
        this.status = status;
        this.mensaje = mensaje;
        this.detalles = List.copyOf(detalles);
    }

    public ApiException(Response.Status status, String clave, Object... argumentos) {
        this(status, new MensajeClave(clave, argumentos), List.of());
    }

    /** Error 400 con la lista de campos que no pasaron la validación. */
    public static ApiException validacion(List<MensajeClave> detalles) {
        return new ApiException(Response.Status.BAD_REQUEST, new MensajeClave("error.validacion"), detalles);
    }

    public Response.Status getStatus() {
        return status;
    }

    public MensajeClave getMensaje() {
        return mensaje;
    }

    public List<MensajeClave> getDetalles() {
        return detalles;
    }
}
