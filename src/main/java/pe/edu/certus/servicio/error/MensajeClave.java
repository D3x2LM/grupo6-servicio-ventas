package pe.edu.certus.servicio.error;

/**
 * Clave de un mensaje de i18n y los valores que se insertan en él.
 */
public record MensajeClave(String clave, Object... argumentos) {
}
