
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
    val playerLabel: String = "Player ID",
    val requiresZone: Boolean = false,
    val requiresServer: Boolean = false,
    val numericPlayerId: Boolean = false
)

private val checkGames = listOf(
    CheckGame(
        name = "Mobile Legends",
        apiName = "Mobile Legends",
        key = "ml_global",
        requiresZone = true,
        numericPlayerId = true
    ),
    CheckGame(
        name = "PUBG Mobile",
        apiName = "PUBG Package",
        key = "pubg_package",
        numericPlayerId = true
    ),
    CheckGame(
        name = "Magic Chess Go Go",
        apiName = "Magic Chess: Go Go",
        key = "mcgg_global",
        requiresZone = true,
        numericPlayerId = true
    ),
    CheckGame(
        name = "Blood Strike",
        apiName = "Blood Strike",
        key = "blood_strike"
    ),
    CheckGame(
        name = "Arena Breakout",
        apiName = "Arena Breakout",
        key = "arena_breakout"
    ),
    CheckGame(
        name = "Delta Force",
        apiName = "Delta Force",
        key = "delta_force",
        playerLabel = "User ID"
    ),
    CheckGame(
        name = "Heartopia",
        apiName = "Heartopia",
        key = "heartopia",
        playerLabel = "User ID",
        requiresServer = true
    ),
    CheckGame(
        name = "Racing Master",
        apiName = "Racing Master",
        key = "racing_master",
        playerLabel = "User id"
    )
)

private val heartopiaServers = listOf(
    "Global",
    "SEA",
    "America",
    "Asia",
    "TW,HK,MO"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckIdScreen() {

    var selectedGame by remember {
        mutableStateOf(checkGames.first())
    }

    var playerId by remember { mutableStateOf("") }
    var zoneId by remember { mutableStateOf("") }
    var selectedServer by remember { mutableStateOf("Global") }

    var gameExpanded by remember { mutableStateOf(false) }
    var serverExpanded by remember { mutableStateOf(false) }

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

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Select your game and enter your ${selectedGame.playerLabel}.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // GAME SELECTION
        item {
            ExposedDropdownMenuBox(
                expanded = gameExpanded,
                onExpandedChange = {
                    if (!loading) {
                        gameExpanded = !gameExpanded
                    }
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
                            expanded = gameExpanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    enabled = !loading
                )

                ExposedDropdownMenu(
                    expanded = gameExpanded,
                    onDismissRequest = {
                        gameExpanded = false
                    }
                ) {
                    checkGames.forEach { game ->
                        DropdownMenuItem(
                            text = {
                                Text(game.name)
                            },
                            onClick = {
                                selectedGame = game
                                gameExpanded = false

                                playerId = ""
                                zoneId = ""
                                selectedServer = "Global"

                                result = null
                                error = null
                            }
                        )
                    }
                }
            }
        }

        // PLAYER ID
        item {
            OutlinedTextField(
                value = playerId,
                onValueChange = {
                    playerId = it
                    result = null
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(selectedGame.playerLabel)
                },
                singleLine = true,
                enabled = !loading
            )
        }

        // ZONE ID FOR MOBILE LEGENDS AND MAGIC CHESS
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
                    label = {
                        Text("Zone ID")
                    },
                    singleLine = true,
                    enabled = !loading
                )
            }
        }

        // HEARTOPIA SERVER SELECTION
        if (selectedGame.requiresServer) {
            item {
                ExposedDropdownMenuBox(
                    expanded = serverExpanded,
                    onExpandedChange = {
                        if (!loading) {
                            serverExpanded = !serverExpanded
                        }
                    }
                ) {
                    OutlinedTextField(
                        value = selectedServer,
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Select Server")
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = serverExpanded
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !loading
                    )

                    ExposedDropdownMenu(
                        expanded = serverExpanded,
                        onDismissRequest = {
                            serverExpanded = false
                        }
                    ) {
                        heartopiaServers.forEach { server ->
                            DropdownMenuItem(
                                text = {
                                    Text(server)
                                },
                                onClick = {
                                    selectedServer = server
                                    serverExpanded = false
                                    result = null
                                    error = null
                                }
                            )
                        }
                    }
                }
            }
        }

        // CHECK BUTTON
        item {
            Button(
                onClick = {

                    val cleanPlayerId = playerId.trim()
                    val cleanZoneId = zoneId.trim()

                    if (cleanPlayerId.isBlank()) {
                        error = "Please enter ${selectedGame.playerLabel}"
                        return@Button
                    }

                    if (cleanPlayerId.length > 64) {
                        error = "ID must not exceed 64 characters"
                        return@Button
                    }

                    if (
                        selectedGame.numericPlayerId &&
                        !cleanPlayerId.all { it.isDigit() }
                    ) {
                        error = "Please enter a valid numeric ID"
                        return@Button
                    }

                    if (selectedGame.requiresZone) {

                        if (cleanZoneId.isBlank()) {
                            error = "Please enter Zone ID"
                            return@Button
                        }

                        if (
                            !cleanZoneId.all { it.isDigit() } ||
                            cleanZoneId.length > 64
                        ) {
                            error = "Zone ID must contain numbers only"
                            return@Button
                        }
                    }

                    scope.launch {

                        loading = true
                        error = null
                        result = null

                        try {

                            val serverId = when {
                                selectedGame.requiresZone -> cleanZoneId
                                selectedGame.requiresServer -> selectedServer
                                else -> ""
                            }

                            val response = repository.checkPlayerId(
                                game = selectedGame.apiName,
                                gameKey = selectedGame.key,
                                playerId = cleanPlayerId,
                                serverId = serverId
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

        // ERROR MESSAGE
        if (error != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error.orEmpty(),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        // CHECK RESULT
        result?.let { checkResult ->

            item {

                val statusText = when (checkResult.verified) {
                    true -> "ID VERIFIED"
                    false -> "INVALID ID"
                    null -> "VERIFICATION UNAVAILABLE"
                }

                val statusColor = when (checkResult.verified) {
                    true -> MaterialTheme.colorScheme.primary
                    false -> MaterialTheme.colorScheme.error
                    null -> MaterialTheme.colorScheme.tertiary
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "CHECK RESULT",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor
                        )

                        Text(
                            text = checkResult.message
                                ?: "ID check completed"
                        )

                        checkResult.player_name?.let {
                            HorizontalDivider()

                            Text(
                                text = "Player Name",
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = it,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        checkResult.region?.let {
                            Text("Region: $it")
                        }

                        checkResult.selected_region?.let {
                            if (it != checkResult.region) {
                                Text("Selected Region: $it")
                            }
                        }

                        checkResult.check_provider?.let {
                            Text(
                                text = "Provider: $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (checkResult.region_from_provider) {
                            Text(
                                text = "Region confirmed by provider",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
