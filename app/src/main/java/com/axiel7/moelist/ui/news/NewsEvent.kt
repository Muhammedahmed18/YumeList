package com.axiel7.moelist.ui.news

import com.axiel7.moelist.ui.base.event.UiEvent

interface NewsEvent : UiEvent {
    /** Pull to refresh / Retry: asks MAL again. */
    fun refresh()
}
