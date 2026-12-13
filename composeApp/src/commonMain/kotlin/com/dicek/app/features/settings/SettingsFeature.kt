package com.dicek.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.DialogSceneStrategy
import com.dicek.app.i18n.AppStrings
import com.dicek.app.i18n.LanguageSwitcher
import com.dicek.app.i18n.appStrings
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import com.dicek.app.theme.ThemeModeSwitcher
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass

@Serializable
data object SettingsRoute : AppRoute

@Serializable
data object AboutDialogRoute : AppRoute

object SettingsFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(SettingsRoute::class)
        subclass(AboutDialogRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? = when (route) {
        is SettingsRoute -> "/settings"
        is AboutDialogRoute -> "/about"
        else -> null
    }

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? = when (url.path) {
        "/settings" -> SettingsRoute
        "/about" -> AboutDialogRoute
        else -> null
    }

    override fun titleFor(route: AppRoute, strings: AppStrings): String? = when (route) {
        is SettingsRoute -> strings.settingsTitle
        is AboutDialogRoute -> strings.navDialog
        else -> null
    }

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<SettingsRoute> {
            SettingsScreen(
                backStack = navigator.entries,
                onOpenAboutDialog = { navigator.navigate(AboutDialogRoute) },
                onBack = { navigator.pop() },
            )
        }

        // 通过 DialogSceneStrategy.dialog() 元数据将普通路由以弹窗形式呈现
        entry<AboutDialogRoute>(
            metadata = DialogSceneStrategy.dialog(),
        ) {
            AboutDialogContent(
                onDismiss = { navigator.pop() },
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    backStack: List<AppRoute>,
    onOpenAboutDialog: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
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
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(16.dp))
            ThemeModeSwitcher()
            Spacer(Modifier.height(16.dp))
            LanguageSwitcher()
            Spacer(Modifier.height(20.dp))

            Card(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "当前 BackStack（共 ${backStack.size} 项）",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    backStack.forEachIndexed { index, route ->
                        Text(
                            text = "${index + 1}. $route",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onOpenAboutDialog) {
                    Text("打开 Dialog 路由")
                }
                OutlinedButton(onClick = onBack) {
                    Text(strings.back)
                }
            }
        }
    }
}

@Composable
private fun AboutDialogContent(onDismiss: () -> Unit) {
    val strings = appStrings()
    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 360.dp).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "关于路由架构",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "本弹窗本身就是一个 Navigation 3 路由（AboutDialogRoute），通过 DialogSceneStrategy 元数据渲染在当前页面之上，并支持系统返回键关闭。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(onClick = onDismiss) {
                    Text("知道了")
                }
            }
        }
    }
}
