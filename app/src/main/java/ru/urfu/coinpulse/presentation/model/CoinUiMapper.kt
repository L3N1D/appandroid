package ru.urfu.coinpulse.presentation.model

import ru.urfu.coinpulse.core.designsystem.format.asCompactCurrency
import ru.urfu.coinpulse.core.designsystem.format.asCompactNumber
import ru.urfu.coinpulse.core.designsystem.format.asPercent
import ru.urfu.coinpulse.core.designsystem.format.asPrice
import ru.urfu.coinpulse.core.designsystem.format.initials
import ru.urfu.coinpulse.domain.model.ChartRange
import ru.urfu.coinpulse.domain.model.Coin
import ru.urfu.coinpulse.domain.model.CoinDetails

fun Coin.toRowUiModel(isFavorite: Boolean = false): CoinRowUiModel = CoinRowUiModel(
    id = id,
    rankText = "#$rank",
    name = name,
    logo = toLogoUiModel(),
    subtitleText = "$symbol · ${marketCap.asCompactCurrency()}",
    priceText = price.asPrice(),
    changeText = change24h.asPercent(),
    isPositive = isPositive24h,
    sparkline = sparkline,
    sparklineMin = sparkline.minOrNull(),
    sparklineMax = sparkline.maxOrNull(),
    isFavorite = isFavorite,
)

fun CoinDetails.toDetailsUiModel(
    range: ChartRange,
    chartPoints: List<Double>,
): CoinDetailsUiModel {
    val rangeChange = when (range) {
        ChartRange.DAY -> coin.change24h
        ChartRange.WEEK -> coin.change7d
        ChartRange.MONTH -> change30d
        ChartRange.YEAR -> change1y
    }
    val links = buildList {
        add(CoinLinkUiModel("Website", homepage))
        githubUrl?.let { add(CoinLinkUiModel("GitHub", it)) }
        subredditUrl?.let { add(CoinLinkUiModel("Reddit", it)) }
    }
    val chartMin = chartPoints.minOrNull()
    val chartMax = chartPoints.maxOrNull()
    return CoinDetailsUiModel(
        title = coin.name,
        topBarSubtitle = "${coin.symbol} · Rank #${coin.rank}",
        logo = coin.toLogoUiModel(),
        name = coin.name,
        symbol = coin.symbol,
        rankText = "#${coin.rank}",
        marketCapCaption = "${coin.marketCap.asCompactCurrency()} market cap",
        priceText = coin.price.asPrice(),
        changeText = rangeChange.asPercent(),
        changeIsPositive = rangeChange >= 0,
        rangePeriodText = "past ${range.label}",
        high24hText = "H ${coin.high24h.asPrice()}",
        chart = CoinChartUiModel(
            points = chartPoints,
            minValue = chartMin,
            maxValue = chartMax,
            minPriceText = chartMin?.asPrice().orEmpty(),
            maxPriceText = chartMax?.asPrice().orEmpty(),
            isPositive = rangeChange >= 0,
        ),
        marketCapText = coin.marketCap.asCompactCurrency(),
        fullyDilutedText = fullyDilutedValuation?.asCompactCurrency() ?: "—",
        volume24hText = coin.volume24h.asCompactCurrency(),
        circulatingText = "${coin.circulatingSupply.asCompactNumber()} ${coin.symbol}",
        athText = coin.ath.asPrice(),
        atlText = coin.atl.asPrice(),
        aboutTitle = "About ${coin.name}",
        description = description,
        links = links,
        categories = categories,
        genesisDate = genesisDate,
        hashingAlgorithmText = hashingAlgorithm ?: "Fiat-backed",
        totalSupplyText = totalSupply?.let { "${it.asCompactNumber()} ${coin.symbol}" } ?: "—",
        change30dText = change30d.asPercent(),
        change1yText = change1y.asPercent(),
        lastUpdated = lastUpdated,
    )
}

private fun Coin.toLogoUiModel(): CoinLogoUiModel = CoinLogoUiModel(
    imageUrl = imageUrl,
    contentDescription = "$name logo",
    fallbackText = name.initials(),
    paletteSeed = id.hashCode() and Int.MAX_VALUE,
)
