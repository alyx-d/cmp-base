package com.dicek.app.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexJustifyContent
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dicek.app.di.AppEnvironment
import com.dicek.app.features.auth.ProfileRoute
import com.dicek.app.features.detail.DetailRoute
import com.dicek.app.features.form.FormRoute
import com.dicek.app.features.logging.LogViewerRoute
import com.dicek.app.features.settings.AboutDialogRoute
import com.dicek.app.features.settings.SettingsRoute
import com.dicek.app.i18n.AppStrings
import com.dicek.app.i18n.appStrings
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import com.dicek.app.platformName
import com.dicek.app.theme.ThemeModeSwitcher
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass
import org.koin.compose.koinInject

@Serializable
data object HomeRoute : AppRoute

object HomeFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(HomeRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? =
        if (route is HomeRoute) "/" else null

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? =
        if (url.path == "/") HomeRoute else null

    override fun titleFor(route: AppRoute, strings: AppStrings): String? =
        if (route is HomeRoute) strings.appTitle else null

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<HomeRoute> {
            HomeScreen(
                onOpenDetail = { count ->
                    navigator.navigate(
                        DetailRoute(
                            itemId = "counter-$count",
                            title = "计数器快照 #$count",
                        ),
                    )
                },
                onOpenProfile = { navigator.navigate(ProfileRoute) },
                onOpenSettings = { navigator.navigate(SettingsRoute) },
                onOpenAboutDialog = { navigator.navigate(AboutDialogRoute) },
                onOpenLogViewer = { navigator.navigate(LogViewerRoute) },
                onOpenForm = { navigator.navigate(FormRoute) },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    onOpenDetail: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAboutDialog: () -> Unit,
    onOpenLogViewer: () -> Unit,
    onOpenForm: () -> Unit,
) {
    // 使用 rememberSaveable，验证在 Navigation 3 出栈/入栈期间页面状态保持
    var count by rememberSaveable { mutableIntStateOf(0) }
    val strings = appStrings()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.runningPlatform(platformName()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))
            ThemeModeSwitcher()
            Spacer(Modifier.height(24.dp))

            Card(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Kotlin 2.4.21 · Compose 1.13.0 · Navigation 3",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.clickCount(count),
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { count++ }) {
                        Text(strings.tapPlusOne)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = strings.navDemoSection,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            FlexBox(
                modifier = Modifier.widthIn(max = 460.dp),
                config = {
                    wrap(FlexWrap.Wrap)
                    justifyContent(FlexJustifyContent.Center)
                    gap(8.dp)
                },
            ) {
                FilledTonalButton(onClick = { onOpenDetail(count) }) {
                    Text(strings.navDetail)
                }
                FilledTonalButton(onClick = onOpenProfile) {
                    Text(strings.navProfile)
                }
                OutlinedButton(onClick = onOpenSettings) {
                    Text(strings.navSettings)
                }
                OutlinedButton(onClick = onOpenAboutDialog) {
                    Text(strings.navDialog)
                }
                if (koinInject<AppEnvironment>().enableDebugTools) {
                    OutlinedButton(onClick = onOpenLogViewer) {
                        Text(strings.navLogs)
                    }
                }
                FilledTonalButton(onClick = onOpenForm) {
                    Text(strings.navForm)
                }
            }
        }
    }
}
