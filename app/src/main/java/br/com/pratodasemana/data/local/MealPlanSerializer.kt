package br.com.pratodasemana.data.local

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

/** Ensina o DataStore a ler e gravar o plano como JSON usando kotlinx.serialization. */
object MealPlanSerializer : Serializer<MealPlanRecord> {

    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue: MealPlanRecord = MealPlanRecord()

    override suspend fun readFrom(input: InputStream): MealPlanRecord =
        try {
            json.decodeFromString(MealPlanRecord.serializer(), input.readBytes().decodeToString())
        } catch (exception: SerializationException) {
            throw CorruptionException("Arquivo do plano semanal inválido", exception)
        }

    override suspend fun writeTo(t: MealPlanRecord, output: OutputStream) {
        output.write(json.encodeToString(MealPlanRecord.serializer(), t).encodeToByteArray())
    }
}
