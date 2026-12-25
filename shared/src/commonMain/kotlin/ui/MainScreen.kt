package ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.select_file
import payload_extract_gui.shared.generated.resources.select_output_dir
import state.AppViewModel
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import ui.dialog.AboutDialog
import ui.dialog.PartitionDetailDialog
import ui.dialog.UrlInputDialog
import util.createFilePicker
import util.isWideScreen

@Composable
fun MainScreen() {
    val viewModel = remember { AppViewModel() }
    val filePicker = remember { createFilePicker() }
    val isWide = isWideScreen()
    val pageBackdrop = rememberBlurBackdrop()

    val selectFileTitle = stringResource(Res.string.select_file)
    val selectOutputDirTitle = stringResource(Res.string.select_output_dir)

    DisposableEffect(Unit) {
        onDispose { viewModel.dispose() }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        CompositionLocalProvider(LocalPageBackdrop provides pageBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (pageBackdrop != null) Modifier.layerBackdrop(pageBackdrop) else Modifier),
            ) {
                if (isWide) {
                    WideScreenContent(
                        viewModel = viewModel,
                        filePicker = filePicker,
                        selectFileTitle = selectFileTitle,
                        selectOutputDirTitle = selectOutputDirTitle,
                    )
                } else {
                    CompactContent(
                        viewModel = viewModel,
                        filePicker = filePicker,
                        selectFileTitle = selectFileTitle,
                        selectOutputDirTitle = selectOutputDirTitle,
                    )
                }
            }
            Dialogs(viewModel = viewModel)
        }
    }
}

@Composable
fun Dialogs(
    viewModel: AppViewModel,
) {
    AboutDialog(
        show = viewModel.showAboutDialog,
        onDismissRequest = { viewModel.showAboutDialog = false },
    )
    UrlInputDialog(
        show = viewModel.showUrlDialog,
        onDismiss = { viewModel.showUrlDialog = false },
        onConfirm = { url ->
            viewModel.setInputUrl(url)
            viewModel.showUrlDialog = false
        },
    )
    PartitionDetailDialog(
        show = viewModel.showPartitionDetail,
        partition = viewModel.partitionDetailData,
        onDismissRequest = { viewModel.dismissPartitionDetail() },
        onDismissFinished = { viewModel.clearPartitionDetail() },
    )
}
