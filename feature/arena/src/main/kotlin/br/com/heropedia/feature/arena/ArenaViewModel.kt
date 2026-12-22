package br.com.heropedia.feature.arena

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.loadable
import br.com.heropedia.core.model.BattleResult
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.battle
import br.com.heropedia.core.model.famous
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Corner { LEFT, RIGHT }

enum class Phase { PREPARING, FIGHTING, FINISHED }

data class ArenaUiState(
    val left: Character,
    val right: Character,
    val roster: List<Character>,
    val choosing: Corner? = null,
    val bet: Int? = null,
    val phase: Phase = Phase.PREPARING,
) {
    val result: BattleResult? get() = if (phase == Phase.FINISHED) battle(left, right) else null
}

@HiltViewModel(assistedFactory = ArenaViewModel.Factory::class)
class ArenaViewModel @AssistedInject constructor(
    @Assisted private val challengerId: Int?,
    private val repository: CharacterRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<Loadable<ArenaUiState>>(Loadable.Loading)
    val state: StateFlow<Loadable<ArenaUiState>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = Loadable.Loading
        viewModelScope.launch {
            _state.value = loadable {
                val roster = repository.all()
                val left = roster.firstOrNull { it.id == challengerId } ?: roster.famous().first()
                ArenaUiState(left, randomRival(roster, left.id), roster)
            }
        }
    }

    fun choose(corner: Corner?) = change { it.copy(choosing = corner) }

    fun pick(character: Character) = change {
        when (it.choosing) {
            Corner.LEFT -> it.copy(left = character)
            Corner.RIGHT -> it.copy(right = character)
            null -> it
        }.reset()
    }

    fun shuffleRival() = change { it.copy(right = randomRival(it.roster, it.left.id, it.right.id)).reset() }

    fun bet(characterId: Int) = change { it.copy(bet = if (it.bet == characterId) null else characterId) }

    fun fight() {
        change { it.copy(phase = Phase.FIGHTING) }
        viewModelScope.launch {
            delay(IMPACT_MS)
            change { if (it.phase == Phase.FIGHTING) it.copy(phase = Phase.FINISHED) else it }
        }
    }

    private fun ArenaUiState.reset() = copy(choosing = null, bet = null, phase = Phase.PREPARING)

    private fun randomRival(roster: List<Character>, vararg except: Int): Character =
        roster.famous().filter { it.id !in except }.let { it[Random.nextInt(it.size)] }

    private fun change(transform: (ArenaUiState) -> ArenaUiState) = _state.update {
        if (it is Loadable.Ready) Loadable.Ready(transform(it.value)) else it
    }

    @AssistedFactory
    interface Factory {
        fun create(challengerId: Int?): ArenaViewModel
    }

    private companion object {
        /** Duração da animação de impacto (70 quadros a 60 fps). */
        const val IMPACT_MS = 1_170L
    }
}
