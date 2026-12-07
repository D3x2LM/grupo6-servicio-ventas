package pe.edu.certus.servicio.recurso;

import java.util.List;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.certus.servicio.modelo.Persona;
import pe.edu.certus.servicio.servicio.UsuarioService;

/**
 * Recurso REST de usuarios.
 * <ul>
 *   <li>{@code GET  /api/users} lista los usuarios (200).</li>
 *   <li>{@code POST /api/users} registra un usuario (201) o devuelve los errores de validación (400).</li>
 * </ul>
 */
@Component
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    private final UsuarioService servicio;

    public UserResource(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GET
    public List<Persona> listar() {
        return servicio.listar();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registrar(Persona persona) {
        return Response.status(Response.Status.CREATED).entity(servicio.registrar(persona)).build();
    }
}
