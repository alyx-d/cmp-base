package com.dicek.app

import com.dicek.app.coroutines.AppDispatchers
import com.dicek.app.di.AppEnvironment
import com.dicek.app.features.detail.DetailEffect
import com.dicek.app.features.detail.DetailRoute
import com.dicek.app.features.detail.DetailViewModel
import com.dicek.app.features.form.FormEffect
import com.dicek.app.features.form.FormViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private val testDispatchers = object : AppDispatchers {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun detailViewModelSyncUpdatesStateAndEmitsEffect() = runTest(testDispatcher) {
        val vm = DetailViewModel(
            route = DetailRoute(itemId = "item-42", title = "测试"),
            environment = AppEnvironment.Dev,
            dispatchers = testDispatchers,
        )

        vm.incrementNote()
        assertEquals(1, vm.state.value.noteCount)

        vm.simulateAsyncSync()
        assertTrue(vm.state.value.isSyncing)

        advanceUntilIdle()
        assertFalse(vm.state.value.isSyncing)
        assertEquals(2, vm.state.value.noteCount)
        assertEquals(
            DetailEffect.ShowMessage("同步完成：item-42"),
            vm.effects.first(),
        )
    }

    @Test
    fun formViewModelValidatesAndSubmits() = runTest(testDispatcher) {
        val vm = FormViewModel(dispatchers = testDispatchers)

        // 空表单提交应触发校验错误
        vm.submit()
        assertNotNull(vm.state.value.usernameError)
        assertNotNull(vm.state.value.passwordError)

        // 输入合法用户名与密码
        vm.onUsernameChange("alice")
        vm.passwordState.edit { append("123456") }
        vm.onBioChange("hello")
        vm.submit()

        assertNull(vm.state.value.usernameError)
        assertNull(vm.state.value.passwordError)
        assertEquals(FormEffect.Submitted("alice"), vm.effects.first())

        vm.reset()
        assertEquals("", vm.state.value.username)
        assertEquals("", vm.passwordState.text.toString())
    }
}
