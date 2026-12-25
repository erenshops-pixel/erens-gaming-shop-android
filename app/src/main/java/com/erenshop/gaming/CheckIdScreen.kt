package com.erenshop.gaming

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class CheckGame(
    val name: String,
    val key: String,
    val requiresZone: Boolean = false
)

private val checkGames = listOf(
    CheckGame("Mobile Legends", "mobile_legends", true),
    CheckGame("PUBG Mobile", "pubg_mobile"),
    CheckGame("Magic Chess Go Go", "magic_chess_go_go", true),
    CheckGame("Blood Strike", "blood_strike"),
    CheckGame("Arena Breakout", "arena_breakout"),
    CheckGame("Delta Force", "delta_force"),
    CheckGame("Heartopia", "heartopia"),
    CheckGame("Racing Master", "racing_master")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckIdScreen() {
    var selectedGame by remember { mutableStateOf(checkGames.first()) }
    var playerId by remember { mutableStateOf("") }
    var zoneId by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<CheckIdResponse?>(null) }

    val repository = remember { ShopRepository() }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "CHECK PLAYER ID",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Select your game and enter your Player ID.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedGame.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Game") },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Gamepad,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    checkGames.forEach { game ->
                        DropdownMenuItem(
                            text = { Text(game.name) },
                            onClick = {
                                selectedGame = game
                                expanded = false
                                playerId = ""
                                zoneId = ""
                                result = null
                                error = null
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = playerId,
                onValueChange = {
                    playerId = it
                    result = null
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Player ID") },
                singleLine = true
            )
        }

        if (selectedGame.requiresZone) {
            item {
                OutlinedTextField(
                    value = zoneId,
                    onValueChange = {
                        zoneId = it
                        result = null
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Zone ID") },
                    singleLine = true
                )
            }
        }

        item {
            Button(
                onClick = {
                    if (playerId.isBlank()) {
                        error = "Please enter Player ID"
                        return@Button
                    }

                    if (selectedGame.requiresZone && zoneId.isBlank()) {
                        error = "Please enter Zone ID"
                        return@Button
                    }

                    scope.launch {
                        loading = true
                        error = null
                        result = null

                        val response = repository.checkPlayerId(
                            game = selectedGame.name,
                            gameKey = selectedGame.key,
                            playerId = playerId,
                            serverId = zoneId
                        )

                        loading = false

                        response.onSuccess {
                            result = it
                        }.onFailure {
                            error = it.message ?: "Unable to check Player ID"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !loading
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("CHECK ID")
                }
            }
        }

        if (error != null) {
            item {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (result != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CHECK RESULT",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = result!!.message ?: "ID check completed"
                        )

                        result!!.player_name?.let { playerName ->
                            Text(
                                text = "Player Name: $playerName",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
