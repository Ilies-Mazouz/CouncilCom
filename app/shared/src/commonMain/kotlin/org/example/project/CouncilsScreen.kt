package org.example.project

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CouncilsScreen(
    api: ApiClient,
    userName: String,
    onOpenCouncil: (Council) -> Unit,
    onOpenInbox: () -> Unit,
    onLogout: () -> Unit,
) {
    var councils by remember { mutableStateOf<List<Council>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    // Runs once when the screen appears (like useEffect with [] in React)
    LaunchedEffect(Unit) {
        try {
            councils = api.councils()
        } catch (e: Exception) {
            error = "Could not load your councils"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Header(title = "Hi $userName, your councils") {
            TextButton(onClick = onOpenInbox) { Text("Inbox") }
            TextButton(onClick = onLogout) { Text("Log out") }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
        // Only draws the rows that are visible (like a JavaFX ListView)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(councils, key = { it.id }) { council ->
                CouncilRow(council, onClick = { onOpenCouncil(council) })
            }
        }
    }
}

@Composable
private fun CouncilRow(council: Council, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(council.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            // My role in this council
            AssistChip(onClick = {}, label = { Text(council.role.name) })
        }
    }
}
