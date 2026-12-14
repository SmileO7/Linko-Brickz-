package com.linkobrickz.app.ui.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkobrickz.app.ui.theme.BrickBlue
import com.linkobrickz.app.ui.theme.DeepRed

@Composable
fun LoginScreen(vm: AuthViewModel, onGoToRegister: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    BrickAuthLayout(title = "LinkoBrickz", headerHeight = 300.dp, titleTop = 184.dp, titleSize = 46.sp) {
        BrickField(
            value = email,
            onValueChange = { email = it; vm.clearError() },
            label = "E-Mail",
            isError = ui.error != null,
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(14.dp))
        BrickField(
            value = password,
            onValueChange = { password = it; vm.clearError() },
            label = "Passwort",
            isError = ui.error != null,
            keyboardType = KeyboardType.Password,
            visualTransformation = PasswordVisualTransformation()
        )

        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 14.dp)) {
            ui.error?.let { Text(it, color = DeepRed, fontSize = 14.sp) }
        }

        BrickButton(
            text = "Anmelden",
            enabled = !ui.loading && email.isNotBlank() && password.isNotBlank(),
            loading = ui.loading,
            onClick = { vm.signIn(email, password) }
        )
        Spacer(Modifier.height(14.dp))
        TextButton(
            onClick = onGoToRegister,
            enabled = !ui.loading,
            colors = ButtonDefaults.textButtonColors(contentColor = BrickBlue)
        ) { Text("Konto erstellen") }
    }
}
