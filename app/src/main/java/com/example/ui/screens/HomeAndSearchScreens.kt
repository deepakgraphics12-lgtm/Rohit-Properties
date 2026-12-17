package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppConstants
import com.example.data.model.Property
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.PropertyCard
import com.example.ui.components.RohitLogoMark
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.SoftSurface
import com.example.ui.viewmodel.PropertyFilterState
import com.example.ui.viewmodel.UiState
import com.example.util.IntentActions
import kotlinx.coroutines.delay

private data class PromoBanner(
    val title: String,
    val subtitle: String,
    val badge: String,
    val imageRes: Int,
    val targetAction: String
)

private val HOME_BANNERS = listOf(
    PromoBanner(
        title = "Rohit Property App is Here",
        subtitle = "Verified Flats, Plots & Shops across PCMC & PMC",
        badge = "PCMC & PMC",
        imageRes = R.drawable.img_banner_pcmc,
        targetAction = "search"
    ),
    PromoBanner(
        title = "Society Redevelopment Experts",
        subtitle = "Free Feasibility Proposal • Extra Carpet Area • Corpus Fund",
        badge = "REDEVELOPMENT",
        imageRes = R.drawable.img_prop_modern_villa,
        targetAction = "redevelopment"
    ),
    PromoBanner(
        title = "Plot Joint Venture Partners",
        subtitle = "Share Your Plot • Receive Brand New Flats + Cash",
        badge = "JOINT VENTURE",
        imageRes = R.drawable.img_prop_commercial_plot,
        targetAction = "jv"
    )
)

@Composable
fun HomeScreen(
    propertiesState: UiState<List<Property>>,
    filterState: PropertyFilterState,
    favoriteIds: Set<String>,
    isAdmin: Boolean,
    onSearchBarClick: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleLocation: (String) -> Unit,
    onBudgetChange: (Float) -> Unit,
    onBhkSelect: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenRedevelopment: () -> Unit,
    onOpenJointVenture: () -> Unit,
    onPropertyClick: (Property) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSeedSampleCatalog: () -> Unit
) {
    val context = LocalContext.current
    var showFilterSheet by remember { mutableStateOf(false) }

    if (showFilterSheet) {
        FilterBottomSheet(
            filterState = filterState,
            onToggleLocation = onToggleLocation,
            onBudgetChange = onBudgetChange,
            onBhkSelect = onBhkSelect,
            onClearAll = onClearFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Branded Royal Navy Header + Search Trigger
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(RoyalNavy, RoyalNavyLight))
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RohitLogoMark(compact = true)
                    Surface(
                        color = BurnishedGold,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .clickable { IntentActions.dialNumber(context, AppConstants.ROHIT_PHONE) }
                            .testTag("header_call_rohit")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call Rohit",
                                tint = RoyalNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Call",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalNavy
                            )
                        }
                    }
                }

                // Search bar button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable(onClick = onSearchBarClick)
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BurnishedGold)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = RoyalNavy
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Search Wakad, Hinjewadi, Baner...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showFilterSheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (filterState.activeFilterCount > 0) {
                                        Badge(containerColor = BurnishedGold, contentColor = RoyalNavy) {
                                            Text("${filterState.activeFilterCount}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Open property filters",
                                    tint = RoyalNavy
                                )
                            }
                        }
                    }
                }
            }
        }

        // Promo Banner Carousel
        item {
            HomeBannerCarousel(
                onBannerClick = { action ->
                    when (action) {
                        "redevelopment" -> onOpenRedevelopment()
                        "jv" -> onOpenJointVenture()
                        else -> onSearchBarClick()
                    }
                }
            )
        }

        // Category Buttons Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Explore Categories",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AppConstants.HOME_CATEGORIES) { category ->
                        val selected = filterState.selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = {
                                when (category) {
                                    "Redevelopment" -> onOpenRedevelopment()
                                    "Joint Venture" -> onOpenJointVenture()
                                    else -> onCategorySelected(category)
                                }
                            },
                            label = {
                                Text(
                                    text = category,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PureWhite,
                                labelColor = RoyalNavy,
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = BrightGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BurnishedGold,
                                selectedBorderColor = BurnishedGold
                            ),
                            modifier = Modifier.testTag("category_chip_$category")
                        )
                    }
                }
            }
        }

        // Section Header + Filter Trigger
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (filterState.selectedCategory == "All") "Featured & Verified Properties" else "${filterState.selectedCategory} Properties",
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalNavy
                    )
                    if (filterState.activeFilterCount > 0) {
                        Text(
                            text = "${filterState.activeFilterCount} filter(s) active",
                            style = MaterialTheme.typography.bodySmall,
                            color = BurnishedGold
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showFilterSheet = true },
                    border = BorderStroke(1.dp, BurnishedGold),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = null,
                        tint = RoyalNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Filter", color = RoyalNavy)
                }
            }
        }

        // Property List States
        when (propertiesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BurnishedGold)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Unable to load properties", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                            Text(propertiesState.message, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        }
                    }
                }
            }
            is UiState.Success -> {
                val list = propertiesState.data
                if (list.isEmpty()) {
                    item {
                        EmptyPropertiesCard(
                            hasActiveFilters = filterState.activeFilterCount > 0 || filterState.selectedCategory != "All",
                            isAdmin = isAdmin,
                            onClearFilters = onClearFilters,
                            onSeedSamples = onSeedSampleCatalog
                        )
                    }
                } else {
                    items(list, key = { it.id }) { property ->
                        PropertyCard(
                            property = property,
                            isFavorite = property.id in favoriteIds,
                            onClick = { onPropertyClick(property) },
                            onToggleFavorite = { onToggleFavorite(property.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBannerCarousel(
    onBannerClick: (String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { HOME_BANNERS.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % HOME_BANNERS.size
            pagerState.animateScrollToPage(next)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = HOME_BANNERS[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clickable { onBannerClick(banner.targetAction) },
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.5.dp, BurnishedGold)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = banner.imageRes),
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        RoyalNavy.copy(alpha = 0.92f),
                                        RoyalNavy.copy(alpha = 0.68f),
                                        RoyalNavy.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = BurnishedGold,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = banner.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = BrightGold
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite
                        )
                    }
                }
            }
        }

        // Indicator dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(HOME_BANNERS.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) BurnishedGold else SlateMuted.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    propertiesState: UiState<List<Property>>,
    filterState: PropertyFilterState,
    favoriteIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleLocation: (String) -> Unit,
    onBudgetChange: (Float) -> Unit,
    onBhkSelect: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onPropertyClick: (Property) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    if (showFilterSheet) {
        FilterBottomSheet(
            filterState = filterState,
            onToggleLocation = onToggleLocation,
            onBudgetChange = onBudgetChange,
            onBhkSelect = onBhkSelect,
            onClearAll = onClearFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Search PCMC & PMC",
                style = MaterialTheme.typography.headlineSmall,
                color = BrightGold
            )
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Search Wakad, Hinjewadi, Baner, RERA...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalNavy) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (filterState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = RoyalNavy)
                            }
                        }
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(Icons.Filled.Tune, contentDescription = "Filters", tint = BurnishedGold)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = BurnishedGold,
                    unfocusedBorderColor = BurnishedGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Buy", "Rent", "Plot", "Shop")) { cat ->
                    val selected = filterState.selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onCategorySelected(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = RoyalNavyLight,
                            labelColor = PureWhite,
                            selectedContainerColor = BurnishedGold,
                            selectedLabelColor = RoyalNavy
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (filterState.activeFilterCount > 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filterState.activeFilterCount} active filter(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalNavy
                        )
                        TextButton(onClick = onClearFilters) {
                            Text("Clear All", color = BurnishedGold)
                        }
                    }
                }
            }

            when (propertiesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BurnishedGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(propertiesState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    val items = propertiesState.data
                    item {
                        Text(
                            text = "${items.size} matching properties",
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateMuted
                        )
                    }
                    if (items.isEmpty()) {
                        item {
                            EmptyPropertiesCard(
                                hasActiveFilters = true,
                                isAdmin = false,
                                onClearFilters = onClearFilters,
                                onSeedSamples = {}
                            )
                        }
                    } else {
                        items(items, key = { it.id }) { property ->
                            PropertyCard(
                                property = property,
                                isFavorite = property.id in favoriteIds,
                                onClick = { onPropertyClick(property) },
                                onToggleFavorite = { onToggleFavorite(property.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPropertiesCard(
    hasActiveFilters: Boolean,
    isAdmin: Boolean,
    onClearFilters: () -> Unit,
    onSeedSamples: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BurnishedGold)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = SoftGoldTint,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Apartment,
                        contentDescription = null,
                        tint = RoyalNavy,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = if (hasActiveFilters) "No Matching Properties Found" else "No Listings Published Yet",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalNavy
            )
            Text(
                text = if (hasActiveFilters) {
                    "Try clearing your location, BHK, or budget filters to view all available PCMC & PMC homes."
                } else {
                    "Properties added by Rohit Property Admin appear here in real time."
                },
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
            if (hasActiveFilters) {
                Button(
                    onClick = onClearFilters,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy, contentColor = BrightGold)
                ) {
                    Text("Reset Filters")
                }
            } else if (isAdmin) {
                Button(
                    onClick = onSeedSamples,
                    colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy)
                ) {
                    Text("Load Sample PCMC & PMC Catalog")
                }
            }
        }
    }
}
