// Limite do modulo: formatacao pura dos campos de entrada.
package br.edu.ifpe.projeto_final_print_flow.ui.format

import java.text.NumberFormat
import java.util.Locale

object FieldFormatters {
    fun digitsOnly(value: String): String = value.filter(Char::isDigit)

    fun normalizePhone(value: String): String = digitsOnly(value)

    fun formatPhone(value: String): String {
        val digits = digitsOnly(value).take(11)
        return when (digits.length) {
            0 -> ""
            in 1..2 -> "(${digits}"
            in 3..6 -> "(${digits.take(2)}) ${digits.drop(2)}"
            in 7..10 -> {
                val prefixLength = if (digits.length == 11) 5 else 4
                "(${digits.take(2)}) ${digits.drop(2).take(prefixLength)}-${digits.drop(2 + prefixLength)}"
            }
            11 -> "(${digits.take(2)}) ${digits.drop(2).take(5)}-${digits.drop(7)}"
            else -> digits
        }
    }

    fun isValidPhone(value: String): Boolean {
        val digits = normalizePhone(value)
        return digits.length == 10 || digits.length == 11
    }

    fun isValidEmail(value: String): Boolean {
        val email = value.trim()
        return email.matches(Regex("^[A-Za-z0-9.!#\\$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$"))
    }

    fun formatCents(cents: Long): String {
        val safeCents = cents.coerceAtLeast(0L)
        val number = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        number.maximumFractionDigits = 2
        number.minimumFractionDigits = 2
        return number.format(safeCents / 100.0)
    }

    fun centsFromDigits(digits: String): Long =
        digits.filter(Char::isDigit).take(12).toLongOrNull() ?: 0L

    fun doubleFromCents(cents: Long): Double = cents / 100.0
}
