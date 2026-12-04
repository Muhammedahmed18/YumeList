package com.axiel7.moelist.ui.more.settings.content

import com.axiel7.moelist.ui.base.event.UiEvent

interface ContentEvent : UiEvent {
    fun setShowNsfw(value: Boolean)
    fun setHideScores(value: Boolean)
    fun setLoadCharacters(value: Boolean)
    fun setShowForYou(value: Boolean)
}
