package com.dicek.app.features.detail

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
import androidx.compose.material3.FilledTonalButton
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
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.RouteFeature
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass

@Serializable
data class DetailRoute(
    val itemId: String,
    val title: String,
    val depth: Int = 1,
) : AppRoute

object DetailFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(DetailRoute::class)
    }

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<DetailRoute> { route ->
            DetailScreen(
                route = route,
                stackSize = navigator.entries.size,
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
    route: DetailRoute,
    stackSize: Int,
    onPushNext: () -> Unit,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
) {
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
                        text = "itemId = ${route.itemId}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "当前层级 depth = ${route.depth} · 总栈深度 = $stackSize",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onPushNext) {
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
