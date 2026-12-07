package pe.edu.certus.servicio.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.certus.servicio.modelo.Venta;

/**
 * Repositorio JPA para la entidad {@link Venta}.
 *
 * <p>Buena práctica: Se anota con {@link Repository} para claridad semántica
 * y mejor integración con el contexto de Spring.</p>
 */
@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
}
