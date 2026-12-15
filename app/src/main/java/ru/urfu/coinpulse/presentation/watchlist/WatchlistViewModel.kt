package ru.urfu.coinpulse.presentation.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.coinpulse.CoinPulseApplication
import ru.urfu.coinpulse.core.designsystem.format.asCompactCurrency
import ru.urfu.coinpulse.domain.model.Coin
import ru.urfu.coinpulse.domain.usecase.ObserveFavoritesUseCase
import ru.urfu.coinpulse.domain.usecase.ToggleFavoriteUseCase
import ru.urfu.coinpulse.presentation.model.CoinRowUiModel
import ru.urfu.coinpulse.presentation.model.toRowUiModel

data class WatchlistUiState(
    val coinRows: List<CoinRowUiModel> = emptyList(),
    val totalMarketCapText: String = "",
    val trackedCountText: String = "",
    val isLoading: Boolean = true,
)

class WatchlistViewModel(
    private val observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchlistUiState())
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    private var favoriteCoins: List<Coin> = emptyList()

    init {
        viewModelScope.launch {
            observeFavorites().collect { favorites ->
                favoriteCoins = favorites
                _uiState.value = WatchlistUiState(
                    coinRows = favorites.map { coin ->
                        coin.toRowUiModel(isFavorite = true)
                    },
                    totalMarketCapText = favorites
                        .sumOf { coin -> coin.marketCap }
                        .asCompactCurrency(),
                    trackedCountText = "${favorites.size} ${if (favorites.size == 1) "asset" else "assets"}",
                    isLoading = false,
                )
            }
        }
    }

    fun onRemoveFavorite(coinId: String) {
        val coin = favoriteCoins.firstOrNull { it.id == coinId } ?: return
        viewModelScope.launch { toggleFavorite(coin) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as CoinPulseApplication
                WatchlistViewModel(
                    observeFavorites = application.container.observeFavorites,
                    toggleFavorite = application.container.toggleFavorite,
                )
            }
        }
    }
}
