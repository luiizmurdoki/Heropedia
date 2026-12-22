package br.com.heropedia.feature.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.UserRepository
import br.com.heropedia.core.data.loadable
import br.com.heropedia.core.designsystem.CharacterCard
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.LoadingState
import br.com.heropedia.core.designsystem.MessageState
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CollectionContent(val favorites: List<Character>, val doneCount: Int)

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val repository: CharacterRepository,
    user: UserRepository,
) : ViewModel() {
    private val characters = MutableStateFlow<Loadable<List<Character>>>(Loadable.Loading)

    val state: StateFlow<Loadable<CollectionContent>> =
        combine(characters, user.favorites, user.doneWorks) { all, favorites, done ->
            when (all) {
                is Loadable.Ready -> Loadable.Ready(CollectionContent(all.value.filter { it.id in favorites }, done.size))
                Loadable.Failed -> Loadable.Failed
                Loadable.Loading -> Loadable.Loading
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Loadable.Loading)

    init {
        load()
    }

    fun load() {
        characters.value = Loadable.Loading
        viewModelScope.launch { characters.value = loadable { repository.all() } }
    }
}

@Composable
fun CollectionRoute(
    padding: PaddingValues,
    onOpen: (Int) -> Unit,
    onExplore: () -> Unit,
    viewModel: CollectionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectionScreen(state, padding, onOpen, onExplore, viewModel::load)
}

@Composable
fun CollectionScreen(
    state: Loadable<CollectionContent>,
    padding: PaddingValues,
    onOpen: (Int) -> Unit,
    onExplore: () -> Unit,
    onRetry: () -> Unit,
) {
    val content = when (state) {
        Loadable.Loading -> return LoadingState()
        Loadable.Failed -> return MessageState(
            stringResource(R.string.error_characters),
            Modifier.fillMaxSize(),
            action = stringResource(R.string.retry) to onRetry,
        )
        is Loadable.Ready -> state.value
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(104.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, padding.calculateBottomPadding() + 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.collection_title),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.displaySmall,
                )
                if (content.doneCount > 0) {
                    Text(
                        pluralStringResource(R.plurals.collection_done, content.doneCount, content.doneCount),
                        style = MaterialTheme.typography.bodyLarge,
                        color = HeroColors.Amber,
                    )
                }
            }
        }
        if (content.favorites.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                MessageState(
                    stringResource(R.string.collection_empty),
                    action = stringResource(R.string.collection_explore) to onExplore,
                )
            }
        } else {
            items(content.favorites, key = { it.id }) { CharacterCard(it, { onOpen(it.id) }) }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                stringResource(R.string.credits),
                Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.bodySmall,
                color = HeroColors.TextMuted,
            )
        }
    }
}
