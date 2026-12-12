package com.dicek.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dicek.app.theme.AppTheme
import com.dicek.app.theme.LocalThemeAppearance
import com.dicek.app.theme.LocalThemeController
import com.dicek.app.theme.ThemeAppearance
import com.dicek.app.theme.ThemeMode

/**
 * 所有平台共享的 UI 入口。
 *
 * Kotlin 2.4.21 / Compose Multiplatform 1.13.0
 */
@Composable
fun App() {
    AppTheme {
        var count by remember { mutableIntStateOf(0) }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Compose Multiplatform",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "运行平台：${platformName()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(16.dp))
                ThemeModeSwitcher()
                Spacer(Modifier.height(24.dp))

                Card(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Kotlin 2.4.21 · Compose 1.13.0",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "已点击 $count 次",
                            style = MaterialTheme.typography.displaySmall,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { count++ }) {
                            Text("点我 +1")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeSwitcher() {
    val controller = LocalThemeController.current
    val appearance = LocalThemeAppearance.current
    val modes = ThemeMode.builtIn

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = controller.mode == mode,
                    onClick = { controller.select(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                    icon = {},
                    label = { Text(mode.switchLabel()) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "当前外观：${if (appearance == ThemeAppearance.Dark) "深色" else "浅色"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun ThemeMode.switchLabel(): String = when (this) {
    ThemeMode.System -> "跟随系统"
    ThemeMode.Light -> "浅色"
    ThemeMode.Dark -> "深色"
}

/** 各平台自行实现，用于在界面上展示当前运行环境。 */
expect fun platformName(): String
