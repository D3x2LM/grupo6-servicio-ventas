package pe.edu.certus.servicio.servicio;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Reglas de validación reutilizables.
 */
public final class Validaciones {

    /** RUC peruano: 11 dígitos; empieza con 10 (persona natural), 15, 16, 17 o 20 (empresa). */
    private static final Pattern RUC = Pattern.compile("^(10|15|16|17|20)\\d{9}$");

    private Validaciones() {
    }

    public static boolean textoInvalido(String texto, int maximo) {
        return texto == null || texto.isBlank() || texto.trim().length() > maximo;
    }

    public static boolean precioInvalido(BigDecimal precio, BigDecimal maximo) {
        return precio == null || precio.signum() < 0 || precio.compareTo(maximo) > 0;
    }

    public static boolean rucValido(String ruc) {
        return ruc != null && RUC.matcher(ruc.trim()).matches();
    }
}
