package com.axiel7.moelist.data.model.media

import androidx.compose.runtime.Immutable
import com.axiel7.moelist.App
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class AlternativeTitles(
    @SerialName("synonyms")
    val synonyms: List<String>?,
    @SerialName("en")
    val en: String,
    @SerialName("ja")
    val ja: String
)

/**
 * The title under the main one on the details screen: the English name, or the original one when
 * titles are in English. Null when it would only repeat [preferred].
 */
fun secondaryTitle(title: String?, en: String?, preferred: String?): String? =
    (if (App.titleLanguage == TitleLanguage.ENGLISH) title else en)
        ?.takeUnless { it.isBlank() || it == preferred }
