package com.livefast.eattrash.raccoonforfriendica.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@AssistedInject
class DefaultBottomNavigationAdapter(@Assisted private val backStack: NavBackStack<NavKey>) : BottomNavigationAdapter {

    override val currentSection = MutableStateFlow(backStack.lastOrNull() as? BottomNavigationSection)

    override fun navigate(section: BottomNavigationSection) {
        val old = currentSection.value
        val resolved = when (section) {
            is BottomNavigationSection.Inbox -> {
                if (old is BottomNavigationSection.Inbox && section.unreadItems == 0) {
                    old
                } else {
                    section
                }
            }

            else -> section
        }
        if (backStack.isNotEmpty()) {
            backStack[0] = resolved
        } else {
            backStack.add(resolved)
        }
        currentSection.update { resolved }
    }
}

@ContributesBinding(AppScope::class)
@AssistedFactory
fun interface DefaultBottomNavigationAdapterFactory : BottomNavigationAdapterFactory {
    override fun create(@Assisted backStack: NavBackStack<NavKey>): DefaultBottomNavigationAdapter
}
