
package com.erenshop.gaming

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080D18)
private val SurfaceDark = Color(0xFF111A2B)
private val NeonCyan = Color(0xFF00E5FF)
private val NeonPurple = Color(0xFFAA65FF)
private val SoftWhite = Color(0xFFEAF5FF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var authState by remember {
                mutableStateOf<Boolean?>(null)
            }

            LaunchedEffect(Unit) {
                val result = AuthRepository.getProfile(
                    this@MainActivity
                )

                authState = result.success
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = SurfaceDark,
                    primary = NeonCyan,
                    secondary = NeonPurple
                )
            ) {
                when (authState) {

                    null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = NeonCyan
                            )
                        }
                    }

                    true -> {
                        ShopApp()
                    }

                    false -> {
                        AuthScreen(
                            onAuthenticated = {
                                authState = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopApp() {

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf(
        "Home",
        "Catalog",
        "History",
        "Wallet",
        "Profile"
    )

    val icons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.GridView,
        Icons.Outlined.ReceiptLong,
        Icons.Outlined.AccountBalanceWallet,
        Icons.Outlined.Person
    )

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = SoftWhite
            ) {
                tabs.forEachIndexed { index, label ->

                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        icon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                label,
                                fontSize = 10.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            indicatorColor = Color(0xFF193344),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { padding ->

        when (selectedTab) {

            0 -> HomeScreen(
                Modifier.padding(padding)
            )

            else -> ComingSoonScreen(
                tabs[selectedTab],
                Modifier.padding(padding)
            )
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                IconButton(onClick = {}) {
                    Icon(
                        Icons.Outlined.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = SoftWhite
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF123B52),
                                Color(0xFF30204F)
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "WELCOME TO",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Eren's Gaming Shop",
                        color = SoftWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Game Top-up • Digital Products • Gift Cards",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Text(
                "EXPLORE STORE",
                color = SoftWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            StoreCategory(
                title = "GAME TOP-UP",
                subtitle = "Top up your favorite games",
                icon = Icons.Outlined.SportsEsports,
                accent = NeonCyan
            )
        }

        item {
            StoreCategory(
                title = "DIGITAL STORE",
                subtitle = "Premium apps and digital services",
                icon = Icons.Outlined.Storefront,
                accent = NeonPurple
            )
        }

        item {
            StoreCategory(
                title = "GIFT CARD",
                subtitle = "Digital gift cards and vouchers",
                icon = Icons.Outlined.CardGiftcard,
                accent = Color(0xFFFFC857)
            )
        }

        item {
            Text(
                "POPULAR GAMES",
                color = SoftWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Live catalog images and products will be connected to the shop backend.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun StoreCategory(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                SurfaceDark,
                RoundedCornerShape(14.dp)
            )
            .clickable { }
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(32.dp)
        )

        Spacer(
            Modifier.width(15.dp)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                title,
                color = SoftWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Text(
                subtitle,
                color = Color.Gray,
                fontSize = 11.sp
            )
        }

        Icon(
            Icons.Outlined.ArrowForwardIos,
            contentDescription = "Open",
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun ComingSoonScreen(
    title: String,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                Icons.Outlined.Construction,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(42.dp)
            )

            Spacer(
                Modifier.height(12.dp)
            )

            Text(
                title,
                color = SoftWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Coming soon",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}
