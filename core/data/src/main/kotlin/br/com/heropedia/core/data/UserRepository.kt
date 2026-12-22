package br.com.heropedia.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** O que a pessoa marcou. Fica só no aparelho. */
interface UserRepository {
    val favorites: Flow<Set<Int>>

    /** Obras vistas, jogadas ou lidas. Vale para todos os personagens que aparecem nelas. */
    val doneWorks: Flow<Set<String>>

    suspend fun toggleFavorite(characterId: Int)
    suspend fun toggleDone(workId: String)
}

@Singleton
class DataStoreUserRepository @Inject constructor(
    private val store: DataStore<Preferences>,
) : UserRepository {
    override val favorites = store.data.map { prefs ->
        prefs[FAVORITES].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }
    override val doneWorks = store.data.map { it[DONE].orEmpty() }

    override suspend fun toggleFavorite(characterId: Int) = toggle(FAVORITES, characterId.toString())
    override suspend fun toggleDone(workId: String) = toggle(DONE, workId)

    private suspend fun toggle(key: Preferences.Key<Set<String>>, value: String) {
        store.edit { prefs ->
            val current = prefs[key].orEmpty()
            prefs[key] = if (value in current) current - value else current + value
        }
    }

    private companion object {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val DONE = stringSetPreferencesKey("done_works")
    }
}
