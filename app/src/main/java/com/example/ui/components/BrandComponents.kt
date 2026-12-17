package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.KingBed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppConstants
import com.example.data.model.Property
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.PropertyFilterState
import com.example.util.ImageCompressor
import com.example.util.IntentActions

@Composable
fun RohitLogoMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.rohit_icon_fg),
            contentDescription = "Rohit Property Golden R Logo",
            modifier = Modifier
                .size(if (compact) 40.dp else 56.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, BurnishedGold, RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "ROHIT PROPERTY",
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                color = BrightGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "PCMC & PMC",
                style = MaterialTheme.typography.labelMedium,
                color = BurnishedGold,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun SplashOverlay(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RoyalNavy, RoyalNavyLight, RoyalNavy)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.rohit_icon_fg),
                    contentDescription = "Rohit Property Emblem",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.dp, BurnishedGold, RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "ROHIT PROPERTY",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "PCMC & PMC REAL ESTATE",
                    style = MaterialTheme.typography.labelLarge,
                    color = BurnishedGold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(3.dp)
                        .background(BurnishedGold, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun PropertyImage(
    imageRef: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val model = remember(imageRef) { ImageCompressor.resolveCoilModel(imageRef) }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = painterResource(id = R.drawable.img_prop_luxury_flat),
        error = painterResource(id = R.drawable.img_prop_luxury_flat),
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun PropertyCard(
    property: Property,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("property_card_${property.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BurnishedGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                PropertyImage(
                    imageRef = property.images.firstOrNull().orEmpty(),
                    contentDescription = property.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    RoyalNavy.copy(alpha = 0.28f),
                                    RoyalNavy.copy(alpha = 0.0f),
                                    RoyalNavy.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // Top-left category & featured tags
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = RoyalNavy,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BurnishedGold)
                    ) {
                        Text(
                            text = property.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (property.featured) {
                        Surface(
                            color = BurnishedGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "FEATURED",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Top-right favorite heart (48.dp touch target)
                Surface(
                    color = PureWhite.copy(alpha = 0.92f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_button_${property.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favorites" else "Save property",
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else RoyalNavy,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Bottom-left verified badge
                if (property.verified) {
                    Surface(
                        color = RoyalNavy.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Property",
                                tint = BrightGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Rohit Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrightGold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = property.priceDisplay,
                        style = MaterialTheme.typography.titleLarge,
                        color = BurnishedGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (property.reraNumber.isNotBlank()) {
                        Surface(
                            color = SoftGoldTint,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = property.reraNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Text(
                    text = property.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = BurnishedGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${property.location}, Pune",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmIvory, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (property.bhk > 0) {
                        SpecPill(Icons.Outlined.KingBed, "${property.bhk} BHK")
                    } else {
                        SpecPill(Icons.Filled.Apartment, property.type)
                    }
                    SpecPill(Icons.Filled.SquareFoot, "${property.carpetAreaSqFt} sq.ft")
                    SpecPill(Icons.Filled.Apartment, property.furnished)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { IntentActions.dialNumber(context, AppConstants.ROHIT_PHONE) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = RoyalNavy
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("card_call_button_${property.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = {
                            IntentActions.openWhatsApp(
                                context,
                                "Hi Rohit, I am interested in ${property.title} (${property.priceDisplay}) in ${property.location}."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("card_whatsapp_button_${property.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = { IntentActions.shareProperty(context, property) },
                        border = BorderStroke(1.dp, BurnishedGold),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("card_share_button_${property.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share property",
                            tint = RoyalNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoyalNavy,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = RoyalNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    filterState: PropertyFilterState,
    onToggleLocation: (String) -> Unit,
    onBudgetChange: (Float) -> Unit,
    onBhkSelect: (Int?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter PCMC & PMC Properties",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy
                )
                TextButton(onClick = onClearAll) {
                    Text("Reset", color = BurnishedGold)
                }
            }

            // BHK Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Configuration (BHK)",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val bhkOptions = listOf(null to "Any", 1 to "1 BHK", 2 to "2 BHK", 3 to "3+ BHK")
                    bhkOptions.forEach { (value, label) ->
                        val selected = filterState.selectedBhk == value
                        FilterChip(
                            selected = selected,
                            onClick = { onBhkSelect(value) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                }
            }

            // Budget Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val budgetLabel = if (filterState.maxBudgetLakhs >= 250f) {
                    "Any Budget (₹20L – ₹2.5Cr+)"
                } else if (filterState.maxBudgetLakhs >= 100f) {
                    "Up to ₹${String.format("%.2f", filterState.maxBudgetLakhs / 100f)} Cr"
                } else {
                    "Up to ₹${filterState.maxBudgetLakhs.toInt()} Lakhs"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Max Budget", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                    Text(budgetLabel, style = MaterialTheme.typography.titleSmall, color = BurnishedGold)
                }
                Slider(
                    value = filterState.maxBudgetLakhs,
                    onValueChange = onBudgetChange,
                    valueRange = 20f..250f,
                    colors = SliderDefaults.colors(
                        thumbColor = BurnishedGold,
                        activeTrackColor = RoyalNavy,
                        inactiveTrackColor = SoftGoldTint
                    )
                )
            }

            // Locations FlowRow
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PCMC & PMC Locations",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalNavy
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppConstants.PCMC_PMC_LOCATIONS.forEach { loc ->
                        val selected = loc in filterState.selectedLocations
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleLocation(loc) },
                            label = { Text(loc) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalNavy,
                    contentColor = BrightGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Show Matching Properties", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
