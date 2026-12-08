# Arquitectura: Screaming Architecture

La estructura **grita de qué trata la app** (tarjetas, deudas, score, balance…) y no de qué framework usa. Cada feature es una carpeta con las mismas cinco capas:

```
mx/gpcore/ikamoney/
├── auth/            Inicio de sesión, registro, Google
├── inicio/          Resumen (junta score, balance, tarjetas y avisos)
├── balance/         Balance del mes y proyección
├── priorizador/     ¿Qué deuda pago primero? + plan de pagos
├── score/           Índice de salud financiera
├── tarjetas/        Tarjetas de crédito y compras a MSI
├── deudas/          Préstamos y créditos
├── movimientos/     Ingresos y gastos
├── alertas/         Avisos
├── actividad/       Bitácora de eventos (MongoDB)
├── perfil/          Mi cuenta, idioma, cerrar sesión
└── core/            Lo compartido: red, sesión, Room, tema, componentes, navegación, DI
```

Dentro de cada feature:

| Capa | Qué contiene | Ejemplo (tarjetas) | Depende de |
|---|---|---|---|
| `entities/` | Modelos de datos (`@Serializable` para la API, `@Entity` para Room) y reglas puras | `Tarjeta`, `TarjetaEntrada`, `TarjetaEntity`, `nivelUso()` | nada |
| `services/` | Interfaz Retrofit: un método por endpoint | `TarjetaService` (`GET/POST/PUT/DELETE /api/v1/tarjetas`) | entities |
| `repositories/` | Fuente única de datos: API + Room (caché offline). Nunca lanza excepciones: devuelve `Resultado` | `TarjetaRepository`, `TarjetaDao` | services, entities |
| `controllers/` | ViewModels: estado de la pantalla (`StateFlow`) y acciones del usuario. Validan antes de enviar | `TarjetasViewModel`, `TarjetaFormViewModel` | repositories |
| `views/` | Pantallas `@Composable`. Solo dibujan el estado y llaman al controller | `TarjetasScreen`, `TarjetaDetalleScreen` | controllers |

Regla de dependencias: **views → controllers → repositories → services → entities**. Una vista nunca llama a Retrofit ni a Room directamente.

## Flujo de una petición

```
TarjetasScreen ──(alAbrir)──> TarjetasViewModel.refrescar()
                                   │
                                   ▼
                          TarjetaRepository.refrescar()
                           │                        │
            llamarApi { TarjetaService.listar() }   │
                           │ Exito                  │ Fallo(sinConexion)
                           ▼                        ▼
              TarjetaDao.reemplazar(...)     (Room conserva lo último)
                           │
                           ▼
         TarjetaDao.observar(): Flow ──> TarjetasViewModel.estado ──> TarjetasScreen se repinta
```

## `core/`

| Paquete | Qué hace |
|---|---|
| `core/network` | `ClienteApi` (Retrofit + OkHttp con `X-Cliente: movil` y Bearer), `JsonIka` (snake_case ↔ camelCase), `Resultado`, `llamarApi`, traducción de errores |
| `core/session` | `AlmacenSesion`: token y usuario en DataStore; `EstadoSesion` que decide login o app |
| `core/database` | `IkaDatabase` (Room), `RespuestaCacheEntity` y `CacheJson` (red primero, caché si no hay red) |
| `core/di` | `AppContainer`: inyección de dependencias manual (un solo lugar donde se arma todo) |
| `core/navigation` | Rutas, NavHost, menú lateral y barra inferior (las mismas secciones que `menu.ts` de la PWA) |
| `core/ui` | Tema con los colores de la guía de estilo (T20), componentes reutilizables y semáforo |
| `core/util` | Formato de dinero (MXN), fechas y meses según el idioma elegido |

## Por qué inyección manual y no Hilt

Son 9 repositorios y un `AppContainer` de 60 líneas los arma todos. Hilt agregaría anotaciones y generación de código sin cambiar el resultado; con el contenedor manual cada dependencia es visible y los ViewModels se prueban pasando dobles en el constructor.
