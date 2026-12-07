package pe.edu.certus.servicio.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.edu.certus.servicio.dto.IgvRespuesta;
import pe.edu.certus.servicio.dto.IgvSolicitud;
import pe.edu.certus.servicio.dto.ProductoDTO;
import pe.edu.certus.servicio.error.ApiException;
import pe.edu.certus.servicio.error.MensajeClave;

/**
 * Componente reutilizable que calcula el subtotal, el IGV y el total.
 *
 * <p>Lo usan {@code IgvResource} (cálculo rápido) y {@code VentaService} (registro de ventas),
 * así la regla del IGV está escrita en un solo lugar.</p>
 */
@Service
public class CalculadoraIgv {

    public static final int MAX_PRODUCTOS = 100;
    public static final int MAX_NOMBRE = 100;
    public static final int MAX_CANTIDAD = 10_000;
    public static final BigDecimal MAX_PRECIO = new BigDecimal("1000000");

    private final BigDecimal tasa;

    public CalculadoraIgv(@Value("${app.igv.tasa:0.18}") BigDecimal tasa) {
        this.tasa = tasa;
    }

    public BigDecimal getTasa() {
        return tasa;
    }

    /** Calcula los montos de un solo producto (usado al registrar una venta). */
    public IgvRespuesta calcular(BigDecimal precio, int cantidad) {
        BigDecimal subtotal = redondear(precio.multiply(BigDecimal.valueOf(cantidad)));
        return desdeSubtotal(subtotal);
    }

    /** Valida la lista de productos y calcula los montos totales. */
    public IgvRespuesta calcular(IgvSolicitud solicitud) {
        if (solicitud == null || solicitud.productos() == null || solicitud.productos().isEmpty()
                || solicitud.productos().size() > MAX_PRODUCTOS) {
            throw new ApiException(jakarta.ws.rs.core.Response.Status.BAD_REQUEST, "error.igv.sinProductos",
                    MAX_PRODUCTOS);
        }

        List<MensajeClave> errores = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int numero = 1;
        for (ProductoDTO p : solicitud.productos()) {
            if (p == null || Validaciones.textoInvalido(p.nombreProducto(), MAX_NOMBRE)) {
                errores.add(new MensajeClave("error.producto.nombre", numero, MAX_NOMBRE));
            }
            if (p == null || p.cantidad() == null || p.cantidad() < 1 || p.cantidad() > MAX_CANTIDAD) {
                errores.add(new MensajeClave("error.producto.cantidad", numero, MAX_CANTIDAD));
            }
            if (p == null || Validaciones.precioInvalido(p.precio(), MAX_PRECIO)) {
                errores.add(new MensajeClave("error.producto.precio", numero, MAX_PRECIO));
            }
            if (errores.isEmpty()) {
                subtotal = subtotal.add(p.precio().multiply(BigDecimal.valueOf(p.cantidad())));
            }
            numero++;
        }
        if (!errores.isEmpty()) {
            throw ApiException.validacion(errores);
        }
        return desdeSubtotal(redondear(subtotal));
    }

    private IgvRespuesta desdeSubtotal(BigDecimal subtotal) {
        BigDecimal igv = redondear(subtotal.multiply(tasa));
        return new IgvRespuesta(subtotal, igv, subtotal.add(igv));
    }

    private static BigDecimal redondear(BigDecimal monto) {
        return monto.setScale(2, RoundingMode.HALF_UP);
    }
}
