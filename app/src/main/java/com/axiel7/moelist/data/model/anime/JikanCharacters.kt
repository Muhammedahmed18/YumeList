package com.axiel7.moelist.data.model.anime

import com.axiel7.moelist.data.model.media.Character
import com.axiel7.moelist.data.model.media.MainPicture
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JikanCharactersResponse(
    val data: List<JikanCharacter> = emptyList()
)

/** Only the ids and voice actors: MAL's own API has the rest. */
@Serializable
data class JikanCharacter(
    val character: Entry,
    @SerialName("voice_actors")
    val voiceActors: List<JikanVoiceActor> = emptyList(),
) {
    @Serializable
    data class Entry(
        @SerialName("mal_id")
        val malId: Int,
    )
}

@Serializable
data class JikanVoiceActor(
    val person: Person,
    val language: String? = null,
) {
    @Serializable
    data class Person(
        @SerialName("mal_id")
        val malId: Int,
        val name: String? = null,
        val images: Images? = null,
    )

    @Serializable
    data class Images(
        val jpg: Jpg? = null,
    )

    @Serializable
    data class Jpg(
        @SerialName("image_url")
        val imageUrl: String? = null,
    )

    fun toVoiceActor() = Character.VoiceActor(
        node = Character.Node(
            id = person.malId,
            // Comes as "Last, First", or a single name
            firstName = person.name?.substringAfter(", "),
            lastName = person.name?.substringBefore(", ", missingDelimiterValue = ""),
            mainPicture = MainPicture(medium = person.images?.jpg?.imageUrl),
        ),
        language = language,
    )
}
