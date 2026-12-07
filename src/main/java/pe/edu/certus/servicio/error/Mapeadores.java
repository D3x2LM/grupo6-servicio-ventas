package pe.edu.certus.servicio.error;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.NotAllowedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import pe.edu.certus.servicio.i18n.Idioma;
import pe.edu.certus.servicio.i18n.Mensajes;

/**
 * Convierte cualquier error en una respuesta JSON con el formato {@link ErrorRespuesta},
 * traducida al idioma del cliente. Así el cliente nunca recibe páginas HTML ni trazas internas.
 */
public final class Mapeadores {

    private static final Logger LOG = LoggerFactory.getLogger(Mapeadores.class);

    private Mapeadores() {
    }

    /** Lógica común: resuelve el idioma, traduce los textos y arma la respuesta. */
    abstract static class Base {

        @Context
        private HttpHeaders headers;

        @Context
        private UriInfo uriInfo;

        private final Mensajes mensajes;

        Base(Mensajes mensajes) {
            this.mensajes = mensajes;
        }

        Response construir(Response.Status status, MensajeClave mensaje, List<MensajeClave> detalles) {
            Locale locale = Idioma.resolver(headers, uriInfo);
            ErrorRespuesta cuerpo = new ErrorRespuesta(
                    status.getStatusCode(),
                    mensajes.texto("error.titulo." + status.getStatusCode(), locale),
                    mensajes.texto(mensaje.clave(), locale, mensaje.argumentos()),
                    detalles.stream()
                            .map(d -> mensajes.texto(d.clave(), locale, d.argumentos()))
                            .toList(),
                    uriInfo != null ? "/" + uriInfo.getPath() : "",
                    Instant.now());
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON_TYPE)
                    .header(HttpHeaders.CONTENT_LANGUAGE, locale.getLanguage())
                    .entity(cuerpo)
                    .build();
        }
    }

    /** Errores de negocio y de validación. */
    public static class Negocio extends Base implements ExceptionMapper<ApiException> {
        public Negocio(Mensajes mensajes) {
            super(mensajes);
        }

        @Override
        public Response toResponse(ApiException e) {
            return construir(e.getStatus(), e.getMensaje(), e.getDetalles());
        }
    }

    /** JSON mal escrito o con tipos incorrectos (por ejemplo, texto en lugar de número). */
    public static class JsonInvalido extends Base implements ExceptionMapper<JsonProcessingException> {
        public JsonInvalido(Mensajes mensajes) {
            super(mensajes);
        }

        @Override
        public Response toResponse(JsonProcessingException e) {
            LOG.debug("JSON inválido: {}", e.getOriginalMessage());
            return construir(Response.Status.BAD_REQUEST, new MensajeClave("error.json.invalido"), List.of());
        }
    }

    /** Errores HTTP estándar: ruta inexistente, método no permitido, tipo de contenido incorrecto. */
    public static class Http extends Base implements ExceptionMapper<WebApplicationException> {
        public Http(Mensajes mensajes) {
            super(mensajes);
        }

        @Override
        public Response toResponse(WebApplicationException e) {
            if (e instanceof NotFoundException) {
                return construir(Response.Status.NOT_FOUND, new MensajeClave("error.recurso.noEncontrado"), List.of());
            }
            if (e instanceof NotAllowedException) {
                return construir(Response.Status.METHOD_NOT_ALLOWED, new MensajeClave("error.metodo.noPermitido"),
                        List.of());
            }
            if (e instanceof NotSupportedException) {
                return construir(Response.Status.UNSUPPORTED_MEDIA_TYPE, new MensajeClave("error.tipo.noSoportado"),
                        List.of());
            }
            if (e.getResponse() != null && e.getResponse().getStatus() == 400) {
                return construir(Response.Status.BAD_REQUEST, new MensajeClave("error.json.invalido"), List.of());
            }
            LOG.error("Error HTTP no controlado", e);
            return construir(Response.Status.INTERNAL_SERVER_ERROR, new MensajeClave("error.interno"), List.of());
        }
    }

    /** Cualquier otro error: se registra en el log y se responde sin exponer detalles internos. */
    public static class Inesperado extends Base implements ExceptionMapper<Exception> {
        public Inesperado(Mensajes mensajes) {
            super(mensajes);
        }

        @Override
        public Response toResponse(Exception e) {
            LOG.error("Error inesperado", e);
            return construir(Response.Status.INTERNAL_SERVER_ERROR, new MensajeClave("error.interno"), List.of());
        }
    }
}
