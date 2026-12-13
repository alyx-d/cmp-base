package com.dicek.app.features.form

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dicek.app.architecture.BaseViewModel
import com.dicek.app.coroutines.AppDispatchers
import com.dicek.app.feedback.LocalFeedbackController
import com.dicek.app.i18n.AppStrings
import com.dicek.app.logging.AppLogger
import com.dicek.app.navigation.AppRoute
import com.dicek.app.navigation.Navigator
import com.dicek.app.navigation.ParsedRouteUrl
import com.dicek.app.navigation.RouteFeature
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinViewModel

private const val MAX_BIO_LENGTH = 120

@Serializable
data object FormRoute : AppRoute

data class FormUiState(
    val username: String = "",
    val usernameError: String? = null,
    val passwordVisible: Boolean = false,
    val passwordError: String? = null,
    val bio: String = "",
)

sealed interface FormEffect {
    data class Submitted(val username: String) : FormEffect
}

@KoinViewModel
class FormViewModel(
    dispatchers: AppDispatchers,
) : BaseViewModel<FormUiState, FormEffect>(
    initialState = FormUiState(),
    dispatchers = dispatchers,
) {
    private val logger = AppLogger.tag("Form")
    val passwordState = TextFieldState()

    fun onUsernameChange(value: String) {
        updateState {
            copy(
                username = value,
                usernameError = if (value.isNotBlank() && value.length < 3) "用户名至少 3 个字符" else null,
            )
        }
    }

    fun togglePasswordVisible() {
        updateState { copy(passwordVisible = !passwordVisible) }
    }

    fun onBioChange(value: String) {
        if (value.length <= MAX_BIO_LENGTH) {
            updateState { copy(bio = value) }
        }
    }

    fun submit() {
        val state = currentState
        val passwordText = passwordState.text.toString()
        val nameErr = when {
            state.username.isBlank() -> "请输入用户名"
            state.username.length < 3 -> "用户名至少 3 个字符"
            else -> null
        }
        val pwdErr = when {
            passwordText.isBlank() -> "请输入密码"
            passwordText.length < 6 -> "密码至少 6 位"
            else -> null
        }
        if (nameErr != null || pwdErr != null) {
            updateState { copy(usernameError = nameErr, passwordError = pwdErr) }
            return
        }
        updateState { copy(passwordError = null) }
        logger.i(metadata = mapOf("username" to state.username, "bioLength" to state.bio.length.toString())) {
            "表单校验通过"
        }
        sendEffect(FormEffect.Submitted(state.username))
    }

    fun reset() {
        passwordState.clearText()
        updateState { FormUiState() }
    }
}

object FormFeature : RouteFeature {
    override fun PolymorphicModuleBuilder<NavKey>.registerSerializers() {
        subclass(FormRoute::class)
    }

    override fun encodeUrl(route: AppRoute): String? =
        if (route is FormRoute) "/form" else null

    override fun decodeUrl(url: ParsedRouteUrl): AppRoute? =
        if (url.path == "/form") FormRoute else null

    override fun titleFor(route: AppRoute, strings: AppStrings): String? =
        if (route is FormRoute) strings.navForm else null

    override fun EntryProviderScope<NavKey>.registerEntries(navigator: Navigator) {
        entry<FormRoute> {
            val viewModel = koinViewModel<FormViewModel>()
            val uiState by viewModel.state.collectAsState()
            val feedback = LocalFeedbackController.current

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is FormEffect.Submitted -> feedback.showMessage("提交成功：${effect.username}")
                    }
                }
            }

            FormScreen(
                uiState = uiState,
                passwordState = viewModel.passwordState,
                onUsernameChange = viewModel::onUsernameChange,
                onTogglePasswordVisible = viewModel::togglePasswordVisible,
                onBioChange = viewModel::onBioChange,
                onSubmit = viewModel::submit,
                onReset = viewModel::reset,
                onBack = { navigator.pop() },
            )
        }
    }
}

@Composable
private fun FormScreen(
    uiState: FormUiState,
    passwordState: TextFieldState,
    onUsernameChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onBioChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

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
                text = "输入框与表单示例",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(16.dp))

            Card(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.username,
                        onValueChange = onUsernameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("用户名") },
                        placeholder = { Text("至少 3 个字符") },
                        singleLine = true,
                        isError = uiState.usernameError != null,
                        supportingText = uiState.usernameError?.let { msg -> { Text(msg) } },
                        trailingIcon = if (uiState.username.isNotEmpty()) {
                            {
                                TextButton(onClick = { onUsernameChange("") }) {
                                    Text("清空")
                                }
                            }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                        ),
                    )

                    OutlinedSecureTextField(
                        state = passwordState,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("密码") },
                        placeholder = { Text("至少 6 位") },
                        isError = uiState.passwordError != null,
                        supportingText = uiState.passwordError?.let { msg -> { Text(msg) } },
                        textObfuscationMode = if (uiState.passwordVisible) {
                            TextObfuscationMode.Visible
                        } else {
                            TextObfuscationMode.RevealLastTyped
                        },
                        trailingIcon = {
                            TextButton(onClick = onTogglePasswordVisible) {
                                Text(if (uiState.passwordVisible) "隐藏" else "显示")
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                        ),
                    )

                    OutlinedTextField(
                        value = uiState.bio,
                        onValueChange = onBioChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("个人备注（多行）") },
                        placeholder = { Text("选填，最多 $MAX_BIO_LENGTH 字") },
                        minLines = 3,
                        maxLines = 5,
                        supportingText = {
                            Text("${uiState.bio.length} / $MAX_BIO_LENGTH")
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSubmit()
                            },
                        ),
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onSubmit()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("提交校验")
                        }
                        OutlinedButton(onClick = onReset) {
                            Text("重置")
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
