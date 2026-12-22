package br.com.heropedia.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.heropedia.core.designsystem.CharacterBrowser
import br.com.heropedia.core.designsystem.CharacterCard
import br.com.heropedia.core.designsystem.CharacterImage
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.HeroIcons
import br.com.heropedia.core.designsystem.LoadingState
import br.com.heropedia.core.designsystem.MessageState
import br.com.heropedia.core.designsystem.PrimaryButton
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.core.designsystem.SecondaryButton
import br.com.heropedia.core.designsystem.color
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.famous
import br.com.heropedia.core.model.featuredOn
import br.com.heropedia.core.model.Alignment as Side
import java.time.LocalDate

@Composable
fun HomeRoute(
    padding: PaddingValues,
    onOpen: (Int) -> Unit,
    onChallenge: (Int) -> Unit,
    onSearch: () -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state, LocalDate.now().toEpochDay(), padding, onOpen, onChallenge, onSearch, viewModel::load)
}

@Composable
fun HomeScreen(
    state: Loadable<List<Character>>,
    today: Long,
    padding: PaddingValues,
    onOpen: (Int) -> Unit,
    onChallenge: (Int) -> Unit,
    onSearch: () -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        Loadable.Loading -> LoadingState()
        Loadable.Failed -> CatalogError(onRetry)
        is Loadable.Ready -> {
            val famous = remember(state) { state.value.famous() }
            val featured = remember(state, today) { state.value.featuredOn(today) }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 24.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                if (featured != null) item { Featured(featured, onOpen, onChallenge, onSearch) }
                item { CharacterRow(R.string.popular, famous.filter { it.id != featured?.id }, onOpen) }
                item {
                    CharacterRow(R.string.filter_villains, famous.filter { it.alignment == Side.VILLAIN }, onOpen)
                }
            }
        }
    }
}

@Composable
private fun Featured(character: Character, onOpen: (Int) -> Unit, onChallenge: (Int) -> Unit, onSearch: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(580.dp)) {
        CharacterImage(character.imageUrl, null, Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to HeroColors.Night.copy(alpha = .55f),
                    .3f to Color.Transparent,
                    .55f to HeroColors.Night.copy(alpha = .35f),
                    .82f to HeroColors.Night.copy(alpha = .94f),
                    1f to HeroColors.Night,
                ),
            ),
        )
        Row(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(CircleShape)
                .background(HeroColors.Night.copy(alpha = .7f))
                .border(1.dp, HeroColors.Text.copy(alpha = .25f), CircleShape)
                .clickable(role = Role.Button, onClick = onSearch)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(HeroIcons.Search, null, Modifier.size(20.dp), tint = HeroColors.Text)
            Text(stringResource(R.string.search_hint), style = MaterialTheme.typography.bodyLarge, color = HeroColors.TextMuted)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp)) {
            Text(
                stringResource(R.string.featured_today),
                style = MaterialTheme.typography.labelLarge,
                color = character.alignment.color,
            )
            Text(character.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall)
            val details = listOfNotNull(character.fullName?.takeIf { it != character.name }, character.publisher)
            if (details.isNotEmpty()) {
                Text(details.joinToString(" · "), style = MaterialTheme.typography.bodyLarge, color = HeroColors.TextMuted)
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(stringResource(R.string.see_character), { onOpen(character.id) })
                SecondaryButton(stringResource(R.string.challenge), { onChallenge(character.id) }, icon = HeroIcons.Arena)
            }
        }
    }
}

@Composable
private fun CharacterRow(title: Int, characters: List<Character>, onOpen: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            stringResource(title),
            Modifier.padding(horizontal = 20.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(characters, key = { it.id }) { CharacterCard(it, { onOpen(it.id) }, Modifier.width(132.dp)) }
        }
    }
}

@Composable
fun ExploreRoute(padding: PaddingValues, onOpen: (Int) -> Unit, viewModel: CatalogViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExploreScreen(state, padding, onOpen, viewModel::load)
}

@Composable
fun ExploreScreen(
    state: Loadable<List<Character>>,
    padding: PaddingValues,
    onOpen: (Int) -> Unit,
    onRetry: () -> Unit,
    initialQuery: String = "",
) {
    when (state) {
        Loadable.Loading -> LoadingState()
        Loadable.Failed -> CatalogError(onRetry)
        is Loadable.Ready -> CharacterBrowser(
            state.value,
            onSelect = { onOpen(it.id) },
            modifier = Modifier.statusBarsPadding().padding(top = 12.dp),
            initialQuery = initialQuery,
            bottomPadding = padding,
        )
    }
}

@Composable
private fun CatalogError(onRetry: () -> Unit) {
    MessageState(
        stringResource(R.string.error_characters),
        Modifier.fillMaxSize(),
        action = stringResource(R.string.retry) to onRetry,
    )
}
