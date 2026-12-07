package pe.edu.certus.servicio.servicio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de las reglas de validación.
 */
class ValidacionesTest {

    @Test
    @DisplayName("Acepta RUC de empresa y de persona natural")
    void aceptaRucValidos() {
        assertTrue(Validaciones.rucValido("20123456789"));
        assertTrue(Validaciones.rucValido("10456789012"));
        assertTrue(Validaciones.rucValido(" 20601234567 "));
    }

    @Test
    @DisplayName("Rechaza RUC con longitud, prefijo o caracteres incorrectos")
    void rechazaRucInvalidos() {
        assertFalse(Validaciones.rucValido(null));
        assertFalse(Validaciones.rucValido("123"));
        assertFalse(Validaciones.rucValido("30123456789"));
        assertFalse(Validaciones.rucValido("2012345678A"));
        assertFalse(Validaciones.rucValido("201234567890"));
    }

    @Test
    @DisplayName("Detecta textos vacíos o demasiado largos")
    void validaTextos() {
        assertTrue(Validaciones.textoInvalido(null, 10));
        assertTrue(Validaciones.textoInvalido("   ", 10));
        assertTrue(Validaciones.textoInvalido("abcdefghijk", 10));
        assertFalse(Validaciones.textoInvalido("Laptop", 10));
    }

    @Test
    @DisplayName("Detecta precios negativos o fuera del límite")
    void validaPrecios() {
        BigDecimal maximo = new BigDecimal("1000");
        assertTrue(Validaciones.precioInvalido(null, maximo));
        assertTrue(Validaciones.precioInvalido(new BigDecimal("-0.01"), maximo));
        assertTrue(Validaciones.precioInvalido(new BigDecimal("1000.01"), maximo));
        assertFalse(Validaciones.precioInvalido(BigDecimal.ZERO, maximo));
        assertFalse(Validaciones.precioInvalido(new BigDecimal("999.99"), maximo));
    }
}
