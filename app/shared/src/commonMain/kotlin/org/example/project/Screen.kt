package org.example.project

// Every screen of the app. A sealed class is like an enum,
// but each screen can carry its own data (e.g. which council is open).
sealed class Screen {
    data object Login : Screen()
    data object Councils : Screen()
    data class Notes(val council: Council) : Screen()
    data object Inbox : Screen()
}
