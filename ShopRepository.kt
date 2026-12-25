
package com.erenshop.gaming

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

data class ShopGame(
    val key: String,
    val name: String
)

data class ShopProduct(
    val code: String,
    val name: String,
    val price: Double,
    val stock: Int?,
    val imageUrl: String?,
    val kind: String,
    val unit: String?,
    val minQty: Int?,
    val maxQty: Int?,
    val minAmountUsd: Double?,
    val maxAmountUsd: Double?,
    val requiredFields: JSONArray,
    val vipDiscount: Double,
    val vipTier: String
)

data class ShopResponse(
    val success: Boolean,
    val message: String,
    val data: JSONObject? = null
)

object ShopRepository {

    private const val BASE_URL = "https://eren-shop.cc.cd/"

    private fun parse(result: ApiResult): ShopResponse {
        return try {
            val json = JSONObject(result.body)
            ShopResponse(
                success = result.success && json.optBoolean("success", true),
                message = json.optString(
                    "message",
                    if (result.success) "Success" else "Request failed."
                ),
                data = json
            )
        } catch (_: Exception) {
            ShopResponse(
                success = false,
                message = result.body.ifBlank {
                    "Unable to read server response."
                }
            )
        }
    }

    suspend fun getGames(context: Context): ShopResponse {
        return parse(
            ApiClient.request(
                context,
                "GET",
                "/api/catalog/games"
            )
        )
    }

    suspend fun getProducts(
        context: Context,
        gameKey: String
    ): ShopResponse {
        val encoded = URLEncoder.encode(gameKey, "UTF-8")

        return parse(
            ApiClient.request(
                context,
                "GET",
                "/api/catalog/products?game=$encoded"
            )
        )
    }

    fun readGames(response: ShopResponse): List<ShopGame> {
        val array = response.data?.optJSONArray("games")
            ?: return emptyList()

        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(
                    ShopGame(
                        key = item.optString("key"),
                        name = item.optString("name")
                    )
                )
            }
        }
    }

    fun readProducts(response: ShopResponse): List<ShopProduct> {
        val array = response.data?.optJSONArray("products")
            ?: return emptyList()

        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue

                val image = item.optString("image_url")
                    .takeIf { it.isNotBlank() && it != "null" }

                add(
                    ShopProduct(
                        code = item.optString("code"),
                        name = item.optString("name"),
                        price = item.optDouble("price", 0.0),
                        stock = if (item.isNull("stock")) null
                            else item.optInt("stock"),
                        imageUrl = image?.let {
                            if (it.startsWith("http")) it
                            else BASE_URL.trimEnd('/') + "/" + it.trimStart('/')
                        },
                        kind = item.optString("kind", "fixed"),
                        unit = item.optString("unit")
                            .takeIf { it.isNotBlank() && it != "null" },
                        minQty = if (item.isNull("min_qty")) null
                            else item.optInt("min_qty"),
                        maxQty = if (item.isNull("max_qty")) null
                            else item.optInt("max_qty"),
                        minAmountUsd = if (item.isNull("min_amount_usd")) null
                            else item.optDouble("min_amount_usd"),
                        maxAmountUsd = if (item.isNull("max_amount_usd")) null
                            else item.optDouble("max_amount_usd"),
                        requiredFields = item.optJSONArray("required_fields")
                            ?: JSONArray(),
                        vipDiscount = item.optDouble(
                            "vip_discount_percent", 0.0
                        ),
                        vipTier = item.optString("vip_tier", "Member")
                    )
                )
            }
        }
    }

    suspend fun quote(
        context: Context,
        gameKey: String,
        productCode: String,
        quantity: Int? = null,
        amountUsd: String? = null
    ): ShopResponse {
        val body = JSONObject().apply {
            put("game_key", gameKey)
            put("product_code", productCode)

            quantity?.let { put("quantity", it) }
            amountUsd?.let { put("amount_usd", it) }
        }

        return parse(
            ApiClient.request(
                context,
                "POST",
                "/api/catalog/quote",
                body
            )
        )
    }

    suspend fun placeOrder(
        context: Context,
        gameKey: String,
        productCode: String,
        playerId: String = "",
        serverId: String = "",
        username: String = "",
        quantity: Int? = null,
        amountUsd: String? = null,
        walletCurrency: String = "MMK",
        inputs: List<String> = emptyList(),
        fulfillmentData: JSONObject? = null,
        promoCode: String = ""
    ): ShopResponse {
        val body = JSONObject().apply {
            put("game_key", gameKey)
            put("product_code", productCode)
            put("player_id", playerId)
            put("server_id", serverId)
            put("username", username)
            put("wallet_currency", walletCurrency)
            put("inputs", JSONArray(inputs))

            quantity?.let { put("quantity", it) }
            amountUsd?.let { put("amount_usd", it) }

            fulfillmentData?.let {
                put("fulfillment_data", it)
            }

            if (promoCode.isNotBlank()) {
                put("promo_code", promoCode.trim())
            }
        }

        return parse(
            ApiClient.request(
                context,
                "POST",
                "/api/order",
                body
            )
        )
    }

    suspend fun checkPlayerId(
        context: Context,
        gameKey: String,
        gameName: String,
        playerId: String,
        zoneId: String = ""
    ): ShopResponse {
        val body = JSONObject().apply {
            put("game", gameName)
            put("game_key", gameKey)
            put("player_id", playerId.trim())
            put("server_id", zoneId.trim())
        }
        return parse(ApiClient.request(context, "POST", "/api/check-id", body))
    }

    suspend fun getAccount(context: Context): ShopResponse {
        return parse(
            ApiClient.request(
                context,
                "GET",
                "/api/me"
            )
        )
    }

    suspend fun deleteAccount(
        context: Context,
        password: String
    ): ShopResponse {
        val body = JSONObject().apply {
            put("password", password)
            put("confirm", "DELETE")
        }

        return parse(
            ApiClient.request(
                context,
                "POST",
                "/api/account/delete",
                body
            )
        )
    }

    fun accountProfile(response: ShopResponse): JSONObject? {
        return response.data?.optJSONObject("profile")
    }

    fun accountOrders(response: ShopResponse): JSONArray {
        return response.data?.optJSONArray("orders")
            ?: JSONArray()
    }

    fun accountDeposits(response: ShopResponse): JSONArray {
        return response.data?.optJSONArray("deposits")
            ?: JSONArray()
    }

    fun accountTransactions(response: ShopResponse): JSONArray {
        return response.data?.optJSONArray("transactions")
            ?: JSONArray()
    }

    fun accountUsdtTransactions(response: ShopResponse): JSONArray {
        return response.data?.optJSONArray("usdt_transactions")
            ?: JSONArray()
    }
}
