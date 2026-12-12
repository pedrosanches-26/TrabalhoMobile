package br.com.pratodasemana.ui.common

import androidx.annotation.StringRes
import br.com.pratodasemana.R
import br.com.pratodasemana.domain.model.DataError

/** Motivo de erro que a tela sabe exibir. Mantém a UI independente dos detalhes da camada de dados. */
enum class ErrorReason(@param:StringRes val messageRes: Int) {
    NO_CONNECTION(R.string.error_no_connection),
    NOT_FOUND(R.string.error_not_found),
    UNEXPECTED(R.string.error_unexpected),
}

fun DataError.toErrorReason(): ErrorReason = when (this) {
    is DataError.NoConnection -> ErrorReason.NO_CONNECTION
    is DataError.NotFound -> ErrorReason.NOT_FOUND
    is DataError.Unexpected -> ErrorReason.UNEXPECTED
}
