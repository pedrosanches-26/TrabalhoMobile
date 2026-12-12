package br.com.pratodasemana.domain.model

/** Falhas que a camada de dados pode devolver, sem expor detalhes de HTTP ou de JSON. */
sealed class DataError : Exception() {
    /** Sem internet ou servidor inacessível. */
    class NoConnection : DataError()

    /** O item pedido não existe (ex.: receita removida da API). */
    class NotFound : DataError()

    /** Resposta inesperada do servidor (erro 5xx, JSON inválido etc.). */
    class Unexpected : DataError()
}
