package ui.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.cancel
import payload_extract_gui.shared.generated.resources.clear
import payload_extract_gui.shared.generated.resources.confirm
import payload_extract_gui.shared.generated.resources.ic_clear
import payload_extract_gui.shared.generated.resources.ic_paste
import payload_extract_gui.shared.generated.resources.input_url
import payload_extract_gui.shared.generated.resources.input_url_summary
import payload_extract_gui.shared.generated.resources.paste
import payload_extract_gui.shared.generated.resources.url
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun UrlInputDialog(
    show: Boolean,
    backdrop: Backdrop,
    onDismiss: () -> Unit,
    onDismissFinished: () -> Unit = {},
    onConfirm: (String) -> Unit,
) {
    // Reset on open, not on close, so the text stays visible through the exit animation.
    val urlState = rememberTextFieldState()
    LaunchedEffect(show) {
        if (show) urlState.clearText()
    }
    val clipboardManager = LocalClipboardManager.current
    val confirm: () -> Unit = {
        val url = urlState.text.toString()
        if (url.isNotBlank()) onConfirm(url)
    }

    GlassDialog(
        show = show,
        backdrop = backdrop,
        title = stringResource(Res.string.input_url),
        summary = stringResource(Res.string.input_url_summary),
        onDismissRequest = onDismiss,
        onDismissFinished = onDismissFinished,
    ) {
        GlassTextField(
            state = urlState,
            label = stringResource(Res.string.url),
            useLabelAsPlaceholder = true,
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 4),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { confirm() },
            trailingIcon = {
                if (urlState.text.isEmpty()) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_paste),
                        contentDescription = stringResource(Res.string.paste),
                        tint = MiuixTheme.colorScheme.onSecondaryVariant,
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .size(20.dp)
                            .clickable(
                                indication = null,
                                interactionSource = null,
                            ) {
                                clipboardManager.getText()?.text?.let {
                                    urlState.setTextAndPlaceCursorAtEnd(it)
                                }
                            },
                    )
                } else {
                    Icon(
                        painter = painterResource(Res.drawable.ic_clear),
                        contentDescription = stringResource(Res.string.clear),
                        tint = MiuixTheme.colorScheme.onSecondaryVariant,
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .size(20.dp)
                            .clickable(
                                indication = null,
                                interactionSource = null,
                            ) { urlState.clearText() },
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = onDismiss,
                role = GlassDialogButtonRole.Normal,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(Res.string.cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = confirm,
                enabled = urlState.text.isNotBlank(),
                role = GlassDialogButtonRole.Primary,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(Res.string.confirm),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}
