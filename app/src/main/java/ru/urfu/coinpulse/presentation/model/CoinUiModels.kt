package ru.urfu.coinpulse.presentation.model

/** Presentation-ready data for the coin logo/fallback avatar. */
data class CoinLogoUiModel(
    val imageUrl: String,
    val contentDescription: String,
    val fallbackText: String,
    val paletteSeed: Int,
)

/** Ready-to-render row for the Markets and Watchlist lists. */
data class CoinRowUiModel(
    val id: String,
    val rankText: String,
    val name: String,
    val logo: CoinLogoUiModel,
    val subtitleText: String,
    val priceText: String,
    val changeText: String,
    val isPositive: Boolean,
    val sparkline: List<Double>,
    val sparklineMin: Double?,
    val sparklineMax: Double?,
    val isFavorite: Boolean = false,
)

data class CoinChartUiModel(
    val points: List<Double> = emptyList(),
    val minValue: Double? = null,
    val maxValue: Double? = null,
    val minPriceText: String = "",
    val maxPriceText: String = "",
    val isPositive: Boolean = true,
)

data class CoinLinkUiModel(
    val label: String,
    val url: String,
)

/** Everything the coin details screen renders, already formatted by the ViewModel. */
data class CoinDetailsUiModel(
    val title: String,
    val topBarSubtitle: String,
    val logo: CoinLogoUiModel,
    val name: String,
    val symbol: String,
    val rankText: String,
    val marketCapCaption: String,
    val priceText: String,
    val changeText: String,
    val changeIsPositive: Boolean,
    val rangePeriodText: String,
    val high24hText: String,
    val chart: CoinChartUiModel,
    val marketCapText: String,
    val fullyDilutedText: String,
    val volume24hText: String,
    val circulatingText: String,
    val athText: String,
    val atlText: String,
    val aboutTitle: String,
    val description: String,
    val links: List<CoinLinkUiModel>,
    val categories: List<String>,
    val genesisDate: String,
    val hashingAlgorithmText: String,
    val totalSupplyText: String,
    val change30dText: String,
    val change1yText: String,
    val lastUpdated: String,
)
