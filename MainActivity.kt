package com.erenshop.gaming

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

internal val Background = Color(0xFF080D18)
internal val SurfaceDark = Color(0xFF111A2B)
internal val SurfaceLight = Color(0xFF19263B)
internal val NeonCyan = Color(0xFF00E5FF)
internal val NeonPurple = Color(0xFFAA65FF)
internal val Gold = Color(0xFFFFC857)
internal val SoftWhite = Color(0xFFEAF5FF)
internal val Muted = Color(0xFF91A0B7)
internal val Green = Color(0xFF4ADE80)
internal val Red = Color(0xFFFF647C)

private fun money(value: Double): String {
    return NumberFormat.getNumberInstance(Locale.US).format(value)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var authenticated by remember {
                mutableStateOf<Boolean?>(null)
            }

            LaunchedEffect(Unit) {
                val result = AuthRepository.getProfile(this@MainActivity)
                authenticated = result.success
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = SurfaceDark,
                    primary = NeonCyan,
                    secondary = NeonPurple
                )
            ) {
                when (authenticated) {
                    null -> Box(
                        Modifier
                            .fillMaxSize()
                            .background(Background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                    }

                    true -> ShopApp(
                        onLogout = { authenticated = false }
                    )

                    false -> AuthScreen(
                        onAuthenticated = { authenticated = true }
                    )
                }
            }
        }
    }
}

@Composable
fun ShopApp(onLogout: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var catalogCategory by remember {
        mutableStateOf("GAME TOP-UP")
    }

    var games by remember {
        mutableStateOf<List<ShopGame>>(emptyList())
    }

    var products by remember {
        mutableStateOf<List<ShopProduct>>(emptyList())
    }

    var selectedGame by remember {
        mutableStateOf<ShopGame?>(null)
    }

    var selectedProduct by remember {
        mutableStateOf<ShopProduct?>(null)
    }

    var account by remember {
        mutableStateOf<ShopResponse?>(null)
    }

    var loading by remember { mutableStateOf(false) }
    var accountLoading by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    fun message(value: String) {
        scope.launch {
            snackbar.showSnackbar(value)
        }
    }

    fun loadAccount() {
        scope.launch {
            accountLoading = true

            val result = ShopRepository.getAccount(context)
            account = result

            accountLoading = false

            if (!result.success) {
                message(result.message)
            }
        }
    }

    fun loadGames() {
        scope.launch {
            loading = true

            val result = ShopRepository.getGames(context)

            if (result.success) {
                games = ShopRepository.readGames(result)

                if (selectedGame == null) {
                    selectedGame = games.firstOrNull()
                }
            } else {
                message(result.message)
            }

            loading = false
        }
    }

    fun loadProducts(game: ShopGame) {
        scope.launch {
            selectedGame = game
            products = emptyList()
            loading = true

            val result = ShopRepository.getProducts(
                context,
                game.key
            )

            if (result.success) {
                products = ShopRepository.readProducts(result)
            } else {
                message(result.message)
            }

            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadAccount()
        loadGames()
    }

    LaunchedEffect(selectedGame?.key) {
        val game = selectedGame ?: return@LaunchedEffect

        val result = ShopRepository.getProducts(
            context,
            game.key
        )

        if (result.success) {
            products = ShopRepository.readProducts(result)
        }
    }

    val digitalKeys = setOf(
        "capcut",
        "telegram",
        "telegram_premium",
        "telegram_stars",
        "gemini"
    )

    val giftGames = listOf(
        ShopGame("binance_giftcard", "Binance USDT Gift Card"),
        ShopGame("pubg_giftcard", "PUBG Mobile UC Gift Card")
    )

    val visibleGames = when (catalogCategory) {
        "DIGITAL" -> games.filter {
            it.key in digitalKeys
        }

        "GIFT CARD" -> giftGames

        else -> games.filter {
            it.key !in digitalKeys
        }
    }

    val profile = ShopRepository.accountProfile(
        account ?: ShopResponse(false, "")
    )

    Scaffold(
        containerColor = Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbar)
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = SoftWhite
            ) {
                val labels = listOf(
                    "Home",
                    "Games",
                    "Check ID",
                    "Orders",
                    "Wallet",
                    "Profile"
                )

                val icons = listOf(
                    Icons.Outlined.Home,
                    Icons.Outlined.GridView,
                    Icons.Outlined.ManageSearch,
                    Icons.Outlined.ReceiptLong,
                    Icons.Outlined.AccountBalanceWallet,
                    Icons.Outlined.Person
                )

                labels.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index

                            if (index == 1 && games.isEmpty()) {
                                loadGames()
                            }
                            if (index >= 3) {
                                loadAccount()
                            }
                        },
                        icon = {
                            Icon(
                                icons[index],
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(label, fontSize = 10.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            indicatorColor = Color(0xFF193344),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    profile = profile,
                    onCatalog = {
                        selectedTab = 1
                    },
                    onCategory = {
                        catalogCategory = it
                        selectedTab = 1
                    },
                    onCheckId = { selectedTab = 2 }
                )

                1 -> CatalogScreen(
                    category = catalogCategory,
                    onCategory = {
                        catalogCategory = it
                        selectedGame = null
                        products = emptyList()
                    },
                    games = visibleGames,
                    selectedGame = selectedGame,
                    products = products,
                    loading = loading,
                    onSelectGame = {
                        loadProducts(it)
                    },
                    onSelectProduct = {
                        selectedProduct = it
                    },
                    onRefresh = {
                        loadGames()
                    }
                )

                2 -> CheckIdScreen()

                3 -> HistoryScreen(
                    account = account,
                    loading = accountLoading,
                    onRefresh = {
                        loadAccount()
                    }
                )

                4 -> WalletScreen(
                    profile = profile,
                    account = account,
                    loading = accountLoading,
                    onRefresh = {
                        loadAccount()
                    }
                )

                5 -> ProfileScreen(
                    profile = profile,
                    loading = accountLoading,
                    onRefresh = {
                        loadAccount()
                    },
                    onLogout = {
                        scope.launch {
                            AuthRepository.logout(context)
                            onLogout()
                        }
                    },
                    onDelete = {
                        deleteDialog = true
                    }
                )
            }
        }
    }

    selectedProduct?.let { product ->
        val game = selectedGame

        if (game != null) {
            OrderDialog(
                game = game,
                product = product,
                onDismiss = {
                    selectedProduct = null
                },
                onMessage = {
                    message(it)
                },
                onCompleted = {
                    selectedProduct = null
                    loadAccount()
                    message("Order submitted successfully.")
                }
            )
        }
    }

    if (deleteDialog) {
        DeleteAccountDialog(
            onDismiss = {
                deleteDialog = false
            },
            onMessage = {
                message(it)
            },
            onDeleted = {
                deleteDialog = false
                onLogout()
            }
        )
    }
}

@Composable
fun HomeScreen(
    profile: JSONObject?,
    onCatalog: () -> Unit,
    onCategory: (String) -> Unit,
    onCheckId: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 17.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "EREN'S",
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )

                    Text(
                        "GAMING SHOP",
                        color = SoftWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF123B52),
                                Color(0xFF30204F)
                            )
                        ),
                        RoundedCornerShape(15.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "WELCOME BACK",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        profile?.optString("account_name")
                            ?.takeIf { it.isNotBlank() } ?: "Gamer",
                        color = SoftWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Game Top-up • Digital Products • Gift Cards",
                        color = Muted,
                        fontSize = 11.sp
                    )

                    OutlinedButton(
                        onClick = onCatalog,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = NeonCyan
                        )
                    ) {
                        Text("Explore Catalog")

                        Spacer(Modifier.width(7.dp))

                        Icon(
                            Icons.Outlined.ArrowForward,
                            contentDescription = null
                        )
                    }
                }
            }
        }

        item {
            CheckIdHomeCard(onClick = onCheckId)
        }

        item {
            Text(
                "EXPLORE STORE",
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        item {
            StoreCategory(
                title = "GAME TOP-UP",
                subtitle = "Top up your favorite games",
                icon = Icons.Outlined.SportsEsports,
                accent = NeonCyan
            ) {
                onCategory("GAME TOP-UP")
            }
        }

        item {
            StoreCategory(
                title = "DIGITAL",
                subtitle = "Premium apps and digital services",
                icon = Icons.Outlined.Storefront,
                accent = NeonPurple
            ) {
                onCategory("DIGITAL")
            }
        }

        item {
            StoreCategory(
                title = "GIFT CARD",
                subtitle = "Digital gift cards and vouchers",
                icon = Icons.Outlined.CardGiftcard,
                accent = Gold
            ) {
                onCategory("GIFT CARD")
            }
        }
    }
}

@Composable
fun StoreCategory(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(
                SurfaceDark,
                RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(30.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Text(
                subtitle,
                color = Muted,
                fontSize = 11.sp
            )
        }

        Icon(
            Icons.Outlined.ArrowForwardIos,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
fun CatalogScreen(
    category: String,
    onCategory: (String) -> Unit,
    games: List<ShopGame>,
    selectedGame: ShopGame?,
    products: List<ShopProduct>,
    loading: Boolean,
    onSelectGame: (ShopGame) -> Unit,
    onSelectProduct: (ShopProduct) -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CATALOG",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        tint = NeonCyan
                    )
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    "GAME TOP-UP",
                    "DIGITAL",
                    "GIFT CARD"
                ).forEach { tab ->

                    val accent = when (tab) {
                        "DIGITAL" -> NeonPurple
                        "GIFT CARD" -> Gold
                        else -> NeonCyan
                    }

                    FilterChip(
                        selected = category == tab,
                        onClick = {
                            onCategory(tab)
                        },
                        label = {
                            Text(
                                tab,
                                fontSize = 10.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                when (tab) {
                                    "DIGITAL" -> Icons.Outlined.Store
                                    "GIFT CARD" -> Icons.Outlined.CardGiftcard
                                    else -> Icons.Outlined.SportsEsports
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor =
                                accent.copy(alpha = 0.15f),
                            selectedLabelColor = accent,
                            selectedLeadingIconColor = accent,
                            labelColor = Muted
                        )
                    )
                }
            }
        }

        if (games.isEmpty() && !loading) {
            item {
                EmptyMessage(
                    "No catalog items available.",
                    "Please refresh and try again."
                )
            }
        }

        items(
            items = games,
            key = { it.key }
        ) { game ->

            val selected = selectedGame?.key == game.key

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        if (selected) {
                            Color(0xFF153448)
                        } else {
                            SurfaceDark
                        },
                        RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        onSelectGame(game)
                    }
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    when (category) {
                        "DIGITAL" -> Icons.Outlined.Apps
                        "GIFT CARD" -> Icons.Outlined.CardGiftcard
                        else -> Icons.Outlined.SportsEsports
                    },
                    contentDescription = null,
                    tint = when (category) {
                        "DIGITAL" -> NeonPurple
                        "GIFT CARD" -> Gold
                        else -> NeonCyan
                    },
                    modifier = Modifier.size(25.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    game.name,
                    color = SoftWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = Muted
                )
            }
        }

        if (selectedGame != null) {
            item {
                Text(
                    selectedGame.name,
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        }

        if (loading) {
            item {
                LoadingLine("Loading live products...")
            }
        }

        if (!loading && selectedGame != null && products.isEmpty()) {
            item {
                EmptyMessage(
                    "No products available.",
                    "Please select another item or refresh."
                )
            }
        }

        items(
            items = products,
            key = { it.code }
        ) { product ->
            ProductCard(
                product = product,
                category = category,
                onClick = {
                    onSelectProduct(product)
                }
            )
        }
    }
}

@Composable
fun ProductCard(
    product: ShopProduct,
    category: String,
    onClick: () -> Unit
) {
    val accent = when (category) {
        "DIGITAL" -> NeonPurple
        "GIFT CARD" -> Gold
        else -> NeonCyan
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.size(65.dp)
                    )
                } else {
                    Box(
                        Modifier
                            .size(65.dp)
                            .background(
                                SurfaceLight,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        product.name,
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "${money(product.price)} MMK",
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    if (product.vipDiscount > 0) {
                        Text(
                            "${money(product.vipDiscount)}% VIP discount",
                            color = Green,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            if (product.stock != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(
                                if (product.stock > 0) Green else Red,
                                RoundedCornerShape(50)
                            )
                    )

                    Text(
                        if (product.stock > 0) {
                            "Stock: ${product.stock}"
                        } else {
                            "Out of stock"
                        },
                        color = if (product.stock > 0) Green else Red,
                        fontSize = 10.sp
                    )
                }
            }

            Button(
                onClick = onClick,
                enabled = product.stock == null || product.stock > 0,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Background,
                    disabledContainerColor = SurfaceLight,
                    disabledContentColor = Muted
                ),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    when (category) {
                        "DIGITAL" -> "Buy"
                        "GIFT CARD" -> "Get Gift Card"
                        else -> "Review & Buy"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OrderDialog(
    game: ShopGame,
    product: ShopProduct,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
    onCompleted: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var quantity by remember { mutableStateOf("1") }
    var amount by remember { mutableStateOf("") }
    var playerId by remember { mutableStateOf("") }
    var serverId by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }
    var walletCurrency by remember { mutableStateOf("MMK") }
    var submitting by remember { mutableStateOf(false) }

    val inputs = remember {
        mutableStateMapOf<String, String>()
    }

    var quote by remember {
        mutableStateOf<ShopResponse?>(null)
    }

    fun requestQuote() {
        scope.launch {
            val result = ShopRepository.quote(
                context = context,
                gameKey = game.key,
                productCode = product.code,
                quantity = quantity.toIntOrNull(),
                amountUsd = amount.toDoubleOrNull()?.toString()
            )

            quote = result

            if (!result.success) {
                onMessage(result.message)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            )
        ) {
            LazyColumn(
                modifier = Modifier.padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Review & Buy",
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )

                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = Muted
                            )
                        }
                    }

                    Text(
                        "${game.name} • ${product.name}",
                        color = SoftWhite,
                        fontSize = 13.sp
                    )
                }

                if (product.kind == "unit") {
                    item {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = {
                                quantity = it
                            },
                            label = {
                                Text("Quantity")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (product.kind == "amount") {
                    item {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = {
                                amount = it
                            },
                            label = {
                                Text("Amount (USD)")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Text(
                        "Account Information",
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    OutlinedTextField(
                        value = playerId,
                        onValueChange = {
                            playerId = it
                        },
                        label = {
                            Text("Player ID")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = serverId,
                        onValueChange = {
                            serverId = it
                        },
                        label = {
                            Text("Server ID (if required)")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                        },
                        label = {
                            Text("Username (if required)")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                items(
                    (0 until product.requiredFields.length()).toList()
                ) { index ->

                    val field = product.requiredFields.optJSONObject(index)
                    val key = field?.optString("key").orEmpty()

                    val label = field?.optString("label")
                        ?.takeIf { it.isNotBlank() } ?: key

                    if (key.isNotBlank()) {
                        OutlinedTextField(
                            value = inputs[key] ?: "",
                            onValueChange = {
                                inputs[key] = it
                            },
                            label = {
                                Text(label)
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = {
                            promoCode = it
                        },
                        label = {
                            Text("Promo Code (optional)")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text(
                        "Payment Currency",
                        color = SoftWhite,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("MMK", "USDT").forEach { currency ->
                            FilterChip(
                                selected = walletCurrency == currency,
                                onClick = {
                                    walletCurrency = currency
                                },
                                label = {
                                    Text(currency)
                                }
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            requestQuote()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Price")
                    }
                }

                item {
                    quote?.data?.let { data ->
                        Text(
                            "Total: ${data.optString("price_mmk", "—")} MMK",
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (submitting) {
                                return@Button
                            }

                            scope.launch {
                                submitting = true

                                val result = ShopRepository.placeOrder(
                                    context = context,
                                    gameKey = game.key,
                                    productCode = product.code,
                                    playerId = playerId,
                                    serverId = serverId,
                                    username = username,
                                    quantity = quantity.toIntOrNull(),
                                    amountUsd = amount.toDoubleOrNull()?.toString(),
                                    walletCurrency = walletCurrency,
                                    fulfillmentData = JSONObject(inputs.toMap()),
                                    promoCode = promoCode
                                )

                                submitting = false

                                if (result.success) {
                                    onCompleted()
                                } else {
                                    onMessage(result.message)
                                }
                            }
                        },
                        enabled = !submitting,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Background
                        )
                    ) {
                        if (submitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Background,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Confirm Order",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    account: ShopResponse?,
    loading: Boolean,
    onRefresh: () -> Unit
) {
    val orders = ShopRepository.accountOrders(
        account ?: ShopResponse(false, "")
    )

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "ORDER HISTORY",
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )

                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        tint = NeonCyan
                    )
                }
            }
        }

        if (loading) {
            item {
                LoadingLine("Loading order history...")
            }
        } else if (orders.length() == 0) {
            item {
                EmptyMessage(
                    "No orders yet.",
                    "Your completed and pending orders will appear here."
                )
            }
        } else {
            items(
                (0 until orders.length()).toList()
            ) { index ->
                RecordCard(
                    record = orders.optJSONObject(index) ?: JSONObject(),
                    title = "Order"
                )
            }
        }
    }
}

@Composable
fun WalletScreen(
    profile: JSONObject?,
    account: ShopResponse?,
    loading: Boolean,
    onRefresh: () -> Unit
) {
    val deposits = ShopRepository.accountDeposits(
        account ?: ShopResponse(false, "")
    )

    val transactions = ShopRepository.accountTransactions(
        account ?: ShopResponse(false, "")
    )

    val usdtTransactions = ShopRepository.accountUsdtTransactions(
        account ?: ShopResponse(false, "")
    )

    val mmkBalance = profile?.optDouble("balance_mmk", 0.0) ?: 0.0
    val usdtBalance = profile?.optDouble("balance_usdt", 0.0) ?: 0.0

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "MY WALLET",
                    color = SoftWhite,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = "Refresh",
                        tint = NeonCyan
                    )
                }
            }
        }

        item {
            BalanceCard(
                title = "MMK BALANCE",
                balance = "${money(mmkBalance)} Ks",
                accent = NeonCyan
            )
        }

        item {
            BalanceCard(
                title = "USDT BALANCE",
                balance = "${money(usdtBalance)} USDT",
                accent = NeonPurple
            )
        }

        item {
            Text(
                "DEPOSIT HISTORY",
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (loading) {
            item {
                LoadingLine("Loading wallet records...")
            }
        } else if (deposits.length() == 0) {
            item {
                EmptyMessage(
                    "No deposits found.",
                    "Your deposit records will appear here."
                )
            }
        } else {
            items(
                (0 until deposits.length()).toList()
            ) { index ->
                RecordCard(
                    record = deposits.optJSONObject(index) ?: JSONObject(),
                    title = "Deposit"
                )
            }
        }

        item {
            Text(
                "MMK TRANSACTIONS",
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(
            (0 until transactions.length()).toList()
        ) { index ->
            RecordCard(
                record = transactions.optJSONObject(index) ?: JSONObject(),
                title = "Transaction"
            )
        }

        item {
            Text(
                "USDT TRANSACTIONS",
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(
            (0 until usdtTransactions.length()).toList()
        ) { index ->
            RecordCard(
                record = usdtTransactions.optJSONObject(index) ?: JSONObject(),
                title = "USDT Transaction"
            )
        }
    }
}

@Composable
fun ProfileScreen(
    profile: JSONObject?,
    loading: Boolean,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onDelete: () -> Unit
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(17.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(
                "MY PROFILE",
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        item {
            ProfileInfo(profile)
        }

        item {
            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Outlined.Refresh,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Refresh Profile")
            }
        }

        item {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceLight,
                    contentColor = NeonCyan
                )
            ) {
                Icon(
                    Icons.Outlined.Logout,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Log Out")
            }
        }

        item {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Red
                )
            ) {
                Icon(
                    Icons.Outlined.DeleteForever,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Delete Account")
            }
        }

        item {
            if (loading) {
                LoadingLine("Refreshing profile...")
            }
        }
    }
}

@Composable
fun BalanceCard(
    title: String,
    balance: String,
    accent: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                balance,
                color = accent,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoadingLine(message: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = NeonCyan,
            strokeWidth = 2.dp
        )

        Spacer(Modifier.width(10.dp))

        Text(
            message,
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun EmptyMessage(
    title: String,
    subtitle: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                SurfaceDark,
                RoundedCornerShape(12.dp)
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            Icons.Outlined.Inbox,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(30.dp)
        )

        Text(
            title,
            color = SoftWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Text(
            subtitle,
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun RecordCard(
    record: JSONObject,
    title: String
) {
    val preferredKeys = listOf(
        "order_id",
        "transaction_id",
        "deposit_id",
        "product_name",
        "product",
        "game_name",
        "amount",
        "amount_mmk",
        "amount_usdt",
        "currency",
        "status",
        "created_at",
        "date",
        "description",
        "type"
    )

    val values = mutableListOf<Pair<String, String>>()

    preferredKeys.forEach { key ->
        if (record.has(key) && !record.isNull(key)) {
            val value = record.optString(key, "")

            if (value.isNotBlank()) {
                values.add(key to value)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title.uppercase(Locale.US),
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            if (values.isEmpty()) {
                Text(
                    "Record information unavailable",
                    color = Muted,
                    fontSize = 12.sp
                )
            } else {
                values.forEach { (key, value) ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            key.replace("_", " ")
                                .uppercase(Locale.US),
                            color = Muted,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            value,
                            color = if (key == "status") {
                                when (value.lowercase(Locale.US)) {
                                    "success",
                                    "completed",
                                    "approved" -> Green

                                    "failed",
                                    "rejected",
                                    "cancelled" -> Red

                                    else -> SoftWhite
                                }
                            } else {
                                SoftWhite
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfo(profile: JSONObject?) {
    val fields = listOf(
        "account_name" to "Account Name",
        "username" to "Username",
        "email" to "Email",
        "telegram_id" to "Telegram ID",
        "phone" to "Phone"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Icon(
                Icons.Outlined.AccountCircle,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(42.dp)
            )

            fields.forEach { (key, label) ->
                val value = profile?.optString(key).orEmpty()

                if (value.isNotBlank() && value != "null") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            label,
                            color = Muted,
                            fontSize = 10.sp
                        )

                        Text(
                            value,
                            color = SoftWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
    onDeleted: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var password by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!deleting) {
                onDismiss()
            }
        },
        containerColor = SurfaceDark,
        title = {
            Text(
                "Delete Account",
                color = Red,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "This action cannot be undone. Enter your password to confirm.",
                    color = SoftWhite
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                    },
                    label = {
                        Text("Password")
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !deleting && password.isNotBlank(),
                onClick = {
                    scope.launch {
                        deleting = true

                        val result = ShopRepository.deleteAccount(
                            context,
                            password
                        )

                        deleting = false

                        if (result.success) {
                            AuthRepository.logout(context)
                            onDeleted()
                        } else {
                            onMessage(result.message)
                        }
                    }
                }
            ) {
                Text(
                    if (deleting) "Deleting..." else "Delete",
                    color = Red
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !deleting,
                onClick = onDismiss
            ) {
                Text(
                    "Cancel",
                    color = Muted
                )
            }
        }
    )
}

