package br.com.heropedia.core.data

import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Cache simples em arquivos JSON. Arquivo corrompido conta como ausente. */
class JsonFileCache(
    private val dir: File,
    private val json: Json,
    private val io: CoroutineDispatcher,
    private val now: () -> Long = System::currentTimeMillis,
) {
    suspend fun <T> read(key: String, serializer: KSerializer<T>, maxAgeMs: Long = Long.MAX_VALUE): T? =
        withContext(io) {
            val file = File(dir, "$key.json")
            if (!file.exists() || now() - file.lastModified() > maxAgeMs) return@withContext null
            try {
                json.decodeFromString(serializer, file.readText())
            } catch (_: SerializationException) {
                null
            }
        }

    suspend fun <T> write(key: String, serializer: KSerializer<T>, value: T) = withContext(io) {
        dir.mkdirs()
        val temp = File(dir, "$key.tmp")
        temp.writeText(json.encodeToString(serializer, value))
        temp.renameTo(File(dir, "$key.json"))
        Unit
    }
}
