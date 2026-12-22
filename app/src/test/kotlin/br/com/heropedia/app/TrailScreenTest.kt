package br.com.heropedia.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import br.com.heropedia.core.designsystem.HeropediaTheme
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.PowerStats
import br.com.heropedia.core.model.Work
import br.com.heropedia.core.model.WorkType
import br.com.heropedia.core.model.buildTrail
import br.com.heropedia.feature.character.CharacterActions
import br.com.heropedia.feature.character.CharacterScreen
import br.com.heropedia.feature.character.CharacterUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30], application = android.app.Application::class, qualifiers = "w400dp-h900dp")
class TrailScreenTest {
    @get:Rule val rule = createComposeRule()

    private val works = listOf(
        Work("a", WorkType.FILM, "Primeiro filme", 1989, synopsis = "O mordomo sabia de tudo."),
        Work("b", WorkType.GAME, "Primeiro jogo", 2009, synopsis = "O vilão era o prefeito."),
    )
    private val character = Character(1, "Capitã", null, Alignment.HERO, null, PowerStats(emptyMap()), "", "")

    private fun show(done: Set<String>, onToggle: (String) -> Unit = {}) = rule.setContent {
        HeropediaTheme {
            CharacterScreen(
                CharacterUiState(
                    Loadable.Ready(character), Loadable.Ready(buildTrail(works, done)), works.map { it.type }.toSet(), done = done,
                ),
                CharacterActions(onToggleDone = onToggle),
                firstVisibleItem = 3,
            )
        }
    }

    @Test
    fun `marca onde a pessoa esta e avisa ao tocar`() {
        var toggled = ""
        show(done = setOf("a")) { toggled = it }
        rule.onNodeWithText("1 de 2 no caminho").assertIsDisplayed()
        rule.onNodeWithText("Você está aqui").assertIsDisplayed()
        rule.onNodeWithText("Já vi").assertIsOn()
        rule.onNodeWithText("Já joguei").performClick()
        assertEquals("b", toggled)
    }

    @Test
    fun `sinopse fica escondida ate tocar, menos no que ja foi visto`() {
        show(done = setOf("a"))
        rule.onNodeWithText("O mordomo sabia de tudo.").assertIsDisplayed()
        assertEquals(0, rule.onAllNodesWithText("O vilão era o prefeito.").fetchSemanticsNodes().size)
        rule.onNodeWithText("Sinopse escondida. Toque para ver.").performClick()
        rule.onNodeWithText("O vilão era o prefeito.").assertIsDisplayed()
    }
}
