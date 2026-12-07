package pe.edu.certus.servicio.dto;

import java.math.BigDecimal;

/**
 * Cuerpo de la solicitud {@code POST /api/ventas}.
 *
 * <p>El cliente solo envía estos datos; el id, los montos y la fecha los calcula el servidor.</p>
 */
public record VentaSolicitud(String nombreCliente, String rucCliente, String nombreProducto, Integer cantidad,
        BigDecimal precio) {
}
