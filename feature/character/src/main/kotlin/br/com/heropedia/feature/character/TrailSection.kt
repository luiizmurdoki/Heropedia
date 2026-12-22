package br.com.heropedia.feature.character

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.heropedia.core.designsystem.FilterRow
import br.com.heropedia.core.designsystem.HeroAnimation
import br.com.heropedia.core.designsystem.HeroColors
import br.com.heropedia.core.designsystem.HeroIcons
import br.com.heropedia.core.designsystem.MessageState
import br.com.heropedia.core.designsystem.PrimaryButton
import br.com.heropedia.core.designsystem.R
import br.com.heropedia.core.designsystem.WorkPoster
import br.com.heropedia.core.designsystem.color
import br.com.heropedia.core.designsystem.doneLabel
import br.com.heropedia.core.designsystem.label
import br.com.heropedia.core.designsystem.pluralLabel
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.Trail
import br.com.heropedia.core.model.Work
import br.com.heropedia.core.model.WorkType

internal data class TrailStop(val work: Work, val firstOfYear: Boolean)

@Composable
internal fun TrailHeader(state: CharacterUiState, actions: CharacterActions, onGoToNext: () -> Unit) {
    Column(Modifier.padding(top = 32.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.padding(horizontal = 20.dp)) { SectionTitle(stringResource(R.string.trail)) }
        when (val trail = state.trail) {
            Loadable.Loading -> MessageState(stringResource(R.string.trail_searching), animation = HeroAnimation.LOADING)
            Loadable.Failed -> MessageState(
                stringResource(R.string.error_works),
                action = stringResource(R.string.retry) to actions.onRetryWorks,
            )
            is Loadable.Ready ->
                if (state.availableTypes.isEmpty()) MessageState(stringResource(R.string.trail_empty))
                else TrailControls(trail.value, state, actions, onGoToNext)
        }
    }
}

@Composable
private fun TrailControls(trail: Trail, state: CharacterUiState, actions: CharacterActions, onGoToNext: () -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            stringResource(R.string.trail_progress, trail.doneCount, trail.total),
            style = MaterialTheme.typography.bodyLarge,
            color = HeroColors.TextMuted,
        )
        LinearProgressIndicator(
            progress = { if (trail.total == 0) 0f else trail.doneCount / trail.total.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = HeroColors.Amber,
            trackColor = HeroColors.SurfaceHigh,
            drawStopIndicator = {},
        )
        if (trail.nextId == null) {
            Text(stringResource(R.string.trail_complete), style = MaterialTheme.typography.titleMedium, color = HeroColors.Amber)
        } else {
            PrimaryButton(
                stringResource(if (trail.started) R.string.trail_resume else R.string.trail_start),
                onGoToNext,
            )
        }
    }
    if (state.availableTypes.size > 1) {
        FilterRow(
            options = listOf<Pair<WorkType?, String>>(null to stringResource(R.string.works_all)) +
                WorkType.entries.filter { it in state.availableTypes }.map { it to stringResource(it.pluralLabel) },
            selected = state.filter,
            onSelect = actions.onFilter,
            contentPadding = PaddingValues(horizontal = 20.dp),
        )
    }
}

private val SpineWidth = 64.dp

@Composable
internal fun TrailStopRow(
    stop: TrailStop,
    done: Boolean,
    here: Boolean,
    started: Boolean,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spine = if (done) HeroColors.Amber else HeroColors.Outline
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(start = 8.dp, end = 20.dp)) {
        Box(
            Modifier.width(SpineWidth).fillMaxHeight().drawBehind {
                drawLine(
                    spine,
                    Offset(size.width / 2, 0f),
                    Offset(size.width / 2, size.height),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = if (done) null else PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 7.dp.toPx())),
                )
            },
            contentAlignment = Alignment.TopCenter,
        ) {
            if (stop.firstOfYear) {
                Text(
                    stop.work.year?.toString() ?: stringResource(R.string.no_year),
                    Modifier
                        .padding(top = 4.dp)
                        .clip(CircleShape)
                        .background(HeroColors.Text)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = HeroColors.Night,
                    maxLines = 1,
                )
            } else {
                Box(
                    Modifier
                        .padding(top = 22.dp)
                        .size(14.dp)
                        .background(if (done) HeroColors.Amber else HeroColors.Night, CircleShape)
                        .border(3.dp, spine, CircleShape),
                )
            }
        }
        Column(Modifier.weight(1f).padding(bottom = 14.dp)) {
            if (here) HereStamp(started)
            WorkCard(stop.work, done, here, onToggleDone)
        }
    }
}

@Composable
private fun HereStamp(started: Boolean) {
    Text(
        stringResource(if (started) R.string.you_are_here else R.string.start_here),
        Modifier
            .padding(start = 8.dp, top = 4.dp, bottom = 8.dp)
            .rotate(-2f)
            .background(HeroColors.Amber, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.titleSmall,
        color = HeroColors.Night,
    )
}

@Composable
private fun WorkCard(work: Work, done: Boolean, here: Boolean, onToggleDone: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HeroColors.Surface)
            .border(if (here) 2.dp else 1.dp, if (here) HeroColors.Amber else HeroColors.SurfaceHigh, shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // A capa sem imagem repete o título ao lado, então o leitor de tela a ignora.
        WorkPoster(work, Modifier.width(84.dp).height(122.dp).clearAndSetSemantics {})
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(work.type.label), style = MaterialTheme.typography.labelMedium, color = work.type.color)
                work.rating?.takeIf { it > 0 }?.let {
                    Text(
                        "★ " + String.format(LocalLocale.current.platformLocale, "%.1f", it),
                        style = MaterialTheme.typography.labelMedium,
                        color = HeroColors.Amber,
                    )
                }
            }
            Text(work.title, style = MaterialTheme.typography.titleMedium)
            work.synopsis?.takeIf { it.isNotBlank() }?.let { Spoiler(it, revealed = done) }
            DoneToggle(work.type, done, onToggleDone)
        }
    }
}

/** Sinopse borrada até a pessoa tocar. Quem já marcou a obra não precisa de proteção. */
@Composable
private fun Spoiler(text: String, revealed: Boolean) {
    var opened by rememberSaveable { mutableStateOf(false) }
    if (opened || revealed) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = HeroColors.TextMuted)
        return
    }
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).clickable { opened = true },
        contentAlignment = Alignment.Center,
    ) {
        // O desfoque só existe a partir do Android 12; antes disso a sinopse nem é desenhada.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Text(
                text,
                Modifier.blur(9.dp).clearAndSetSemantics {},
                style = MaterialTheme.typography.bodyMedium,
                color = HeroColors.TextMuted.copy(alpha = .6f),
                maxLines = 3,
            )
        }
        Text(
            stringResource(R.string.spoiler_hidden),
            Modifier.padding(6.dp),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DoneToggle(type: WorkType, done: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .toggleable(value = done, role = Role.Checkbox) { onToggle() }
            .padding(end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(26.dp)
                .background(if (done) HeroColors.Amber else Color.Transparent, CircleShape)
                .border(2.dp, if (done) HeroColors.Amber else HeroColors.TextMuted, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (done) Icon(HeroIcons.Check, null, Modifier.size(16.dp), tint = HeroColors.Night)
        }
        Text(
            stringResource(type.doneLabel),
            style = MaterialTheme.typography.labelLarge,
            color = if (done) HeroColors.Amber else HeroColors.Text,
        )
    }
}
