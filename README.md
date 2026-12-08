# IkaMoney · App Android

App nativa de **IkaMoney** en **Kotlin + Jetpack Compose**. Es la versión Android de la PWA (`ikamoney-frontend`) y consume la misma API REST (`ikamoney-backend`, FastAPI en la nube).

**Problema que resuelve:** mucha gente en México usa tarjetas de crédito y compras a meses sin intereses sin saber cuánto le queda libre al mes, cuánto paga de intereses ni qué deuda conviene liquidar primero. IkaMoney junta tarjetas, préstamos, ingresos y gastos y responde tres preguntas: **¿cómo estoy?** (score de 0 a 100), **¿me alcanza?** (balance y proyección a 6–12 meses) y **¿qué pago primero?** (priorizador de deudas con el ahorro en pesos).

## Cumplimiento de la rúbrica

| Requisito | Dónde está |
|---|---|
| Kotlin 100 % + Jetpack Compose | `app/src/main/java/mx/gpcore/ikamoney/**` (sin XML de layouts) |
| Screaming Architecture (views / controllers / services / entities / repositories) | Una carpeta por feature, ver [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) |
| API REST propia en la nube + Swagger | `ikamoney-backend` (FastAPI). Swagger en `https://<tu-api>/docs` (`DOCS_PUBLICOS=true`) |
| BD en la nube (no SQLite) | MySQL 8 en la VM de la nube (fuente de verdad) |
| Servicio de terceros | **Google Sign-In** (Credential Manager → `POST /api/auth/google`, validado contra Google). El backend además usa **Gemini** (lectura de estados de cuenta) y **Brevo** (correo) |
| Git colaborativo | Ramas `feature/*`, PRs a `develop` → `main`, `main` protegida. Ver [docs/FLUJO_GIT.md](docs/FLUJO_GIT.md) |
| **Extra** NoSQL | MongoDB Atlas: bitácora de eventos (pantalla *Actividad*) |
| **Extra** Colas | RabbitMQ (CloudAMQP): la API publica cada escritura, un worker la consume y la guarda en Mongo |
| **Extra** Room | Caché offline: tablas `tarjeta`, `deuda` y `respuesta_cache` (score, balance, priorizador, movimientos, avisos) |
| **Extra** CI/CD + traducciones | `.github/workflows/android.yml` (pruebas, lint, APK, Release) · `values/` (es) y `values-en/` (en) con selector de idioma en *Mi cuenta* |
| **Extra** IA documentada | [docs/PROMPTS.md](docs/PROMPTS.md) |

## Pantallas

| Pantalla | Endpoint | Equivalente en la PWA |
|---|---|---|
| Iniciar sesión / Registro / Recuperar | `/api/auth/login`, `/registro`, `/google`, `/recuperar-contrasena` | `LoginPage`, `RegisterPage`, `ForgotPasswordPage` |
| Inicio | score + proyección + tarjetas + deudas + alertas | `HomePage` |
| Balance y proyección | `GET /api/v1/proyeccion?meses=6\|12` | `BalancePage` |
| Deudas (¿qué pago primero?) | `GET /api/v1/priorizador?extra_mensual=` | `RankingPage` + `PlanPage` |
| Score | `GET /api/v1/score`, `/score/historial` | `ScorePage` |
| Tarjetas y deudas (+ detalle, formularios, MSI) | `/api/v1/tarjetas`, `/deudas`, `/msi` | `TarjetasDeudasPage`, `TarjetaDetallePage`, formularios |
| Ingresos y gastos | `/api/v1/movimientos?mes=`, `/categorias`, `/cuentas` | `MovimientosPage` |
| Avisos | `GET/PATCH /api/v1/alertas` | `AlertasPage` |
| Actividad | `GET /api/v1/actividad` (MongoDB) | *(nueva)* |
| Mi cuenta | idioma, versión, Swagger, cerrar sesión | `CuentaPage` |

## Correr el proyecto

1. Android Studio Ladybug (2024.2) o más nuevo, JDK 17.
2. Clona y abre la carpeta en Android Studio. Gradle descarga todo solo.
3. Crea `local.properties` en la raíz (no se sube a Git):

   ```properties
   # Backend en la nube (con / al final). Sin esto usa http://10.0.2.2:8000/ (tu compu vista desde el emulador)
   API_URL=https://tu-api.cloudapp.azure.com/
   # "Web client ID" de Google Cloud (ver docs/GOOGLE_SIGN_IN.md). Sin esto el botón de Google avisa que no está configurado.
   GOOGLE_WEB_CLIENT_ID=1234567890-xxxx.apps.googleusercontent.com
   ```

4. ▶ Run en un emulador (API 26+) o en tu celular.

### Backend local (opcional)

```sh
cd ../ikamoney-backend
docker compose up --build -d
docker compose exec api python -m app.crear_tablas
docker compose exec api python -m app.seed_demo   # cuenta demo@ikamoney.dev / Demo12345
```

Con el emulador no hace falta `API_URL`: la app apunta a `http://10.0.2.2:8000/`.

## Pruebas

```sh
./gradlew testDebugUnitTest   # validación, formato, contrato JSON con la API, controllers
./gradlew lintDebug
./gradlew assembleDebug        # APK en app/build/outputs/apk/debug/
```

## Cómo funciona por dentro

- **Sesión:** el login manda `X-Cliente: movil` y el backend responde el JWT en el cuerpo (la PWA lo recibe en una cookie HttpOnly). La app lo guarda en DataStore y lo manda como `Authorization: Bearer`. Si el backend responde 401, la sesión se borra y la app vuelve al login sola.
- **Offline:** cada repositorio pide primero a la API; si responde, guarda en Room; si no hay red, devuelve lo guardado y la pantalla muestra *"Sin conexión: estás viendo los últimos datos guardados"*. Al cerrar sesión se vacía Room.
- **Errores:** el backend siempre responde `{codigo, mensaje, campos}`. Los mensajes ya vienen en español y los errores por campo se pintan debajo de cada input.
