package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultBottomNavigationAdapterTest {

    @Test
    fun `given empty backStack when initialized then currentSection is null`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertNull(sut.currentSection.value)
    }

    @Test
    fun `given backStack with section when initialized then currentSection matches last section`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Home, BottomNavigationSection.Explore)
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertEquals(BottomNavigationSection.Explore, sut.currentSection.value)
    }

    @Test
    fun `given backStack with non-section key when initialized then currentSection is null`() {
        val backStack = NavBackStack<NavKey>(Destination.Main)
        val sut = DefaultBottomNavigationAdapter(backStack)

        assertNull(sut.currentSection.value)
    }

    @Test
    fun `when navigate to Home then backStack and currentSection are updated`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Explore)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(BottomNavigationSection.Home)

        assertEquals(BottomNavigationSection.Home, backStack[0])
        assertEquals(BottomNavigationSection.Home, sut.currentSection.value)
    }

    @Test
    fun `when navigate to Explore then backStack and currentSection are updated`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(BottomNavigationSection.Explore)

        assertEquals(BottomNavigationSection.Explore, backStack[0])
        assertEquals(BottomNavigationSection.Explore, sut.currentSection.value)
    }

    @Test
    fun `when navigate to Profile then backStack and currentSection are updated`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(BottomNavigationSection.Profile)

        assertEquals(BottomNavigationSection.Profile, backStack[0])
        assertEquals(BottomNavigationSection.Profile, sut.currentSection.value)
    }

    @Test
    fun `given non-Inbox currentSection when navigate to Inbox with zero unread then currentSection is updated`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)
        val target = BottomNavigationSection.Inbox(unreadItems = 0)

        sut.navigate(target)

        assertEquals(target, backStack[0])
        assertEquals(target, sut.currentSection.value)
    }

    @Test
    fun `given non-Inbox currentSection when navigate to Inbox with unread items then currentSection is updated`() {
        val backStack = NavBackStack<NavKey>(BottomNavigationSection.Home)
        val sut = DefaultBottomNavigationAdapter(backStack)
        val target = BottomNavigationSection.Inbox(unreadItems = 5)

        sut.navigate(target)

        assertEquals(target, backStack[0])
        assertEquals(target, sut.currentSection.value)
    }

    @Test
    fun `given empty backStack when navigate then section is added to backStack and currentSection is updated`() {
        val backStack = NavBackStack<NavKey>()
        val sut = DefaultBottomNavigationAdapter(backStack)

        sut.navigate(BottomNavigationSection.Explore)

        assertEquals(1, backStack.size)
        assertEquals(BottomNavigationSection.Explore, backStack[0])
        assertEquals(BottomNavigationSection.Explore, sut.currentSection.value)
    }

    @Test
    fun `given Inbox with unread items when navigate to Inbox with zero unread then unread count is preserved`() {
        val initial = BottomNavigationSection.Inbox(unreadItems = 3)
        val backStack = NavBackStack<NavKey>(initial)
        val sut = DefaultBottomNavigationAdapter(backStack)
        val target = BottomNavigationSection.Inbox(unreadItems = 0)

        sut.navigate(target)

        assertEquals(initial, backStack[0])
        assertEquals(initial, sut.currentSection.value)
    }

    @Test
    fun `given Inbox with unread items when navigate to Inbox with non-zero unread then currentSection is updated`() {
        val initial = BottomNavigationSection.Inbox(unreadItems = 3)
        val backStack = NavBackStack<NavKey>(initial)
        val sut = DefaultBottomNavigationAdapter(backStack)
        val target = BottomNavigationSection.Inbox(unreadItems = 7)

        sut.navigate(target)

        assertEquals(target, backStack[0])
        assertEquals(target, sut.currentSection.value)
    }
}
