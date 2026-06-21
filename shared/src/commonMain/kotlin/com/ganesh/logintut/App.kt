package com.ganesh.logintut

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        var loggedInUserEmail by rememberSaveable { mutableStateOf<String?>(null) }

        if (loggedInUserEmail == null) {
            LoginScreen(
                onLoginSuccess = { email ->
                    loggedInUserEmail = email
                }
            )
        } else {
            HomeScreen(
                userEmail = loggedInUserEmail!!,
                onLogout = {
                    loggedInUserEmail = null
                }
            )
        }
    }
}