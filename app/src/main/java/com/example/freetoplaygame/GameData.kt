package com.example.freetoplaygame

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Game(
    val id: Int,
    val title: String,
    val thumbnail: String,
    @SerializedName("short_description") val shortDescription: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    @SerializedName("release_date") val releaseDate: String
)

data class GameDetail(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val description: String,
    @SerializedName("short_description") val shortDescription: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    @SerializedName("release_date") val releaseDate: String,
    @SerializedName("minimum_system_requirements") val minimumSystemRequirements: MinimumSystemRequirements?,
    val screenshots: List<Screenshot>
)

data class MinimumSystemRequirements(
    val os: String?,
    val processor: String?,
    val memory: String?,
    val graphics: String?,
    val storage: String?
)

data class Screenshot(
    val id: Int,
    val image: String
)

interface GameApi {
    @GET("games")
    suspend fun getGames(): List<Game>

    @GET("game")
    suspend fun getGame(@Query("id") id: Int): GameDetail
}

object RetrofitClient {
    val api: GameApi = Retrofit.Builder()
        .baseUrl("https://www.freetogame.com/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GameApi::class.java)
}

class GamesListViewModel : ViewModel() {
    var games by mutableStateOf<List<Game>>(emptyList())
    var isLoading by mutableStateOf(true)
    var errorMessage by mutableStateOf<String?>(null)

    init {
        loadGames()
    }

    fun loadGames() {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            try {
                games = RetrofitClient.api.getGames()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Something went wrong"
            }
            isLoading = false
        }
    }
}

class GameDetailViewModel : ViewModel() {
    var game by mutableStateOf<GameDetail?>(null)
    var isLoading by mutableStateOf(true)
    var errorMessage by mutableStateOf<String?>(null)

    fun load(gameId: Int) {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            try {
                game = RetrofitClient.api.getGame(gameId)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Something went wrong"
            }
            isLoading = false
        }
    }
}
