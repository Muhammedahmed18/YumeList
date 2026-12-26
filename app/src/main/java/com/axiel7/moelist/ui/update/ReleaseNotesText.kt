package com.axiel7.moelist.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.axiel7.moelist.ui.theme.Spacing12
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.utils.NoteSpan
import com.axiel7.moelist.utils.ReleaseNote

/** Release notes from GitHub, with headings and bullets in the app's own type styles. */
@Composable
fun ReleaseNotesText(
    notes: List<ReleaseNote>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing8),
    ) {
        notes.forEachIndexed { index, note ->
            when (note) {
                is ReleaseNote.Heading -> Text(
                    text = note.spans.toAnnotatedString(),
                    style = if (note.level <= 2) MaterialTheme.typography.titleMediumEmphasized
                    else MaterialTheme.typography.titleSmallEmphasized,
                    color = colors.onSurface,
                    modifier = Modifier
                        .padding(top = if (index == 0) Spacing8 else Spacing12)
                        .semantics { heading() },
                )

                is ReleaseNote.Bullet -> Row(
                    modifier = Modifier.padding(start = if (note.nested) Spacing16 else Spacing8),
                    horizontalArrangement = Arrangement.spacedBy(Spacing8),
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primary,
                    )
                    Text(
                        text = note.spans.toAnnotatedString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }

                is ReleaseNote.Paragraph -> Text(
                    text = note.spans.toAnnotatedString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

private fun List<NoteSpan>.toAnnotatedString(): AnnotatedString = buildAnnotatedString {
    this@toAnnotatedString.forEach { span ->
        val style = SpanStyle(
            fontWeight = if (span.bold) FontWeight.SemiBold else null,
            fontFamily = if (span.code) FontFamily.Monospace else null,
        )
        withStyle(style) { append(span.text) }
    }
}
