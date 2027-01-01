package com.axiel7.moelist.ui.base.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

private val Tabs = listOf(Route.Tab.Home, Route.Tab.Anime, Route.Tab.Manga)

/**
 * One back stack per bottom bar tab. Home is always underneath the current tab, so back ends on
 * Home and only Home closes the app. Survives configuration changes and process death.
 */
@Stable
class NavigationState(
    private val tabIndex: MutableIntState,
    private val backStacks: Map<Route.Tab, NavBackStack<NavKey>>,
) {
    var currentTab: Route.Tab
        get() = Tabs[tabIndex.intValue]
        set(value) {
            tabIndex.intValue = Tabs.indexOf(value)
        }

    val currentStack: NavBackStack<NavKey> get() = backStacks.getValue(currentTab)

    /** The screen on top. */
    val currentRoute: NavKey get() = currentStack.last()

    /**
     * The entries NavDisplay shows: Home's stack, then the current tab's. [pageDecorator] is
     * drawn around every screen.
     */
    @Composable
    fun toEntries(
        pageDecorator: NavEntryDecorator<NavKey>,
        entryProvider: (NavKey) -> NavEntry<NavKey>,
    ): List<NavEntry<NavKey>> {
        // Every stack is decorated, also the hidden ones, so they keep their state and ViewModels
        val entries = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    pageDecorator,
                    rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                    rememberViewModelStoreNavEntryDecorator<NavKey>(),
                ),
                entryProvider = entryProvider,
            )
        }
        val tabsInUse = if (currentTab == Route.Tab.Home) listOf(Route.Tab.Home)
        else listOf(Route.Tab.Home, currentTab)
        return tabsInUse.flatMap { entries.getValue(it) }
    }
}

@Composable
fun rememberNavigationState(): NavigationState {
    val tabIndex = rememberSaveable { mutableIntStateOf(0) }
    val backStacks = Tabs.associateWith { rememberNavBackStack(it) }
    return remember { NavigationState(tabIndex, backStacks) }
}
