package com.axiel7.moelist.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A release as GitHub's API returns it. */
@Serializable
data class GitHubRelease(
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("html_url")
    val htmlUrl: String,
    val body: String? = null,
    @SerialName("published_at")
    val publishedAt: String? = null,
    val assets: List<GitHubAsset> = emptyList(),
)

@Serializable
data class GitHubAsset(
    val name: String,
    val size: Long = 0,
    val state: String? = null,
)

/** The latest release and the APK in it that fits this device. Kept in preferences as JSON. */
@Serializable
data class AppRelease(
    /** Without the tag's "v", such as "3.6.0". */
    val version: String,
    val pageUrl: String,
    /** Release notes, in GitHub's Markdown. */
    val notes: String,
    /** ISO date and time. */
    val publishedAt: String?,
    val apkName: String,
    val apkSize: Long,
)
