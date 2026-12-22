package br.com.heropedia.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Work
import coil3.compose.AsyncImage

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = HeroColors.Text, contentColor = HeroColors.Night),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        border = BorderStroke(1.dp, HeroColors.Text.copy(alpha = .4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = HeroColors.Text),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        if (icon != null) Icon(icon, null, Modifier.padding(end = 8.dp).size(18.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Botão redondo que fica legível por cima de imagem. */
@Composable
fun OverlayIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = HeroColors.Text,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = HeroColors.Night.copy(alpha = .65f),
            contentColor = tint,
        ),
    ) { Icon(icon, description, Modifier.size(22.dp)) }
}

@Composable
fun <T> FilterRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .selectable(selected = active, role = Role.Tab) { onSelect(value) }
                    .background(if (active) HeroColors.Text else Color.Transparent)
                    .border(1.dp, if (active) HeroColors.Text else HeroColors.Outline, CircleShape)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) HeroColors.Night else HeroColors.Text,
                )
            }
        }
    }
}

@Composable
fun HeroSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = CircleShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(stringResource(R.string.search_hint), style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(HeroIcons.Search, null, Modifier.size(20.dp)) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(HeroIcons.Close, stringResource(R.string.clear_search), Modifier.size(18.dp))
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = HeroColors.Surface,
            focusedContainerColor = HeroColors.Surface,
            unfocusedBorderColor = HeroColors.Outline,
        ),
    )
}

@Composable
fun CharacterCard(character: Character, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = character.alignment.color
    val alignment = stringResource(character.alignment.label)
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = "${character.name}, $alignment" },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CharacterImage(
            character.thumbnailUrl,
            null,
            Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(18.dp)).border(2.dp, color, RoundedCornerShape(18.dp)),
        )
        Column(Modifier.padding(horizontal = 4.dp).padding(bottom = 6.dp)) {
            Text(character.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            // Há mais de um Batman e mais de um Nova: o nome civil diz qual é qual.
            Text(
                character.fullName?.takeIf { it != character.name } ?: alignment,
                style = MaterialTheme.typography.bodySmall,
                color = HeroColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CharacterImage(url: String, description: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model = url,
        contentDescription = description,
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
        modifier = modifier.background(Brush.verticalGradient(listOf(HeroColors.SurfaceHigh, HeroColors.Surface))),
    )
}

/** Pôster da obra. Sem imagem, desenha uma capa com o título na cor do tipo. */
@Composable
fun WorkPoster(work: Work, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(work.type.color, work.type.color.copy(alpha = .35f), HeroColors.Night))),
    ) {
        Text(
            work.title,
            Modifier.align(Alignment.BottomStart).padding(8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = HeroColors.Text,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (work.posterUrl != null) {
            AsyncImage(work.posterUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(modifier.fillMaxSize().semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        LoopingAnimation(HeroAnimation.LOADING, Modifier.size(180.dp))
    }
}

@Composable
fun MessageState(
    message: String,
    modifier: Modifier = Modifier,
    animation: HeroAnimation? = null,
    action: Pair<String, () -> Unit>? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        if (animation != null) LoopingAnimation(animation, Modifier.size(180.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, color = HeroColors.TextMuted, textAlign = TextAlign.Center)
        if (action != null) PrimaryButton(action.first, action.second)
    }
}
