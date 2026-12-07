package pe.edu.certus.servicio.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.certus.servicio.dto.IgvRespuesta;
import pe.edu.certus.servicio.dto.IgvSolicitud;
import pe.edu.certus.servicio.dto.ProductoDTO;
import pe.edu.certus.servicio.error.ApiException;

/**
 * Pruebas unitarias de la regla de negocio del IGV (no necesitan levantar el servidor).
 */
class CalculadoraIgvTest {

    private final CalculadoraIgv calculadora = new CalculadoraIgv(new BigDecimal("0.18"));

    private static ProductoDTO producto(String nombre, Integer cantidad, String precio) {
        return new ProductoDTO(nombre, cantidad, precio == null ? null : new BigDecimal(precio));
    }

    @Test
    @DisplayName("Calcula subtotal, IGV y total de varios productos")
    void calculaVariosProductos() {
        IgvRespuesta r = calculadora.calcular(new IgvSolicitud(List.of(
                producto("Teclado", 2, "50.00"),
                producto("Mouse", 3, "30.00"))));

        assertEquals(new BigDecimal("190.00"), r.subtotal());
        assertEquals(new BigDecimal("34.20"), r.igv());
        assertEquals(new BigDecimal("224.20"), r.total());
    }

    @Test
    @DisplayName("Redondea los montos a 2 decimales")
    void redondeaADosDecimales() {
        IgvRespuesta r = calculadora.calcular(new IgvSolicitud(List.of(producto("Cable", 3, "19.99"))));

        assertEquals(new BigDecimal("59.97"), r.subtotal());
        assertEquals(new BigDecimal("10.79"), r.igv());
        assertEquals(new BigDecimal("70.76"), r.total());
    }

    @Test
    @DisplayName("Calcula los montos de un solo producto (registro de ventas)")
    void calculaUnProducto() {
        IgvRespuesta r = calculadora.calcular(new BigDecimal("2500.00"), 2);

        assertEquals(new BigDecimal("5000.00"), r.subtotal());
        assertEquals(new BigDecimal("900.00"), r.igv());
        assertEquals(new BigDecimal("5900.00"), r.total());
    }

    @Test
    @DisplayName("Rechaza una lista de productos vacía")
    void rechazaListaVacia() {
        ApiException e = assertThrows(ApiException.class,
                () -> calculadora.calcular(new IgvSolicitud(List.of())));

        assertEquals(400, e.getStatus().getStatusCode());
        assertEquals("error.igv.sinProductos", e.getMensaje().clave());
    }

    @Test
    @DisplayName("Informa todos los errores de un producto inválido")
    void informaTodosLosErrores() {
        ApiException e = assertThrows(ApiException.class,
                () -> calculadora.calcular(new IgvSolicitud(List.of(producto("", 0, "-1")))));

        assertEquals(400, e.getStatus().getStatusCode());
        assertEquals(3, e.getDetalles().size());
    }
}
