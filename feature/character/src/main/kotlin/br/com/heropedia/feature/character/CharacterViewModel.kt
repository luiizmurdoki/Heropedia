package br.com.heropedia.feature.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.UserRepository
import br.com.heropedia.core.data.WorksRepository
import br.com.heropedia.core.data.loadable
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.Trail
import br.com.heropedia.core.model.Work
import br.com.heropedia.core.model.WorkType
import br.com.heropedia.core.model.buildTrail
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CharacterUiState(
    val character: Loadable<Character> = Loadable.Loading,
    val trail: Loadable<Trail> = Loadable.Loading,
    val availableTypes: Set<WorkType> = emptySet(),
    val filter: WorkType? = null,
    val done: Set<String> = emptySet(),
    val favorite: Boolean = false,
)

@HiltViewModel(assistedFactory = CharacterViewModel.Factory::class)
class CharacterViewModel @AssistedInject constructor(
    @Assisted private val characterId: Int,
    private val characters: CharacterRepository,
    private val works: WorksRepository,
    private val user: UserRepository,
) : ViewModel() {
    private val character = MutableStateFlow<Loadable<Character>>(Loadable.Loading)
    private val allWorks = MutableStateFlow<Loadable<List<Work>>>(Loadable.Loading)
    private val filter = MutableStateFlow<WorkType?>(null)

    val state: StateFlow<CharacterUiState> =
        combine(character, allWorks, filter, user.doneWorks, user.favorites) { character, works, filter, done, favorites ->
            CharacterUiState(
                character = character,
                trail = when (works) {
                    is Loadable.Ready -> Loadable.Ready(buildTrail(works.value, done, filter))
                    Loadable.Failed -> Loadable.Failed
                    Loadable.Loading -> Loadable.Loading
                },
                availableTypes = (works as? Loadable.Ready)?.value.orEmpty().map { it.type }.toSet(),
                filter = filter,
                done = done,
                favorite = characterId in favorites,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CharacterUiState())

    init {
        load()
    }

    fun load() {
        character.value = Loadable.Loading
        viewModelScope.launch {
            val loaded = loadable { characters.byId(characterId) ?: error("Personagem $characterId não existe") }
            character.value = loaded
            if (loaded is Loadable.Ready) fetchWorks(loaded.value)
        }
    }

    fun retryWorks() {
        val current = (character.value as? Loadable.Ready)?.value ?: return
        viewModelScope.launch { fetchWorks(current) }
    }

    private suspend fun fetchWorks(of: Character) {
        allWorks.value = Loadable.Loading
        allWorks.value = loadable { works.worksOf(of) }
    }

    fun setFilter(type: WorkType?) {
        filter.value = type
    }

    fun toggleFavorite() {
        viewModelScope.launch { user.toggleFavorite(characterId) }
    }

    fun toggleDone(workId: String) {
        viewModelScope.launch { user.toggleDone(workId) }
    }

    @AssistedFactory
    interface Factory {
        fun create(characterId: Int): CharacterViewModel
    }
}
