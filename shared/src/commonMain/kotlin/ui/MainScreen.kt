package ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.app_name
import payload_extract_gui.shared.generated.resources.select_file
import payload_extract_gui.shared.generated.resources.select_output_dir
import state.AppViewModel
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.dialog.AboutDialog
import ui.dialog.PartitionDetailDialog
import ui.dialog.UrlInputDialog
import util.createFilePicker
import util.isWideScreen

@Composable
fun MainScreen() {
    val viewModel = remember { AppViewModel() }
    val scrollBehavior = MiuixScrollBehavior()
    val filePicker = remember { createFilePicker() }
    val isWide = isWideScreen()
    // Two recordings, mirroring the official GlassPage example:
    // - contentBackdrop records only the scrollable page content; the glass top bar samples it.
    // - pageBackdrop records the whole page surface (bars included) and is sampled by the glass
    //   dialogs, which are hosted by the outer Scaffold's popup host, outside both recordings.
    val contentBackdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    val pageBackdrop = rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface)
    // Only record the full-page layer while a dialog is visible (including its exit animation),
    // so the common case pays no extra offscreen capture. Mirrors the official GlassPage sample:
    // the flags below are read during composition, so recording starts in the same frame the
    // dialog appears; [dialogLatch] keeps it alive until the exit animation has finished.
    val anyDialogVisible = viewModel.showUrlDialog ||
        viewModel.showPartitionDetail ||
        viewModel.showAboutDialog
    var dialogLatch by remember { mutableStateOf(false) }
    // The dialog flags themselves already start recording in the frame a dialog appears; the
    // latch only keeps it running until onDismissFinished reports the exit animation is done.
    LaunchedEffect(anyDialogVisible) {
        if (anyDialogVisible) dialogLatch = true
    }
    val pageBackdropActive = dialogLatch || anyDialogVisible
    val onDialogDismissed: () -> Unit = { dialogLatch = false }

    val selectFileTitle = stringResource(Res.string.select_file)
    val selectOutputDirTitle = stringResource(Res.string.select_output_dir)

    DisposableEffect(Unit) {
        onDispose { viewModel.dispose() }
    }

    // Outer host: provides the MiuixPopupHost that GlassDialog needs. Its popup slot is not part
    // of the recorded layers below, so dialogs and their scrims never sample themselves.
    // The outer Scaffold only hosts popups; the inner Scaffold owns insets so the top bar and
    // list padding are applied exactly once (matching the original single-Scaffold layout).
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (pageBackdropActive) Modifier.layerBackdrop(pageBackdrop) else Modifier),
        ) {
            if (isWide) {
                Scaffold { innerPadding ->
                    WideScreenContent(
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                        scrollBehavior = scrollBehavior,
                        filePicker = filePicker,
                        selectFileTitle = selectFileTitle,
                        selectOutputDirTitle = selectOutputDirTitle,
                        backdrop = pageBackdrop,
                        onDialogDismissed = onDialogDismissed,
                    )
                }
            } else {
                Scaffold(
                    topBar = {
                        GlassTopAppBar(
                            title = stringResource(Res.string.app_name),
                            scrollBehavior = scrollBehavior,
                            backdrop = contentBackdrop,
                            // The recorded layer above is a static wrapper, so the progressive
                            // band's sampling stays aligned while the list overscrolls.
                            progressiveBlur = true,
                            navigationIcon = {
                                AboutDialog(
                                    show = viewModel.showAboutDialog,
                                    onShow = { viewModel.showAboutDialog = true },
                                    onDismissRequest = { viewModel.showAboutDialog = false },
                                    onDismissFinished = onDialogDismissed,
                                    backdrop = pageBackdrop,
                                )
                            },
                        )
                    },
                ) { innerPadding ->
                    CompactContent(
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                        scrollBehavior = scrollBehavior,
                        filePicker = filePicker,
                        selectFileTitle = selectFileTitle,
                        selectOutputDirTitle = selectOutputDirTitle,
                        contentBackdrop = contentBackdrop,
                    )
                }
            }
        }
        Dialogs(
            viewModel = viewModel,
            backdrop = pageBackdrop,
            onDialogDismissed = onDialogDismissed,
        )
    }
}

@Composable
fun Dialogs(
    viewModel: AppViewModel,
    backdrop: Backdrop,
    onDialogDismissed: () -> Unit,
) {
    UrlInputDialog(
        show = viewModel.showUrlDialog,
        backdrop = backdrop,
        onDismiss = { viewModel.showUrlDialog = false },
        onDismissFinished = onDialogDismissed,
        onConfirm = { url ->
            viewModel.setInputUrl(url)
            viewModel.showUrlDialog = false
        },
    )
    PartitionDetailDialog(
        show = viewModel.showPartitionDetail,
        backdrop = backdrop,
        partition = viewModel.partitionDetailData,
        onDismissRequest = { viewModel.dismissPartitionDetail() },
        onDismissFinished = {
            viewModel.clearPartitionDetail()
            onDialogDismissed()
        },
    )
}
