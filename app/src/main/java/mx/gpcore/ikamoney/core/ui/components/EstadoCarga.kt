package mx.gpcore.ikamoney.core.ui.components

import mx.gpcore.ikamoney.core.network.Resultado

/** Estado genérico de una pantalla que carga datos: lo usan casi todos los controllers. */
data class EstadoCarga<T>(
    val cargando: Boolean = true,
    val datos: T? = null,
    val desdeCache: Boolean = false,
    val fallo: Resultado.Fallo? = null,
) {
    fun conResultado(r: Resultado<T>): EstadoCarga<T> = when (r) {
        is Resultado.Exito -> EstadoCarga(cargando = false, datos = r.datos, desdeCache = r.desdeCache)
        // Si ya había datos en pantalla y falla una recarga, se conservan y se muestra el error aparte.
        is Resultado.Fallo -> copy(cargando = false, fallo = r)
    }
}
