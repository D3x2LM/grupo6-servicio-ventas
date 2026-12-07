package pe.edu.certus.servicio.i18n;

import java.util.List;
import java.util.Locale;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.UriInfo;

/**
 * Determina el idioma de la respuesta (i18n).
 *
 * <p>Orden de prioridad:</p>
 * <ol>
 *   <li>Parámetro de consulta {@code ?lang=en} o {@code ?lang=es}.</li>
 *   <li>Cabecera HTTP {@code Accept-Language} enviada por el cliente.</li>
 *   <li>Español como idioma por defecto.</li>
 * </ol>
 */
public final class Idioma {

    public static final Locale POR_DEFECTO = Locale.forLanguageTag("es");
    private static final List<String> SOPORTADOS = List.of("es", "en");

    private Idioma() {
    }

    public static Locale resolver(HttpHeaders headers, UriInfo uriInfo) {
        if (uriInfo != null) {
            String lang = uriInfo.getQueryParameters().getFirst("lang");
            Locale desdeParametro = soportado(lang);
            if (desdeParametro != null) {
                return desdeParametro;
            }
        }
        if (headers != null) {
            for (Locale locale : headers.getAcceptableLanguages()) {
                Locale aceptado = soportado(locale.getLanguage());
                if (aceptado != null) {
                    return aceptado;
                }
            }
        }
        return POR_DEFECTO;
    }

    private static Locale soportado(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String idioma = codigo.trim().toLowerCase(Locale.ROOT);
        if (idioma.length() > 2) {
            idioma = idioma.substring(0, 2);
        }
        return SOPORTADOS.contains(idioma) ? Locale.forLanguageTag(idioma) : null;
    }
}
