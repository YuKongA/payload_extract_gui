package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import state.AppViewModel
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import ui.component.errorSection
import ui.component.extractSettingsSection
import ui.component.inputSection
import ui.component.partitionListSection
import ui.component.payloadInfoSection
import util.FilePicker

@Composable
fun CompactContent(
    viewModel: AppViewModel,
    innerPadding: PaddingValues,
    scrollBehavior: ScrollBehavior,
    filePicker: FilePicker,
    selectFileTitle: String,
    selectOutputDirTitle: String,
    contentBackdrop: LayerBackdrop,
) {
    val lazyListState = rememberLazyListState()

    // The recorded layer wraps the scrolling container instead of being attached to the list
    // itself: at the bottom edge the overscroll effect shifts the list, and recording the moving
    // list made the glass top bar sample a stale, clipped frame. The wrapper stays still while the
    // list draws inside it, mirroring the official GlassTopAppBar example.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .layerBackdrop(contentBackdrop)
            .background(MiuixTheme.colorScheme.surface),
    ) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                // Report the elastic offset so the bar can react without competing with the
                // theme overscroll; the explicit effect below replaces the theme-provided one.
                .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            overscrollEffect = null,
            contentPadding = innerPadding,
        ) {
            inputSection(
                inputDisplayName = viewModel.inputDisplayName,
                isLoading = viewModel.isLoading,
                onSelectFile = {
                    filePicker.pickFile(selectFileTitle, listOf(".bin", ".zip")) { file ->
                        if (file != null) viewModel.selectFile(file)
                    }
                },
                onInputUrl = { viewModel.showUrlDialog = true },
                onParse = { viewModel.loadPayload() },
            )

            payloadInfoSection(viewModel.metadata)

            if (viewModel.partitions.isNotEmpty()) {
                extractSettingsSection(
                    outputDir = viewModel.outputDir,
                    threadCount = viewModel.threadCount,
                    verifyHash = viewModel.verifyHash,
                    onSelectOutputDir = {
                        filePicker.pickDirectory(selectOutputDirTitle) { path ->
                            if (path != null) viewModel.updateOutputDir(path)
                        }
                    },
                    onThreadCountChange = { viewModel.threadCount = it },
                    onVerifyHashChange = { viewModel.updateVerifyHash(it) },
                )

                partitionListSection(
                    partitions = viewModel.filteredPartitions,
                    completedPartitions = viewModel.completedPartitions,
                    failedPartitions = viewModel.failedPartitions,
                    currentPartition = viewModel.currentPartition,
                    partitionProgress = viewModel.partitionProgress,
                    extractionEnabled = viewModel.outputDir.isNotBlank(),
                    onExtract = { viewModel.extractPartition(it) },
                    onDetail = { viewModel.openPartitionDetail(it) },
                )
            }

            errorSection(viewModel.errorMessage)
        }
    }
}
