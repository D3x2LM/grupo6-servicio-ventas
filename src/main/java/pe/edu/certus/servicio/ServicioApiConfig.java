package pe.edu.certus.servicio;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.ApplicationPath;
import pe.edu.certus.servicio.config.CorsFilter;
import pe.edu.certus.servicio.error.Mapeadores;
import pe.edu.certus.servicio.i18n.Mensajes;
import pe.edu.certus.servicio.recurso.IgvResource;
import pe.edu.certus.servicio.recurso.InfoResource;
import pe.edu.certus.servicio.recurso.UserResource;
import pe.edu.certus.servicio.recurso.VentaResource;

/**
 * Configuración de Jersey (JAX-RS). Todos los endpoints quedan bajo la ruta base {@code /api}.
 *
 * <p>Registra en un solo lugar los recursos REST, el manejo de errores y el filtro CORS.</p>
 */
@Component
@ApplicationPath("/api")
public final class ServicioApiConfig extends ResourceConfig {

    public ServicioApiConfig(Mensajes mensajes,
            @Value("${app.cors.allowed-origins:*}") String origenesCors) {
        // Recursos REST
        register(InfoResource.class);
        register(UserResource.class);
        register(IgvResource.class);
        register(VentaResource.class);

        // JSON con Jackson, sin los mensajes de error técnicos (en inglés) que trae Jersey por defecto
        register(JacksonFeature.withoutExceptionMappers());

        // Manejo de errores en JSON y traducido (i18n)
        register(new Mapeadores.Negocio(mensajes));
        register(new Mapeadores.JsonInvalido(mensajes));
        register(new Mapeadores.Http(mensajes));
        register(new Mapeadores.Inesperado(mensajes));

        // Permite que otras aplicaciones web consuman la API
        register(new CorsFilter(origenesCors));
    }
}
