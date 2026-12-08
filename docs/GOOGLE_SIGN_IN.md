# Inicio de sesión con Google (servicio de terceros)

## Flujo

1. La app abre la hoja **"Continuar con Google"** de Android con Credential Manager (`GoogleAuthService`).
2. Google devuelve un **ID token** (JWT firmado por Google) con el correo y el nombre.
3. La app lo manda a `POST /api/auth/google` con `X-Cliente: movil`.
4. El backend lo valida **con Google** (`oauth2.googleapis.com/tokeninfo`): firma, vigencia, `aud` = nuestro Web client ID, `iss` = Google y correo verificado.
5. Si el correo ya tiene cuenta, inicia sesión; si no, la crea. Responde el JWT de IkaMoney.

La app nunca confía en el token por sí misma: quien decide es el backend.

## Configuración (una sola vez, ~10 min)

1. Entra a <https://console.cloud.google.com/> y crea un proyecto (ej. `ikamoney`).
2. **APIs y servicios → Pantalla de consentimiento de OAuth:** tipo *Externo*, nombre *IkaMoney*, tu correo. En *Usuarios de prueba* agrega los correos del equipo y del profesor.
3. **APIs y servicios → Credenciales → Crear credenciales → ID de cliente de OAuth**, dos veces:
   - Tipo **Aplicación web**, nombre `IkaMoney backend`. Copia su **Client ID**: es el `GOOGLE_WEB_CLIENT_ID`.
   - Tipo **Android**, paquete `mx.gpcore.ikamoney` y el **SHA-1** de la llave con la que firmas:
     ```sh
     ./gradlew signingReport     # busca "SHA1" en la variante debug
     ```
     Cada integrante tiene su propia llave de debug: agrega un cliente Android por cada SHA-1 (o compartan un `debug.keystore`).
4. En la app, `local.properties`:
   ```properties
   GOOGLE_WEB_CLIENT_ID=xxxxxxxx.apps.googleusercontent.com
   ```
5. En el backend, `.env`:
   ```env
   GOOGLE_CLIENT_IDS=xxxxxxxx.apps.googleusercontent.com
   ```
   y reinicia la API.

## Errores comunes

| Lo que ves | Causa |
|---|---|
| "El inicio con Google no está configurado" | Falta `GOOGLE_WEB_CLIENT_ID` en `local.properties` (recompila) |
| "No hay una cuenta de Google en este teléfono" | El emulador no tiene cuenta: Ajustes → Cuentas → Google. Usa una imagen **con Google Play** |
| "No se pudo iniciar sesión con Google" al instante | El SHA-1 del APK no está registrado en un cliente Android, o el correo no está en *Usuarios de prueba* |
| 401 `GOOGLE_TOKEN_INVALIDO` | `GOOGLE_CLIENT_IDS` del backend no coincide con el Web client ID de la app |
| 503 `GOOGLE_NO_CONFIGURADO` | Falta `GOOGLE_CLIENT_IDS` en el `.env` del backend |
