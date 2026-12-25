package com.axiel7.moelist.ui.calendar

import com.axiel7.moelist.ui.base.event.UiEvent

interface CalendarEvent : UiEvent {
    /** Pull to refresh / Retry: asks MAL again. */
    fun refresh()
}
