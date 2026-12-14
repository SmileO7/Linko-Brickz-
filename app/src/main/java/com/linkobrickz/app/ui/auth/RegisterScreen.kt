package com.linkobrickz.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkobrickz.app.ui.theme.BrickBlue
import com.linkobrickz.app.ui.theme.DeepRed

@Composable
fun RegisterScreen(vm: AuthViewModel, onBack: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    val mismatch = confirm.isNotEmpty() && password != confirm
    val valid = name.isNotBlank() && email.isNotBlank() &&
            password.length >= 6 && password == confirm

    BrickAuthLayout(title = "Konto erstellen", headerHeight = 220.dp, titleTop = 136.dp, titleSize = 36.sp) {
        BrickField(
            value = name,
            onValueChange = { name = it; vm.clearError() },
            label = "Name",
            isError = ui.error != null
        )
        Spacer(Modifier.height(14.dp))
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
            label = "Passwort (min. 6 Zeichen)",
            isError = ui.error != null,
            keyboardType = KeyboardType.Password,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(Modifier.height(14.dp))
        BrickField(
            value = confirm,
            onValueChange = { confirm = it; vm.clearError() },
            label = "Passwort wiederholen",
            isError = mismatch || ui.error != null,
            keyboardType = KeyboardType.Password,
            visualTransformation = PasswordVisualTransformation()
        )

        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 14.dp)) {
            val message = if (mismatch) "Passwörter stimmen nicht überein" else ui.error
            message?.let { Text(it, color = DeepRed, fontSize = 14.sp) }
        }

        BrickButton(
            text = "Registrieren",
            enabled = !ui.loading && valid,
            loading = ui.loading,
            onClick = { vm.register(name, email, password) }
        )
        Spacer(Modifier.height(14.dp))
        TextButton(
            onClick = onBack,
            enabled = !ui.loading,
            colors = ButtonDefaults.textButtonColors(contentColor = BrickBlue)
        ) {
            Text("Schon ein Konto? Anmelden")
        }
    }
}
