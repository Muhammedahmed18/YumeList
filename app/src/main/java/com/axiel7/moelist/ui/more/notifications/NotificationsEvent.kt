package com.axiel7.moelist.ui.more.notifications

import com.axiel7.moelist.ui.base.event.UiEvent
import com.axiel7.moelist.worker.SavedReminder

interface NotificationsEvent : UiEvent {
    fun removeNotification(animeId: Int)
    fun undoRemoveNotification(reminders: List<SavedReminder>)
    fun removeAllNotifications()
}