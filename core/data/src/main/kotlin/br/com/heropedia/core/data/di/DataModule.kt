package br.com.heropedia.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import br.com.heropedia.core.data.BuildConfig
import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.DataStoreUserRepository
import br.com.heropedia.core.data.DefaultCharacterRepository
import br.com.heropedia.core.data.DefaultWorksRepository
import br.com.heropedia.core.data.JsonFileCache
import br.com.heropedia.core.data.PortugueseSheets
import br.com.heropedia.core.data.UserRepository
import br.com.heropedia.core.data.WorksRepository
import br.com.heropedia.core.data.remote.CharacterApi
import br.com.heropedia.core.data.remote.PosterApi
import br.com.heropedia.core.data.remote.WikidataApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {
    private const val CHARACTERS_URL = "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/"
    private const val WIKIDATA_URL = "https://query.wikidata.org/"

    /** O Wikidata recusa clientes que não se identificam. */
    private const val USER_AGENT = "Heropedia/2.0 (Android)"

    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    @Provides
    @Singleton
    fun okHttp(): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(65, TimeUnit.SECONDS)
        .addInterceptor { it.proceed(it.request().newBuilder().header("User-Agent", USER_AGENT).build()) }
        .build()

    private fun retrofit(url: String, client: OkHttpClient, json: Json) = Retrofit.Builder()
        .baseUrl(url)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun characterApi(client: OkHttpClient, json: Json): CharacterApi =
        retrofit(CHARACTERS_URL, client, json).create()

    @Provides
    @Singleton
    fun wikidataApi(client: OkHttpClient, json: Json): WikidataApi =
        retrofit(WIKIDATA_URL, client, json).create()

    @Provides
    @Singleton
    fun cache(@ApplicationContext context: Context, json: Json) =
        JsonFileCache(File(context.filesDir, "cache-v2"), json, Dispatchers.IO)

    @Provides
    @Singleton
    fun portugueseSheets(@ApplicationContext context: Context, json: Json) =
        PortugueseSheets(json, Dispatchers.IO) { context.assets.open("fichas-pt.json") }

    @Provides
    @Singleton
    fun dataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("user") }

    @Provides
    @Singleton
    fun characters(impl: DefaultCharacterRepository): CharacterRepository = impl

    @Provides
    @Singleton
    fun works(wikidata: WikidataApi, client: OkHttpClient, json: Json, cache: JsonFileCache): WorksRepository {
        val server = BuildConfig.SERVER_URL
        val posters: PosterApi? = server.takeIf { it.isNotBlank() }
            ?.let { retrofit(it.trimEnd('/') + "/", client, json).create() }
        return DefaultWorksRepository(wikidata, posters, cache)
    }

    @Provides
    @Singleton
    fun user(impl: DataStoreUserRepository): UserRepository = impl
}
