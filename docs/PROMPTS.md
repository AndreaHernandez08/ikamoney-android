# Uso documentado de IA (vibecoding)

Registro de cómo se usó IA en el proyecto: herramienta, prompt, qué se aceptó y qué se corrigió a mano. Cada integrante agrega aquí sus prompts importantes (la plantilla de PR lo recuerda).

## Metodología

1. **Contexto primero:** al asistente se le da la rúbrica, el repositorio de la PWA y el del backend completos, no fragmentos sueltos.
2. **Restricciones explícitas:** arquitectura, idioma de los nombres, versiones, qué no se debe tocar.
3. **Verificación:** todo lo generado pasa por pruebas (backend: pytest; app: pruebas unitarias + CI) y revisión en PR por otro integrante.
4. **Registro:** prompt + resultado + correcciones humanas, en este archivo.

## Prompts

### P1 · Análisis de la rúbrica (Claude)

> Tengo una PWA (React + Vite) con backend FastAPI + MySQL. Quiero convertirla en app Android que cumpla esta rúbrica [PDF adjunto]. Dime qué partes de la rúbrica cumple ya el backend, qué falta y si sirve envolver la PWA (TWA/Capacitor).

**Resultado:** envolver la PWA daría 0 en "Arquitectura & Lenguaje" (pide 100 % Kotlin + Compose). Plan: reescribir el frontend en Compose reutilizando el backend; agregar Swagger público, token para móvil, Google Sign-In, RabbitMQ + MongoDB, Room, CI/CD e i18n.

### P2 · Backend para la app móvil (Claude)

> Con el backend adjunto: (1) que /docs funcione en producción con una variable de entorno; (2) que login/registro devuelvan el token en el cuerpo si el cliente es la app (encabezado X-Cliente: movil) sin romper la cookie HttpOnly de la PWA; (3) un endpoint POST /api/auth/google que valide el ID token con Google (aud, iss, email_verified) y cree la cuenta si no existe; (4) publicar en RabbitMQ cada escritura exitosa de /api/v1 sin frenar la respuesta, un worker que guarde los eventos en MongoDB y GET /api/v1/actividad. Sin montos en los eventos. Con pruebas pytest y sin romper las existentes.

**Resultado:** `app/core/eventos.py`, `app/core/mongo.py`, `app/worker_eventos.py`, `app/api/routes/actividad.py`, cambios en `auth`, `cookies`, `config`, `main`; 25 pruebas nuevas en `tests/api/test_movil.py`. Las 2,063 pruebas pasan.
**Revisión humana:** <!-- qué cambiaron ustedes -->

### P3 · App Android con Screaming Architecture (Claude)

> Reescribe la PWA adjunta como app Android en Kotlin + Jetpack Compose. Screaming Architecture: una carpeta por feature (auth, inicio, balance, priorizador, score, tarjetas, deudas, movimientos, alertas, actividad, perfil) y dentro views / controllers (ViewModels) / services (Retrofit) / entities / repositories. Mismos colores de index.css, mismas secciones de menu.ts, mismos endpoints. Room como caché offline, textos en strings.xml en español e inglés con selector de idioma, Google Sign-In con Credential Manager, DI manual, GitHub Actions con pruebas, lint y APK.

**Resultado:** proyecto completo (~60 archivos Kotlin), pruebas unitarias del contrato JSON, workflow de CI/CD.
**Revisión humana:** <!-- p. ej. ajustes de diseño, textos, errores de compilación corregidos -->

### P4 · … (agreguen los suyos)

| Fecha | Integrante | Herramienta | Prompt (resumen) | Qué se corrigió |
|---|---|---|---|---|
|  |  | Copilot / Cursor / Claude |  |  |
