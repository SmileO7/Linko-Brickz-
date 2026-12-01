package com.linkobrickz.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkobrickz.app.ui.auth.AuthViewModel
import com.linkobrickz.app.ui.auth.LoginScreen
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import com.linkobrickz.app.ui.auth.RegisterScreen

@Composable
fun LinkoBrickzApp(vm: AuthViewModel = viewModel()) {
    val user by vm.user.collectAsStateWithLifecycle()
    var showRegister by rememberSaveable { mutableStateOf(false) }

    when {
        user != null -> MainScaffold(email = user?.email, onSignOut = vm::signOut)
        showRegister -> RegisterScreen(vm, onBack = { showRegister = false })
        else -> LoginScreen(vm, onGoToRegister = { showRegister = true })
    }
}