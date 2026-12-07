# Servicio de ventas e IGV — Grupo 6 (CERTUS)

![CI/CD](https://github.com/D3x2LM/grupo6-servicio-ventas/actions/workflows/ci-cd.yml/badge.svg)

Aplicativo web con **API REST en Java** para calcular el IGV (18 %), registrar ventas y gestionar usuarios.
Incluye un **panel web** que consume la API, soporte de **idiomas (español e inglés)** y un pipeline de
**integración y entrega continua (CI/CD)** con GitHub Actions y despliegue en Render.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 17 (LTS) |
| Framework | Spring Boot 3.4.4 |
| Servicios REST | Jersey 3.1 (JAX-RS, paquetes `jakarta.*`) |
| Persistencia | Spring Data JPA + H2 (archivo) |
| Construcción | Maven (empaquetado WAR) |
| Pruebas y calidad | JUnit 5, TestRestTemplate, JaCoCo |
| CI/CD | GitHub Actions + Docker + Render |
| Frontend | HTML, CSS y JavaScript (sin librerías) |

## Ejecutar en local

```bash
mvn clean verify                               # compila, ejecuta pruebas y genera la cobertura
java -jar target/servicio-0.0.1-SNAPSHOT.war   # inicia el servicio
```

- Panel web: <http://localhost:8081/>
- API: <http://localhost:8081/api/info>
- Reporte de cobertura: `target/site/jacoco/index.html`

## Endpoints

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/info` | Estado, versión e idioma del servicio | 200 |
| GET | `/api/users` | Lista los usuarios | 200 |
| POST | `/api/users` | Registra un usuario | 201 / 400 |
| POST | `/api/igv` | Calcula subtotal, IGV y total de varios productos | 200 / 400 |
| POST | `/api/ventas` | Registra una venta | 201 / 400 |
| GET | `/api/ventas` | Lista las ventas | 200 |
| GET | `/api/ventas/{id}` | Obtiene una venta | 200 / 404 |

**Idioma de las respuestas:** cabecera `Accept-Language: en` o parámetro `?lang=en`. Por defecto, español.

Todas las respuestas de error tienen el mismo formato:

```json
{
  "status": 400,
  "error": "Solicitud incorrecta",
  "mensaje": "Los datos enviados no son válidos.",
  "detalles": ["El RUC debe tener 11 dígitos y empezar con 10, 15, 16, 17 o 20."],
  "ruta": "/ventas",
  "fecha": "2026-12-07T01:45:39.137Z"
}
```

## Estructura del código

```
src/main/java/pe/edu/certus/servicio/
├── ServicioApplication.java      Punto de entrada (Tomcat embebido o externo)
├── ServicioApiConfig.java        Registro de recursos, errores y CORS (ruta base /api)
├── recurso/                      Capa de presentación: endpoints REST (JAX-RS)
├── servicio/                     Capa de negocio: CalculadoraIgv, VentaService, UsuarioService, Validaciones
├── repositorio/                  Capa de datos: VentaRepository (Spring Data JPA)
├── modelo/                       Entidad Venta y modelo Persona
├── dto/                          Objetos de entrada y salida de la API
├── error/                        Excepciones y respuestas de error en JSON
├── i18n/                         Resolución del idioma y mensajes traducidos
└── config/                       Filtro CORS
src/main/resources/
├── application.properties        Configuración (puerto, base de datos, idiomas)
├── i18n/messages*.properties     Textos en español e inglés
└── static/                       Panel web (index.html, app.js, styles.css)
```

## Variables de entorno

| Variable | Uso | Valor por defecto |
|---|---|---|
| `PORT` | Puerto del servidor | `8081` |
| `DB_URL` | URL de la base de datos | `jdbc:h2:file:./data/ventasdb` |
| `CORS_ORIGINS` | Dominios que pueden consumir la API | `*` |
| `H2_CONSOLE` | Activa la consola H2 (solo en local) | `false` |
| `SHOW_SQL` | Muestra el SQL en la consola | `false` |

## CI/CD

El archivo `.github/workflows/ci-cd.yml` se ejecuta en cada *push* y *pull request*:

1. Compila con Maven y Java 17.
2. Ejecuta las pruebas unitarias y de integración.
3. Genera el reporte de cobertura (JaCoCo) y un resumen de calidad.
4. Publica el WAR y los reportes como artefactos.
5. En la rama `main`, despliega en Render y verifica que `/api/info` responda.

La configuración paso a paso está en `GUIA_EJECUCION.md`.
