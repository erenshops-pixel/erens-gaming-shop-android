package com.erenshop.gaming

class ShopRepository(
    private val api: ShopApi = ApiClient.api
) {
    suspend fun checkPlayerId(
        game: String,
        gameKey: String,
        playerId: String,
        serverId: String = ""
    ): Result<CheckIdResponse> {
        return try {
            val response = api.checkId(
                CheckIdRequest(
                    game = game,
                    game_key = gameKey,
                    player_id = playerId.trim(),
                    server_id = serverId.trim()
                )
            )

            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(
                    Exception(response.message ?: "Check ID failed")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
