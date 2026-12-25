
package com.erenshop.gaming

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val ShopBackground = Color(0xFF080D1B)
private val ShopCard = Color(0xFF121B30)
private val ShopCyan = Color(0xFF16D9F5)
private val ShopPurple = Color(0xFF8857FF)

private data class HomeGame(
    val name: String,
    val subtitle: String,
    val imageUrl: String
)

@Composable
fun HomeScreen(
    onCheckIdClick: () -> Unit = {}
) {
    val games = listOf(
        HomeGame(
            "Mobile Legends",
            "Diamonds & Weekly Pass",
            "https://indexgame.in.th/storage/images/game/1760692107_68f2078ba2034.webp"
        ),
        HomeGame(
            "PUBG Mobile",
            "UC & Game Packages",
            "https://syimg.3dmgame.com/uploadimg/ico/2025/0515/1747294853476299.png"
        ),
        HomeGame(
            "Magic Chess Go Go",
            "Diamonds & Pass",
            "https://static.skyshop.market/uploads/691cad284decb_71aa28af005c558a.webp"
        ),
        HomeGame(
            "Blood Strike",
            "Gold & Packages",
            "https://cdn.ditusi.co.id/uploads/games/AGO5YSNNIBUH72VW3D2B6TY4XY.webp"
        ),
        HomeGame(
            "Arena Breakout",
            "Bonds & Packages",
            "https://static-sg-eo.winudf.com/pics/910bf6d6_PKgDay_SKmy.webp"
        ),
        HomeGame(
            "Delta Force",
            "Game Top-ups",
            "https://danukayastore.com/static/uploads/games/delta-force_icon_1784610034_delta-force-button-replacement-1724855313566.jpg"
        ),
        HomeGame(
            "Heartopia",
            "Game Packages",
            "https://cdn.mobygames.com/covers/26638220-heartopia-iphone-front-cover.png"
        ),
        HomeGame(
            "Racing Master",
            "Game Top-ups",
            "https://img.utdstc.com/icon/6a4/f4e/6a4f4e213538a2e53447c9d9c443cf1ca2439e8e050c8a83cbb51fba5b50628e%3A600"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShopBackground)
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "EREN'S SHOP",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "PREMIUM GAMING STORE",
                    color = ShopCyan,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ShopCard
            ) {
                Icon(
                    Icons.Outlined.Gamepad,
                    contentDescription = "Gaming",
                    tint = ShopCyan,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = ShopCard
            )
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "WELCOME TO EREN'S SHOP",
                    color = ShopCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Level Up Your Gaming Experience",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Fast, secure and convenient game top-ups.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onCheckIdClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShopCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CHECK PLAYER ID")
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Outlined.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "POPULAR GAMES",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(games) { game ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCheckIdClick),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ShopCard
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp)
                    ) {
                        AsyncImage(
                            model = game.imageUrl,
                            contentDescription = game.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            ShopPurple,
                                            ShopCyan
                                        )
                                    )
                                ),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            game.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            game.subtitle,
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
