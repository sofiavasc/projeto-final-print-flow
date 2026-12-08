package br.edu.ifpe.projeto_final_print_flow

import br.edu.ifpe.projeto_final_print_flow.ui.format.FieldFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldFormattersTest {
    @Test
    fun phone_mask_and_normalization() {
        assertEquals("", FieldFormatters.formatPhone(""))
        assertEquals("(11) 99999-9999", FieldFormatters.formatPhone("11999999999"))
        assertEquals("(11) 3333-4444", FieldFormatters.formatPhone("1133334444"))
        assertEquals("11999999999", FieldFormatters.normalizePhone("(11) 99999-9999"))
        assertTrue(FieldFormatters.isValidPhone("11999999999"))
        assertTrue(FieldFormatters.isValidPhone("1133334444"))
        assertFalse(FieldFormatters.isValidPhone("123"))
    }

    @Test
    fun cents_format_and_conversion() {
        assertEquals(1234L, FieldFormatters.centsFromDigits("1234"))
        assertEquals(12.34, FieldFormatters.doubleFromCents(1234L), 0.0001)
        assertTrue(FieldFormatters.formatCents(123456).contains("1.234,56"))
    }

    @Test
    fun email_validation() {
        assertTrue(FieldFormatters.isValidEmail("contato@empresa.com.br"))
        assertFalse(FieldFormatters.isValidEmail("contato"))
        assertFalse(FieldFormatters.isValidEmail("@empresa.com"))
    }

    @Test
    fun quantity_digits_only() {
        assertEquals("123", FieldFormatters.digitsOnly("a1-2 3"))
    }
}
