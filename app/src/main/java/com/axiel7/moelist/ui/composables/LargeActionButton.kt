package com.axiel7.moelist.ui.composables

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.axiel7.moelist.ui.icons.Icons
import com.axiel7.moelist.ui.icons.rounded.Check
import com.axiel7.moelist.ui.theme.ButtonHeightLarge
import com.axiel7.moelist.ui.theme.MoeListTheme
import com.axiel7.moelist.ui.theme.Spacing8

/**
 * The full-width main action of a screen or sheet, with the Expressive press morph.
 *
 * @param isLoading shows a loading indicator in place of the leading icon and ignores taps. The
 * button is not disabled for this: a disabled button turns grey and see-through, which flashes
 * on every tap
 * @param leadingIcon optional icon before the label; it's given the button's icon size
 * @param trailingIcon optional icon after the label; it's given the button's icon size
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LargeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val iconSize = ButtonDefaults.iconSizeFor(ButtonHeightLarge)
    val iconSpacing = ButtonDefaults.iconSpacingFor(ButtonHeightLarge)

    Button(
        onClick = { if (!isLoading) onClick() },
        enabled = enabled,
        shapes = ButtonDefaults.shapes(),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ButtonHeightLarge),
        contentPadding = ButtonDefaults.contentPaddingFor(
            buttonHeight = ButtonHeightLarge,
            hasEndIcon = trailingIcon != null,
        ),
    ) {
        if (isLoading) {
            LoadingIndicator(
                modifier = Modifier.size(iconSize),
                color = LocalContentColor.current,
            )
            Spacer(modifier = Modifier.width(iconSpacing))
        } else if (leadingIcon != null) {
            Box(modifier = Modifier.size(iconSize), propagateMinConstraints = true) {
                leadingIcon()
            }
            Spacer(modifier = Modifier.width(iconSpacing))
        }
        Text(
            text = text,
            style = ButtonDefaults.textStyleFor(ButtonHeightLarge)
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(iconSpacing))
            Box(modifier = Modifier.size(iconSize), propagateMinConstraints = true) {
                trailingIcon()
            }
        }
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun LargeActionButtonPreview() {
    MoeListTheme {
        Surface {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing8)) {
                LargeActionButton(
                    text = "Apply",
                    onClick = {},
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                    },
                )
                LargeActionButton(text = "Signing in", onClick = {}, isLoading = true)
                LargeActionButton(text = "Apply", onClick = {}, enabled = false)
            }
        }
    }
}
