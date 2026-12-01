package com.linkobrickz.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

    @Composable
    fun ProfileScreen(email: String?) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text("E-Mail: ${email ?: "unbekannt"}")
        }
    }