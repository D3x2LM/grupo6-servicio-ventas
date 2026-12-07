# Guía de ejecución y despliegue — Grupo 6

## 1. Requisitos

| Herramienta | Versión | Comprobar |
|---|---|---|
| Java (JDK) | 17 o superior | `java -version` |
| Maven | 3.9 o superior | `mvn -version` |
| Git | Cualquiera reciente | `git --version` |
| Cuenta de GitHub | — | Para el repositorio y el pipeline |
| Cuenta de Render | Plan gratuito | Para el despliegue web |

## 2. Ejecutar en la computadora

```bash
cd servicio
mvn clean verify
java -jar target/servicio-0.0.1-SNAPSHOT.war
```

Abre <http://localhost:8081/> para usar el panel web, o <http://localhost:8081/api/info> para ver la API.

Para usar la consola de la base de datos (solo en local):

```powershell
$env:H2_CONSOLE="true"; java -jar target/servicio-0.0.1-SNAPSHOT.war
```

Después entra a <http://localhost:8081/h2-console> con la URL JDBC `jdbc:h2:file:./data/ventasdb` y el usuario `sa`.

## 3. Probar con Postman

1. En Postman, elige **Import** y selecciona `postman/Grupo6_Servicio_Ventas.postman_collection.json`.
2. Ejecuta la colección completa con **Run collection**: cada solicitud trae pruebas automáticas.
3. Para probar el servicio publicado, cambia la variable `baseUrl` por `https://TU-SERVICIO.onrender.com/api`.

## 4. Subir el proyecto a un único repositorio (GitHub)

La carpeta `servicio` debe ser la raíz del repositorio (donde está `pom.xml`).

```bash
cd servicio
git init
git add .
git commit -m "Servicio de ventas e IGV con i18n y CI/CD - Grupo 6"
git branch -M main
git remote add origin https://github.com/USUARIO/grupo6-servicio-ventas.git
git push -u origin main
```

Cada integrante trabaja en una rama propia y la integra con un *pull request*. El pipeline prueba cada *pull request* antes de unirlo a `main`.

## 5. Desplegar en la web (Render)

1. Entra a <https://render.com> e inicia sesión con GitHub.
2. Elige **New → Web Service** y selecciona el repositorio.
3. Configura:
   - **Language/Runtime:** Docker (Render detecta el `Dockerfile`).
   - **Instance type:** Free.
   - **Auto-Deploy:** Off. Así, el despliegue lo controla el pipeline solo cuando las pruebas pasan.
4. Crea el servicio y espera a que termine el primer despliegue. Render asigna una dirección como `https://grupo6-servicio.onrender.com`.
5. En Render, ve a **Settings → Deploy Hook** y copia la URL.
6. En GitHub, ve a **Settings → Secrets and variables → Actions**:
   - En **Secrets**, crea `RENDER_DEPLOY_HOOK_URL` con la URL del paso 5.
   - En **Variables**, crea `APP_URL` con la dirección del servicio (sin `/` al final).

Desde ese momento, cada *push* a `main` ejecuta el flujo completo: compilar → probar → medir la cobertura → desplegar → verificar.

> El plan gratuito de Render apaga el servicio tras unos minutos sin uso; la primera visita puede tardar cerca de un minuto. La base H2 se reinicia en cada despliegue, lo cual es aceptable para la demostración.

## 6. Evidencias que deben capturar para el informe

1. La pestaña **Actions** de GitHub con la ejecución en verde.
2. El **resumen** de esa ejecución, con el número de pruebas y la cobertura.
3. El panel web abierto en la dirección de Render, en español y en inglés.
4. La colección de Postman ejecutada con todas las pruebas en verde.

## 7. Solución de problemas

| Problema | Solución |
|---|---|
| Puerto 8081 ocupado | Inicia con otro puerto: `java -jar target/servicio-0.0.1-SNAPSHOT.war --server.port=8082` |
| Error al iniciar con una base de datos antigua | Borra la carpeta `data/` y vuelve a iniciar |
| El pipeline no despliega | Revisa que existan el secreto `RENDER_DEPLOY_HOOK_URL` y la variable `APP_URL` |
| La API responde 415 | Envía la cabecera `Content-Type: application/json` |
