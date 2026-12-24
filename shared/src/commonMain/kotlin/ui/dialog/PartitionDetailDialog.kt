package ui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.PartitionInfo
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.close
import payload_extract_gui.shared.generated.resources.operations
import payload_extract_gui.shared.generated.resources.sha256
import payload_extract_gui.shared.generated.resources.size
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import util.formatFileSize

@Composable
fun PartitionDetailDialog(
    show: Boolean,
    backdrop: Backdrop,
    partition: PartitionInfo?,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
) {
    GlassDialog(
        show = show,
        backdrop = backdrop,
        title = partition?.name ?: "",
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
    ) {
        partition?.let { p ->
            // The detail fields scroll on their own when the SHA-256 value is long; the close
            // action stays pinned below the scrollable GlassCard.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                ) {
                    InfoTextView(title = stringResource(Res.string.size), text = formatFileSize(p.size))
                    InfoTextView(title = stringResource(Res.string.operations), text = p.operations.toString())
                    p.hash?.let { hash ->
                        InfoTextView(title = stringResource(Res.string.sha256), text = hash, isLast = true)
                    }
                }
            }
            GlassDialogButton(
                onClick = onDismissRequest,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                role = GlassDialogButtonRole.Primary,
            ) {
                Text(
                    text = stringResource(Res.string.close),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Composable
private fun InfoTextView(title: String, text: String, isLast: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (isLast) 0.dp else 16.dp),
    ) {
        Text(
            text = title,
            color = MiuixTheme.colorScheme.onSecondaryVariant,
            fontSize = 13.sp,
        )
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
