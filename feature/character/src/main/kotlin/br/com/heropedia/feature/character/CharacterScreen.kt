package br.com.heropedia.feature.character

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.heropedia.core.designsystem.CharacterImage
import br.com.heropedia.core.designsystem.HeroAnimation
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.HeroIcons
import br.com.heropedia.core.designsystem.LoadingState
import br.com.heropedia.core.designsystem.MessageState
import br.com.heropedia.core.designsystem.OneShotAnimation
import br.com.heropedia.core.designsystem.OverlayIconButton
import br.com.heropedia.core.designsystem.PowerRadar
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.core.designsystem.SecondaryButton
import br.com.heropedia.core.designsystem.color
import br.com.heropedia.core.designsystem.label
import br.com.heropedia.core.model.Biography
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.WorkType
import kotlinx.coroutines.launch

data class CharacterActions(
    val onBack: () -> Unit = {},
    val onChallenge: () -> Unit = {},
    val onFavorite: () -> Unit = {},
    val onFilter: (WorkType?) -> Unit = {},
    val onToggleDone: (String) -> Unit = {},
    val onRetry: () -> Unit = {},
    val onRetryWorks: () -> Unit = {},
)

@Composable
fun CharacterRoute(characterId: Int, onBack: () -> Unit, onChallenge: (Int) -> Unit) {
    val viewModel = hiltViewModel<CharacterViewModel, CharacterViewModel.Factory> { it.create(characterId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CharacterScreen(
        state,
        CharacterActions(
            onBack = onBack,
            onChallenge = { onChallenge(characterId) },
            onFavorite = viewModel::toggleFavorite,
            onFilter = viewModel::setFilter,
            onToggleDone = viewModel::toggleDone,
            onRetry = viewModel::load,
            onRetryWorks = viewModel::retryWorks,
        ),
    )
}

/** Itens da lista antes da primeira obra: capa, poderes, sobre e cabeçalho da trilha. */
private const val ITEMS_BEFORE_WORKS = 4

@Composable
fun CharacterScreen(state: CharacterUiState, actions: CharacterActions, firstVisibleItem: Int = 0) {
    val character = when (val loaded = state.character) {
        Loadable.Loading -> return LoadingState()
        Loadable.Failed -> return MessageState(
            stringResource(R.string.error_characters),
            Modifier.fillMaxSize(),
            action = stringResource(R.string.retry) to actions.onRetry,
        )
        is Loadable.Ready -> loaded.value
    }
    val list = rememberLazyListState(firstVisibleItem)
    val scope = rememberCoroutineScope()
    val belowTopBar = with(LocalDensity.current) {
        (WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 84.dp).roundToPx()
    }
    val trail = (state.trail as? Loadable.Ready)?.value
    val stops = remember(trail) {
        trail?.years.orEmpty().flatMap { year -> year.works.mapIndexed { i, work -> TrailStop(work, i == 0) } }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(
                bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
        ) {
            item { Cover(character, state.favorite, actions) }
            item { Powers(character) }
            item { About(character) }
            item {
                TrailHeader(state, actions, onGoToNext = {
                    val index = stops.indexOfFirst { it.work.id == trail?.nextId }
                    if (index >= 0) scope.launch { list.animateScrollToItem(ITEMS_BEFORE_WORKS + index, -belowTopBar) }
                })
            }
            items(stops, key = { it.work.id }) { stop ->
                TrailStopRow(
                    stop = stop,
                    done = stop.work.id in state.done,
                    here = stop.work.id == trail?.nextId,
                    started = trail?.started == true,
                    onToggleDone = { actions.onToggleDone(stop.work.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
        val pastCover by remember { derivedStateOf { list.firstVisibleItemIndex > 0 } }
        TopBar(character.name, visible = pastCover, actions.onBack)
    }
}

/** Só o botão sobre a capa; depois dela ganha fundo e o nome, para não cobrir a lista. */
@Composable
private fun TopBar(title: String, visible: Boolean, onBack: () -> Unit) {
    val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "barra")
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(HeroColors.Night, alpha = alpha) }
            .statusBarsPadding()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OverlayIconButton(HeroIcons.Back, stringResource(R.string.back), onBack)
        if (visible) {
            Text(
                title,
                Modifier.graphicsLayer { this.alpha = alpha },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Cover(character: Character, favorite: Boolean, actions: CharacterActions) {
    Box(Modifier.fillMaxWidth().height(540.dp)) {
        CharacterImage(character.imageUrl, character.name, Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to HeroColors.Night.copy(alpha = .4f),
                    .25f to Color.Transparent,
                    .55f to HeroColors.Night.copy(alpha = .3f),
                    .85f to HeroColors.Night.copy(alpha = .94f),
                    1f to HeroColors.Night,
                ),
            ),
        )
        FavoriteButton(favorite, actions.onFavorite, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp))
        Column(
            Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val color = character.alignment.color
            Text(
                stringResource(character.alignment.label),
                Modifier
                    .clip(CircleShape)
                    .background(HeroColors.Night.copy(alpha = .6f))
                    .border(1.5.dp, color, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelMedium,
                color = color,
            )
            Text(character.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall)
            character.fullName?.takeIf { it != character.name }?.let {
                Text(it, style = MaterialTheme.typography.bodyLarge, color = HeroColors.TextMuted)
            }
            character.brazilianName?.let {
                Text(stringResource(R.string.brazilian_name, it), style = MaterialTheme.typography.bodyLarge)
            }
            SecondaryButton(
                stringResource(R.string.challenge),
                actions.onChallenge,
                Modifier.padding(top = 6.dp),
                icon = HeroIcons.Arena,
            )
        }
    }
}

@Composable
private fun FavoriteButton(favorite: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    var celebrating by remember { mutableStateOf(false) }
    Box(modifier.size(48.dp), contentAlignment = Alignment.Center) {
        OverlayIconButton(
            icon = if (favorite) HeroIcons.HeartFilled else HeroIcons.Heart,
            description = stringResource(if (favorite) R.string.favorite_remove else R.string.favorite_add),
            onClick = {
                celebrating = !favorite
                onToggle()
            },
            tint = if (favorite) HeroColors.Pink else HeroColors.Text,
        )
        if (celebrating) {
            OneShotAnimation(HeroAnimation.FAVORITE, Modifier.requiredSize(120.dp)) { celebrating = false }
        }
    }
}

@Composable
private fun Powers(character: Character) {
    Column(Modifier.padding(horizontal = 20.dp).padding(top = 32.dp)) {
        SectionTitle(stringResource(R.string.powers))
        PowerRadar(character.stats, character.alignment.color, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun About(character: Character) {
    val facts = listOf(
        R.string.publisher to character.publisher,
        R.string.first_appearance to character.firstAppearance,
        R.string.occupation to character.occupation,
        R.string.affiliation to character.affiliation,
        R.string.base to character.base,
        R.string.place_of_birth to character.placeOfBirth,
        R.string.race to character.race,
        R.string.height_weight to listOfNotNull(character.height, character.weight).joinToString(" · ").ifEmpty { null },
        R.string.aliases to character.aliases.joinToString(", ").ifEmpty { null },
    ).mapNotNull { (label, value) -> value?.let { label to it } }
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.padding(horizontal = 20.dp).padding(top = 28.dp)) {
        SectionTitle(stringResource(R.string.about))
        Column(
            Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(HeroColors.Surface)
                .animateContentSize()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            character.biography?.let { Summary(it, expanded) }
            facts.take(if (expanded) facts.size else COLLAPSED_FACTS).forEach { (label, value) ->
                Column {
                    Text(stringResource(label), style = MaterialTheme.typography.bodySmall, color = HeroColors.TextMuted)
                    Text(value, style = MaterialTheme.typography.bodyLarge, maxLines = if (expanded) Int.MAX_VALUE else 2)
                }
            }
            if (facts.size > COLLAPSED_FACTS) {
                TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(if (expanded) R.string.about_less else R.string.about_more))
                }
            }
        }
    }
}

/** A licença da Wikipédia pede crédito e link, por isso a fonte aparece mesmo com o texto recolhido. */
@Composable
private fun Summary(biography: Biography, expanded: Boolean) {
    val uriHandler = LocalUriHandler.current
    Column {
        Text(
            biography.text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_SUMMARY_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        // Sem navegador instalado, abrir o link lança exceção.
        TextButton(
            onClick = { runCatching { uriHandler.openUri(biography.sourceUrl) } },
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(stringResource(R.string.biography_source), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private const val COLLAPSED_SUMMARY_LINES = 5
private const val COLLAPSED_FACTS = 3

@Composable
internal fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
}
