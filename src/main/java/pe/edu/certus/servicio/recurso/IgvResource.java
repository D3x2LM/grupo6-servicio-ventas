package pe.edu.certus.servicio.recurso;

import org.springframework.stereotype.Component;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import pe.edu.certus.servicio.dto.IgvRespuesta;
import pe.edu.certus.servicio.dto.IgvSolicitud;
import pe.edu.certus.servicio.servicio.CalculadoraIgv;

/**
 * Recurso REST de cálculo del IGV (18 %).
 * <ul>
 *   <li>{@code POST /api/igv} recibe una lista de productos y devuelve subtotal, IGV y total (200).</li>
 * </ul>
 * La lógica está en {@link CalculadoraIgv}; este recurso solo recibe y responde.
 */
@Component
@Path("/igv")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class IgvResource {

    private final CalculadoraIgv calculadora;

    public IgvResource(CalculadoraIgv calculadora) {
        this.calculadora = calculadora;
    }

    @POST
    public IgvRespuesta calcular(IgvSolicitud solicitud) {
        return calculadora.calcular(solicitud);
    }
}
