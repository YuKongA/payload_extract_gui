package ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import model.ExtractProgress
import model.PartitionInfo
import org.jetbrains.compose.resources.stringResource
import payload_extract_gui.shared.generated.resources.Res
import payload_extract_gui.shared.generated.resources.partitions_count
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun LazyListScope.partitionListSection(
    partitions: List<PartitionInfo>,
    completedPartitions: Set<String>,
    failedPartitions: Map<String, String>,
    currentPartition: String?,
    partitionProgress: Map<String, ExtractProgress>,
    extractionEnabled: Boolean,
    onExtract: (String) -> Unit,
    onDetail: (PartitionInfo) -> Unit,
) {
    item(key = "partition_header") {
        SmallTitle(text = stringResource(Res.string.partitions_count, partitions.size))
    }

    itemsIndexed(
        items = partitions,
        key = { _, partition -> partition.name },
    ) { index, partition ->
        val status = when (partition.name) {
            currentPartition -> PartitionStatus.EXTRACTING
            in completedPartitions -> PartitionStatus.COMPLETED
            in failedPartitions -> PartitionStatus.FAILED
            else -> PartitionStatus.IDLE
        }
        val isFirst = index == 0
        val isLast = index == partitions.lastIndex
        val topCorner = if (isFirst) 16.dp else 0.dp
        val bottomCorner = if (isLast) 16.dp else 0.dp
        val containerColor = MiuixTheme.colorScheme.surfaceContainer
        val seamBleed = if (!isLast && containerColor.alpha == 1f) {
            Modifier.drawBehind {
                val bleedTop = (size.height - 2f).coerceAtLeast(0f)
                drawRect(
                    color = containerColor,
                    topLeft = Offset(0f, bleedTop),
                    size = Size(size.width, size.height - bleedTop + 2f),
                )
            }
        } else {
            Modifier
        }
        val shapeModifier = if (topCorner == 0.dp && bottomCorner == 0.dp) {
            Modifier.background(containerColor)
        } else {
            Modifier
                .squircleClip(
                    topStart = topCorner,
                    topEnd = topCorner,
                    bottomStart = bottomCorner,
                    bottomEnd = bottomCorner,
                )
                .background(containerColor)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = if (isLast) 12.dp else 0.dp)
                .then(seamBleed)
                .then(shapeModifier),
        ) {
            PartitionListItem(
                partition = partition,
                status = status,
                progress = partitionProgress[partition.name],
                extractionEnabled = extractionEnabled,
                onExtract = { onExtract(partition.name) },
                onDetail = { onDetail(partition) },
            )
        }
    }
}
