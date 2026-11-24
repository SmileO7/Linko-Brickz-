package com.linkobrickz.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.linkobrickz.app.ui.auth.AuthViewModel
import com.linkobrickz.app.ui.auth.LoginScreen

@Composable
fun LinkoBrickzApp(vm: AuthViewModel = viewModel()) {
    val user by vm.user.collectAsStateWithLifecycle()

    if (user == null) {
        LoginScreen(vm)
    } else {
        HomeScreen(email = user?.email, onSignOut = vm::signOut)
    }
}