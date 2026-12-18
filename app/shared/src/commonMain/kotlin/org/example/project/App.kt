package org.example.project

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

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
            when (val current = screen) {
                Screen.Login -> LoginScreen(api, onLoggedIn = { user ->
                    userName = user.displayName
                    screen = Screen.Councils
                })

                Screen.Councils -> CouncilsScreen(
                    api,
                    userName,
                    onOpenCouncil = { council -> screen = Screen.Notes(council) },
                    onOpenInbox = { screen = Screen.Inbox },
                    onLogout = { logout() },
                )

                // `current` is smart-cast to Screen.Notes here, so .council is available
                is Screen.Notes -> NotesScreen(
                    api,
                    current.council,
                    onBack = { screen = Screen.Councils },
                )

                Screen.Inbox -> InboxScreen(api, onBack = { screen = Screen.Councils })
            }
        }
    }
}
