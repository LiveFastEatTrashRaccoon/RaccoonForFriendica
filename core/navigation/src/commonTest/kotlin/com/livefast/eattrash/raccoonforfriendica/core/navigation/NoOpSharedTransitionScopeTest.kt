package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.LayoutDirection
import dev.mokkery.mock
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame

class NoOpSharedTransitionScopeTest {

    @Test
    fun `when reading isTransitionActive then returns false`() {
        assertFalse(NoOpSharedTransitionScope.isTransitionActive)
    }

    @Test
    fun `when skipToLookaheadSize then returns same modifier`() {
        val modifier = Modifier

        val result = with(NoOpSharedTransitionScope) {
            modifier.skipToLookaheadSize(enabled = { true })
        }

        assertSame(modifier, result)
    }

    @Test
    fun `when skipToLookaheadPosition then returns same modifier`() {
        val modifier = Modifier

        val result = with(NoOpSharedTransitionScope) {
            modifier.skipToLookaheadPosition(enabled = { true })
        }

        assertSame(modifier, result)
    }

    @Test
    fun `when renderInSharedTransitionScopeOverlay then returns same modifier`() {
        val modifier = Modifier

        val result = with(NoOpSharedTransitionScope) {
            modifier.renderInSharedTransitionScopeOverlay(
                zIndexInOverlay = 1f,
                renderInOverlay = { true },
            )
        }

        assertSame(modifier, result)
    }

    @Test
    fun `when toLookaheadCoordinates then returns same coordinates`() {
        val coordinates = mock<LayoutCoordinates>()

        val result = with(NoOpSharedTransitionScope) {
            coordinates.toLookaheadCoordinates()
        }

        assertSame(coordinates, result)
    }

    @Test
    fun `when OverlayClip called then returns clip instance`() {
        val clip = NoOpSharedTransitionScope.OverlayClip(RectangleShape)

        assertNotNull(clip)
    }

    @Test
    fun `when accessing lookaheadScopeCoordinates then throws IllegalStateException`() {
        val placementScope = object : Placeable.PlacementScope() {
            override val parentWidth: Int = 0
            override val parentLayoutDirection: LayoutDirection = LayoutDirection.Ltr
        }

        val exception = assertFailsWith<IllegalStateException> {
            with(NoOpSharedTransitionScope) {
                with(placementScope) {
                    lookaheadScopeCoordinates
                }
            }
        }
        assertNotNull(exception.message)
    }
}
