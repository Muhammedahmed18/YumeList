package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.score.ScoreSlider
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CheckCircle
import com.axiel7.moelist.ui.theme.Spacing24
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.Spacing16
import com.axiel7.moelist.ui.theme.Spacing8
import com.axiel7.moelist.ui.theme.Spacing4
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.ShapeCardLarge
import com.axiel7.moelist.utils.DateUtils.toLocalized
import java.time.LocalDate

private val DialogIconSize = 48.dp

/**
 * M3 dialog shown right after an anime/manga entry moves to Completed
 * (via the quick +1 episode/chapter action) while its score is still unset.
 * Lets the user rate it on the spot instead of forgetting to later.
 */
@Composable
fun SetScoreDialog(
    mediaTitle: String,
    finishDate: LocalDate?,
    onDismiss: () -> Unit,
    onFinish: (score: Int) -> Unit,
) {
    // Kept across rotation
    var score by rememberSaveable { mutableIntStateOf(0) }

    // BasicAlertDialog gives dialog semantics, insets and the standard dialog width limits
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = ShapeCardLarge,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(
                // Scrolls when large fonts or landscape leave too little height
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(DialogIconSize)
                        .padding(bottom = Spacing8)
                )

                Text(
                    text = stringResource(R.string.set_score_dialog_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(Spacing4))

                Text(
                    text = mediaTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                if (finishDate != null) {
                    Text(
                        text = stringResource(
                            R.string.set_score_dialog_finished_on,
                            finishDate.toLocalized()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(Spacing20))

                ScoreSlider(
                    score = score,
                    onValueChange = { score = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Spacing16))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    // M3 dialog actions: end-aligned, 8dp apart
                    horizontalArrangement = Arrangement.spacedBy(Spacing8, Alignment.End),
                ) {
                    TextButton(
                        onClick = onDismiss,
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(text = stringResource(R.string.skip))
                    }
                    Button(
                        onClick = { onFinish(score) },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(text = stringResource(R.string.rate))
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SetScoreDialogPreview() {
    MoeListTheme {
        SetScoreDialog(
            mediaTitle = "Frieren: Beyond Journey's End",
            finishDate = LocalDate.now(),
            onDismiss = {},
            onFinish = {},
        )
    }
}
