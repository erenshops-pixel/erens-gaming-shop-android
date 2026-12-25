
package com.erenshop.gaming

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class CheckGame(
    val name: String,
    val apiName: String,
    val key: String,
    val requiresZone: Boolean = false,
    val numericPlayerId: Boolean = false
)

private val checkGames = listOf(
    CheckGame(
        "Mobile Legends",
        "Mobile Legends",
        "ml_global",
        requiresZone = true,
        numericPlayerId = true
    ),
    CheckGame(
        "PUBG Mobile",
        "PUBG Package",
        "pubg_package",
        numericPlayerId = true
    ),
    CheckGame(
        "Magic Chess Go Go",
        "Magic Chess: Go Go",
        "mcgg_global",
        requiresZone = true,
        numericPlayerId = true
    ),
    CheckGame(
        "Blood Strike",
        "Blood Strike",
        "blood_strike"
    ),
    CheckGame(
        "Arena Breakout",
        "Arena Breakout",
        "arena_breakout"
    ),
    CheckGame(
        "Delta Force",
        "Delta Force",
        "delta_force"
    ),
    CheckGame(
        "Heartopia",
        "Heartopia",
        "heartopia"
    ),
    CheckGame(
        "Racing Master",
        "Racing Master",
        "racing_master"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckIdScreen() {
    var selectedGame by remember {
        mutableStateOf(checkGames.first())
    }

    var playerId by remember { mutableStateOf("") }
    var zoneId by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember {
        mutableStateOf<CheckIdResponse?>(null)
    }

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
                onExpandedChange = {
                    expanded = !expanded
                }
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
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    checkGames.forEach { game ->
                        DropdownMenuItem(
                            text = {
                                Text(game.name)
                            },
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
                singleLine = true,
                enabled = !loading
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
                    singleLine = true,
                    enabled = !loading
                )
            }
        }

        item {
            Button(
                onClick = {
                    val cleanPlayerId = playerId.trim()
                    val cleanZoneId = zoneId.trim()

                    if (cleanPlayerId.isBlank()) {
                        error = "Please enter Player ID"
                        return@Button
                    }

                    if (cleanPlayerId.length > 64) {
                        error = "Player ID must not exceed 64 characters"
                        return@Button
                    }

                    if (
                        selectedGame.numericPlayerId &&
                        !cleanPlayerId.all { it.isDigit() }
                    ) {
                        error = "Please enter a valid numeric Player ID"
                        return@Button
                    }

                    if (selectedGame.requiresZone) {
                        if (cleanZoneId.isBlank()) {
                            error = "Please enter Zone ID"
                            return@Button
                        }

                        if (!cleanZoneId.all { it.isDigit() }) {
                            error = "Zone ID must contain numbers only"
                            return@Button
                        }
                    }

                    scope.launch {
                        loading = true
                        error = null
                        result = null

                        try {
                            val response = repository.checkPlayerId(
                                game = selectedGame.apiName,
                                gameKey = selectedGame.key,
                                playerId = cleanPlayerId,
                                serverId = cleanZoneId
                            )

                            response.onSuccess {
                                result = it
                            }.onFailure {
                                error = it.message
                                    ?: "Unable to check Player ID"
                            }
                        } catch (e: Exception) {
                            error = e.message
                                ?: "Unable to check Player ID"
                        } finally {
                            loading = false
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
                    text = error.orEmpty(),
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
                            text = result?.message
                                ?: "ID check completed"
                        )

                        result?.player_name?.let { playerName ->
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
