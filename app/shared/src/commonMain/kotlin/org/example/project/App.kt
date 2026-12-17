package org.example.project

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            // One ApiClient for the whole app: it keeps the token after login
            val api = remember { ApiClient() }
            var user by remember { mutableStateOf<LoginResponse?>(null) }

            val loggedIn = user
            if (loggedIn == null) {
                LoginScreen(api, onLoggedIn = { user = it })
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Welcome, ${loggedIn.displayName}!")
                }
            }
        }
    }
}
