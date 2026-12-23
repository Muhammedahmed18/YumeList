package com.axiel7.moelist.data.model.media

import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.base.Localizable
import kotlinx.serialization.Serializable

@Serializable
enum class MediaType : Localizable {
    ANIME, MANGA;

    override val labelRes: Int
        get() = when (this) {
            ANIME -> R.string.anime
            MANGA -> R.string.manga
        }
}