package pe.edu.certus.servicio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Punto de entrada del servicio.
 *
 * <p>Se puede ejecutar de dos formas:</p>
 * <ul>
 *   <li>Con Tomcat embebido: {@code java -jar servicio-0.0.1-SNAPSHOT.war}.</li>
 *   <li>Copiando el WAR a un servidor Tomcat externo (gracias a {@link SpringBootServletInitializer}).</li>
 * </ul>
 */
@SpringBootApplication
public class ServicioApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(ServicioApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(ServicioApplication.class);
    }
}
