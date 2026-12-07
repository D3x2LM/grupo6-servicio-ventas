package pe.edu.certus.servicio.servicio;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.ws.rs.core.Response;
import pe.edu.certus.servicio.dto.IgvRespuesta;
import pe.edu.certus.servicio.dto.VentaSolicitud;
import pe.edu.certus.servicio.error.ApiException;
import pe.edu.certus.servicio.error.MensajeClave;
import pe.edu.certus.servicio.modelo.Venta;
import pe.edu.certus.servicio.repositorio.VentaRepository;

/**
 * Reglas de negocio de las ventas: valida los datos, calcula los montos con
 * {@link CalculadoraIgv} y guarda la venta con {@link VentaRepository}.
 */
@Service
public class VentaService {

    private static final Logger LOG = LoggerFactory.getLogger(VentaService.class);

    private final VentaRepository repositorio;
    private final CalculadoraIgv calculadora;

    public VentaService(VentaRepository repositorio, CalculadoraIgv calculadora) {
        this.repositorio = repositorio;
        this.calculadora = calculadora;
    }

    @Transactional
    public Venta registrar(VentaSolicitud solicitud) {
        if (solicitud == null) {
            throw new ApiException(Response.Status.BAD_REQUEST, "error.solicitud.vacia");
        }
        validar(solicitud);

        IgvRespuesta montos = calculadora.calcular(solicitud.precio(), solicitud.cantidad());

        Venta venta = new Venta();
        venta.setNombreCliente(solicitud.nombreCliente().trim());
        venta.setRucCliente(solicitud.rucCliente().trim());
        venta.setNombreProducto(solicitud.nombreProducto().trim());
        venta.setCantidad(solicitud.cantidad());
        venta.setPrecio(solicitud.precio().setScale(2, java.math.RoundingMode.HALF_UP));
        venta.setSubtotal(montos.subtotal());
        venta.setIgv(montos.igv());
        venta.setTotal(montos.total());

        Venta guardada = repositorio.save(venta);
        LOG.info("Venta registrada: id={}, ruc={}, total={}", guardada.getId(), guardada.getRucCliente(),
                guardada.getTotal());
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Venta> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Venta buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ApiException(Response.Status.NOT_FOUND, "error.venta.noEncontrada", id));
    }

    private void validar(VentaSolicitud s) {
        List<MensajeClave> errores = new ArrayList<>();
        if (Validaciones.textoInvalido(s.nombreCliente(), CalculadoraIgv.MAX_NOMBRE)) {
            errores.add(new MensajeClave("error.venta.cliente", CalculadoraIgv.MAX_NOMBRE));
        }
        if (!Validaciones.rucValido(s.rucCliente())) {
            errores.add(new MensajeClave("error.venta.ruc"));
        }
        if (Validaciones.textoInvalido(s.nombreProducto(), CalculadoraIgv.MAX_NOMBRE)) {
            errores.add(new MensajeClave("error.venta.producto", CalculadoraIgv.MAX_NOMBRE));
        }
        if (s.cantidad() == null || s.cantidad() < 1 || s.cantidad() > CalculadoraIgv.MAX_CANTIDAD) {
            errores.add(new MensajeClave("error.venta.cantidad", CalculadoraIgv.MAX_CANTIDAD));
        }
        if (Validaciones.precioInvalido(s.precio(), CalculadoraIgv.MAX_PRECIO)) {
            errores.add(new MensajeClave("error.venta.precio", CalculadoraIgv.MAX_PRECIO));
        }
        if (!errores.isEmpty()) {
            throw ApiException.validacion(errores);
        }
    }
}
