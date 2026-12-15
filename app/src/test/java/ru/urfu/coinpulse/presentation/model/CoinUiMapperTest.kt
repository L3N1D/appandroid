package ru.urfu.coinpulse.presentation.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.urfu.coinpulse.domain.model.ChartRange
import ru.urfu.coinpulse.domain.model.Coin
import ru.urfu.coinpulse.domain.model.CoinDetails

class CoinUiMapperTest {

    @Test
    fun `row ui model contains formatted display strings and chart bounds`() {
        val model = coin().toRowUiModel(isFavorite = true)

        assertEquals("bitcoin", model.id)
        assertEquals("#1", model.rankText)
        assertEquals("Bitcoin", model.name)
        assertEquals("BTC · $2.00T", model.subtitleText)
        assertEquals("$1,234.50", model.priceText)
        assertEquals("+1.25%", model.changeText)
        assertTrue(model.isPositive)
        assertTrue(model.isFavorite)
        assertEquals("Bitcoin logo", model.logo.contentDescription)
        assertEquals("B", model.logo.fallbackText)
        assertEquals(1.0, model.sparklineMin ?: 0.0, 0.0)
        assertEquals(3.0, model.sparklineMax ?: 0.0, 0.0)
    }

    @Test
    fun `row ui model formats negative change with unicode minus`() {
        val model = coin(change24h = -1.25).toRowUiModel()

        assertEquals("−1.25%", model.changeText)
        assertFalse(model.isPositive)
        assertFalse(model.isFavorite)
    }

    @Test
    fun `details ui model formats stats, chart labels and links`() {
        val model = details().toDetailsUiModel(
            range = ChartRange.MONTH,
            chartPoints = listOf(10.0, 20.0, 15.0),
        )

        assertEquals("Bitcoin", model.title)
        assertEquals("BTC · Rank #1", model.topBarSubtitle)
        assertEquals("$2.00T market cap", model.marketCapCaption)
        assertEquals("#1", model.rankText)
        assertEquals("$1,234.50", model.priceText)
        assertEquals("+3.00%", model.changeText)
        assertTrue(model.changeIsPositive)
        assertEquals("past 30D", model.rangePeriodText)
        assertEquals("H $1,300.00", model.high24hText)
        assertEquals(10.0, model.chart.minValue ?: 0.0, 0.0)
        assertEquals(20.0, model.chart.maxValue ?: 0.0, 0.0)
        assertEquals("$10.00", model.chart.minPriceText)
        assertEquals("$20.00", model.chart.maxPriceText)
        assertTrue(model.chart.isPositive)
        assertEquals("$2.00T", model.marketCapText)
        assertEquals("—", model.fullyDilutedText)
        assertEquals("$50.00B", model.volume24hText)
        assertEquals("19.00M BTC", model.circulatingText)
        assertEquals("$69,000.00", model.athText)
        assertEquals("$67.81", model.atlText)
        assertEquals("About Bitcoin", model.aboutTitle)
        assertEquals("Fiat-backed", model.hashingAlgorithmText)
        assertEquals("—", model.totalSupplyText)
        assertEquals("+3.00%", model.change30dText)
        assertEquals("−5.00%", model.change1yText)
        assertEquals(listOf("Website", "GitHub"), model.links.map { it.label })
        assertEquals(listOf("https://bitcoin.org", "https://github.com/bitcoin/bitcoin"), model.links.map { it.url })
        assertEquals(listOf("Layer 1"), model.categories)
    }

    @Test
    fun `details ui model uses selected range for change and clears empty chart labels`() {
        val model = details().toDetailsUiModel(
            range = ChartRange.WEEK,
            chartPoints = emptyList(),
        )

        assertEquals("−2.50%", model.changeText)
        assertFalse(model.changeIsPositive)
        assertEquals("past 7D", model.rangePeriodText)
        assertFalse(model.chart.isPositive)
        assertEquals(null, model.chart.minValue)
        assertEquals(null, model.chart.maxValue)
        assertEquals("", model.chart.minPriceText)
        assertEquals("", model.chart.maxPriceText)
    }

    private fun coin(
        change24h: Double = 1.25,
    ) = Coin(
        id = "bitcoin",
        rank = 1,
        symbol = "BTC",
        name = "Bitcoin",
        imageUrl = "https://example.com/btc.png",
        price = 1234.5,
        change24h = change24h,
        change7d = -2.5,
        marketCap = 2_000_000_000_000L,
        volume24h = 50_000_000_000L,
        high24h = 1300.0,
        low24h = 1200.0,
        circulatingSupply = 19_000_000.0,
        maxSupply = 21_000_000.0,
        ath = 69_000.0,
        atl = 67.81,
        sparkline = listOf(1.0, 3.0, 2.0),
    )

    private fun details() = CoinDetails(
        coin = coin(),
        description = "Bitcoin description",
        homepage = "https://bitcoin.org",
        githubUrl = "https://github.com/bitcoin/bitcoin",
        subredditUrl = null,
        categories = listOf("Layer 1"),
        genesisDate = "2009-01-03",
        hashingAlgorithm = null,
        change30d = 3.0,
        change60d = 4.0,
        change1y = -5.0,
        fullyDilutedValuation = null,
        totalSupply = null,
        lastUpdated = "2026-11-06T12:00:00Z",
    )
}
