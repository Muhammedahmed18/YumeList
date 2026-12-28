package com.axiel7.moelist.data.model.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.axiel7.moelist.R
import com.axiel7.moelist.data.model.base.Localizable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.apache.commons.text.StringEscapeUtils

@Serializable
data class Character(
    val node: Node,
    val role: Role? = null,
    @SerialName("voice_actors")
    val voiceActors: List<VoiceActor> = emptyList(),
) {
    @Serializable
    data class Node(
        @SerialName("id")
        val id: Int,
        @SerialName("first_name")
        val firstName: String? = null,
        @SerialName("last_name")
        val lastName: String? = null,
        @SerialName("alternative_name")
        val alternativeName: String? = null,
        @SerialName("main_picture")
        val mainPicture: MainPicture? = null,
        @SerialName("biography")
        val biography: String? = null,
    ) {
        fun fullName(): String {
            // MAL API returns special characters escaped
            val firstNameUnescaped = StringEscapeUtils.unescapeHtml4(firstName.orEmpty())
            val lastNameUnescaped = StringEscapeUtils.unescapeHtml4(lastName.orEmpty())
            return "$firstNameUnescaped $lastNameUnescaped".trim()
        }
    }

    @Serializable
    data class VoiceActor(
        val node: Node,
        val language: String? = null,
    )

    @Serializable
    enum class Role : Localizable {
        @SerialName("Main")
        MAIN,

        @SerialName("Supporting")
        SUPPORTING;

        @Composable
        override fun localized() = when (this) {
            MAIN -> stringResource(R.string.role_main)
            SUPPORTING -> stringResource(R.string.role_supporting)
        }
    }

    fun fullName() = node.fullName()

    /** The Japanese voice actor, or the first one listed when there's none (or no language). */
    fun mainVoiceActor(): VoiceActor? =
        voiceActors.find { it.language.equals("Japanese", ignoreCase = true) }
            ?: voiceActors.firstOrNull()
}
