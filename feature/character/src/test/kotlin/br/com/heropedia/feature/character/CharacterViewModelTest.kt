package br.com.heropedia.feature.character

import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.UserRepository
import br.com.heropedia.core.data.WorksRepository
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.PowerStats
import br.com.heropedia.core.model.Trail
import br.com.heropedia.core.model.Work
import br.com.heropedia.core.model.WorkType
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {
    private val batman = Character(70, "Batman", "Bruce Wayne", Alignment.HERO, "DC", PowerStats(emptyMap()), "", "")
    private val works = listOf(
        Work("c", WorkType.COMIC, "HQ", 1940),
        Work("f", WorkType.FILM, "Filme", 1989),
        Work("g", WorkType.GAME, "Jogo", 2009),
    )

    private class FakeUser : UserRepository {
        override val favorites = MutableStateFlow(emptySet<Int>())
        override val doneWorks = MutableStateFlow(emptySet<String>())
        override suspend fun toggleFavorite(characterId: Int) {
            favorites.value = favorites.value.let { if (characterId in it) it - characterId else it + characterId }
        }
        override suspend fun toggleDone(workId: String) {
            doneWorks.value = doneWorks.value.let { if (workId in it) it - workId else it + workId }
        }
    }

    private var offline = false
    private val characters = object : CharacterRepository {
        override suspend fun all() = listOf(batman)
    }
    private val worksRepository = object : WorksRepository {
        override suspend fun worksOf(character: Character) = if (offline) throw IOException() else works
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel() = CharacterViewModel(70, characters, worksRepository, FakeUser()).also { vm ->
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
    }

    private val CharacterViewModel.trail: Trail get() = (state.value.trail as Loadable.Ready).value

    @Test
    fun `marcar uma obra avanca a parada`() = runTest {
        val vm = viewModel()
        assertEquals("c", vm.trail.nextId)
        vm.toggleDone("c")
        assertEquals("f", vm.trail.nextId)
        vm.toggleDone("c")
        assertEquals("c", vm.trail.nextId)
    }

    @Test
    fun `filtro reduz a trilha mas mantem as opcoes`() = runTest {
        val vm = viewModel()
        vm.setFilter(WorkType.GAME)
        assertEquals(1, vm.trail.total)
        assertEquals(setOf(WorkType.COMIC, WorkType.FILM, WorkType.GAME), vm.state.value.availableTypes)
    }

    @Test
    fun `falha nas obras nao esconde a ficha e da para tentar de novo`() = runTest {
        offline = true
        val vm = viewModel()
        assertTrue(vm.state.value.character is Loadable.Ready)
        assertEquals(Loadable.Failed, vm.state.value.trail)
        offline = false
        vm.retryWorks()
        assertEquals(3, vm.trail.total)
    }

    @Test
    fun `favoritar liga e desliga`() = runTest {
        val vm = viewModel()
        vm.toggleFavorite()
        assertTrue(vm.state.value.favorite)
        vm.toggleFavorite()
        assertTrue(!vm.state.value.favorite)
    }
}
