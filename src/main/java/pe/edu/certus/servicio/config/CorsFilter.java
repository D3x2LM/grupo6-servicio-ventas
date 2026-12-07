package pe.edu.certus.servicio.config;

import java.util.Arrays;
import java.util.List;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MultivaluedMap;

/**
 * Permite que otras aplicaciones web (de otros dominios) consuman la API desde el navegador.
 * Los orígenes permitidos se configuran con la propiedad {@code app.cors.allowed-origins}.
 */
public class CorsFilter implements ContainerResponseFilter {

    private final List<String> origenesPermitidos;

    public CorsFilter(String origenesPermitidos) {
        this.origenesPermitidos = Arrays.stream(origenesPermitidos.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toList();
    }

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        String origen = request.getHeaderString("Origin");
        if (origen == null) {
            return;
        }
        boolean todos = origenesPermitidos.contains("*");
        if (!todos && !origenesPermitidos.contains(origen)) {
            return;
        }
        MultivaluedMap<String, Object> headers = response.getHeaders();
        headers.putSingle("Access-Control-Allow-Origin", todos ? "*" : origen);
        headers.putSingle("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.putSingle("Access-Control-Allow-Headers", "Content-Type, Accept-Language");
        headers.putSingle("Access-Control-Expose-Headers", "Content-Language, Location");
        headers.putSingle("Vary", "Origin");
    }
}
