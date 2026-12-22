package com.perutravel.app.core.common

import java.util.Locale

/**
 * Formatea montos almacenados en soles (PEN) según la moneda preferida del usuario.
 * Tipo de cambio referencial fijo para el modo local/offline.
 */
object CurrencyFormatter {
    const val DEFAULT_PEN_PER_USD = 3.75

    fun format(amountPen: Double, currencyCode: String): String {
        return if (currencyCode.equals("USD", ignoreCase = true)) {
            val usd = amountPen / DEFAULT_PEN_PER_USD
            "$ ${String.format(Locale.US, "%.2f", usd)} USD"
        } else {
            "S/ ${String.format(Locale.US, "%.2f", amountPen)} PEN"
        }
    }
}
