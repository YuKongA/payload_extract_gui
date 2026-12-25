package ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.app_name
import state.AppViewModel
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import ui.component.errorSection
import ui.component.extractSettingsSection
import ui.component.inputSection
import ui.component.partitionListSection
import ui.component.payloadInfoSection
import ui.dialog.AboutButton
import util.FilePicker

@Composable
fun CompactContent(
    viewModel: AppViewModel,
    filePicker: FilePicker,
    selectFileTitle: String,
    selectOutputDirTitle: String,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val contentBackdrop = rememberBlurBackdrop()
    val lazyListState = rememberLazyListState()

    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(Res.string.app_name),
                scrollBehavior = scrollBehavior,
                backdrop = contentBackdrop,
                progressiveBlur = true,
                navigationIcon = {
                    AboutButton(onClick = { viewModel.showAboutDialog = true })
                },
            )
        },
        popupHost = {},
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (contentBackdrop != null) Modifier.layerBackdrop(contentBackdrop) else Modifier),
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollTopAppBar(scrollBehavior)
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
}
