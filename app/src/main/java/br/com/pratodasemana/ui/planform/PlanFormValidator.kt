package br.com.pratodasemana.ui.planform

import br.com.pratodasemana.domain.model.WeekDay

enum class FieldError {
    REQUIRED,
    NOT_A_NUMBER,
    OUT_OF_RANGE,
    TOO_LONG,
}

data class PlanFormErrors(
    val day: FieldError? = null,
    val servings: FieldError? = null,
    val note: FieldError? = null,
) {
    val hasErrors: Boolean get() = day != null || servings != null || note != null
}

/** Regras do formulário de agendamento. É uma função pura, testada em `PlanFormValidatorTest`. */
object PlanFormValidator {
    const val MIN_SERVINGS = 1
    const val MAX_SERVINGS = 20
    const val MAX_NOTE_LENGTH = 120

    fun validate(day: WeekDay?, servingsText: String, note: String): PlanFormErrors {
        val servingsTrimmed = servingsText.trim()
        val servings = servingsTrimmed.toIntOrNull()
        return PlanFormErrors(
            day = if (day == null) FieldError.REQUIRED else null,
            servings = when {
                servingsTrimmed.isEmpty() -> FieldError.REQUIRED
                servings == null -> FieldError.NOT_A_NUMBER
                servings !in MIN_SERVINGS..MAX_SERVINGS -> FieldError.OUT_OF_RANGE
                else -> null
            },
            note = if (note.trim().length > MAX_NOTE_LENGTH) FieldError.TOO_LONG else null,
        )
    }
}
