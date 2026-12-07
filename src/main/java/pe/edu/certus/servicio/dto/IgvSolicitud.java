package pe.edu.certus.servicio.dto;

import java.util.List;

/**
 * Cuerpo de la solicitud {@code POST /api/igv}.
 */
public record IgvSolicitud(List<ProductoDTO> productos) {
}
