package br.com.heropedia.feature.arena

import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.model.Alignment
import br.com.heropedia.core.model.Attribute
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import br.com.heropedia.core.model.PowerStats
import br.com.heropedia.core.model.famousIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArenaViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val roster = (famousIds + 9_999).map { id ->
        Character(
            id, "P$id", null, Alignment.HERO, null,
            PowerStats(Attribute.entries.associateWith { id % 100 }), "", "",
        )
    }
    private val repository = object : CharacterRepository {
        override suspend fun all() = roster
    }
    private val ArenaViewModel.ui get() = (state.value as Loadable.Ready).value

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `quem desafia fica na esquerda e o rival e outro`() = runTest(dispatcher) {
        val vm = ArenaViewModel(9_999, repository)
        advanceUntilIdle()
        assertEquals(9_999, vm.ui.left.id)
        repeat(50) {
            val before = vm.ui.right.id
            vm.shuffleRival()
            assertNotEquals(before, vm.ui.right.id)
            assertNotEquals(vm.ui.left.id, vm.ui.right.id)
        }
    }

    @Test
    fun `resultado so aparece depois do impacto`() = runTest(dispatcher) {
        val vm = ArenaViewModel(null, repository)
        advanceUntilIdle()
        vm.fight()
        runCurrent()
        assertEquals(Phase.FIGHTING, vm.ui.phase)
        assertNull(vm.ui.result)
        advanceUntilIdle()
        assertEquals(Phase.FINISHED, vm.ui.phase)
    }

    @Test
    fun `trocar lutador no meio da luta cancela o resultado e a aposta`() = runTest(dispatcher) {
        val vm = ArenaViewModel(null, repository)
        advanceUntilIdle()
        vm.bet(vm.ui.left.id)
        vm.fight()
        runCurrent()
        vm.choose(Corner.RIGHT)
        vm.pick(roster.last())
        advanceUntilIdle()
        assertEquals(9_999, vm.ui.right.id)
        assertEquals(Phase.PREPARING, vm.ui.phase)
        assertNull(vm.ui.bet)
    }
}
