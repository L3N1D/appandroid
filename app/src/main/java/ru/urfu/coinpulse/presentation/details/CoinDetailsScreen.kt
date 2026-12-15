package ru.urfu.coinpulse.presentation.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.urfu.coinpulse.domain.model.ChartRange
import ru.urfu.coinpulse.presentation.components.ChangeBadge
import ru.urfu.coinpulse.presentation.components.CoinLogo
import ru.urfu.coinpulse.core.designsystem.components.ErrorState
import ru.urfu.coinpulse.presentation.components.PriceChart
import ru.urfu.coinpulse.core.designsystem.components.SkeletonList
import ru.urfu.coinpulse.presentation.components.changeColor
import ru.urfu.coinpulse.presentation.model.CoinDetailsUiModel
import ru.urfu.coinpulse.presentation.model.CoinLinkUiModel
import ru.urfu.coinpulse.core.designsystem.theme.Divider
import ru.urfu.coinpulse.core.designsystem.theme.Negative
import ru.urfu.coinpulse.core.designsystem.theme.Primary
import ru.urfu.coinpulse.core.designsystem.theme.PrimaryMuted
import ru.urfu.coinpulse.core.designsystem.theme.Surface
import ru.urfu.coinpulse.core.designsystem.theme.SurfaceElevated
import ru.urfu.coinpulse.core.designsystem.theme.SurfaceHighest
import ru.urfu.coinpulse.core.designsystem.theme.TextPrimary
import ru.urfu.coinpulse.core.designsystem.theme.TextSecondary
import ru.urfu.coinpulse.core.designsystem.theme.TextTertiary
import ru.urfu.coinpulse.core.designsystem.theme.Warning

@Composable
fun CoinDetailsRoute(
    onBack: () -> Unit,
    viewModel: CoinDetailsViewModel = viewModel(factory = CoinDetailsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CoinDetailsScreen(
        state = state,
        onBack = onBack,
        onFavoriteClick = viewModel::onFavoriteClick,
        onRangeSelected = viewModel::onRangeSelected,
        onRetryChart = viewModel::retryChart,
        onRetry = { viewModel.loadDetails(forceRefresh = true) },
    )
}

@Composable
fun CoinDetailsScreen(
    state: CoinDetailsUiState,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRangeSelected: (ChartRange) -> Unit,
    onRetryChart: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        DetailsTopBar(
            title = state.details?.title ?: "Coin details",
            subtitle = state.details?.topBarSubtitle,
            isFavorite = state.isFavorite,
            onBack = onBack,
            onFavoriteClick = onFavoriteClick,
        )

        when {
            state.isLoading -> SkeletonList(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                count = 4,
            )

            state.error != null -> ErrorState(
                message = state.error ?: "Could not load the coin",
                onRetry = onRetry,
                modifier = Modifier.weight(1f),
            )

            state.details != null -> DetailsContent(
                details = state.details,
                chartRange = state.chartRange,
                isChartLoading = state.isChartLoading,
                chartError = state.chartError,
                onRangeSelected = onRangeSelected,
                onRetryChart = onRetryChart,
            )
        }
    }
}

@Composable
private fun DetailsTopBar(
    title: String,
    subtitle: String?,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary,
                )
            }
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove from watchlist" else "Add to watchlist",
                tint = if (isFavorite) Warning else TextSecondary,
            )
        }
    }
}

@Composable
private fun DetailsContent(
    details: CoinDetailsUiModel,
    chartRange: ChartRange,
    isChartLoading: Boolean,
    chartError: String?,
    onRangeSelected: (ChartRange) -> Unit,
    onRetryChart: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinLogo(logo = details.logo, size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = details.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = details.symbol,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextTertiary,
                                )
                            }
                            Text(
                                text = details.marketCapCaption,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PrimaryMuted)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = details.rankText,
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = details.priceText,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChangeBadge(
                            text = details.changeText,
                            isPositive = details.changeIsPositive,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = details.rangePeriodText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = details.high24hText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PriceChart(
                            points = details.chart.points,
                            minValue = details.chart.minValue,
                            maxValue = details.chart.maxValue,
                            positive = details.chart.isPositive,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (isChartLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp,
                                color = Primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = details.chart.minPriceText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = details.chart.maxPriceText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary,
                        )
                    }
                    if (chartError != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = chartError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Negative,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRetryChart) {
                                Text(
                                    text = "Retry",
                                    color = Negative,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    RangeSelector(
                        selected = chartRange,
                        onSelect = onRangeSelected,
                    )
                }
            }
        }

        item(key = "stats") {
            MarketStatsCard(details = details)
        }

        item(key = "about") {
            AboutCoinCard(details = details)
        }

        item(key = "links") {
            LinksCard(links = details.links)
        }

        item(key = "categories") {
            CategoriesCard(categories = details.categories)
        }

        item(key = "meta") {
            MetaCard(details = details)
        }

        item(key = "footer") {
            Text(
                text = "Mock data shaped after the public CoinGecko API. Live network calls arrive in the next practice.",
                style = MaterialTheme.typography.labelMedium,
                color = TextTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun RangeSelector(
    selected: ChartRange,
    onSelect: (ChartRange) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceHighest)
            .padding(3.dp),
    ) {
        ChartRange.entries.forEach { range ->
            val active = range == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) PrimaryMuted else Color.Transparent)
                    .clickable { onSelect(range) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = range.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) Primary else TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun MarketStatsCard(
    details: CoinDetailsUiModel,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Market stats",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = details.changeText,
                    style = MaterialTheme.typography.labelLarge,
                    color = changeColor(details.changeIsPositive),
                )
            }
            Spacer(Modifier.height(14.dp))

            ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
                val marketCap = createRef()
                val fdv = createRef()
                val volume = createRef()
                val circulating = createRef()
                val ath = createRef()
                val atl = createRef()
                val middle = createGuidelineFromStart(0.5f)

                val gap = 10.dp
                val rowGap = 12.dp
                val cellHeight = 66.dp

                StatCell(
                    label = "MARKET CAP",
                    value = details.marketCapText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(marketCap) {
                            width = Dimension.fillToConstraints
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(middle, margin = gap / 2)
                        },
                )
                StatCell(
                    label = "FULLY DILUTED",
                    value = details.fullyDilutedText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(fdv) {
                            width = Dimension.fillToConstraints
                            top.linkTo(parent.top)
                            start.linkTo(middle, margin = gap / 2)
                            end.linkTo(parent.end)
                        },
                )
                StatCell(
                    label = "24H VOLUME",
                    value = details.volume24hText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(volume) {
                            width = Dimension.fillToConstraints
                            top.linkTo(marketCap.bottom, margin = rowGap)
                            start.linkTo(parent.start)
                            end.linkTo(middle, margin = gap / 2)
                        },
                )
                StatCell(
                    label = "CIRCULATING",
                    value = details.circulatingText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(circulating) {
                            width = Dimension.fillToConstraints
                            top.linkTo(fdv.bottom, margin = rowGap)
                            start.linkTo(middle, margin = gap / 2)
                            end.linkTo(parent.end)
                        },
                )
                StatCell(
                    label = "ALL-TIME HIGH",
                    value = details.athText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(ath) {
                            width = Dimension.fillToConstraints
                            top.linkTo(volume.bottom, margin = rowGap)
                            start.linkTo(parent.start)
                            end.linkTo(middle, margin = gap / 2)
                        },
                )
                StatCell(
                    label = "ALL-TIME LOW",
                    value = details.atlText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cellHeight)
                        .constrainAs(atl) {
                            width = Dimension.fillToConstraints
                            top.linkTo(circulating.bottom, margin = rowGap)
                            start.linkTo(middle, margin = gap / 2)
                            end.linkTo(parent.end)
                        },
                )
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextTertiary,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AboutCoinCard(details: CoinDetailsUiModel) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = details.aboutTitle,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = details.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = if (expanded) Int.MAX_VALUE else 5,
                overflow = TextOverflow.Ellipsis,
            )
            TextButton(
                onClick = { expanded = !expanded },
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    text = if (expanded) "Show less" else "Read more",
                    color = Primary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinksCard(links: List<CoinLinkUiModel>) {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = "Official links",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                links.forEach { link ->
                    OutlinedButton(
                        onClick = {
                            runCatching { uriHandler.openUri(link.url) }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Divider),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = link.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoriesCard(categories: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { category ->
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = Primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PrimaryMuted)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaCard(details: CoinDetailsUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Divider.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = "Details",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            MetaRow("Genesis date", details.genesisDate)
            MetaDivider()
            MetaRow("Consensus / standard", details.hashingAlgorithmText)
            MetaDivider()
            MetaRow("Total supply", details.totalSupplyText)
            MetaDivider()
            MetaRow("30d change", details.change30dText)
            MetaDivider()
            MetaRow("1y change", details.change1yText)
            MetaDivider()
            MetaRow("Last updated", details.lastUpdated)
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
        )
    }
}

@Composable
private fun MetaDivider() {
    HorizontalDivider(color = Divider.copy(alpha = 0.55f))
}
