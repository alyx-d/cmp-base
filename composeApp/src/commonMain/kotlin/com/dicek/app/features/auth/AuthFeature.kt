package com.dicek.app.features.auth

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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dicek.app.features.home.HomeRoute
import com.dicek.app.i18n.AppStrings
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import com.dicek.app.navigation.RouteInterceptor
import com.dicek.app.storage.InMemoryKeyValueStorage
import com.dicek.app.storage.KeyValueStorage
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass

/**
 * 轻量认证会话状态，供 [AuthInterceptor] 和认证相关页面共享，并通过 [KeyValueStorage] 持久化。
 */
@Stable
class AuthSession(
    private val storage: KeyValueStorage = InMemoryKeyValueStorage(),
) {
    var username by mutableStateOf(storage.getString(KEY_USERNAME))
        private set

    val isLoggedIn: Boolean
        get() = username != null

    fun login(name: String = "DemoUser") {
        username = name
        storage.putString(KEY_USERNAME, name)
    }

    fun logout() {
        username = null
        storage.remove(KEY_USERNAME)
    }

    private companion object {
        const val KEY_USERNAME = "auth_username"
    }
}

/**
 * 鉴权路由拦截器：当目标路由声明 `requiresAuth = true` 且未登录时，自动重定向到 [LoginRoute]，
 * 并携带原始目标路由，登录成功后自动接续跳转。
 */
class AuthInterceptor(
    private val session: AuthSession,
) : RouteInterceptor {
    override fun intercept(context: RouteInterceptor.NavigationContext): RouteInterceptor.Result {
        if (context.target.requiresAuth && !session.isLoggedIn) {
            return RouteInterceptor.Result.Redirect(
                LoginRoute(redirectTo = context.target),
            )
        }
        return RouteInterceptor.Result.Proceed
    }
}

@Serializable
data object ProfileRoute : AppRoute {
    override val requiresAuth: Boolean = true
}

@Serializable
data class LoginRoute(
    val redirectTo: AppRoute? = null,
) : AppRoute

class AuthFeature(
    private val session: AuthSession,
) : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(ProfileRoute::class)
        subclass(LoginRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? = when (route) {
        is ProfileRoute -> "/profile"
        is LoginRoute -> "/login"
        else -> null
    }

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? = when (url.path) {
        "/profile" -> ProfileRoute
        "/login" -> LoginRoute()
        else -> null
    }

    override fun titleFor(route: AppRoute, strings: AppStrings): String? = when (route) {
        is ProfileRoute -> strings.navProfile
        is LoginRoute -> "登录"
        else -> null
    }

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<LoginRoute> { route ->
            LoginScreen(
                pendingRouteName = route.redirectTo?.let { it::class.simpleName } ?: "首页",
                onLogin = {
                    session.login("Antigravity")
                    navigator.replaceTop(route.redirectTo ?: HomeRoute)
                },
                onCancel = { navigator.pop() },
            )
        }

        entry<ProfileRoute> {
            ProfileScreen(
                username = session.username ?: "Guest",
                onLogout = {
                    session.logout()
                    navigator.popUpTo { it is HomeRoute }
                },
                onBack = { navigator.pop() },
            )
        }
    }
}

@Composable
private fun LoginScreen(
    pendingRouteName: String,
    onLogin: () -> Unit,
    onCancel: () -> Unit,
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
            Card(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "需要登录",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "路由拦截器已拦截访问，登录后将自动继续前往：$pendingRouteName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onLogin) {
                            Text("一键登录并继续")
                        }
                        OutlinedButton(onClick = onCancel) {
                            Text("取消")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    username: String,
    onLogout: () -> Unit,
    onBack: () -> Unit,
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
            Card(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "个人中心（受保护路由）",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "当前登录用户：$username",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onLogout) {
                            Text("退出登录")
                        }
                        OutlinedButton(onClick = onBack) {
                            Text("返回")
                        }
                    }
                }
            }
        }
    }
}
