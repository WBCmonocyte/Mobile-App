package com.example.easysport.ui.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.easysport.data.remote.PaymentApiClient
import com.example.easysport.data.repository.LanguageStore
import com.example.easysport.ui.common.tr
import kotlinx.coroutines.launch

@Composable
internal fun PasswordResetDialog(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    var waitSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(waitSeconds) {
        if (waitSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            waitSeconds--
        }
    }

    fun requestCode() {
        busy = true
        scope.launch {
            PaymentApiClient.resetPassword(email.trim()).onSuccess {
                sent = true
                waitSeconds = 60
                message = LanguageStore.tr(
                    "Nếu email đã đăng ký, mã sẽ đến hộp thư của bạn. Có thể yêu cầu mã mới sau 60 giây.",
                    "If this email is registered, a verification code has been sent. You can request a new code in 60 seconds."
                )
            }.onFailure {
                message = it.localizedMessage ?: LanguageStore.tr("Gửi mã thất bại.", "Failed to send code.")
            }
            busy = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(if (done) tr("Đã đổi mật khẩu", "Password changed") else tr("Quên mật khẩu", "Forgot password")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (done) {
                    Text(tr("Bạn có thể đăng nhập bằng mật khẩu mới.", "You can now sign in with your new password."))
                } else {
                    OutlinedTextField(
                        email,
                        { email = it },
                        enabled = !sent && !busy,
                        singleLine = true,
                        label = { Text(tr("Email đã đăng ký", "Registered email")) }
                    )
                    if (sent) {
                        OutlinedTextField(
                            code,
                            { code = it.filter { c -> c in '0'..'9' }.take(6) },
                            singleLine = true,
                            label = { Text(tr("Mã 6 chữ số", "6-digit code")) }
                        )
                        OutlinedTextField(
                            password,
                            { password = it },
                            singleLine = true,
                            label = { Text(tr("Mật khẩu mới", "New password")) },
                            visualTransformation = PasswordVisualTransformation()
                        )
                        OutlinedTextField(
                            repeatPassword,
                            { repeatPassword = it },
                            singleLine = true,
                            label = { Text(tr("Nhập lại mật khẩu", "Confirm password")) },
                            visualTransformation = PasswordVisualTransformation()
                        )
                        Text(tr("Dùng 8–128 ký tự, gồm ít nhất một chữ số.", "Use 8–128 characters, including at least one number."))
                        TextButton(onClick = { requestCode() }, enabled = !busy && waitSeconds == 0) {
                            Text(
                                if (waitSeconds == 0) tr("Gửi lại mã", "Resend code")
                                else tr("Gửi lại sau ${waitSeconds}s", "Resend in ${waitSeconds}s")
                            )
                        }
                    }
                    if (message.isNotEmpty()) Text(message)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                when {
                    done -> onClose()
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                        message = LanguageStore.tr("Nhập địa chỉ email hợp lệ.", "Enter a valid email address.")
                    !sent -> requestCode()
                    code.length != 6 || password.length !in 8..128 || password.none { it in '0'..'9' } ->
                        message = LanguageStore.tr(
                            "Kiểm tra mã và độ dài mật khẩu, gồm ít nhất một chữ số.",
                            "Check the 6-digit code and password length (8–128 chars with at least one digit)."
                        )
                    password != repeatPassword ->
                        message = LanguageStore.tr("Hai mật khẩu chưa khớp.", "Passwords do not match.")
                    else -> {
                        busy = true
                        scope.launch {
                            PaymentApiClient.resetPassword(email.trim(), code, password)
                                .onSuccess { done = true }
                                .onFailure {
                                    message = it.localizedMessage ?: LanguageStore.tr("Đổi mật khẩu thất bại.", "Password reset failed.")
                                }
                            busy = false
                        }
                    }
                }
            }) {
                Text(
                    if (done) tr("Đăng nhập", "Sign in")
                    else if (sent) tr("Đổi mật khẩu", "Change password")
                    else tr("Gửi mã", "Send code")
                )
            }
        },
        dismissButton = { if (!done) TextButton(onClick = onClose, enabled = !busy) { Text(tr("Hủy", "Cancel")) } }
    )
}
