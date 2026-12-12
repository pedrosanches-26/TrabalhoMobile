package br.com.pratodasemana.ui

import br.com.pratodasemana.domain.model.WeekDay
import br.com.pratodasemana.ui.planform.FieldError
import br.com.pratodasemana.ui.planform.PlanFormValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlanFormValidatorTest {

    @Test
    fun `formulario valido nao tem erros`() {
        val errors = PlanFormValidator.validate(WeekDay.MONDAY, "4", "Sem cebola")
        assertFalse(errors.hasErrors)
    }

    @Test
    fun `dia e porcoes sao obrigatorios`() {
        val errors = PlanFormValidator.validate(null, " ", "")
        assertEquals(FieldError.REQUIRED, errors.day)
        assertEquals(FieldError.REQUIRED, errors.servings)
    }

    @Test
    fun `porcoes fora do intervalo sao rejeitadas`() {
        assertEquals(FieldError.OUT_OF_RANGE, PlanFormValidator.validate(WeekDay.MONDAY, "0", "").servings)
        assertEquals(FieldError.OUT_OF_RANGE, PlanFormValidator.validate(WeekDay.MONDAY, "21", "").servings)
        assertEquals(FieldError.NOT_A_NUMBER, PlanFormValidator.validate(WeekDay.MONDAY, "a", "").servings)
    }

    @Test
    fun `observacao longa demais e rejeitada`() {
        val note = "x".repeat(PlanFormValidator.MAX_NOTE_LENGTH + 1)
        assertEquals(FieldError.TOO_LONG, PlanFormValidator.validate(WeekDay.MONDAY, "2", note).note)
    }
}
