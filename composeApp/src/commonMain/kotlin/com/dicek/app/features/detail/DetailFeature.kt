package com.dicek.app.features.detail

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dicek.app.architecture.BaseViewModel
import com.dicek.app.coroutines.AppDispatchers
import com.dicek.app.di.AppEnvironment
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.feedback.LocalFeedbackController
import com.dicek.app.i18n.AppStrings
import com.dicek.app.logging.AppLogger
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import com.dicek.app.navigation.encodeUrlComponent
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Duration.Companion.milliseconds

@Serializable
data class DetailRoute(
    val itemId: String,
    val title: String,
    val depth: Int = 1,
) : AppRoute

data class DetailUiState(
    val route: DetailRoute,
    val envName: String,
    val noteCount: Int = 0,
    val isSyncing: Boolean = false,
)

sealed interface DetailEffect {
    data class ShowMessage(val text: String) : DetailEffect
}

/**
 * 标准业务 ViewModel 模板：
 * - `@KoinViewModel` 由 Koin Compiler Plugin 自动注册，生命周期绑定到 Navigation 3 `NavEntry`
 * - `@InjectedParam` 接收强类型路由参数 [DetailRoute]，其余依赖由 Koin 自动注入
 */
@KoinViewModel
class DetailViewModel(
    @InjectedParam route: DetailRoute,
    environment: AppEnvironment,
    dispatchers: AppDispatchers,
) : BaseViewModel<DetailUiState, DetailEffect>(
    initialState = DetailUiState(route = route, envName = environment.name),
    dispatchers = dispatchers,
) {
    private val logger = AppLogger.tag("DetailVM")

    fun incrementNote() {
        updateState { copy(noteCount = noteCount + 1) }
    }

    fun simulateAsyncSync() {
        if (currentState.isSyncing) return
        updateState { copy(isSyncing = true) }
        launchIO {
            logger.d { "开始异步同步 itemId=${currentState.route.itemId}" }
            delay(400.milliseconds)
            updateState { copy(isSyncing = false, noteCount = noteCount + 1) }
            sendEffect(DetailEffect.ShowMessage("同步完成：${currentState.route.itemId}"))
        }
    }

    override fun onCleared() {
        logger.d { "DetailViewModel 已销毁 itemId=${currentState.route.itemId}" }
        super.onCleared()
    }
}

object DetailFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(DetailRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? {
        if (route !is DetailRoute) return null
        return "/detail/${encodeUrlComponent(route.itemId)}" +
            "?title=${encodeUrlComponent(route.title)}&depth=${route.depth}"
    }

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? {
        if (url.segments.firstOrNull() != "detail") return null
        val itemId = url.segments.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return null
        val title = url.query["title"]?.takeIf { it.isNotBlank() } ?: "详情 $itemId"
        val depth = url.query["depth"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        return DetailRoute(itemId = itemId, title = title, depth = depth)
    }

    override fun titleFor(route: AppRoute, strings: AppStrings): String? =
        if (route is DetailRoute) route.title else null

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<DetailRoute> { route ->
            val viewModel = koinViewModel<DetailViewModel>(key = route.itemId) {
                parametersOf(route)
            }
            val uiState by viewModel.state.collectAsState()
            val feedback = LocalFeedbackController.current

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is DetailEffect.ShowMessage -> feedback.showMessage(effect.text)
                    }
                }
            }

            DetailScreen(
                uiState = uiState,
                stackSize = navigator.entries.size,
                onIncrementNote = viewModel::incrementNote,
                onSync = viewModel::simulateAsyncSync,
                onPushNext = {
                    val nextDepth = route.depth + 1
                    navigator.navigate(
                        DetailRoute(
                            itemId = "${route.itemId}->$nextDepth",
                            title = "嵌套详情第 $nextDepth 层",
                            depth = nextDepth,
                        ),
                    )
                },
                onBack = { navigator.pop() },
                onBackToHome = {
                    navigator.popUpTo { it is HomeRoute }
                },
            )
        }
    }
}

@Composable
private fun DetailScreen(
    uiState: DetailUiState,
    stackSize: Int,
    onIncrementNote: () -> Unit,
    onSync: () -> Unit,
    onPushNext: () -> Unit,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val route = uiState.route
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
            Card(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = route.title,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "itemId = ${route.itemId} · env = ${uiState.envName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "当前层级 depth = ${route.depth} · 总栈深度 = $stackSize · VM 计数 = ${uiState.noteCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            FlexBox(
                config = {
                    wrap(FlexWrap.Wrap)
                    justifyContent(FlexJustifyContent.Center)
                    rowGap(8.dp)
                    columnGap(10.dp)
                },
            ) {
                Button(onClick = onIncrementNote) {
                    Text("VM +1")
                }
                Button(onClick = onSync, enabled = !uiState.isSyncing) {
                    Text(if (uiState.isSyncing) "同步中..." else "异步同步 +1")
                }
                FilledTonalButton(onClick = onPushNext) {
                    Text("继续入栈")
                }
                FilledTonalButton(onClick = onBack) {
                    Text("返回上一页")
                }
                OutlinedButton(onClick = onBackToHome) {
                    Text("回到首页")
                }
            }
        }
    }
}
