package pe.edu.certus.servicio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica que la aplicación completa (Spring, Jersey, JPA e i18n) arranca sin errores.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:contexto;DB_CLOSE_DELAY=-1")
class ServicioApplicationTests {

    @Test
    @DisplayName("El contexto de Spring Boot se carga correctamente")
    void contextLoads() {
        // Si la configuración tuviera un error, Spring no podría iniciar y la prueba fallaría.
    }
}
