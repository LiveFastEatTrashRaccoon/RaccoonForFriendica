package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.navigation3.runtime.NavBackStack
import app.cash.turbine.test
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNavigationCoordinatorTest {
    private val navigationAdapterFactory = mock<NavigationAdapterFactory>()
    private val bottomNavigationAdapterFactory = mock<BottomNavigationAdapterFactory>()

    private val sut =
        DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when setBottomBarScrollConnection then result is as expected`() = runTest {
        val connection = mock<NestedScrollConnection>(MockMode.autofill)
        sut.setBottomBarScrollConnection(connection)

        val res = sut.getBottomBarScrollConnection()
        assertEquals(connection, res)
    }

    @Test
    fun `when setCurrentSection then result is as expected`() {
        val adapter =
            mock<BottomNavigationAdapter>(MockMode.autoUnit) {
                every { currentSection } returns MutableStateFlow(BottomNavigationSection.Home)
            }
        every { bottomNavigationAdapterFactory.create(any()) } returns adapter
        sut.setupBottomNavigationAdapter(NavBackStack())
        val section = BottomNavigationSection.Explore

        sut.setCurrentSection(section)

        verify { adapter.navigate(section) }
    }

    @Test
    fun `when setCurrentSection twice then onDoubleTabSelection is triggered`() = runTest {
        val section = BottomNavigationSection.Explore
        val adapter =
            mock<BottomNavigationAdapter>(MockMode.autoUnit) {
                every { currentSection } returns MutableStateFlow(section)
            }
        every { bottomNavigationAdapterFactory.create(any()) } returns adapter
        sut.setupBottomNavigationAdapter(NavBackStack())

        launch {
            delay(DELAY)
            sut.setCurrentSection(section)
        }

        sut.onDoubleTabSelection.test {
            val res = awaitItem()
            assertEquals(section, res)
        }
    }

    @Test
    fun `given adapter can pop when setupRootNavigationAdapter then canPop is as expected`() = runTest {
        val initial = sut.canPop.value
        assertFalse(initial)
        val adapter =
            mock<NavigationAdapter>(MockMode.autoUnit) {
                every { canPop } returns MutableStateFlow(true)
            }
        every { navigationAdapterFactory.create(any()) } returns adapter
        sut.setupRootNavigationAdapter(NavBackStack())

        val value = sut.canPop.value
        assertTrue(value)
    }

    @Test
    fun `when setExitMessageVisible then value is as expected`() = runTest {
        val initial = sut.exitMessageVisible.value
        assertFalse(initial)

        sut.setExitMessageVisible(true)
        val value = sut.exitMessageVisible.value
        assertTrue(value)
    }

    @Test
    fun `when showGlobalMessage then value is as expected`() = runTest {
        val text = "Global message"

        launch {
            sut.showGlobalMessage(text)
        }

        sut.globalMessage.test {
            val item = awaitItem()
            assertEquals(text, item)
        }
    }

    @Test
    fun `when push then interactions are as expected`() = runTest {
        val destination = Destination.Settings
        val adapter =
            mock<NavigationAdapter>(MockMode.autoUnit) {
                every { canPop } returns MutableStateFlow(true)
            }
        every { navigationAdapterFactory.create(any()) } returns adapter
        sut.setupRootNavigationAdapter(NavBackStack())

        launch {
            sut.push(destination)
        }
        advanceTimeBy(DELAY)

        val canPop = sut.canPop.value
        assertTrue(canPop)
        verify {
            adapter.navigate(destination)
        }
    }

    @Test
    fun `when replace then interactions are as expected`() = runTest {
        val destination = Destination.Settings
        val adapter =
            mock<NavigationAdapter>(MockMode.autoUnit) {
                every { canPop } returns MutableStateFlow(true)
            }
        every { navigationAdapterFactory.create(any()) } returns adapter
        sut.setupRootNavigationAdapter(NavBackStack())

        launch {
            sut.replace(destination)
        }
        advanceTimeBy(DELAY)

        val canPop = sut.canPop.value
        assertTrue(canPop)
        verify {
            adapter.navigate(destination = destination, replaceTop = true)
        }
    }

    @Test
    fun `when pop then interactions are as expected`() = runTest {
        val adapter =
            mock<NavigationAdapter>(MockMode.autoUnit) {
                every { canPop } returns MutableStateFlow(false)
            }
        every { navigationAdapterFactory.create(any()) } returns adapter
        sut.setupRootNavigationAdapter(NavBackStack())

        launch {
            sut.pop()
        }
        advanceTimeBy(DELAY)

        val canPop = sut.canPop.value
        assertFalse(canPop)
        verify {
            adapter.pop()
        }
    }

    @Test
    fun `when popUntilRoot then interactions are as expected`() = runTest {
        val adapter =
            mock<NavigationAdapter>(MockMode.autoUnit) {
                every { canPop } returns MutableStateFlow(false)
            }
        every { navigationAdapterFactory.create(any()) } returns adapter
        sut.setupRootNavigationAdapter(NavBackStack())

        sut.popUntilRoot()

        verify {
            adapter.popUntilRoot()
        }
    }

    @Test
    fun `when submitDeeplink then event flow emits`() = runTest {
        val url = "https://www.google.com"
        launch {
            advanceTimeBy(DELAY)
            sut.submitDeeplink(url)
        }
        sut.deepLinkUrl.test {
            val item = awaitItem()
            assertEquals(url, item)
        }
    }

    @Test
    fun `given shared transition scope set when getSharedTransitionScope then the result matches`() = runTest {
        val scope = mock<SharedTransitionScope>()
        sut.setSharedTransitionScope(scope)

        val res = sut.getSharedTransitionScope()

        assertEquals(scope, res)
    }

    @Test
    fun `given shared transition scope not set when getSharedTransitionScope then returns fallback`() = runTest {
        val res = sut.getSharedTransitionScope()

        assertEquals(NoOpSharedTransitionScope, res)
    }

    @Test
    fun `given bottomBarScrollConnection not set when getBottomBarScrollConnection then returns null`() {
        assertNull(sut.getBottomBarScrollConnection())
    }

    @Test
    fun `when setBottomBarScrollConnection to null then connection is cleared`() {
        val connection = mock<NestedScrollConnection>(MockMode.autofill)
        sut.setBottomBarScrollConnection(connection)

        sut.setBottomBarScrollConnection(null)

        assertNull(sut.getBottomBarScrollConnection())
    }

    @Test
    fun `given no root adapter when navigation actions invoked then no error is thrown`() {
        sut.push(Destination.Settings)
        sut.replace(Destination.Search)
        sut.pop()
        sut.popUntilRoot()

        assertFalse(sut.canPop.value)
    }

    @Test
    fun `given no bottom adapter when setCurrentSection then no error is thrown`() {
        sut.setCurrentSection(BottomNavigationSection.Home)

        assertNull(sut.currentBottomNavSection.value)
    }

    @Test
    fun `when setupRootNavigationAdapter called again then previous adapter updates are ignored`() = runTest {
        val firstCanPop = MutableStateFlow(true)
        val firstAdapter = mock<NavigationAdapter>(MockMode.autoUnit) {
            every { canPop } returns firstCanPop
        }
        val secondCanPop = MutableStateFlow(false)
        val secondAdapter = mock<NavigationAdapter>(MockMode.autoUnit) {
            every { canPop } returns secondCanPop
        }
        every { navigationAdapterFactory.create(any()) } returns firstAdapter
        sut.setupRootNavigationAdapter(NavBackStack())
        assertTrue(sut.canPop.value)

        every { navigationAdapterFactory.create(any()) } returns secondAdapter
        sut.setupRootNavigationAdapter(NavBackStack())
        assertFalse(sut.canPop.value)

        firstCanPop.value = true
        assertFalse(sut.canPop.value)

        secondCanPop.value = true
        assertTrue(sut.canPop.value)
    }

    @Test
    fun `when setupBottomNavigationAdapter called again then previous adapter updates are ignored`() = runTest {
        val firstSection = MutableStateFlow<BottomNavigationSection?>(BottomNavigationSection.Home)
        val firstAdapter = mock<BottomNavigationAdapter>(MockMode.autoUnit) {
            every { currentSection } returns firstSection
        }
        val secondSection = MutableStateFlow<BottomNavigationSection?>(BottomNavigationSection.Explore)
        val secondAdapter = mock<BottomNavigationAdapter>(MockMode.autoUnit) {
            every { currentSection } returns secondSection
        }
        every { bottomNavigationAdapterFactory.create(any()) } returns firstAdapter
        sut.setupBottomNavigationAdapter(NavBackStack())
        assertEquals(BottomNavigationSection.Home, sut.currentBottomNavSection.value)

        every { bottomNavigationAdapterFactory.create(any()) } returns secondAdapter
        sut.setupBottomNavigationAdapter(NavBackStack())
        assertEquals(BottomNavigationSection.Explore, sut.currentBottomNavSection.value)

        firstSection.value = BottomNavigationSection.Profile
        assertEquals(BottomNavigationSection.Explore, sut.currentBottomNavSection.value)

        secondSection.value = BottomNavigationSection.Profile
        assertEquals(BottomNavigationSection.Profile, sut.currentBottomNavSection.value)
    }

    @Test
    fun `when setCurrentSection with same section then adapter navigate is not called`() = runTest {
        val section = BottomNavigationSection.Home
        val adapter = mock<BottomNavigationAdapter>(MockMode.autoUnit) {
            every { currentSection } returns MutableStateFlow(section)
        }
        every { bottomNavigationAdapterFactory.create(any()) } returns adapter
        sut.setupBottomNavigationAdapter(NavBackStack())

        sut.setCurrentSection(section)

        verify(VerifyMode.not) { adapter.navigate(any()) }
    }

    @Test
    fun `given paused dispatcher when setupRootNavigationAdapter then canPop is synchronized immediately`() = runTest {
        val coordinator = DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        val adapterCanPop = MutableStateFlow(true)
        val adapter = mock<NavigationAdapter>(MockMode.autoUnit) {
            every { canPop } returns adapterCanPop
        }
        every { navigationAdapterFactory.create(any()) } returns adapter

        coordinator.setupRootNavigationAdapter(NavBackStack())

        assertTrue(coordinator.canPop.value)

        adapterCanPop.value = false
        runCurrent()
        assertFalse(coordinator.canPop.value)
    }

    @Test
    fun `given paused dispatcher when setupBottomNavigationAdapter then section is synchronized immediately`() =
        runTest {
            val coordinator = DefaultNavigationCoordinator(
                navigationAdapterFactory = navigationAdapterFactory,
                bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
                dispatcher = StandardTestDispatcher(testScheduler),
            )
            val adapterSection = MutableStateFlow<BottomNavigationSection?>(BottomNavigationSection.Explore)
            val adapter = mock<BottomNavigationAdapter>(MockMode.autoUnit) {
                every { currentSection } returns adapterSection
            }
            every { bottomNavigationAdapterFactory.create(any()) } returns adapter

            coordinator.setupBottomNavigationAdapter(NavBackStack())

            assertEquals(BottomNavigationSection.Explore, coordinator.currentBottomNavSection.value)

            adapterSection.value = BottomNavigationSection.Profile
            runCurrent()
            assertEquals(BottomNavigationSection.Profile, coordinator.currentBottomNavSection.value)
        }

    @Test
    fun `given non-zero delay when showGlobalMessage then message is emitted after delay`() = runTest {
        val coordinator = DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        val text = "Delayed message"

        coordinator.globalMessage.test {
            coordinator.showGlobalMessage(message = text, delay = DELAY)
            runCurrent()
            expectNoEvents()

            advanceTimeBy(DELAY)
            runCurrent()

            assertEquals(text, awaitItem())
        }
    }

    companion object {
        val DELAY = 250.milliseconds
    }
}
