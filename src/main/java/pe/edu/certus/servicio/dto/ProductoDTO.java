package pe.edu.certus.servicio.dto;

import java.math.BigDecimal;

/**
 * Producto de una solicitud de cálculo de IGV.
 */
public record ProductoDTO(String nombreProducto, Integer cantidad, BigDecimal precio) {
}
