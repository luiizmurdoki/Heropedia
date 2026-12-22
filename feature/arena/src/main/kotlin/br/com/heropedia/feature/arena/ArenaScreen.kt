package br.com.heropedia.feature.arena

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.heropedia.core.designsystem.CharacterBrowser
import br.com.heropedia.core.designsystem.CharacterImage
import br.com.heropedia.core.designsystem.HeroAnimation
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.HeroIcons
import br.com.heropedia.core.designsystem.LoadingState
import br.com.heropedia.core.designsystem.MessageState
import br.com.heropedia.core.designsystem.OneShotAnimation
import br.com.heropedia.core.designsystem.PrimaryButton
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.core.designsystem.SecondaryButton
import br.com.heropedia.core.designsystem.label
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.BattleResult
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable

/** Cada canto tem sua cor: dois heróis podem se enfrentar, então a cor do lado não serviria. */
private val LeftColor = HeroColors.Cyan
private val RightColor = HeroColors.Pink

data class ArenaActions(
    val onChoose: (Corner?) -> Unit = {},
    val onPick: (Character) -> Unit = {},
    val onShuffle: () -> Unit = {},
    val onBet: (Int) -> Unit = {},
    val onFight: () -> Unit = {},
    val onRetry: () -> Unit = {},
)

@Composable
fun ArenaRoute(challengerId: Int?, padding: PaddingValues) {
    val viewModel = hiltViewModel<ArenaViewModel, ArenaViewModel.Factory> { it.create(challengerId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ArenaScreen(
        state,
        padding,
        ArenaActions(
            viewModel::choose, viewModel::pick, viewModel::shuffleRival, viewModel::bet, viewModel::fight, viewModel::load,
        ),
    )
}

@Composable
fun ArenaScreen(state: Loadable<ArenaUiState>, padding: PaddingValues, actions: ArenaActions) {
    when (state) {
        Loadable.Loading -> LoadingState()
        Loadable.Failed -> MessageState(
            stringResource(R.string.error_characters),
            Modifier.fillMaxSize(),
            action = stringResource(R.string.retry) to actions.onRetry,
        )
        is Loadable.Ready -> if (state.value.choosing != null) {
            FighterPicker(state.value, padding, actions)
        } else {
            Duel(state.value, padding, actions)
        }
    }
}

@Composable
private fun FighterPicker(state: ArenaUiState, padding: PaddingValues, actions: ArenaActions) {
    BackHandler { actions.onChoose(null) }
    val opponent = if (state.choosing == Corner.LEFT) state.right else state.left
    Column(Modifier.statusBarsPadding().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.arena_choose),
            Modifier.padding(horizontal = 20.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        CharacterBrowser(state.roster.filter { it.id != opponent.id }, actions.onPick, bottomPadding = padding)
    }
}

@Composable
private fun Duel(state: ArenaUiState, padding: PaddingValues, actions: ArenaActions) {
    val result = state.result
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = padding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            stringResource(R.string.arena_title),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.displaySmall,
        )
        Box(contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Fighter(state.left, LeftColor, result, Modifier.weight(1f)) { actions.onChoose(Corner.LEFT) }
                Fighter(state.right, RightColor, result, Modifier.weight(1f)) { actions.onChoose(Corner.RIGHT) }
            }
            if (state.phase == Phase.FIGHTING) {
                // matchParentSize: a explosão passa das bordas sem empurrar o resto da tela.
                Box(Modifier.matchParentSize().zIndex(1f), contentAlignment = Alignment.Center) {
                    OneShotAnimation(HeroAnimation.VERSUS, Modifier.requiredSize(380.dp))
                }
            } else {
                Box(
                    Modifier.size(56.dp).background(HeroColors.Text, CircleShape).border(4.dp, HeroColors.Night, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("VS", style = MaterialTheme.typography.titleMedium, color = HeroColors.Night) }
            }
        }
        if (result != null) {
            ResultCard(state, result)
        } else {
            BetRow(state, actions.onBet)
        }
        if (state.phase == Phase.FINISHED) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(stringResource(R.string.arena_again), actions.onShuffle, Modifier.weight(1f))
                ShareButton(state, result, Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(
                    stringResource(R.string.arena_fight),
                    actions.onFight,
                    Modifier.fillMaxWidth(),
                    enabled = state.phase == Phase.PREPARING,
                )
                SecondaryButton(
                    stringResource(R.string.arena_shuffle),
                    actions.onShuffle,
                    Modifier.fillMaxWidth(),
                    icon = HeroIcons.Shuffle,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Attribute.entries.forEach { AttributeDuel(it, state.left, state.right) }
        }
    }
}

@Composable
private fun Fighter(
    character: Character,
    color: Color,
    result: BattleResult?,
    modifier: Modifier = Modifier,
    onChange: () -> Unit,
) {
    val lost = result?.winnerId != null && result.winnerId != character.id
    val alpha by animateFloatAsState(if (lost) .45f else 1f, label = "derrota")
    val shape = RoundedCornerShape(22.dp)
    Box(modifier.aspectRatio(.68f).clip(shape).border(if (result?.winnerId == character.id) 4.dp else 2.dp, color, shape)) {
        CharacterImage(character.imageUrl, null, Modifier.fillMaxSize().alpha(alpha))
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, HeroColors.Night.copy(alpha = .95f))))
                .padding(start = 14.dp, end = 14.dp, top = 40.dp, bottom = 4.dp),
        ) {
            Text(character.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val description = stringResource(R.string.arena_change) + " " + character.name
            TextButton(
                onClick = onChange,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.widthIn(min = 1.dp).semantics { contentDescription = description },
            ) { Text(stringResource(R.string.arena_change), color = HeroColors.Text) }
        }
    }
}

@Composable
private fun BetRow(state: ArenaUiState, onBet: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.arena_bet), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(state.left to LeftColor, state.right to RightColor).forEach { (character, color) ->
                val chosen = state.bet == character.id
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .selectable(chosen, enabled = state.phase == Phase.PREPARING, role = Role.RadioButton) {
                            onBet(character.id)
                        }
                        .background(if (chosen) color else Color.Transparent)
                        .border(1.5.dp, color, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        character.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (chosen) HeroColors.Night else HeroColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultCard(state: ArenaUiState, result: BattleResult) {
    val leftWon = result.winnerId == state.left.id
    val winner = when (result.winnerId) {
        state.left.id -> state.left
        state.right.id -> state.right
        else -> null
    }
    val color = when {
        winner == null -> HeroColors.Amber
        leftWon -> LeftColor
        else -> RightColor
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(HeroColors.Surface)
            .border(2.dp, color, RoundedCornerShape(22.dp))
            .animateContentSize()
            .padding(20.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            winner?.let { stringResource(R.string.arena_winner, it.name) } ?: stringResource(R.string.arena_draw),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        val decisive = result.decisive
        Text(
            if (winner == null || decisive == null) {
                stringResource(R.string.arena_draw_detail)
            } else {
                stringResource(
                    R.string.arena_score,
                    if (leftWon) result.leftWins else result.rightWins,
                    if (leftWon) result.rightWins else result.leftWins,
                    stringResource(decisive.label).lowercase(),
                )
            },
            style = MaterialTheme.typography.bodyLarge,
            color = HeroColors.TextMuted,
            textAlign = TextAlign.Center,
        )
        if (state.bet != null && winner != null) {
            Text(
                stringResource(if (state.bet == winner.id) R.string.arena_bet_right else R.string.arena_bet_wrong),
                style = MaterialTheme.typography.titleSmall,
                color = HeroColors.Amber,
            )
        }
    }
}

@Composable
private fun ShareButton(state: ArenaUiState, result: BattleResult?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val text = when (result?.winnerId) {
        state.left.id -> stringResource(R.string.arena_share_text, state.left.name, state.right.name)
        state.right.id -> stringResource(R.string.arena_share_text, state.right.name, state.left.name)
        else -> stringResource(R.string.arena_share_draw, state.left.name, state.right.name)
    }
    SecondaryButton(
        stringResource(R.string.arena_share),
        onClick = {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, null))
        },
        modifier = modifier,
    )
}

@Composable
private fun AttributeDuel(attribute: Attribute, left: Character, right: Character) {
    val name = stringResource(attribute.label)
    val leftValue = left.stats[attribute]
    val rightValue = right.stats[attribute]
    val description = "$name: ${left.name} $leftValue, ${right.name} $rightValue"
    Column(
        Modifier.semantics(mergeDescendants = true) { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "$leftValue",
                style = MaterialTheme.typography.titleSmall,
                color = if (leftValue >= rightValue) LeftColor else HeroColors.TextMuted,
            )
            Text(name, style = MaterialTheme.typography.bodyMedium, color = HeroColors.TextMuted)
            Text(
                "$rightValue",
                style = MaterialTheme.typography.titleSmall,
                color = if (rightValue >= leftValue) HeroColors.PinkText else HeroColors.TextMuted,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bar(leftValue, LeftColor, Alignment.CenterEnd, Modifier.weight(1f))
            Bar(rightValue, RightColor, Alignment.CenterStart, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Bar(value: Int, color: Color, from: Alignment, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState((value / 100f).coerceIn(0f, 1f), tween(700), label = "barra")
    Box(modifier.height(8.dp).clip(CircleShape).background(HeroColors.SurfaceHigh), contentAlignment = from) {
        Box(Modifier.fillMaxWidth(fraction).height(8.dp).background(color, CircleShape))
    }
}
