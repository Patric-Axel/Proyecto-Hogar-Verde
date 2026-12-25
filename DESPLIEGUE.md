# Guía de despliegue — Hogar Verde (Angular + Spring Boot + MySQL) en Vercel y Railway

Guía paso a paso para publicar el proyecto con:

- **Frontend Angular** → Vercel (sitio estático, gratis)
- **Backend Spring Boot (Java 21)** → Railway
- **Base de datos MySQL** → Railway

> Precios y condiciones verificados en diciembre de 2026. Revisa siempre las páginas oficiales antes de contratar.

---

## 1. Arquitectura

```
Navegador
   │  https://tu-app.vercel.app
   ▼
Vercel (Angular estático + rewrites)
   │  /api/*  y  /img/*  →  proxy transparente
   ▼
Railway · Backend Spring Boot (container, puerto 8080)
   │  red privada de Railway
   ▼
Railway · MySQL (bd_venta_plantas)
```

### Por qué se hace así (decisiones importantes del proyecto)

1. **El frontend usa rutas relativas**: `API_BASE_URL = '/api/v1'` e `IMAGE_BASE_URL = '/img'` (`ProyectoLP2-frontend/src/app/core/config/api.config.ts`). Con los **rewrites** de Vercel el navegador cree que todo es el mismo dominio y no hay que cambiar código del frontend.
2. **La autenticación es por sesión HTTP** (`JSESSIONID` con `HttpSession`), no por JWT. Si el frontend llamara directamente a Railway desde otro dominio, el navegador no enviaría la cookie (SameSite / bloqueo de cookies de terceros) y el login fallaría. Con los rewrites, la cookie se guarda en el dominio de Vercel y todo funciona.
3. **La BD está en modo `validate`**: `spring.jpa.hibernate.ddl-auto=validate`. El backend **no crea tablas**; hay que importar `ProyectoLP2-backend/script_bd.txt` antes de arrancarlo.
4. **Imágenes y reportes Jasper** están empaquetados dentro del jar (`src/main/resources/static/img` y `src/main/resources/reportes/*.jasper`), así que funcionan en Railway sin configuración extra. Las imágenes se sirven bajo `/img`, que también necesita rewrite en Vercel.
5. **Spring Boot no se puede desplegar tal cual en Vercel** (Vercel es para frontend/serverless; el backend necesita proceso persistente y sesiones en memoria). Por eso backend y MySQL van en Railway.

---

## 2. Requisitos previos

- Cuenta de **GitHub** con el repositorio subido (`Proyecto Hogar Verde`).
- Cuenta de **Vercel** (plan Hobby, gratis) conectada a GitHub.
- Cuenta de **Railway** (plan Free o Hobby). Las cuentas nuevas empiezan con un **trial de 30 días** (5 USD de crédito, sin sleep, 1 GB de RAM por servicio).
- Opcional: **DBeaver**, **MySQL Workbench** o el cliente `mysql` para importar la base de datos.
- Opcional: CLI de Railway (`npm i -g @railway/cli`) y de Vercel (`npm i -g vercel`).

> El repositorio ya tiene `.gitignore` para `target/`, `node_modules/`, `dist/`, `.angular/` y `.env`.

---

## 3. Cambios en el repositorio antes de desplegar

### 3.1 Backend: leer el puerto de Railway (`PORT`)

Railway inyecta la variable `PORT`, pero Spring Boot no la lee por defecto. Añade al final de `ProyectoLP2-backend/src/main/resources/application.properties`:

```properties
server.port=${PORT:8080}
```

Así en local sigue usando 8080 y en Railway escucha en el puerto que le asigne la plataforma.

Opcionalmente, para el plan **Free** de Railway (0,5 GB de RAM por servicio), añade también:

```properties
# Mantener bajo el consumo de RAM y permitir que el servicio duerma cuando está inactivo
spring.datasource.hikari.minimum-idle=0
spring.datasource.hikari.maximum-pool-size=2
spring.datasource.hikari.idle-timeout=30000
```

### 3.2 Frontend: crear `ProyectoLP2-frontend/vercel.json`

Crea este archivo **antes** del primer despliegue (sustituye `TU-BACKEND` por el dominio real de Railway cuando lo tengas; si aún no lo tienes, despliega primero el backend y vuelve a desplegar el frontend):

```json
{
  "$schema": "https://openapi.vercel.sh/vercel.json",
  "framework": "angular",
  "buildCommand": "npm run build",
  "outputDirectory": "dist/frontend-angular/browser",
  "rewrites": [
    {
      "source": "/api/(.*)",
      "destination": "https://TU-BACKEND.up.railway.app/api/$1"
    },
    {
      "source": "/img/(.*)",
      "destination": "https://TU-BACKEND.up.railway.app/img/$1"
    },
    {
      "source": "/(.*)",
      "destination": "/index.html"
    }
  ]
}
```

- `/api/*` e `/img/*` se reenvían al backend de Railway (Vercel actúa de proxy y conserva cookies y cabeceras).
- La última regla (`/(.*)` → `/index.html`) es el **fallback de SPA**: sin ella, recargar `/catalogo`, `/admin/productos`, etc. devuelve 404.
- El orden importa: las reglas se evalúan de arriba hacia abajo.
- El directorio de salida real del build de Angular 22 es `dist/frontend-angular/browser` (el builder `@angular/build:application` lo genera ahí).

> Alternativa sin tocar Vercel: desplegar también el frontend en Railway como sitio estático. Para esta guía usamos Vercel.

---

## 4. Paso 1 — MySQL en Railway

1. En [railway.com](https://railway.com) crea un **New Project → Empty Project** (o directamente desde el dashboard).
2. Pulsa **New → Database → Add MySQL**. Espera a que quede en estado *Active*.
3. Renombra el servicio a **`MySQL`** (clic en el servicio → Settings → Service Name). Esto permite usar las variables de referencia `${{MySQL.MYSQLHOST}}`, etc. Si lo llamas de otra forma, ajusta las referencias en el paso 5.
4. Consigue los datos de conexión pública para importar el esquema:
   - Abre el servicio MySQL → pestaña **Connect** (o Settings → Networking → **Public Networking** / TCP Proxy y actívalo si no lo está).
   - Anota el **host público**, el **puerto público**, el **usuario** y la **contraseña** (en la pestaña *Variables* del servicio: `MYSQLUSER`, `MYSQLPASSWORD`, `MYSQLPUBLICHOST`/`MYSQL_PUBLIC_HOST` y el puerto público; los nombres exactos pueden variar, usa lo que muestre la pestaña Connect).
5. Importa el esquema con DBeaver, MySQL Workbench o el cliente `mysql`. El script crea la base `bd_venta_plantas` e inserta los datos de ejemplo:

   ```bash
   mysql -h <HOST_PUBLICO> -P <PUERTO_PUBLICO> -u root -p --protocol=TCP < ProyectoLP2-backend/script_bd.txt
   ```

   - En DBeaver/Workbench: nueva conexión MySQL con el host/puerto públicos, usuario `root` y su contraseña; abre `script_bd.txt` y ejecútalo completo.
   - El script empieza con `DROP DATABASE IF EXISTS bd_venta_plantas; CREATE DATABASE bd_venta_plantas; USE bd_venta_plantas;`, así que crea su propia base. **Apunta `DB_URL` a `bd_venta_plantas`** (ver paso 5).

   **Alternativa** si prefieres usar la base por defecto de Railway (`railway`): elimina las 3 primeras líneas del script (las de `DROP/CREATE/USE`) y ejecútalo dentro de la base `railway`; luego en `DB_URL` usa `${{MySQL.MYSQLDATABASE}}` en lugar de `bd_venta_plantas`.

6. Comprueba que se crearon las tablas (por ejemplo, `SELECT COUNT(*) FROM producto;` debe devolver 20).

> No publiques el puerto público de MySQL sin necesidad; para el backend usaremos la red privada de Railway.

---

## 5. Paso 2 — Backend Spring Boot en Railway

1. En el mismo proyecto de Railway: **New → GitHub Repo** y selecciona tu repositorio.
2. En la configuración del servicio:
   - **Root Directory**: `ProyectoLP2-backend`
   - Railpack detecta Maven y Java 21 a partir del `pom.xml` (`<java.version>21</java.version>`). No hace falta Dockerfile.
   - Build por defecto: `mvn package` (los tests usan H2 con `@ActiveProfiles("test")`, no necesitan MySQL). Si el build fallara por los tests, define como Build Command `mvn -DskipTests package`.
   - Start Command (solo si la detección automática falla):
     ```bash
     java -jar target/ProyectoLP2_Plantas-0.0.1-SNAPSHOT.jar
     ```
3. Ve a **Variables** y añade (en *Raw Editor* o una a una; escribe `${{` para que Railway autocomplete las referencias):

   | Variable | Valor |
   |---|---|
   | `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/bd_venta_plantas?useSSL=false&serverTimezone=America/Lima&allowPublicKeyRetrieval=true` |
   | `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
   | `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
   | `CORS_ALLOWED_ORIGIN` | `https://tu-app.vercel.app` (cámbialo cuando tengas la URL de Vercel; sin barra final) |
   | `JAVA_TOOL_OPTIONS` | `-XX:MaxRAMPercentage=70` (recomendado en plan Free) |

   Notas:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` y `CORS_ALLOWED_ORIGIN` ya están soportadas por `application.properties` (`${DB_URL:...}`, `${CORS_ALLOWED_ORIGIN:...}`).
   - `useSSL=false&allowPublicKeyRetrieval=true` es lo correcto para la **red privada** de Railway. Si algún día conectas por el proxy público, usa `useSSL=true` (Railway exige TLS en público).
   - `PORT` lo pone Railway automáticamente; no lo definas tú.
   - Si tu servicio MySQL no se llama `MySQL`, cambia el prefijo de las referencias.
4. Guarda los cambios (Railway redespliega automáticamente).
5. En **Settings → Networking** pulsa **Generate Domain**. Deja el *target port* en `8080`. Obtendrás algo como `https://proyecto-backend.up.railway.app`.
6. Revisa **Deployments → View Logs**: debe aparecer `Started ProyectoLp2PlantasApplication in ... seconds`.
7. Prueba el backend directamente:

   - `https://TU-BACKEND.up.railway.app/api/v1/productos` → JSON con productos.
   - `https://TU-BACKEND.up.railway.app/swagger-ui.html` → Swagger UI.
   - `https://TU-BACKEND.up.railway.app/img/aloe-vera.png` → imagen.

---

## 6. Paso 3 — Frontend Angular en Vercel

1. Asegúrate de que `ProyectoLP2-frontend/vercel.json` ya tiene la URL real del backend de Railway (paso 3.2). Si cambias la URL después, haz commit y Vercel redespliega.
2. En [vercel.com](https://vercel.com): **Add New → Project → Import Git Repository** y elige tu repositorio.
3. Configuración del proyecto:
   - **Root Directory**: `ProyectoLP2-frontend`
   - **Framework Preset**: Angular
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist/frontend-angular/browser`
   - **Install Command**: `npm install` (o `npm ci` si prefieres lockfile estricto)
   - **Node.js Version**: `24.x` (o `22.x`). Angular 22 exige `^20.19.0 || ^22.12.0 || >=24.0.0` según `package-lock.json`; no uses Node 20 antiguo.
   - **Environment Variables**: ninguna. El frontend usa rutas relativas y los rewrites de `vercel.json`.
4. Pulsa **Deploy** y espera el build (`ng build` con configuración de producción).
5. Copia la URL que te da Vercel, por ejemplo `https://hogar-verde.vercel.app`.
6. Vuelve a Railway → servicio backend → **Variables** y actualiza:
   `CORS_ALLOWED_ORIGIN = https://hogar-verde.vercel.app` (exactamente el origen, sin `/` final).
   Con los rewrites de Vercel el navegador no hace peticiones cross-origin, pero mantenerlo correcto evita fallos si algo llama directo al backend.
7. Si cambiaste `vercel.json` o variables, haz **Redeploy** en Vercel/Railway.

---

## 7. Paso 4 — Verificación (smoke test)

Haz esta lista en orden y en el navegador (con DevTools → Network abierto):

- [ ] `GET https://TU-BACKEND.up.railway.app/api/v1/productos` devuelve 200 y JSON.
- [ ] La home de Vercel (`https://tu-app.vercel.app`) carga el catálogo y las imágenes (`/img/...` salen con 200 a través del dominio de Vercel).
- [ ] Recargar directamente `https://tu-app.vercel.app/catalogo` y `/login` devuelve 200 (no 404) → fallback SPA funcionando.
- [ ] Login con un usuario de ejemplo (`carlos@gmail.com` / `123456` es admin en los datos de prueba) → 200 y en DevTools aparece la cookie `JSESSIONID` para el dominio de Vercel.
- [ ] Estando logueado, `GET /api/v1/auth/me` devuelve el usuario (cookie enviada correctamente).
- [ ] Panel admin (`/admin/productos`, `/admin/pedidos`, `/admin/usuarios`) carga y permite operar.
- [ ] Reportes PDF (`/admin/reportes`) descargan el PDF → JasperReports funciona en Railway.
- [ ] Logout (`POST /api/v1/auth/logout`) devuelve 204 y luego `/api/v1/auth/me` devuelve 401.
- [ ] Registro de un usuario nuevo funciona.
- [ ] Tras unos minutos sin uso en plan Free, el primer request tarda más (cold start) pero responde; si estaba dormido, puede pedir volver a iniciar sesión.

---

## 8. Cómo actualizar el proyecto

- **Backend o frontend**: haz `git push` a la rama conectada. Railway y Vercel redespliegan automáticamente (cada uno vigila su Root Directory).
- **Cambios de esquema de BD**: como `ddl-auto=validate`, si añades columnas/tablas nuevas actualiza primero la BD en Railway (migración manual o herramienta tipo Flyway/Liquibase) y luego despliega el backend.
- **Si cambia el dominio del backend** (por ejemplo, regeneras el dominio de Railway): actualiza las dos reglas de `vercel.json` con la nueva URL y haz commit/redeploy en Vercel. En plan Hobby puedes usar un dominio personalizado para el backend y que la URL sea estable.
- **Orden recomendado para cambios que afectan a ambos**: primero BD, después backend, después frontend.

---

## 9. Planes, límites y costos

### Railway (precios de diciembre de 2026)

| Plan | Coste | Qué incluye | Notas para este proyecto |
|---|---|---|---|
| **Trial** (cuentas nuevas, 30 días) | 0 USD | 5 USD de crédito único, sin sleep, 1 GB RAM/servicio, dominios propios | Ideal para la primera presentación |
| **Free** | 0 USD/mes, sin tarjeta | 5 USD de uso al mes, 1 proyecto, 3 servicios, 1 vCPU / 0,5 GB RAM por servicio, MySQL single-node con 0,5 GB de volumen, dominios `*.up.railway.app` (sin dominio propio en containers) | Los servicios y la BD **duermen** a los 5–10 min sin tráfico y despiertan al siguiente request. Si se agota el crédito, se pausa hasta el siguiente ciclo |
| **Hobby** | 5 USD/mes (incluye 5 USD de uso) | Always-on, dominios personalizados, más RAM/servicios/replicas | Úsalo si quieres que no duerma y dominio propio |

Consejos para el plan Free:

- El backend y MySQL comparten los 5 USD/mes de crédito y cada uno está limitado a 0,5 GB de RAM.
- Las propiedades `spring.datasource.hikari.*` del paso 3.1 ayudan a que el backend no mantenga conexiones abiertas que impidan dormir y a reducir consumo.
- `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=70` evita que la JVM intente usar más memoria de la disponible.
- Si ves que el crédito se agota antes de fin de mes, puedes pausar el proyecto cuando no lo estés mostrando o pasar a Hobby (5 USD/mes).

### Vercel

- Plan **Hobby**: 0 USD para proyectos personales. El tráfico del proxy/rewrites hacia Railway cuenta como invocaciones de funciones de Vercel, pero para una demo de portafolio entra holgadamente en el uso gratuito.

### Comparación rápida con Azure (referencia)

| Opción | Coste aproximado/mes |
|---|---|
| Railway Free | 0 USD |
| Railway Hobby | 5 USD |
| Azure App Service B1 Linux + Azure Database for MySQL Flexible B1ms (always-on) | ~28 USD (más ~23 USD que Railway Hobby) |
| Azure Container Apps (escala a cero) | ~0 USD de cómputo dentro del cupo gratuito, pero la BD gestionada se paga aparte (~12–15 USD/mes) |
| Azure for Students | 0 USD si eres estudiante elegible (100 USD de crédito/12 meses + cuotas gratuitas) |

---

## 10. Seguridad antes de hacer la demo pública

- [ ] **Cambia la contraseña del admin** de los datos de ejemplo (`carlos@gmail.com` / `123456`). Los usuarios del script tienen contraseñas en texto plano; para una demo pública, crea tu propio admin con contraseña segura (el `PasswordEncoder` acepta BCrypt al registrarse) y/o actualiza los datos.
- [ ] No uses datos personales reales en la BD de demo (pedidos, correos, teléfonos).
- [ ] Revisa `application.properties`: la contraseña local `988141398` está como fallback de desarrollo; en Railway las variables de entorno la sustituyen. Considera quitarla del repositorio antes de hacerlo público.
- [ ] Nunca subas `.env` ni tokens al repositorio (ya está ignorado).
- [ ] La BD debe estar accesible solo por la red privada de Railway; no dejes el proxy público de MySQL abierto más tiempo del necesario para importar el script.
- [ ] `SecurityConfig` desactiva CSRF y las sesiones viven en memoria: mantén **1 sola réplica** del backend. Al reiniciar/redesplegar se pierden las sesiones (los usuarios deben volver a iniciar sesión).
- [ ] Revisa `CORS_ALLOWED_ORIGIN`: solo el origen exacto de tu frontend (sin `*`, sin barra final).

---

## 11. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| El backend no responde / "Application failed to respond" en Railway | Spring Boot escucha en 8080 pero Railway espera `PORT`, o el target port no coincide | Añade `server.port=${PORT:8080}` a `application.properties`; en Settings → Networking deja target port `8080` |
| El backend falla al arrancar con `Schema-validation: missing table ...` | No se importó `script_bd.txt` o `DB_URL` apunta a una base equivocada | Importa el script y verifica que `DB_URL` usa `/bd_venta_plantas` (o la base donde importaste) |
| `Access denied for user` | Variables de referencia mal escritas o servicio MySQL con otro nombre | Revisa `DB_USERNAME`/`DB_PASSWORD` y el nombre del servicio en `${{...}}` |
| `Communications link failure` / error de clave pública | Faltan parámetros en la URL JDBC o estás usando el host público | Usa `MYSQLHOST`/`MYSQLPORT` internos con `useSSL=false&allowPublicKeyRetrieval=true` |
| El login funciona pero las siguientes peticiones dan 401 en Vercel | El navegador está llamando directo a Railway (cross-origin) y no envía la cookie | Usa los rewrites de `vercel.json`; no cambies `API_BASE_URL` a una URL absoluta. Verifica en Network que las peticiones van a `/api/v1/...` en el dominio de Vercel |
| Error de CORS | `CORS_ALLOWED_ORIGIN` no coincide exactamente con el origen de Vercel | Pon `https://tu-app.vercel.app` sin `/` final y redespliega el backend |
| Recargar `/catalogo` o `/admin/...` da 404 en Vercel | Falta la regla SPA en `vercel.json` | Añade `{ "source": "/(.*)", "destination": "/index.html" }` como última regla y redespliega |
| Las imágenes (`/img/...`) dan 404 | Falta el rewrite de `/img` o el backend no está accesible | Revisa la regla `/img/(.*)` y prueba `https://TU-BACKEND.up.railway.app/img/aloe-vera.png` |
| El build de Vercel falla por versión de Node | Node demasiado antiguo para Angular 22 | Ajusta Node.js Version a `24.x` o `22.x` en Settings del proyecto |
| El build de Railway falla en los tests | Tests ejecutándose en el build | Usa `mvn -DskipTests package` como Build Command |
| El primer acceso tras un rato tarda mucho o da 502 en Railway Free | Servicio dormido (cold start) | Espera y reintenta; pasa a Hobby si necesitas always-on |
| Sesión perdida de repente | El backend se reinició/durmió y las sesiones están en memoria | Es esperado; vuelve a iniciar sesión. Mantén 1 réplica |
| "Service stopped" / sin respuesta a mitad de mes en Railway Free | Se agotó el crédito mensual de 5 USD | Espera al siguiente ciclo o sube a Hobby; aplica los ajustes de Hikari/JVM del paso 3.1 |
| El PDF de reportes da error 500 | Recurso Jasper no encontrado o error de datos | Revisa los logs de Railway; los `.jasper` van dentro del jar en `/reportes/` y no dependen de rutas de Windows |

---

## 12. Alternativas (resumen)

- **Todo en Railway + Vercel** es la opción recomendada para esta guía: gratuita con Railway Free, sin tocar código salvo `server.port` y `vercel.json`.
- **Servidor casero**: también es viable (Docker Compose con MySQL + backend + Caddy/Nginx y Cloudflare Tunnel para HTTPS sin abrir puertos). Coste ~0 USD salvo electricidad; a cambio gestionas uptime, seguridad y backups. Requiere IP pública o túnel (CGNAT).
- **Oracle Cloud Always Free**: VM ARM always-on gratis para siempre, pero con más administración (SO, TLS, backups).
- **Render Free / Google Cloud Run**: backend gratis con scale-to-zero, pero necesitas Dockerfile y una BD MySQL externa (p. ej. TiDB Cloud Starter) y hay más piezas que mantener.

---

## 13. Checklist final de publicación

- [ ] `server.port=${PORT:8080}` en `application.properties`
- [ ] `vercel.json` en `ProyectoLP2-frontend` con la URL real de Railway
- [ ] MySQL en Railway con `script_bd.txt` importado
- [ ] Backend en Railway con `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGIN` y dominio generado
- [ ] Frontend en Vercel con Root Directory `ProyectoLP2-frontend`, Node 24.x/22.x y output `dist/frontend-angular/browser`
- [ ] Smoke test completo (sección 7)
- [ ] Contraseña del admin de demo cambiada
- [ ] Enlace de la demo y credenciales de prueba añadidos al README del repositorio
