package com.kutirakone.feature.auth

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun OtpVerifyScreen(
    phoneNumber: String,
    uiState: AuthUiState,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var otpValue by remember { mutableStateOf(List(6) { "" }) }
    val focusRequesters = remember { List(6) { FocusRequester() } }
    var countdown by remember { mutableStateOf(60) }

    LaunchedEffect(countdown) {
        if (countdown > 0) { delay(1000L); countdown-- }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Verify OTP", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("6-digit OTP sent to $phoneNumber", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until 6) {
                BasicTextField(
                    value = otpValue[i],
                    onValueChange = { newValue ->
                        if (newValue.length <= 1 && newValue.all { it.isDigit() }) {
                            val newOtp = otpValue.toMutableList()
                            newOtp[i] = newValue
                            otpValue = newOtp
                            if (newValue.isNotEmpty() && i < 5) focusRequesters[i + 1].requestFocus()
                            if (newOtp.all { it.isNotEmpty() }) onVerifyOtp(newOtp.joinToString(""))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .focusRequester(focusRequesters[i])
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Backspace && otpValue[i].isEmpty() && i > 0) {
                                focusRequesters[i - 1].requestFocus()
                                val newOtp = otpValue.toMutableList()
                                newOtp[i - 1] = ""
                                otpValue = newOtp
                                true
                            } else false
                        },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                    decorationBox = { innerTextField ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        ) { innerTextField() }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        if (uiState is AuthUiState.Error) {
            Text(uiState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState is AuthUiState.Verifying) CircularProgressIndicator()

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = { countdown = 60; onResendOtp() },
            enabled = countdown == 0 && uiState !is AuthUiState.Verifying
        ) {
            Text(if (countdown > 0) "Resend OTP in ${countdown}s" else "Resend OTP")
        }
    }
}
