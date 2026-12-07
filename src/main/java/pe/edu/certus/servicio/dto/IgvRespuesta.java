package pe.edu.certus.servicio.dto;

import java.math.BigDecimal;

/**
 * Resultado del cálculo: subtotal, IGV y total, siempre con 2 decimales.
 */
public record IgvRespuesta(BigDecimal subtotal, BigDecimal igv, BigDecimal total) {
}
