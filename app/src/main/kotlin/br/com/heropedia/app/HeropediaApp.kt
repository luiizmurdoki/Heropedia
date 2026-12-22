package br.com.heropedia.app

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.HeroIcons
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.feature.arena.ArenaRoute
import br.com.heropedia.feature.character.CharacterRoute
import br.com.heropedia.feature.collection.CollectionRoute
import br.com.heropedia.feature.home.ExploreRoute
import br.com.heropedia.feature.home.HomeRoute
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey
@Serializable data object ExploreKey : NavKey
@Serializable data class ArenaKey(val challengerId: Int? = null) : NavKey
@Serializable data object CollectionKey : NavKey
@Serializable data class CharacterKey(val id: Int) : NavKey

enum class Tab(@param:StringRes val label: Int, val icon: ImageVector, val key: NavKey) {
    HOME(R.string.tab_home, HeroIcons.Home, HomeKey),
    EXPLORE(R.string.tab_explore, HeroIcons.Search, ExploreKey),
    ARENA(R.string.tab_arena, HeroIcons.Arena, ArenaKey()),
    COLLECTION(R.string.tab_collection, HeroIcons.Heart, CollectionKey),
    ;

    companion object {
        fun of(key: NavKey?): Tab? = when (key) {
            HomeKey -> HOME
            ExploreKey -> EXPLORE
            is ArenaKey -> ARENA
            CollectionKey -> COLLECTION
            else -> null
        }
    }
}

/** Trocar de aba volta ao Início por baixo, então "voltar" sempre passa por ele antes de sair. */
internal fun MutableList<NavKey>.switchTo(tab: Tab) {
    if (Tab.of(lastOrNull()) == tab) return
    while (size > 1) removeAt(lastIndex)
    if (tab != Tab.HOME) add(tab.key)
}

@Composable
fun HeropediaApp() {
    val stack = rememberNavBackStack(HomeKey)
    val open: (Int) -> Unit = { stack.add(CharacterKey(it)) }
    val challenge: (Int) -> Unit = { stack.add(ArenaKey(it)) }
    val current = Tab.of(stack.lastOrNull())

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = { if (current != null) HeroNavigationBar(current) { stack.switchTo(it) } },
    ) { padding ->
        NavDisplay(
            backStack = stack,
            onBack = { stack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<HomeKey> { HomeRoute(padding, open, challenge, onSearch = { stack.switchTo(Tab.EXPLORE) }) }
                entry<ExploreKey> { ExploreRoute(padding, open) }
                entry<ArenaKey> { ArenaRoute(it.challengerId, padding) }
                entry<CollectionKey> { CollectionRoute(padding, open, onExplore = { stack.switchTo(Tab.EXPLORE) }) }
                entry<CharacterKey> { CharacterRoute(it.id, onBack = { stack.removeLastOrNull() }, challenge) }
            },
        )
    }
}

@Composable
fun HeroNavigationBar(current: Tab, onSelect: (Tab) -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to Color.Transparent, .55f to HeroColors.Night))
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Row(
            Modifier
                .widthIn(max = 480.dp)
                .clip(shape)
                .background(HeroColors.Surface)
                .border(1.dp, HeroColors.SurfaceHigh, shape)
                .padding(6.dp)
                .selectableGroup(),
        ) {
            Tab.entries.forEach { tab ->
                val selected = tab == current
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .selectable(selected, role = Role.Tab) { onSelect(tab) }
                        .background(if (selected) HeroColors.SurfaceHigh else Color.Transparent)
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                ) {
                    val color = if (selected) HeroColors.Text else HeroColors.TextMuted
                    Icon(tab.icon, null, Modifier.size(21.dp), tint = color)
                    Text(stringResource(tab.label), style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
                }
            }
        }
    }
}
