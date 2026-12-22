package br.com.heropedia.core.data

import br.com.heropedia.core.model.Loadable
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Transforma falhas de rede em estado de tela. Qualquer outro erro é defeito e deve aparecer. */
suspend fun <T> loadable(block: suspend () -> T): Loadable<T> = try {
    Loadable.Ready(block())
} catch (_: IOException) {
    Loadable.Failed
} catch (_: HttpException) {
    Loadable.Failed
} catch (_: SerializationException) {
    Loadable.Failed
}
