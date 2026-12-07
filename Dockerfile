# Imagen del servicio para desplegar en Render (o cualquier plataforma con Docker)

# Etapa 1: compilar el WAR con Maven
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# Las pruebas ya se ejecutan en GitHub Actions antes de desplegar
RUN mvn -B package -DskipTests

# Etapa 2: imagen liviana solo con Java para ejecutar
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 1001 servicio && mkdir -p /app/data && chown servicio /app/data
COPY --from=compilacion /app/target/servicio-0.0.1-SNAPSHOT.war app.war
USER servicio
ENV PORT=8081
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.war"]
