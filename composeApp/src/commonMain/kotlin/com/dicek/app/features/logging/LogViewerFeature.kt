package com.dicek.app.features.logging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dicek.app.i18n.AppStrings
import com.dicek.app.logging.AppLogger
import com.dicek.app.logging.DefaultLogFormatter
import com.dicek.app.logging.LogLevel
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass

@Serializable
data object LogViewerRoute : AppRoute

object LogViewerFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(LogViewerRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? =
        if (route is LogViewerRoute) "/logs" else null

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? =
        if (url.path == "/logs") LogViewerRoute else null

    override fun titleFor(route: AppRoute, strings: AppStrings): String? =
        if (route is LogViewerRoute) strings.navLogs else null

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<LogViewerRoute> {
            LogViewerScreen(
                onBack = { navigator.pop() },
            )
        }
    }
}

@Composable
private fun LogViewerScreen(onBack: () -> Unit) {
    var selectedMinLevel by remember { mutableStateOf(LogLevel.VERBOSE) }
    val formatter = remember { DefaultLogFormatter(includeStackTrace = true) }
    val demoLogger = remember { AppLogger.tag("Demo") }

    val filteredEvents = AppLogger.memorySink.events
        .asReversed()
        .filter { it.level.priority >= selectedMinLevel.priority }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "日志系统面板（${filteredEvents.size}）",
                    style = MaterialTheme.typography.titleLarge,
                )
                OutlinedButton(onClick = onBack) {
                    Text("返回")
                }
            }

            Spacer(Modifier.height(8.dp))

            FlexBox(
                config = {
                    wrap(FlexWrap.Wrap)
                    rowGap(4.dp)
                    columnGap(6.dp)
                },
            ) {
                LogLevel.entries.forEach { level ->
                    FilterChip(
                        selected = selectedMinLevel == level,
                        onClick = { selectedMinLevel = level },
                        label = { Text(level.name) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            FlexBox(
                config = {
                    wrap(FlexWrap.Wrap)
                    gap(8.dp)
                },
            ) {
                Button(
                    onClick = {
                        demoLogger.i(metadata = mapOf("action" to "tap")) { "记录一条 INFO 日志" }
                    },
                ) {
                    Text("写 INFO")
                }
                Button(
                    onClick = {
                        demoLogger.w(metadata = mapOf("code" to "429")) { "模拟限流警告" }
                    },
                ) {
                    Text("写 WARN")
                }
                Button(
                    onClick = {
                        demoLogger.e(
                            throwable = IllegalStateException("示例异常堆栈"),
                            metadata = mapOf("module" to "LogViewer"),
                        ) { "模拟异常上报" }
                    },
                ) {
                    Text("写 ERROR")
                }
                OutlinedButton(onClick = { AppLogger.memorySink.clear() }) {
                    Text("清空")
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredEvents) { event ->
                    val containerColor = when (event.level) {
                        LogLevel.ERROR -> MaterialTheme.colorScheme.errorContainer
                        LogLevel.WARN -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                    ) {
                        Text(
                            text = formatter.format(event),
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}
