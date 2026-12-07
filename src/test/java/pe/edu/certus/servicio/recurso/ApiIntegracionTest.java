package pe.edu.certus.servicio.recurso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Pruebas de integración: levantan el servicio completo en un puerto aleatorio
 * y lo consumen por HTTP, igual que lo haría Postman u otra aplicación.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:integracion;DB_CLOSE_DELAY=-1")
class ApiIntegracionTest {

    @Autowired
    private TestRestTemplate http;

    private ResponseEntity<JsonNode> enviar(HttpMethod metodo, String ruta, String json, String idioma) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (idioma != null) {
            headers.set(HttpHeaders.ACCEPT_LANGUAGE, idioma);
        }
        return http.exchange(ruta, metodo, new HttpEntity<>(json, headers), JsonNode.class);
    }

    @Test
    @DisplayName("GET /api/info responde en español por defecto y en inglés con ?lang=en")
    void infoEnDosIdiomas() {
        ResponseEntity<JsonNode> es = http.getForEntity("/api/info", JsonNode.class);
        ResponseEntity<JsonNode> en = http.getForEntity("/api/info?lang=en", JsonNode.class);

        assertEquals(200, es.getStatusCode().value());
        assertEquals("UP", es.getBody().get("estado").asText());
        assertEquals("Español", es.getBody().get("idioma").asText());
        assertEquals("English", en.getBody().get("idioma").asText());
    }

    @Test
    @DisplayName("POST /api/ventas registra la venta con 201, Location y montos con 2 decimales")
    void registraYConsultaVenta() {
        String json = "{\"nombreCliente\":\"Juan Perez\",\"rucCliente\":\"20123456789\","
                + "\"nombreProducto\":\"Laptop\",\"cantidad\":2,\"precio\":2500.00}";

        ResponseEntity<JsonNode> creada = enviar(HttpMethod.POST, "/api/ventas", json, null);

        assertEquals(201, creada.getStatusCode().value());
        assertNotNull(creada.getHeaders().getLocation());
        assertEquals(0, new BigDecimal("900.00").compareTo(creada.getBody().get("igv").decimalValue()));
        assertEquals(0, new BigDecimal("5900.00").compareTo(creada.getBody().get("total").decimalValue()));

        long id = creada.getBody().get("id").asLong();
        ResponseEntity<JsonNode> consultada = http.getForEntity("/api/ventas/" + id, JsonNode.class);
        assertEquals(200, consultada.getStatusCode().value());
        assertEquals("Juan Perez", consultada.getBody().get("nombreCliente").asText());
    }

    @Test
    @DisplayName("POST /api/ventas rechaza un RUC inválido con 400 y el detalle del error")
    void rechazaRucInvalido() {
        String json = "{\"nombreCliente\":\"Juan\",\"rucCliente\":\"123\","
                + "\"nombreProducto\":\"Laptop\",\"cantidad\":1,\"precio\":10}";

        ResponseEntity<JsonNode> r = enviar(HttpMethod.POST, "/api/ventas", json, "es");

        assertEquals(400, r.getStatusCode().value());
        assertEquals(1, r.getBody().get("detalles").size());
        assertTrue(r.getBody().get("detalles").get(0).asText().contains("RUC"));
    }

    @Test
    @DisplayName("Los errores se traducen según la cabecera Accept-Language")
    void erroresTraducidos() {
        ResponseEntity<JsonNode> r = enviar(HttpMethod.POST, "/api/users", "{\"nombre\":\"\",\"edad\":-5}", "en");

        assertEquals(400, r.getStatusCode().value());
        assertEquals("Bad request", r.getBody().get("error").asText());
        assertEquals(3, r.getBody().get("detalles").size());
    }

    @Test
    @DisplayName("GET /api/ventas/{id} inexistente responde 404 en formato JSON")
    void ventaInexistente() {
        ResponseEntity<JsonNode> r = http.getForEntity("/api/ventas/999999", JsonNode.class);

        assertEquals(404, r.getStatusCode().value());
        assertEquals(404, r.getBody().get("status").asInt());
    }

    @Test
    @DisplayName("Un JSON mal escrito responde 400 con un mensaje claro")
    void jsonInvalido() {
        ResponseEntity<JsonNode> r = enviar(HttpMethod.POST, "/api/igv", "{\"productos\": [", "es");

        assertEquals(400, r.getStatusCode().value());
        assertEquals("El JSON enviado no tiene un formato válido.", r.getBody().get("mensaje").asText());
    }

    @Test
    @DisplayName("POST /api/igv calcula los montos y los devuelve con 2 decimales")
    void calculaIgv() {
        String json = "{\"productos\":[{\"nombreProducto\":\"Teclado\",\"cantidad\":2,\"precio\":50.00},"
                + "{\"nombreProducto\":\"Mouse\",\"cantidad\":3,\"precio\":30.00}]}";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> r = http.exchange("/api/igv", HttpMethod.POST, new HttpEntity<>(json, headers),
                String.class);

        assertEquals(200, r.getStatusCode().value());
        assertEquals("{\"subtotal\":190.00,\"igv\":34.20,\"total\":224.20}", r.getBody());
    }
}
