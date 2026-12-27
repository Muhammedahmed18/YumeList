package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.score.ScoreSlider
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.outlined.CheckCircle
import com.axiel7.moelist.ui.theme.Spacing20
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.utils.DateUtils.toLocalized
import java.time.LocalDate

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

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = stringResource(R.string.set_score_dialog_title),
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(
                // Scrolls when large fonts or landscape leave too little height
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = mediaTitle,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )

                if (finishDate != null) {
                    Text(
                        text = stringResource(
                            R.string.set_score_dialog_finished_on,
                            finishDate.toLocalized()
                        ),
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(Spacing20))

                ScoreSlider(
                    score = score,
                    onValueChange = { score = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onFinish(score) },
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.rate))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
            ) {
                Text(text = stringResource(R.string.skip))
            }
        },
    )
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
