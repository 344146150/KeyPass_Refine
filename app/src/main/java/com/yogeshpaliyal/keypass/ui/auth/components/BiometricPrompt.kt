package com.yogeshpaliyal.keypass.ui.auth.components

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt as SystemBiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.yogeshpaliyal.keypass.R
import com.yogeshpaliyal.keypass.ui.redux.actions.Action
import com.yogeshpaliyal.keypass.ui.redux.actions.NavigationAction
import com.yogeshpaliyal.keypass.ui.redux.actions.ToastActionStr
import com.yogeshpaliyal.keypass.ui.redux.states.HomeState
import org.reduxkotlin.compose.rememberTypedDispatcher

/**
 * 系统指纹弹窗。
 *
 * 外观由系统决定，改不了；这里只控制三件事：什么时候弹、失败怎么计数、满 [failLimit] 次后主动撤下。
 *
 * @param onFailLimitReached 连续不匹配达到上限时回调，调用方据此降到数字密码
 */
@Composable
fun BiometricPrompt(
    show: Boolean,
    onDismiss: () -> Unit,
    failLimit: Int = 5,
    onFailLimitReached: () -> Unit = {}
) {
    if (!show) {
        return
    }

    val context = LocalContext.current
    val dispatch = rememberTypedDispatcher<Action>()

    val promptHolder = remember { mutableStateOf<SystemBiometricPrompt?>(null) }
    val failedCount = remember { mutableIntStateOf(0) }
    val cancelledByUs = remember { mutableStateOf(false) }

    // 弹窗还在系统层活着时组件被移除，必须手动 cancel，否则会一直挂在屏幕上
    DisposableEffect(Unit) {
        onDispose { promptHolder.value?.cancelAuthentication() }
    }

    LaunchedEffect(key1 = Unit) {
        val fragmentActivity = context as? FragmentActivity ?: return@LaunchedEffect
        val executor = ContextCompat.getMainExecutor(fragmentActivity)

        val prompt = SystemBiometricPrompt(
            fragmentActivity,
            executor,
            object : SystemBiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    super.onAuthenticationError(errorCode, errString)
                    if (cancelledByUs.value) {
                        // 我们自己撤下的，不再打扰用户
                        onDismiss()
                        return
                    }
                    onDismiss()
                    dispatch(
                        ToastActionStr(context.getString(R.string.authentication_error, errString))
                    )
                }

                override fun onAuthenticationSucceeded(
                    result: SystemBiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    dispatch(NavigationAction(HomeState(), true))
                }

                override fun onAuthenticationFailed() {
                    // 单次指纹不匹配，系统弹窗不会关，继续累加
                    super.onAuthenticationFailed()
                    failedCount.intValue += 1
                    if (failedCount.intValue >= failLimit) {
                        cancelledByUs.value = true
                        promptHolder.value?.cancelAuthentication()
                        onFailLimitReached()
                    }
                }
            }
        )

        promptHolder.value = prompt

        val promptInfo = SystemBiometricPrompt.PromptInfo.Builder()
            .setTitle(context.getString(R.string.app_name))
            .setSubtitle(context.getString(R.string.login_to_enter_keypass))
            .setAllowedAuthenticators(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
            .setNegativeButtonText(context.getText(R.string.cancel))
            .build()

        prompt.authenticate(promptInfo)
    }
}
