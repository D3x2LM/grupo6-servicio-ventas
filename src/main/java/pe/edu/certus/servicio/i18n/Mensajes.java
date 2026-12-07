package pe.edu.certus.servicio.i18n;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

/**
 * Obtiene los textos traducidos desde {@code i18n/messages*.properties}.
 */
@Component
public class Mensajes {

    private final MessageSource messageSource;

    public Mensajes(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String texto(String clave, Locale locale, Object... argumentos) {
        return messageSource.getMessage(clave, argumentos, clave, locale);
    }
}
