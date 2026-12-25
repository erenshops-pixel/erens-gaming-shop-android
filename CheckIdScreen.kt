package com.erenshop.gaming

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

private data class CheckGame(
    val key: String,
    val label: String,
    val name: String,
    val image: String,
    val playerLabel: String = "Player ID",
    val zoneRequired: Boolean = false,
    val numeric: Boolean = false
)

private val checkGames = listOf(
    CheckGame("ml_global", "Mobile Legends", "Mobile Legends", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSw-cwvUjBxmrrGzIfxiNk-rQWB_1YLhMLs9SCsGwBXEw&s=10", zoneRequired = true, numeric = true),
    CheckGame("pubg_package", "PUBG Mobile", "PUBG Mobile", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDfk0aq97IZZcCNhI_1H5eG_WlqnIaLpoDkxe-TjNmnA&s", numeric = true),
    CheckGame("mcgg_global", "Magic Chess Go Go", "Magic Chess: Go Go", "https://gogogo.com/en-my/assets/images/games/1740389645_15ea692d7490ca264ca2.png", zoneRequired = true, numeric = true),
    CheckGame("blood_strike", "Blood Strike", "Blood Strike", "https://media.pocketgamer.com/artwork/na-36044-1723131768/blood-strike-keyvisual.jpg"),
    CheckGame("arena_breakout", "Arena Breakout", "Arena Breakout", "https://nyxgameawards.com/upload/entry/files/NGE101496/39321695183344.jpg"),
    CheckGame("delta_force", "Delta Force", "Delta Force", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVgLCYVFY3Eyvgi8Cp6UKnRp5BtTx-SR33wh6SZSMVcA&s=10", playerLabel = "User ID"),
    CheckGame("heartopia", "Heartopia", "Heartopia", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwA8gFYUfRpVkLwD_lb-GrpUPz1MjE9p_MpMZ-x_lYPw&s=10", playerLabel = "User ID"),
    CheckGame("racing_master", "Racing Master", "Racing Master", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTLv1imog6RLczWqqArjzjJdPUVXCjR6jidtW1a_onlJQ&s", playerLabel = "User ID")
)

@Composable
fun CheckIdHomeCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFF10283B), Color(0xFF202044))),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.ManageSearch, null, tint = NeonCyan, modifier = Modifier.size(34.dp))
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text("CHECK YOUR GAME ID", color = SoftWhite, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Spacer(Modifier.height(3.dp))
            Text("Verify your Player ID before ordering.", color = Muted, fontSize = 11.sp)
        }
        Text("OPEN", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckIdScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedGame by remember { mutableStateOf(checkGames.first()) }
    var menuExpanded by remember { mutableStateOf(false) }
    var playerId by remember { mutableStateOf("") }
    var zoneId by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var resultState by remember { mutableStateOf<String?>(null) }
    var resultMessage by remember { mutableStateOf("") }
    var playerName by remember { mutableStateOf("") }
    var resultRegion by remember { mutableStateOf("") }

    fun clearResult() {
        resultState = null
        resultMessage = ""
        playerName = ""
        resultRegion = ""
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(SurfaceDark, RoundedCornerShape(18.dp))
                    .padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).background(Color(0xFF10394A), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.ManageSearch, null, tint = NeonCyan, modifier = Modifier.size(29.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("CHECK YOUR GAME ID", color = SoftWhite, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("Choose the exact game and region before checking your Player ID.", color = Muted, fontSize = 11.sp)
                    }
                }

                Text("GAME / REGION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                ExposedDropdownMenuBox(
                    expanded = menuExpanded,
                    onExpandedChange = { menuExpanded = !menuExpanded }
                ) {
                    Row(
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                            .background(SurfaceLight, RoundedCornerShape(13.dp))
                            .clickable { menuExpanded = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(selectedGame.image, selectedGame.name, Modifier.size(42.dp).background(Color(0xFF0B1422), RoundedCornerShape(9.dp)))
                        Spacer(Modifier.width(12.dp))
                        Text(selectedGame.label, color = SoftWhite, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded)
                    }
                    ExposedDropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(SurfaceDark)
                    ) {
                        checkGames.forEach { game ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(game.image, game.name, Modifier.size(38.dp).background(SurfaceLight, RoundedCornerShape(8.dp)))
                                        Spacer(Modifier.width(11.dp))
                                        Text(game.label, color = SoftWhite, fontSize = 13.sp)
                                    }
                                },
                                onClick = {
                                    selectedGame = game
                                    menuExpanded = false
                                    playerId = ""
                                    zoneId = ""
                                    clearResult()
                                }
                            )
                        }
                    }
                }

                if (selectedGame.zoneRequired) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(selectedGame.playerLabel, color = Muted, fontSize = 11.sp)
                            OutlinedTextField(
                                value = playerId,
                                onValueChange = { playerId = it.take(64); clearResult() },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter Player ID", color = Muted, fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = if (selectedGame.numeric) KeyboardType.Number else KeyboardType.Text),
                                colors = checkFieldColors()
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Zone ID", color = Muted, fontSize = 11.sp)
                            OutlinedTextField(
                                value = zoneId,
                                onValueChange = { zoneId = it.take(64); clearResult() },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter Zone ID", color = Muted, fontSize = 12.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = checkFieldColors()
                            )
                        }
                    }
                } else {
                    Column {
                        Text(selectedGame.playerLabel, color = Muted, fontSize = 11.sp)
                        OutlinedTextField(
                            value = playerId,
                            onValueChange = { playerId = it.take(64); clearResult() },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Enter ${selectedGame.playerLabel}", color = Muted, fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = if (selectedGame.numeric) KeyboardType.Number else KeyboardType.Text),
                            colors = checkFieldColors()
                        )
                    }
                }

                Button(
                    onClick = {
                        val id = playerId.trim()
                        val zone = zoneId.trim()
                        when {
                            id.isEmpty() -> { resultState = "error"; resultMessage = "Please enter your ${selectedGame.playerLabel}." }
                            selectedGame.numeric && !id.all(Char::isDigit) -> { resultState = "error"; resultMessage = "Please enter a valid numeric ${selectedGame.playerLabel}." }
                            selectedGame.zoneRequired && zone.isEmpty() -> { resultState = "error"; resultMessage = "Please enter your Zone ID." }
                            selectedGame.zoneRequired && !zone.all(Char::isDigit) -> { resultState = "error"; resultMessage = "Please enter a valid numeric Zone ID." }
                            else -> {
                                clearResult()
                                checking = true
                                scope.launch {
                                    val response = ShopRepository.checkPlayerId(context, selectedGame.key, selectedGame.name, id, if (selectedGame.zoneRequired) zone else "")
                                    val data = response.data
                                    val status = data?.optString("status", "").orEmpty()
                                    val verified = if (data?.has("verified") == true && !data.isNull("verified")) data.optBoolean("verified") else null
                                    when {
                                        status == "valid" || verified == true -> {
                                            resultState = "valid"
                                            playerName = data?.optString("player_name", "")?.takeIf { it.isNotBlank() && it != "null" }.orEmpty()
                                            resultRegion = data?.optString("region", "")?.takeIf { it.isNotBlank() && it != "null" }.orEmpty()
                                            resultMessage = "Player ID verified successfully."
                                        }
                                        status == "invalid" || verified == false -> {
                                            resultState = "invalid"
                                            resultMessage = data?.optString("message")?.takeIf { it.isNotBlank() } ?: response.message
                                        }
                                        else -> {
                                            resultState = "unavailable"
                                            resultMessage = data?.optString("message")?.takeIf { it.isNotBlank() } ?: response.message.ifBlank { "The provider could not confirm this ID. This does not mean it is invalid." }
                                        }
                                    }
                                    checking = false
                                }
                            }
                        }
                    },
                    enabled = !checking,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color(0xFF15566A)),
                    contentPadding = PaddingValues(1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(listOf(Color(0xFF078CA7), Color(0xFF353B91))),
                            RoundedCornerShape(11.dp)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checking) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                        else Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ManageSearch, null, tint = Color.White)
                            Spacer(Modifier.width(9.dp))
                            Text("CHECK PLAYER ID", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        }
                    }
                }

                resultState?.let { state ->
                    val color = when (state) { "valid" -> Green; "invalid", "error" -> Red; else -> Gold }
                    val title = when (state) { "valid" -> "PLAYER VERIFIED"; "invalid" -> "PLAYER ID NOT VERIFIED"; "error" -> "CHECK YOUR DETAILS"; else -> "VERIFICATION UNAVAILABLE" }
                    Column(
                        Modifier.fillMaxWidth().background(color.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
                            .padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when (state) {
                                "valid" -> Icon(Icons.Outlined.CheckCircle, null, tint = color)
                                "invalid", "error" -> Icon(Icons.Outlined.ErrorOutline, null, tint = color)
                                else -> Icon(Icons.Outlined.WarningAmber, null, tint = color)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        if (state == "valid") {
                            CheckResultRow("${selectedGame.playerLabel}", playerId.trim())
                            if (selectedGame.zoneRequired) CheckResultRow("Zone ID", zoneId.trim())
                            CheckResultRow("Game", selectedGame.name)
                            if (resultRegion.isNotBlank()) CheckResultRow("Region", resultRegion)
                            if (playerName.isNotBlank()) CheckResultRow("Nickname", playerName)
                        }
                        Text(resultMessage, color = SoftWhite, fontSize = 12.sp)
                    }
                }

                Text(
                    "A green result means the provider confirmed the account. An unavailable result does not mean the ID is wrong.",
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun checkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = Color(0xFF456174),
    focusedTextColor = SoftWhite,
    unfocusedTextColor = SoftWhite,
    cursorColor = NeonCyan,
    focusedContainerColor = SurfaceLight,
    unfocusedContainerColor = SurfaceLight
)

@Composable
private fun CheckResultRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 11.sp)
        Text(value, color = SoftWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
