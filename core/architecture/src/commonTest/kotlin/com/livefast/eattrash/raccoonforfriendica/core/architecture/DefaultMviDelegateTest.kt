package com.livefast.eattrash.raccoonforfriendica.core.architecture

import app.cash.turbine.test
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultMviDelegateTest {
    private sealed interface TestIntent {
        data object Action : TestIntent
    }

    private data class TestState(val count: Int = 0, val label: String = "")

    private sealed interface TestEffect {
        data class Message(val text: String) : TestEffect
    }

    @Test
    fun `given initial state when initialized then uiState holds initial state`() = runTest {
        val initialState = TestState(count = 1, label = "initial")
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState)

        assertEquals(initialState, sut.uiState.value)
        sut.uiState.test {
            assertEquals(initialState, awaitItem())
        }
    }

    @Test
    fun `when updateState then uiState is updated`() = runTest {
        val initialState = TestState(count = 0, label = "initial")
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState)

        sut.uiState.test {
            assertEquals(initialState, awaitItem())

            sut.updateState { it.copy(count = 1, label = "updated") }

            assertEquals(TestState(count = 1, label = "updated"), awaitItem())
        }
        assertEquals(TestState(count = 1, label = "updated"), sut.uiState.value)
    }

    @Test
    fun `given sequential updates when updateState then each update receives latest state`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState())

        sut.uiState.test {
            assertEquals(TestState(count = 0, label = ""), awaitItem())

            sut.updateState { it.copy(count = it.count + 1) }
            assertEquals(TestState(count = 1, label = ""), awaitItem())

            sut.updateState { it.copy(count = it.count + 2, label = "done") }
            assertEquals(TestState(count = 3, label = "done"), awaitItem())
        }
    }

    @Test
    fun `when updateState returns equal state then uiState does not emit duplicate`() = runTest {
        val initialState = TestState(count = 1, label = "same")
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState)

        sut.uiState.test {
            assertEquals(initialState, awaitItem())

            sut.updateState { it.copy() }

            expectNoEvents()
        }
    }

    @Test
    fun `given concurrent updates when updateState then all updates are applied`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState(count = 0))
        val updatesCount = 100

        List(updatesCount) {
            launch {
                sut.updateState { it.copy(count = it.count + 1) }
            }
        }.joinAll()

        assertEquals(updatesCount, sut.uiState.value.count)
    }

    @Test
    fun `given active collector when emitEffect then effect is received`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState())
        val expected = TestEffect.Message("hello")

        sut.effects.test {
            sut.emitEffect(expected)

            assertEquals(expected, awaitItem())
        }
    }

    @Test
    fun `given multiple effects when emitEffect then effects are received in order`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState())
        val first = TestEffect.Message("first")
        val second = TestEffect.Message("second")

        sut.effects.test {
            sut.emitEffect(first)
            sut.emitEffect(second)

            assertEquals(first, awaitItem())
            assertEquals(second, awaitItem())
        }
    }

    @Test
    fun `given effect emitted without collectors when collecting later then effect is not replayed`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState())

        sut.emitEffect(TestEffect.Message("dropped"))

        sut.effects.test {
            expectNoEvents()
        }
    }

    @Test
    fun `given effect already consumed when new collector subscribes then effect is not replayed`() = runTest {
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(TestState())
        val expected = TestEffect.Message("one-shot")

        sut.effects.test {
            sut.emitEffect(expected)
            assertEquals(expected, awaitItem())
        }

        sut.effects.test {
            expectNoEvents()
        }
    }

    @Test
    fun `when reduce then uiState is unchanged and no effect is emitted`() = runTest {
        val initialState = TestState(count = 5, label = "unchanged")
        val sut = DefaultMviDelegate<TestIntent, TestState, TestEffect>(initialState)

        sut.effects.test {
            sut.reduce(TestIntent.Action)

            expectNoEvents()
        }
        assertEquals(initialState, sut.uiState.value)
    }
}
