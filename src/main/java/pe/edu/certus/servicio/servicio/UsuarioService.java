package pe.edu.certus.servicio.servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;
import jakarta.ws.rs.core.Response;
import pe.edu.certus.servicio.error.ApiException;
import pe.edu.certus.servicio.error.MensajeClave;
import pe.edu.certus.servicio.modelo.Persona;

/**
 * Gestión de usuarios en memoria (se reinicia al apagar el servicio).
 *
 * <p>{@link CopyOnWriteArrayList} permite atender varias solicitudes a la vez sin errores de concurrencia.</p>
 */
@Service
public class UsuarioService {

    public static final int MAX_TEXTO = 60;
    public static final int EDAD_MINIMA = 0;
    public static final int EDAD_MAXIMA = 120;

    private final List<Persona> usuarios = new CopyOnWriteArrayList<>();

    public UsuarioService() {
        usuarios.add(new Persona("Edwin", "Barrientos", 42));
        usuarios.add(new Persona("Ignacio", "Liszt", 32));
    }

    public List<Persona> listar() {
        return List.copyOf(usuarios);
    }

    public Persona registrar(Persona persona) {
        if (persona == null) {
            throw new ApiException(Response.Status.BAD_REQUEST, "error.solicitud.vacia");
        }
        List<MensajeClave> errores = new ArrayList<>();
        if (Validaciones.textoInvalido(persona.nombre(), MAX_TEXTO)) {
            errores.add(new MensajeClave("error.usuario.nombre", MAX_TEXTO));
        }
        if (Validaciones.textoInvalido(persona.apellido(), MAX_TEXTO)) {
            errores.add(new MensajeClave("error.usuario.apellido", MAX_TEXTO));
        }
        if (persona.edad() == null || persona.edad() < EDAD_MINIMA || persona.edad() > EDAD_MAXIMA) {
            errores.add(new MensajeClave("error.usuario.edad", EDAD_MINIMA, EDAD_MAXIMA));
        }
        if (!errores.isEmpty()) {
            throw ApiException.validacion(errores);
        }
        Persona limpia = new Persona(persona.nombre().trim(), persona.apellido().trim(), persona.edad());
        usuarios.add(limpia);
        return limpia;
    }
}
