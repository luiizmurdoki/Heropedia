package br.com.heropedia.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.search

/** Busca, filtro por lado e grade. Usado em Explorar e na escolha de lutador da Arena. */
@Composable
fun CharacterBrowser(
    characters: List<Character>,
    onSelect: (Character) -> Unit,
    modifier: Modifier = Modifier,
    initialQuery: String = "",
    bottomPadding: PaddingValues = PaddingValues(),
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var alignment by rememberSaveable { mutableStateOf<Alignment?>(null) }
    val found = remember(characters, query, alignment) { characters.search(query, alignment) }

    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HeroSearchField(query, { query = it }, Modifier.padding(horizontal = 20.dp))
        FilterRow(
            options = listOf(
                null to stringResource(R.string.filter_all),
                Alignment.HERO to stringResource(R.string.filter_heroes),
                Alignment.VILLAIN to stringResource(R.string.filter_villains),
                Alignment.NEUTRAL to stringResource(R.string.filter_neutral),
            ),
            selected = alignment,
            onSelect = { alignment = it },
        )
        if (found.isEmpty()) {
            MessageState(stringResource(R.string.empty_search), animation = HeroAnimation.EMPTY_SEARCH)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(104.dp),
                contentPadding = PaddingValues(
                    start = 20.dp, end = 20.dp, bottom = 20.dp + bottomPadding.calculateBottomPadding(),
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        pluralStringResource(R.plurals.results, found.size, found.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = HeroColors.TextMuted,
                    )
                }
                items(found, key = { it.id }) { CharacterCard(it, onClick = { onSelect(it) }) }
            }
        }
    }
}
