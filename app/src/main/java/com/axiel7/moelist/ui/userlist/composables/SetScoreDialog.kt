package com.axiel7.moelist.ui.userlist.composables

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.R
import com.axiel7.moelist.ui.composables.AppDialog
import com.axiel7.moelist.ui.composables.AppDialogMessage
import com.axiel7.moelist.ui.composables.score.LargeScoreSlider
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
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SetScoreDialog(
    mediaTitle: String,
    finishDate: LocalDate?,
    onDismiss: () -> Unit,
    onFinish: (score: Int) -> Unit,
) {
    // Kept across rotation
    var score by rememberSaveable { mutableIntStateOf(0) }

    AppDialog(
        title = stringResource(R.string.set_score_dialog_title),
        confirmLabel = stringResource(R.string.rate),
        onConfirm = { onFinish(score) },
        dismissLabel = stringResource(R.string.skip),
        onDismiss = onDismiss,
        icon = rememberVectorPainter(Icons.Outlined.CheckCircle),
        iconShape = MaterialShapes.Sunny,
        iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
        iconContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Text(
            text = mediaTitle,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (finishDate != null) {
            AppDialogMessage(
                text = stringResource(
                    R.string.set_score_dialog_finished_on,
                    finishDate.toLocalized()
                ),
            )
        }
        Spacer(modifier = Modifier.height(Spacing20))
        LargeScoreSlider(
            title = stringResource(R.string.score),
            score = score,
            onValueChange = { score = it },
        )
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
