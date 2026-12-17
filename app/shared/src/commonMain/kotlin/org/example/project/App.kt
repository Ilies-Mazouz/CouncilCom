package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            // One ApiClient for the whole app: it keeps the token after login
            val api = remember { ApiClient() }
            var screen by remember { mutableStateOf<Screen>(Screen.Login) }
            var userName by remember { mutableStateOf("") }

            fun logout() {
                api.logout()
                screen = Screen.Login
            }

            // Show the screen that matches the current state.
            // `when` must handle every subclass of Screen, or it doesn't compile.
            when (screen) {
                Screen.Login -> LoginScreen(api, onLoggedIn = { user ->
                    userName = user.displayName
                    screen = Screen.Councils
                })

                Screen.Councils -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    Text("Welcome, $userName!")
                    Button(onClick = { logout() }) { Text("Log out") }
                }
            }
        }
    }
}
