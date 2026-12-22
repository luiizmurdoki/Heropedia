package br.com.heropedia.app

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTest {
    @Test
    fun `trocar de aba mantem o inicio por baixo`() {
        val stack = mutableListOf<NavKey>(HomeKey, CharacterKey(70), ArenaKey(70))
        stack.switchTo(Tab.COLLECTION)
        assertEquals(listOf(HomeKey, CollectionKey), stack)
        stack.switchTo(Tab.HOME)
        assertEquals(listOf<NavKey>(HomeKey), stack)
    }

    @Test
    fun `tocar na aba atual nao perde o desafio`() {
        val stack = mutableListOf<NavKey>(HomeKey, ArenaKey(70))
        stack.switchTo(Tab.ARENA)
        assertEquals(listOf(HomeKey, ArenaKey(70)), stack)
    }
}
