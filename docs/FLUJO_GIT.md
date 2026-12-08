# Flujo de trabajo con Git (3 integrantes)

La rúbrica pide **aportes comprobables de los 3**, **ramas** y **Pull Requests, sin subidas directas a `main`**. Esto lo revisa el profesor en el historial de GitHub, así que cada quien debe hacer sus propios commits desde su propia cuenta.

## 1. Preparar el repositorio (una persona, una vez)

```sh
git init
git add .gitignore README.md settings.gradle.kts build.gradle.kts gradle.properties gradle/ gradlew gradlew.bat
git commit -m "chore: estructura base del proyecto Android"
git branch -M main
git remote add origin https://github.com/<org>/ikamoney-android.git
git push -u origin main
git checkout -b develop && git push -u origin develop
```

En GitHub → **Settings → Branches → Add branch ruleset** para `main` y `develop`:

- ✅ Require a pull request before merging (1 aprobación)
- ✅ Require status checks to pass → `build` (el workflow de Android)
- ✅ Block force pushes

Agrega a los otros dos como colaboradores (Settings → Collaborators).

## 2. Reparto sugerido por feature

Las carpetas por feature (Screaming Architecture) hacen que casi no haya conflictos: cada quien toca su carpeta.

| Integrante | Ramas (en orden de integración) | Carpetas |
|---|---|---|
| **A** | `feature/core` · `feature/auth-google` · `feature/perfil-idiomas` · `test/contratos-y-docs` | `core/`, `auth/`, `perfil/`, `res/values*/`, `MainActivity`, `IkaMoneyApp`, `docs/` |
| **B** | `feature/deudas` · `feature/tarjetas` · `feature/priorizador` · `feature/inicio` | `deudas/`, `tarjetas/`, `priorizador/`, `inicio/` |
| **C** | `feature/ci-cd` · `feature/movimientos` · `feature/balance-score` · `feature/alertas-actividad` | `.github/`, `movimientos/`, `balance/`, `score/`, `alertas/`, `actividad/` |
| Backend (cualquiera) | `feature/api-movil`, `feature/eventos-rabbitmq-mongo` | en `ikamoney-backend` |

Orden de merge a `develop`: core → ci-cd → auth-google → deudas → tarjetas → movimientos → priorizador → balance-score → alertas-actividad → perfil-idiomas → inicio → contratos-y-docs. Cada feature registra sus repositorios en `AppContainer` y sus rutas en `AppPrincipal` dentro de su propio PR, así `develop` compila después de cada merge.

## 3. Ciclo de cada feature

```sh
git checkout develop && git pull
git checkout -b feature/tarjetas
# ... trabajar, commits pequeños y frecuentes:
git add app/src/main/java/mx/gpcore/ikamoney/tarjetas/entities
git commit -m "feat(tarjetas): entidades y DTOs de tarjetas y MSI"
git add app/src/main/java/mx/gpcore/ikamoney/tarjetas/services app/src/main/java/mx/gpcore/ikamoney/tarjetas/repositories
git commit -m "feat(tarjetas): servicio Retrofit y repositorio con caché en Room"
git push -u origin feature/tarjetas
```

En GitHub: **Compare & pull request** → base `develop`. Otro integrante revisa y aprueba; el workflow de CI debe pasar en verde. Merge con *Squash and merge* o *Create a merge commit*.

Al final del sprint: PR de `develop` → `main` y un tag para que CI publique el APK como Release:

```sh
git checkout main && git pull
git tag v1.0.0 && git push origin v1.0.0
```

## 4. Mensajes de commit (Conventional Commits)

`feat(score): gráfica de historial` · `fix(auth): mostrar error 422 debajo del campo` · `docs: guía de Google Sign-In` · `test(json): contrato de tarjetas` · `ci: publicar APK en Releases` · `refactor(core): CacheJson genérico`

## 5. Antes de la exposición

- `git shortlog -sn` debe mostrar a los 3 con commits.
- En *Insights → Network* se ven las ramas y los merges.
- Ningún commit directo en `main` (todos llegan por PR).
