package mx.gpcore.ikamoney.core.di

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.gpcore.ikamoney.actividad.repositories.ActividadRepository
import mx.gpcore.ikamoney.actividad.services.ActividadService
import mx.gpcore.ikamoney.alertas.repositories.AlertaRepository
import mx.gpcore.ikamoney.alertas.services.AlertaService
import mx.gpcore.ikamoney.auth.repositories.AuthRepository
import mx.gpcore.ikamoney.auth.services.AuthService
import mx.gpcore.ikamoney.auth.services.GoogleAuthService
import mx.gpcore.ikamoney.balance.repositories.BalanceRepository
import mx.gpcore.ikamoney.balance.services.BalanceService
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.database.IkaDatabase
import mx.gpcore.ikamoney.core.network.ClienteApi
import mx.gpcore.ikamoney.core.network.JsonIka
import mx.gpcore.ikamoney.core.session.AlmacenSesion
import mx.gpcore.ikamoney.deudas.repositories.DeudaRepository
import mx.gpcore.ikamoney.deudas.services.DeudaService
import mx.gpcore.ikamoney.movimientos.repositories.MovimientoRepository
import mx.gpcore.ikamoney.movimientos.services.MovimientoService
import mx.gpcore.ikamoney.priorizador.repositories.PriorizadorRepository
import mx.gpcore.ikamoney.priorizador.services.PriorizadorService
import mx.gpcore.ikamoney.score.repositories.ScoreRepository
import mx.gpcore.ikamoney.score.services.ScoreService
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository
import mx.gpcore.ikamoney.tarjetas.services.TarjetaService

/**
 * Inyección de dependencias manual: un solo lugar donde se arma la app. Cada feature recibe solo lo que
 * usa (su Service de Retrofit, su DAO de Room y la caché), así sus ViewModels se prueban con dobles.
 */
class AppContainer(context: Context) {
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = JsonIka

    val almacenSesion = AlmacenSesion(context)
    val baseLocal: IkaDatabase = IkaDatabase.crear(context)
    private val cache = CacheJson(baseLocal.cacheDao(), json)

    private val api = ClienteApi(
        tokenActual = { almacenSesion.tokenActual },
        // Token vencido o revocado: se borra la sesión y la raíz de navegación regresa al login.
        alNoAutorizado = {
            alcance.launch {
                almacenSesion.borrar()
                withContext(Dispatchers.IO) { baseLocal.clearAllTables() }
            }
        },
    )

    val googleAuth = GoogleAuthService()

    val authRepository = AuthRepository(api.crear<AuthService>(), almacenSesion, baseLocal, json)
    val balanceRepository = BalanceRepository(api.crear<BalanceService>(), cache)
    val priorizadorRepository = PriorizadorRepository(api.crear<PriorizadorService>(), cache)
    val scoreRepository = ScoreRepository(api.crear<ScoreService>(), cache)
    val tarjetaRepository = TarjetaRepository(api.crear<TarjetaService>(), baseLocal.tarjetaDao(), cache, json)
    val deudaRepository = DeudaRepository(api.crear<DeudaService>(), baseLocal.deudaDao(), json)
    val movimientoRepository = MovimientoRepository(api.crear<MovimientoService>(), cache, json)
    val alertaRepository = AlertaRepository(api.crear<AlertaService>(), cache, json)
    val actividadRepository = ActividadRepository(api.crear<ActividadService>(), cache)
}
