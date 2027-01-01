package com.axiel7.moelist.ui.base.navigation

/** Changes [NavigationState] in response to navigation events. */
class Navigator(val state: NavigationState) {

    /** Called before every change, so a back swipe still being animated can make way for it. */
    var onNavigate: () -> Unit = {}

    /** A tab route switches to that tab; anything else is pushed onto the current tab. */
    fun navigate(route: Route) {
        onNavigate()
        if (route is Route.Tab) {
            state.currentTab = route
        } else if (state.currentRoute != route) {
            // The same screen twice in a row would share one state, so it isn't added
            state.currentStack.add(route)
        }
    }

    fun goBack() {
        onNavigate()
        if (state.currentStack.size > 1) state.currentStack.removeLastOrNull()
        else state.currentTab = Route.Tab.Home
    }

    /** Back to the current tab's first screen (tapping the selected tab). */
    fun popToRoot() {
        onNavigate()
        while (state.currentStack.size > 1) state.currentStack.removeLastOrNull()
    }
}
