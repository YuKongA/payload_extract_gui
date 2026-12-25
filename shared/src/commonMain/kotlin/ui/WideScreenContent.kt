package ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.app_name
import payload_extract_gui.shared.generated.resources.icon
import state.AppViewModel
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.utils.overScrollVertical
import ui.component.errorSection
import ui.component.extractSettingsSection
import ui.component.inputSection
import ui.component.partitionListSection
import ui.component.payloadInfoSection
import ui.dialog.AboutButton
import util.FilePicker

@Composable
fun WideScreenContent(
    viewModel: AppViewModel,
    filePicker: FilePicker,
    selectFileTitle: String,
    selectOutputDirTitle: String,
) {
    val leftScrollBehavior = MiuixScrollBehavior()
    val leftBackdrop = rememberBlurBackdrop()
    val leftListState = rememberLazyListState()
    val rightListState = rememberLazyListState()

    Row(modifier = Modifier.fillMaxSize()) {
        // Left pane: TopAppBar + Input + Settings
        Scaffold(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            topBar = {
                GlassTopAppBar(
                    title = stringResource(Res.string.app_name),
                    scrollBehavior = leftScrollBehavior,
                    expandable = false,
                    backdrop = leftBackdrop,
                    progressiveBlur = true,
                    defaultWindowInsetsPadding = false,
                    contentModifier = Modifier.windowInsetsPadding(
                        WindowInsets.displayCutout
                            .union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Start),
                    ),
                    navigationIcon = {
                        AboutButton(onClick = { viewModel.showAboutDialog = true })
                    },
                )
            },
            popupHost = {},
            contentWindowInsets = WindowInsets.systemBars
                .union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.Start),
        ) { leftPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (leftBackdrop != null) Modifier.layerBackdrop(leftBackdrop) else Modifier),
            ) {
                LazyColumn(
                    state = leftListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollTopAppBar(leftScrollBehavior)
                        .nestedScroll(leftScrollBehavior.nestedScrollConnection),
                    overscrollEffect = null,
                    contentPadding = leftPadding,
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
                    }

                    errorSection(viewModel.errorMessage)
                }
            }
        }

        VerticalDivider(modifier = Modifier.fillMaxHeight())

        // Right pane: OTA Info + Partitions (or Logo when empty)
        Scaffold(
            modifier = Modifier
                .weight(1f - 0.42f)
                .fillMaxHeight(),
            popupHost = {},
            contentWindowInsets = WindowInsets.systemBars
                .union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.End),
        ) { rightPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (viewModel.metadata == null && viewModel.partitions.isEmpty()) {
                    Image(
                        painter = painterResource(Res.drawable.icon),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(128.dp),
                    )
                }

                LazyColumn(
                    state = rightListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical(),
                    overscrollEffect = null,
                    contentPadding = rightPadding,
                ) {
                    payloadInfoSection(viewModel.metadata)

                    if (viewModel.partitions.isNotEmpty()) {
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
                }
            }
        }
    }
}
