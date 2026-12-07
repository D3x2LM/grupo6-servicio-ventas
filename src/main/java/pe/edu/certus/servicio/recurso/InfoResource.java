package pe.edu.certus.servicio.recurso;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.certus.servicio.i18n.Idioma;
import pe.edu.certus.servicio.i18n.Mensajes;
import pe.edu.certus.servicio.servicio.CalculadoraIgv;

/**
 * {@code GET /api/info}: estado del servicio, versión, idioma y endpoints disponibles.
 *
 * <p>Sirve para comprobar que el despliegue funciona (lo usa el pipeline de CI/CD)
 * y para mostrar el soporte de idiomas: prueba con {@code ?lang=en}.</p>
 */
@Component
@Path("/info")
@Produces(MediaType.APPLICATION_JSON)
public class InfoResource {

    private final Mensajes mensajes;
    private final CalculadoraIgv calculadora;
    private final String version;

    public InfoResource(Mensajes mensajes, CalculadoraIgv calculadora,
            @Value("${app.version:1.0.0}") String version) {
        this.mensajes = mensajes;
        this.calculadora = calculadora;
        this.version = version;
    }

    @GET
    public Response info(@Context HttpHeaders headers, @Context UriInfo uriInfo) {
        Locale locale = Idioma.resolver(headers, uriInfo);
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("servicio", "servicio-ventas-igv");
        cuerpo.put("version", version);
        cuerpo.put("estado", "UP");
        cuerpo.put("mensaje", mensajes.texto("info.bienvenida", locale));
        cuerpo.put("idioma", mensajes.texto("info.idioma", locale));
        cuerpo.put("idiomasDisponibles", List.of("es", "en"));
        cuerpo.put("tasaIgv", calculadora.getTasa());
        cuerpo.put("endpoints", List.of(
                "GET /api/info", "GET /api/users", "POST /api/users", "POST /api/igv",
                "GET /api/ventas", "GET /api/ventas/{id}", "POST /api/ventas"));
        return Response.ok(cuerpo).header(HttpHeaders.CONTENT_LANGUAGE, locale.getLanguage()).build();
    }
}
