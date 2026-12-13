package com.dicek.app.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp

@Composable
fun ThemeModeSwitcher(modifier: Modifier = Modifier) {
    val controller = LocalThemeController.current
    val appearance = LocalThemeAppearance.current
    val modes = ThemeMode.builtIn
    val palettes = ThemePalette.builtIn

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = controller.mode == mode,
                    onClick = { controller.select(mode) },
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                    icon = {},
                    label = { Text(mode.switchLabel()) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            palettes.forEach { palette ->
                PaletteChip(
                    label = palette.displayName,
                    selected = controller.palette.id == palette.id,
                    onClick = { controller.selectPalette(palette) },
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "当前外观：${if (appearance == ThemeAppearance.Dark) "深色" else "浅色"} · ${controller.palette.displayName}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * 自定义平滑 Hover 态的配色切换胶囊，避免 Web 端默认 Chip 状态层出现双重矩形灰块，并附带手型光标。
 */
@Composable
private fun PaletteChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val colors = MaterialTheme.colorScheme

    val containerColor by animateColorAsState(
        targetValue = when {
            selected && isHovered -> colors.primaryContainer.copy(alpha = 0.88f)
            selected -> colors.primaryContainer
            isHovered -> colors.surfaceContainerHigh
            else -> colors.surfaceContainerLow
        },
        animationSpec = tween(durationMillis = 150),
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> colors.primary.copy(alpha = 0.65f)
            isHovered -> colors.outline
            else -> colors.outline.copy(alpha = 0.4f)
        },
        animationSpec = tween(durationMillis = 150),
    )

    val contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant

    Surface(
        onClick = onClick,
        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        interactionSource = interactionSource,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

private fun ThemeMode.switchLabel(): String = when (this) {
    ThemeMode.System -> "跟随系统"
    ThemeMode.Light -> "浅色"
    ThemeMode.Dark -> "深色"
}
