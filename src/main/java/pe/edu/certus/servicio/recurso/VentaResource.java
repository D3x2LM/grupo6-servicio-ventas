package pe.edu.certus.servicio.recurso;

import java.net.URI;
import java.util.List;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.certus.servicio.dto.VentaSolicitud;
import pe.edu.certus.servicio.modelo.Venta;
import pe.edu.certus.servicio.servicio.VentaService;

/**
 * Recurso REST de ventas.
 * <ul>
 *   <li>{@code POST /api/ventas} registra una venta (201 + cabecera Location).</li>
 *   <li>{@code GET  /api/ventas} lista las ventas, de la más reciente a la más antigua (200).</li>
 *   <li>{@code GET  /api/ventas/{id}} obtiene una venta (200) o responde 404 si no existe.</li>
 * </ul>
 */
@Component
@Path("/ventas")
@Produces(MediaType.APPLICATION_JSON)
public class VentaResource {

    private final VentaService servicio;

    public VentaResource(VentaService servicio) {
        this.servicio = servicio;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registrar(VentaSolicitud solicitud, @Context UriInfo uriInfo) {
        Venta guardada = servicio.registrar(solicitud);
        URI ubicacion = uriInfo.getAbsolutePathBuilder().path(String.valueOf(guardada.getId())).build();
        return Response.created(ubicacion).entity(guardada).build();
    }

    @GET
    public List<Venta> listar() {
        return servicio.listar();
    }

    @GET
    @Path("/{id: \\d+}")
    public Venta buscar(@PathParam("id") Long id) {
        return servicio.buscar(id);
    }
}
