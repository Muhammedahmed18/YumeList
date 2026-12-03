package com.axiel7.moelist.data.repository

/** A date in a list update: null keeps the [saved] one, empty clears it. */
internal fun String?.orSaved(saved: String?): String? =
    if (this == null) saved else ifEmpty { null }
