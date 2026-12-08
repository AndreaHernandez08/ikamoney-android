package mx.gpcore.ikamoney.core.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Currency
import java.util.Locale

/** Formatos de dinero, fechas y meses. Los textos siguen el idioma elegido en la app. */
object Formato {
    private val localeMx = Locale("es", "MX")

    /** $12,345.67 (siempre pesos mexicanos, como el backend). */
    fun dinero(valor: Double, decimales: Boolean = true): String {
        val f = NumberFormat.getCurrencyInstance(localeMx)
        f.currency = Currency.getInstance("MXN")
        if (!decimales) f.maximumFractionDigits = 0
        return f.format(valor)
    }

    fun porcentaje(valor: Double, decimales: Int = 0): String = "%.${decimales}f %%".format(Locale.getDefault(), valor)

    /** "2026-03-15" -> "15 mar 2026". */
    fun fecha(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        return runCatching {
            LocalDate.parse(iso.take(10)).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))
        }.getOrDefault(iso)
    }

    /** Fecha y hora de un ISO con zona (eventos, alertas) en la hora local del teléfono. */
    fun fechaHora(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        val formato = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(Locale.getDefault())
        return runCatching {
            OffsetDateTime.parse(iso).atZoneSameInstant(java.time.ZoneId.systemDefault()).format(formato)
        }.recoverCatching { LocalDateTime.parse(iso.take(19)).format(formato) }.getOrDefault(iso)
    }

    /** "2026-03" -> "marzo 2026". */
    fun mes(periodo: String): String = runCatching {
        val ym = YearMonth.parse(periodo.take(7))
        val nombre = ym.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault())
        "${nombre.replaceFirstChar { it.titlecase(Locale.getDefault()) }} ${ym.year}"
    }.getOrDefault(periodo)

    /** "2026-03" -> "mar". */
    fun mesCorto(periodo: String): String = runCatching {
        YearMonth.parse(periodo.take(7)).month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.getDefault()).trimEnd('.')
    }.getOrDefault(periodo)

    /** 1500.0 -> "1500"; 1500.5 -> "1500.50" (para precargar un campo de texto al editar). */
    fun numeroEditable(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else String.format(Locale.US, "%.2f", v)

    fun hoyIso(): String = LocalDate.now().toString()

    /** Convierte lo que escribe el usuario ("1,250.50", "$1250") en número. Null si no es válido. */
    fun leerMonto(texto: String): Double? =
        texto.replace("$", "").replace(",", "").replace(" ", "").takeIf { it.isNotBlank() }?.toDoubleOrNull()
}
