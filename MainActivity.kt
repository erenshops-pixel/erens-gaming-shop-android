package cc.eren.gamingshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.content.Context
import android.provider.OpenableColumns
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

private val Bg = Color(0xFF090D18)
private val Panel = Color(0xFF121A2B)
private val Cyan = Color(0xFF28D7F2)
private val Purple = Color(0xFF9B72FF)
private val Muted = Color(0xFF9AA8C2)
private val Good = Color(0xFF42D69A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 13, 24)
        window.navigationBarColor = android.graphics.Color.rgb(9, 13, 24)
        setContent { ShopApp() }
    }
}

private class SessionCookieJar : CookieJar {
    private val store = mutableMapOf<String, List<Cookie>>()
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) { store[url.host] = cookies }
    override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host].orEmpty().filter { it.matches(url) }
    fun clear() = store.clear()
}

private object Api {
    private val jar = SessionCookieJar()
    private val client = OkHttpClient.Builder().cookieJar(jar).connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS).writeTimeout(35, TimeUnit.SECONDS).build()
    private val base = BuildConfig.API_BASE_URL.trimEnd('/')

    suspend fun get(path: String): JSONObject = call(path, "GET", null)
    suspend fun post(path: String, data: JSONObject): JSONObject = call(path, "POST", data.toString())
    private suspend fun call(path: String, method: String, body: String?): JSONObject = withContext(Dispatchers.IO) {
        val builder = Request.Builder().url(base + path).header("Accept", "application/json")
            .header("User-Agent", "ErensGamingShop-Android/1.0")
        if (method == "POST") builder.post((body ?: "{}").toRequestBody("application/json; charset=utf-8".toMediaType()))
        val response = client.newCall(builder.build()).execute()
        val text = response.body?.string().orEmpty()
        val json = try { JSONObject(text) } catch (_: Exception) { JSONObject().put("success", false).put("message", "Unexpected server response (${response.code}).") }
        if (!response.isSuccessful && !json.has("message")) json.put("message", "Request failed (${response.code}).")
        if (!response.isSuccessful && response.code == 401) json.put("auth_required", true)
        json
    }
    suspend fun uploadDeposit(context: Context, method: String, amount: String, uri: Uri): JSONObject = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri) ?: throw Exception("Cannot open selected image")
        val displayName = queryDisplayName(context, uri)
        val ext = displayName.substringAfterLast('.', "jpg").lowercase().let { if (it in listOf("jpg", "jpeg", "png", "webp")) it else "jpg" }
        val temp = File.createTempFile("deposit_", ".$ext", context.cacheDir)
        input.use { src -> temp.outputStream().use { dst -> src.copyTo(dst) } }
        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("method", method).addFormDataPart("amount", amount)
            .addFormDataPart("screenshot", "payment_proof.$ext", temp.asRequestBody(mime.toMediaType())).build()
        val req = Request.Builder().url("$base/api/deposit").post(body).header("Accept", "application/json").build()
        val response = client.newCall(req).execute(); temp.delete()
        val text = response.body?.string().orEmpty()
        try { JSONObject(text) } catch (_: Exception) { JSONObject().put("success", false).put("message", "Unexpected server response (${response.code}).") }
    }
    fun clearSession() = jar.clear()
    private fun queryDisplayName(context: Context, uri: Uri): String {
        var name = "payment.jpg"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0) ?: name
        }
        return name
    }
}

private data class Game(val key: String, val name: String)
private data class Product(val code: String, val name: String, val price: String, val stock: String, val image: String, val kind: String, val unit: String, val minQty: Int, val maxQty: Int, val minAmountUsd: String, val maxAmountUsd: String, val fields: JSONArray)

@Composable
private fun ShopApp() {
    val scope = rememberCoroutineScope()
    var loggedIn by remember { mutableStateOf<Boolean?>(null) }
    var profile by remember { mutableStateOf(JSONObject()) }
    var deposits by remember { mutableStateOf(JSONArray()) }
    var orders by remember { mutableStateOf(JSONArray()) }
    var transactions by remember { mutableStateOf(JSONArray()) }
    var paymentInfo by remember { mutableStateOf(JSONObject()) }
    var games by remember { mutableStateOf(listOf<Game>()) }
    var products by remember { mutableStateOf(listOf<Product>()) }
    var selectedGame by remember { mutableStateOf<Game?>(null) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var tab by remember { mutableStateOf("Home") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun notify(text: String, bad: Boolean = false) { message = text; error = bad }
    fun loadAccount() {
        scope.launch {
            busy = true
            try {
                val result = Api.get("/api/me")
                if (result.optBoolean("success")) {
                    loggedIn = true; profile = result.optJSONObject("profile") ?: JSONObject()
                    deposits = result.optJSONArray("deposits") ?: JSONArray()
                    orders = result.optJSONArray("orders") ?: JSONArray()
                    transactions = result.optJSONArray("transactions") ?: JSONArray()
                } else { loggedIn = false; if (result.optBoolean("auth_required")) Api.clearSession() }
            } catch (e: Exception) { loggedIn = false; notify(e.message ?: "Connection failed", true) }
            busy = false
        }
    }
    fun loadPaymentInfo() {
        scope.launch { try { paymentInfo = Api.get("/api/payment-info") } catch (_: Exception) { } }
    }
    fun loadGames() {
        scope.launch {
            try {
                val r = Api.get("/api/catalog/games")
                val arr = r.optJSONArray("games") ?: JSONArray()
                games = (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { Game(it.optString("key"), it.optString("name")) } }
            } catch (e: Exception) { notify(e.message ?: "Could not load catalog", true) }
        }
    }
    fun loadProducts(game: Game) {
        scope.launch {
            busy = true
            try {
                val r = Api.get("/api/catalog/products?game=${java.net.URLEncoder.encode(game.key, "UTF-8")}")
                if (!r.optBoolean("success")) notify(r.optString("message", "Catalog unavailable"), true)
                val arr = r.optJSONArray("products") ?: JSONArray()
                products = (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let { p ->
                    Product(p.optString("code"), p.optString("name"), p.optString("price"), p.optString("stock"), p.optString("image_url"), p.optString("kind"), p.optString("unit"), p.optInt("min_qty", 1), p.optInt("max_qty", 999), p.optString("min_amount_usd"), p.optString("max_amount_usd"), p.optJSONArray("required_fields") ?: JSONArray())
                } }
                selectedGame = game; tab = "Catalog"
            } catch (e: Exception) { notify(e.message ?: "Could not load products", true) }
            busy = false
        }
    }
    LaunchedEffect(Unit) {
        try { val status = Api.get("/auth-status"); loggedIn = status.optBoolean("logged_in") } catch (_: Exception) { loggedIn = false }
        if (loggedIn == true) { loadAccount(); loadGames() }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, secondary = Purple, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (loggedIn != true) {
                AuthScreen(busy, message, error, { notify("") },
                    onLogin = { identity, password -> scope.launch {
                        busy = true
                        try { val r = Api.post("/auth/login", JSONObject().put("identity", identity).put("password", password)); if (r.optBoolean("success")) { loggedIn = true; notify("Welcome back"); loadAccount(); loadGames() } else notify(r.optString("message", "Login failed"), true) }
                        catch (e: Exception) { notify(e.message ?: "Connection failed", true) }; busy = false
                    } },
                    onRegister = { username, email, password, promo -> scope.launch {
                        busy = true
                        try { val r = Api.post("/auth/register", JSONObject().put("username", username).put("email", email).put("password", password).put("promo_code", promo)); if (r.optBoolean("success")) { loggedIn = true; notify("Account created successfully"); loadAccount(); loadGames() } else notify(r.optString("message", "Registration failed"), true) }
                        catch (e: Exception) { notify(e.message ?: "Connection failed", true) }; busy = false
                    } })
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text("EREN'S", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("GAMING SHOP", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold) }
                        IconButton(onClick = { loadAccount(); loadGames() }) { Icon(Icons.Outlined.Refresh, null, tint = Cyan) }
                    }
                    when (tab) {
                        "Home" -> HomeScreen(profile, games, busy, onCatalog = { tab = "Catalog"; loadGames() }, onGame = { loadProducts(it) })
                        "Catalog" -> CatalogScreen(games, products, selectedGame, busy, onGame = { loadProducts(it) }, onBuy = { selectedProduct = it }, onRefresh = { selectedGame = null; products = emptyList(); loadGames() })
                        "History" -> HistoryScreen(orders)
                        "Wallet" -> WalletScreen(profile, deposits, transactions, paymentInfo, busy, onRefresh = { loadAccount(); loadPaymentInfo() }, onUsdt = { amount -> scope.launch {
                            busy = true
                            try { val r = Api.post("/api/usdt/request", JSONObject().put("amount", amount)); notify(r.optString("message", if (r.optBoolean("success")) "Request created" else "Request failed"), !r.optBoolean("success")); if (r.optBoolean("success")) loadAccount() }
                            catch (e: Exception) { notify(e.message ?: "Request failed", true) }; busy = false
                        } }, onSubmitTx = { id, txid -> scope.launch {
                            busy = true
                            try { val r = Api.post("/api/usdt/txid", JSONObject().put("deposit_id", id).put("txid", txid)); notify(r.optString("message", "Submitted"), !r.optBoolean("success")); loadAccount() }
                            catch (e: Exception) { notify(e.message ?: "Submission failed", true) }; busy = false
                        } }, onMmk = { method, amount, uri, context -> scope.launch {
                            busy = true
                            try { val r = Api.uploadDeposit(context, method, amount, uri); notify(r.optString("message", if (r.optBoolean("success")) "Deposit submitted" else "Deposit failed"), !r.optBoolean("success")); if (r.optBoolean("success")) loadAccount() }
                            catch (e: Exception) { notify(e.message ?: "Upload failed", true) }; busy = false
                        } })
                        else -> ProfileScreen(profile, busy, onRefresh = { loadAccount() }, onLogout = { scope.launch { try { Api.post("/logout", JSONObject()) } catch (_: Exception) {}; Api.clearSession(); loggedIn = false; tab = "Home"; notify("Signed out") } })
                    }
                    NavigationBar(containerColor = Panel, contentColor = Muted) {
                        listOf(Triple("Home", Icons.Outlined.Home, "Home"), Triple("Catalog", Icons.Outlined.SportsEsports, "Catalog"), Triple("History", Icons.Outlined.History, "History"), Triple("Wallet", Icons.Outlined.AccountBalanceWallet, "Wallet"), Triple("Profile", Icons.Outlined.Person, "Profile")).forEach { (label, icon, dest) ->
                            NavigationBarItem(selected = tab == dest, onClick = { tab = dest; if (dest == "Catalog") { selectedGame = null; products = emptyList(); loadGames() }; if (dest == "Wallet") { loadAccount(); loadPaymentInfo() }; if (dest == "History" || dest == "Profile") loadAccount() }, icon = { Icon(icon, null) }, label = { Text(label, fontSize = 10.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, selectedTextColor = Cyan, indicatorColor = Cyan.copy(alpha = .12f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                        }
                    }
                }
                if (selectedProduct != null && selectedGame != null) {
                    OrderDialog(selectedProduct!!, selectedGame!!, profile.optDouble("wallet_balance"), onDismiss = { selectedProduct = null }, onConfirm = { fulfillment, quantity, amountUsd ->
                        val p = selectedProduct!!; val g = selectedGame!!; selectedProduct = null
                        scope.launch {
                            busy = true
                            try {
                                val payload = JSONObject().put("game_key", g.key).put("product_code", p.code).put("wallet_currency", "MMK")
                                if (p.fields.length() > 0) payload.put("fulfillment_data", fulfillment)
                                else {
                                    if (fulfillment.has("player_id")) payload.put("player_id", fulfillment.optString("player_id"))
                                    if (fulfillment.has("server_id")) payload.put("server_id", fulfillment.optString("server_id"))
                                    if (fulfillment.has("username")) payload.put("username", fulfillment.optString("username"))
                                }
                                if (p.kind == "unit") payload.put("quantity", quantity.toIntOrNull() ?: 1)
                                if (p.kind == "amount") payload.put("amount_usd", amountUsd)
                                val r = Api.post("/api/order", payload)
                                notify(r.optString("message", if (r.optBoolean("success")) "Order placed" else "Order failed"), !r.optBoolean("success"))
                                if (r.optBoolean("success")) { loadAccount(); tab = "History" }
                            } catch (e: Exception) { notify(e.message ?: "Order failed", true) }; busy = false
                        }
                    })
                }
            }
            if (message.isNotBlank()) {
                Surface(Modifier.fillMaxWidth().padding(12.dp), color = if (error) Color(0xFF542532) else Color(0xFF153D38), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Text(message, Modifier.weight(1f), color = Color.White, fontSize = 13.sp); IconButton(onClick = { notify("") }) { Icon(Icons.Outlined.Close, null, tint = Color.White) } }
                }
            }
        }
    }
}

@Composable
private fun AuthScreen(busy: Boolean, message: String, error: Boolean, clear: () -> Unit,
                       onLogin: (String, String) -> Unit, onRegister: (String, String, String, String) -> Unit) {
    var register by remember { mutableStateOf(false) }
    var identity by remember { mutableStateOf("") }; var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var promo by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 26.dp), verticalArrangement = Arrangement.Center) {
        Text("EREN'S SHOP", color = Cyan, fontWeight = FontWeight.Bold, letterSpacing = 3.sp, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp)); Text(if (register) "Create your account" else "Welcome back", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Text(if (register) "Register to start purchasing." else "Sign in to continue to your shop.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        if (register) { ShopField("Username", username, { username = it }); ShopField("Email address", email, { email = it }, KeyboardType.Email) }
        else ShopField("Username or email", identity, { identity = it })
        ShopField("Password", password, { password = it }, secret = true)
        if (register) ShopField("Promo code (optional)", promo, { promo = it })
        Spacer(Modifier.height(18.dp))
        Button(onClick = { if (register) onRegister(username.trim(), email.trim(), password, promo.trim()) else onLogin(identity.trim(), password) }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg), shape = RoundedCornerShape(14.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(19.dp), color = Bg, strokeWidth = 2.dp) else Text(if (register) "CREATE ACCOUNT" else "SIGN IN", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { register = !register; clear() }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(if (register) "Already have an account? Sign in" else "Create a new account", color = Purple) }
        if (message.isNotBlank()) Text(message, color = if (error) Color(0xFFFF8295) else Good, fontSize = 12.sp)
    }
}

@Composable
private fun ShopField(label: String, value: String, change: (String) -> Unit, keyboard: KeyboardType = KeyboardType.Text, secret: Boolean = false) {
    OutlinedTextField(value, change, Modifier.fillMaxWidth().padding(top = 10.dp), label = { Text(label) }, singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF34415A), focusedLabelColor = Cyan, cursorColor = Cyan))
}

@Composable
private fun HomeScreen(profile: JSONObject, games: List<Game>, busy: Boolean, onCatalog: () -> Unit, onGame: (Game) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) { Text("WELCOME BACK", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp); Text(profile.optString("account_name", profile.optString("username", "Player")), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(14.dp)); Text("MMK WALLET BALANCE", color = Muted, fontSize = 11.sp); Text("${profile.optDouble("wallet_balance").toLong()} Ks", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("${profile.optString("account_role", "CUSTOMER")}  •  ${profile.optString("public_id")}", color = Muted, fontSize = 11.sp) }
            }
        }
        item { Row(verticalAlignment = Alignment.CenterVertically) { Text("Popular games", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); TextButton(onClick = onCatalog) { Text("View all", color = Cyan) } } }
        items(games.take(8)) { game -> Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable { onGame(game) }) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.SportsEsports, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Text(game.name, color = Color.White, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Icon(Icons.Outlined.ChevronRight, null, tint = Muted) } } }
        if (games.isEmpty()) item { Text(if (busy) "Loading catalog…" else "Catalog will appear here.", color = Muted) }
    }
}

@Composable
private fun CatalogScreen(games: List<Game>, products: List<Product>, selected: Game?, busy: Boolean, onGame: (Game) -> Unit, onBuy: (Product) -> Unit, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Catalog", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); IconButton(onClick = onRefresh) { Icon(Icons.Outlined.Refresh, null, tint = Cyan) } }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            if (selected == null) {
                items(games) { g -> Surface(color = Panel, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth().clickable { onGame(g) }) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.SportsEsports, null, tint = Cyan); Spacer(Modifier.width(12.dp)); Text(g.name, color = Color.White, modifier = Modifier.weight(1f)); Icon(Icons.Outlined.ChevronRight, null, tint = Muted) } } }
            } else {
                item { TextButton(onClick = { onRefresh() }) { Text("← Choose another game", color = Purple) }; Text(selected.name, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                items(products) { p -> Surface(color = Panel, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (p.image.isNotBlank()) AsyncImage(model = p.image, contentDescription = p.name, modifier = Modifier.size(58.dp)) else Icon(Icons.Outlined.Inventory2, null, tint = Purple, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(p.name, color = Color.White, fontWeight = FontWeight.SemiBold); Text("${p.price} Ks", color = Cyan, fontSize = 13.sp); if (p.stock.isNotBlank() && p.stock != "null") Text("Stock: ${p.stock}", color = Good, fontSize = 11.sp) }
                    OutlinedButton(onClick = { onBuy(p) }, contentPadding = PaddingValues(horizontal = 12.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Cyan)) { Text("Review & Buy", fontSize = 11.sp) }
                } } }
                if (products.isEmpty()) item { Text(if (busy) "Loading live products…" else "No products available.", color = Muted) }
            }
        }
    }
}

@Composable
private fun OrderDialog(product: Product, game: Game, balance: Double, onDismiss: () -> Unit, onConfirm: (JSONObject, String, String) -> Unit) {
    val values = remember(product.code) { androidx.compose.runtime.mutableStateMapOf<String, String>() }
    var quantity by remember { mutableStateOf(product.minQty.toString()) }
    var amountUsd by remember { mutableStateOf(product.minAmountUsd.ifBlank { "5" }) }
    var quotedPrice by remember { mutableStateOf("") }
    var quoteError by remember { mutableStateOf("") }
    var quoteBusy by remember { mutableStateOf(false) }
    LaunchedEffect(product.code, quantity, amountUsd) {
        quoteBusy = true; quoteError = ""; quotedPrice = ""
        try {
            val payload = JSONObject().put("game_key", game.key).put("product_code", product.code)
            if (product.kind == "unit") payload.put("quantity", quantity.toIntOrNull() ?: 0)
            if (product.kind == "amount") payload.put("amount_usd", amountUsd)
            val quote = Api.post("/api/catalog/quote", payload)
            if (quote.optBoolean("success")) quotedPrice = quote.optString("price_mmk")
            else quoteError = quote.optString("message", "Could not calculate price")
        } catch (e: Exception) { quoteError = e.message ?: "Could not calculate price" }
        quoteBusy = false
    }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel, title = { Text("Review order", color = Color.White) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(product.name, color = Cyan, fontWeight = FontWeight.Bold)
            Text(if (quoteBusy) "Calculating total price…" else if (quotedPrice.isNotBlank()) "Total: ${quotedPrice.toDoubleOrNull()?.toLong() ?: quotedPrice} Ks • Wallet ${balance.toLong()} Ks" else "Unit price: ${product.price} Ks • Wallet ${balance.toLong()} Ks", color = Cyan, fontSize = 12.sp)
            if (quoteError.isNotBlank()) Text(quoteError, color = Color(0xFFFF8295), fontSize = 11.sp)
            if (product.kind == "unit") ShopField("Quantity (${product.minQty}–${product.maxQty})", quantity, { quantity = it }, KeyboardType.Number)
            if (product.kind == "amount") ShopField("Amount in USD (${product.minAmountUsd}–${product.maxAmountUsd})", amountUsd, { amountUsd = it }, KeyboardType.Decimal)
            if (product.fields.length() > 0) {
                for (i in 0 until product.fields.length()) {
                    val field = product.fields.optJSONObject(i) ?: continue
                    val key = field.optString("key")
                    val label = field.optString("label", key) + if (field.optBoolean("required", true)) " *" else " (optional)"
                    ShopField(label, values[key].orEmpty(), { values[key] = it })
                }
            } else {
                ShopField("Player ID (if required)", values["player_id"].orEmpty(), { values["player_id"] = it })
                ShopField("Zone / Server ID (if required)", values["server_id"].orEmpty(), { values["server_id"] = it })
                ShopField("Username / Email (if required)", values["username"].orEmpty(), { values["username"] = it })
            }
            Text("Only enter the account details requested for this product.", color = Muted, fontSize = 11.sp)
        }
    }, confirmButton = { TextButton(onClick = {
        val fulfillment = JSONObject(); values.forEach { (key, value) -> if (value.isNotBlank()) fulfillment.put(key, value.trim()) }
        onConfirm(fulfillment, quantity, amountUsd)
    }, enabled = !quoteBusy && quotedPrice.isNotBlank()) { Text("PLACE ORDER", color = Cyan) } }, dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = Muted) } })
}

@Composable
private fun HistoryScreen(orders: JSONArray) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Order history", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        items((0 until orders.length()).mapNotNull { orders.optJSONObject(it) }) { o ->
            Surface(color = Panel, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(15.dp)) { Row { Text(o.optString("product"), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text(o.optString("status"), color = if (o.optString("status").equals("Completed", true)) Good else Cyan, fontSize = 12.sp) }; Text(o.optString("package"), color = Muted, fontSize = 12.sp); Text("${o.optString("public_id")}  •  ${o.optDouble("amount").toLong()} Ks", color = Muted, fontSize = 11.sp) } }
        }
        if (orders.length() == 0) item { Text("No orders yet.", color = Muted) }
    }
}

@Composable
private fun WalletScreen(profile: JSONObject, deposits: JSONArray, transactions: JSONArray, paymentInfo: JSONObject, busy: Boolean, onRefresh: () -> Unit,
                         onUsdt: (String) -> Unit, onSubmitTx: (String, String) -> Unit,
                         onMmk: (String, String, Uri, Context) -> Unit) {
    val context = LocalContext.current
    var usdtAmount by remember { mutableStateOf("5") }; var txDepositId by remember { mutableStateOf("") }; var txid by remember { mutableStateOf("") }
    var mmkAmount by remember { mutableStateOf("27000") }; var paymentMethod by remember { mutableStateOf("KPay") }; var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedUri = it }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Text("Wallet", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); IconButton(onClick = onRefresh) { Icon(Icons.Outlined.Refresh, null, tint = Cyan) } } }
        item { Surface(color = Panel, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(17.dp)) { Text("MMK BALANCE", color = Muted, fontSize = 11.sp); Text("${profile.optDouble("wallet_balance").toLong()} Ks", color = Cyan, fontSize = 27.sp, fontWeight = FontWeight.Bold); Text("USDT ${"%.4f".format(profile.optDouble("usdt_wallet_balance"))}", color = Purple) } } }
        item { Text("MMK deposit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("KPay", "UAB Pay", "AYA Pay").forEach { m -> FilterChip(selected = paymentMethod == m, onClick = { paymentMethod = m }, label = { Text(m) }) } }
            val methodInfo = paymentInfo.optJSONObject("methods")?.optJSONObject(paymentMethod)
            if (methodInfo != null) {
                Text("Account: ${methodInfo.optString("account")}\nName: ${methodInfo.optString("name")}", color = Color.White, fontSize = 12.sp)
                val qr = methodInfo.optString("qr_url")
                if (qr.isNotBlank()) AsyncImage(model = "https://eren-shop.cc.cd$qr", contentDescription = "$paymentMethod payment QR", modifier = Modifier.size(150.dp).align(Alignment.CenterHorizontally))
            } else Text("Payment details are loading. Refresh if needed.", color = Muted, fontSize = 11.sp)
            ShopField("Amount (minimum 27,000 Ks)", mmkAmount, { mmkAmount = it }, KeyboardType.Number)
            OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.UploadFile, null); Spacer(Modifier.width(6.dp)); Text(if (selectedUri == null) "Choose payment screenshot" else "Screenshot selected") }
            Button(onClick = { selectedUri?.let { onMmk(paymentMethod, mmkAmount, it, context) } }, enabled = selectedUri != null && !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Bg)) { Text("SUBMIT MMK DEPOSIT") }
        } }
        item { Divider(color = Color(0xFF34415A)); Text("USDT BEP-20 deposit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        item { ShopField("USDT amount (minimum 5)", usdtAmount, { usdtAmount = it }, KeyboardType.Decimal); Button(onClick = { onUsdt(usdtAmount) }, enabled = !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("CREATE USDT REQUEST") } }
        item { Text("Submit TxID", color = Color.White, fontWeight = FontWeight.Bold) }
        item { ShopField("Deposit ID", txDepositId, { txDepositId = it }, KeyboardType.Number); ShopField("Transaction hash (0x…)", txid, { txid = it }); OutlinedButton(onClick = { onSubmitTx(txDepositId, txid) }, enabled = txDepositId.isNotBlank() && txid.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("VERIFY TXID", color = Cyan) } }
        item { Text("Recent deposits", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        items((0 until deposits.length()).mapNotNull { deposits.optJSONObject(it) }) { d -> Surface(color = Panel, shape = RoundedCornerShape(12.dp)) { Column(Modifier.padding(13.dp)) { Row { Text(d.optString("public_id"), color = Color.White, modifier = Modifier.weight(1f)); Text(d.optString("status"), color = Cyan) }; Text("${d.optString("amount")} ${d.optString("currency")} • ${d.optString("method")}", color = Muted, fontSize = 12.sp); if (d.optString("method").contains("USDT")) Text("Deposit ID: ${d.optInt("id")}", color = Purple, fontSize = 11.sp) } } }
        item { Text("Wallet transactions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        items((0 until transactions.length()).mapNotNull { transactions.optJSONObject(it) }) { t -> Surface(color = Panel, shape = RoundedCornerShape(12.dp)) { Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(t.optString("type"), color = Color.White); Text(t.optString("reference"), color = Muted, fontSize = 10.sp) }; Text("${t.optDouble("amount").toLong()} Ks", color = Cyan, fontWeight = FontWeight.Bold) } } }
    }
}

@Composable
private fun ProfileScreen(profile: JSONObject, busy: Boolean, onRefresh: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(Icons.Outlined.AccountCircle, null, tint = Cyan, modifier = Modifier.size(48.dp))
            Text(profile.optString("account_name", profile.optString("username")), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(profile.optString("email"), color = Muted); Text("User ID: ${profile.optString("public_id")}", color = Muted, fontSize = 12.sp)
            Text("Role: ${profile.optString("account_role", "CUSTOMER")}", color = Purple, fontSize = 12.sp)
            Text("Total orders: ${profile.optInt("total_orders")}", color = Muted, fontSize = 12.sp)
        } }
        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Refresh account") }
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF572C43))) { Icon(Icons.Outlined.Logout, null); Spacer(Modifier.width(6.dp)); Text("SIGN OUT") }
    }
}
