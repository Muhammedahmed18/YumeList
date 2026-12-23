package com.axiel7.moelist.ui.base.navigation

/** Changes [NavigationState] in response to navigation events. */
class Navigator(val state: NavigationState) {

    /** A tab route switches to that tab; anything else is pushed onto the current tab. */
    fun navigate(route: Route) {
        if (route is Route.Tab) {
            state.currentTab = route
        } else if (state.currentRoute != route) {
            // The same screen twice in a row would share one state, so it isn't added
            state.currentStack.add(route)
        }
    }

    fun goBack() {
        if (state.currentStack.size > 1) state.currentStack.removeLastOrNull()
        else state.currentTab = Route.Tab.Home
    }

    /** Back to the current tab's first screen (tapping the selected tab). */
    fun popToRoot() {
        while (state.currentStack.size > 1) state.currentStack.removeLastOrNull()
    }
}
