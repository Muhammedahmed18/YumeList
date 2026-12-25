package com.axiel7.moelist.ui.home

import com.axiel7.moelist.data.model.recommendation.RecommendedMedia
import com.axiel7.moelist.ui.base.event.UiEvent

interface HomeEvent : UiEvent {
    /** Loads both sections now (first load, Retry). */
    fun initRequestChain(isLoggedIn: Boolean)

    /** Pull to refresh: asks MAL again for every section, For You included. */
    fun refresh(isLoggedIn: Boolean) = initRequestChain(isLoggedIn)

    /**
     * Loads only if needed: Home is rebuilt every time you come back to it, and this skips the
     * reload when both sections already loaded for the same login state.
     */
    fun loadIfNeeded(isLoggedIn: Boolean) = initRequestChain(isLoggedIn)

    /** Retry of the For You section only. */
    fun retryForYou(isLoggedIn: Boolean) {}

    fun addRecommendationToPlan(item: RecommendedMedia) {}
    fun undoAddRecommendationToPlan(item: RecommendedMedia) {}
    fun hideRecommendation(item: RecommendedMedia) {}
    fun undoHideRecommendation(item: RecommendedMedia) {}
    fun onRecommendationActionShown() {}
}
