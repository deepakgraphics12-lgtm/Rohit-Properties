package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConstants
import com.example.data.model.Lead
import com.example.data.model.Property
import com.example.data.model.calculateMonthlyEmi
import com.example.data.model.calculatePriceBreakup
import com.example.data.model.formatIndianCurrency
import com.example.ui.components.PropertyCard
import com.example.ui.components.PropertyImage
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.util.IntentActions
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    property: Property,
    similarProperties: List<Property>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectProperty: (Property) -> Unit,
    onSubmitBuyLead: (Lead) -> Unit
) {
    val context = LocalContext.current
    val isFavorite = property.id in favoriteIds
    val images = property.images.ifEmpty { listOf("drawable:img_prop_luxury_flat") }
    val pagerState = rememberPagerState(pageCount = { images.size })

    val breakup = remember(property.priceInLakhs, property.category) {
        calculatePriceBreakup(property.priceInLakhs, property.category)
    }

    val initialLoanLakhs = remember(property.priceInLakhs, property.category) {
        if (property.category == "Rent") 25f
        else (property.priceInLakhs * 0.80).toFloat().coerceIn(10f, 200f)
    }
    var loanAmountLakhs by remember(property.id) { mutableFloatStateOf(initialLoanLakhs) }
    var interestRate by remember(property.id) { mutableFloatStateOf(8.5f) }
    var tenureYears by remember(property.id) { mutableIntStateOf(20) }
    val emiResult = remember(loanAmountLakhs, interestRate, tenureYears) {
        calculateMonthlyEmi(loanAmountLakhs * 100_000.0, interestRate.toDouble(), tenureYears)
    }

    var showEnquiryDialog by remember { mutableStateOf(false) }

    if (showEnquiryDialog) {
        QuickBuyLeadDialog(
            property = property,
            onDismiss = { showEnquiryDialog = false },
            onSubmit = { lead ->
                onSubmitBuyLead(lead)
                showEnquiryDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = property.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = BrightGold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleFavorite(property.id) }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Save property",
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else BrightGold
                        )
                    }
                    IconButton(onClick = { IntentActions.shareProperty(context, property) }) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share property",
                            tint = PureWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalNavy)
            )
        },
        bottomBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, BurnishedGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { IntentActions.dialNumber(context, AppConstants.ROHIT_PHONE) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = RoyalNavy
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.55f)
                            .height(52.dp)
                            .testTag("detail_call_rohit_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CALL ${AppConstants.ROHIT_PHONE}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            IntentActions.openWhatsApp(
                                context,
                                "Hi Rohit, I want details & site visit for ${property.title} (${property.priceDisplay}) in ${property.location}."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = PureWhite
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(52.dp)
                            .testTag("detail_whatsapp_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftSurface)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Swipeable Photo Gallery
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        PropertyImage(
                            imageRef = images[page],
                            contentDescription = "${property.title} photo ${page + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        color = RoyalNavy.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${images.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Primary Price, Title & RERA Header
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BurnishedGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = property.priceDisplay,
                                style = MaterialTheme.typography.headlineMedium,
                                color = BurnishedGold,
                                fontWeight = FontWeight.Bold
                            )
                            if (property.verified) {
                                Surface(
                                    color = RoyalNavy,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = BrightGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Verified", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                                    }
                                }
                            }
                        }

                        Text(
                            text = property.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = RoyalNavy
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${property.location}, Pune (PCMC / PMC)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                        }

                        if (property.reraNumber.isNotBlank()) {
                            Surface(
                                color = SoftGoldTint,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "MahaRERA / Reg: ${property.reraNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (property.description.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = property.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalNavy
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { IntentActions.openMapLocation(context, property.location) },
                                border = BorderStroke(1.dp, BurnishedGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("detail_map_button")
                            ) {
                                Icon(Icons.Filled.Map, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("View on Map", color = RoyalNavy)
                            }
                            OutlinedButton(
                                onClick = { showEnquiryDialog = true },
                                border = BorderStroke(1.dp, RoyalNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("detail_callback_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.PhoneCallback, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Book Visit", color = RoyalNavy)
                            }
                        }
                    }
                }
            }

            // Key Specifications Grid
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BurnishedGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Property Specifications", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSpecBox(
                                Icons.Filled.Apartment,
                                "Config",
                                if (property.bhk > 0) "${property.bhk} BHK ${property.type}" else property.type,
                                Modifier.weight(1f)
                            )
                            DetailSpecBox(
                                Icons.Filled.SquareFoot,
                                "Carpet Area",
                                "${property.carpetAreaSqFt} sq.ft",
                                Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSpecBox(Icons.Filled.Stairs, "Floor", property.floor, Modifier.weight(1f))
                            DetailSpecBox(Icons.Filled.CompassCalibration, "Facing", property.facing, Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailSpecBox(Icons.Filled.Chair, "Furnished", property.furnished, Modifier.weight(1f))
                            DetailSpecBox(Icons.Filled.DirectionsCar, "Parking", property.parking, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Price Breakup Table
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BurnishedGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (property.category == "Rent") "Move-In Cost Breakup" else "Price Breakup (Estimated)",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalNavy
                        )
                        if (property.category == "Rent") {
                            BreakupRow("Monthly Rent", formatIndianCurrency(breakup.agreementValue))
                            BreakupRow("Security Deposit (3 Months)", formatIndianCurrency(breakup.totalCost))
                            BreakupRow("Agreement & Stamp", formatIndianCurrency(breakup.registrationFee))
                            HorizontalDivider(color = BurnishedGold)
                            BreakupRow("Total Move-In Outlay", formatIndianCurrency(breakup.agreementValue + breakup.totalCost + breakup.registrationFee), bold = true)
                        } else {
                            BreakupRow("Agreement Value", formatIndianCurrency(breakup.agreementValue))
                            BreakupRow("Stamp Duty (7%)", formatIndianCurrency(breakup.stampDuty))
                            BreakupRow("Registration Fee", formatIndianCurrency(breakup.registrationFee))
                            BreakupRow(
                                if (property.category == "Plot") "GST (Exempt on Plot)" else "GST (5% Est.)",
                                formatIndianCurrency(breakup.gstAmount)
                            )
                            HorizontalDivider(color = BurnishedGold)
                            BreakupRow("Total Estimated Cost", formatIndianCurrency(breakup.totalCost), bold = true)
                        }
                    }
                }
            }

            // Interactive EMI Calculator
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, BurnishedGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Home Loan EMI Calculator", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)

                        Surface(
                            color = RoyalNavy,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BurnishedGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Monthly EMI", style = MaterialTheme.typography.labelMedium, color = PureWhite.copy(alpha = 0.8f))
                                Text(
                                    text = "${formatIndianCurrency(emiResult.monthlyEmi)} / mo",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(
                                        text = "Interest: ${formatIndianCurrency(emiResult.totalInterest)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Total: ${formatIndianCurrency(emiResult.totalPayable)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold
                                    )
                                }
                            }
                        }

                        // Loan Amount Slider
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Loan Amount", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                            Text("₹${loanAmountLakhs.roundToInt()} Lakhs", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                        }
                        Slider(
                            value = loanAmountLakhs,
                            onValueChange = { loanAmountLakhs = it },
                            valueRange = 10f..200f,
                            colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = RoyalNavy)
                        )

                        // Interest Rate Slider
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Interest Rate (p.a.)", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                            Text("${String.format("%.1f", interestRate)}%", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                        }
                        Slider(
                            value = interestRate,
                            onValueChange = { interestRate = it },
                            valueRange = 6.5f..12.5f,
                            colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = RoyalNavy)
                        )

                        // Tenure Slider
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tenure", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                            Text("$tenureYears Years", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                        }
                        Slider(
                            value = tenureYears.toFloat(),
                            onValueChange = { tenureYears = it.roundToInt() },
                            valueRange = 5f..30f,
                            colors = SliderDefaults.colors(thumbColor = BurnishedGold, activeTrackColor = RoyalNavy)
                        )
                    }
                }
            }

            // Similar Properties Below
            if (similarProperties.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Similar Properties in PCMC & PMC",
                            style = MaterialTheme.typography.titleLarge,
                            color = RoyalNavy,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(similarProperties, key = { it.id }) { sim ->
                                Box(modifier = Modifier.width(300.dp)) {
                                    PropertyCard(
                                        property = sim,
                                        isFavorite = sim.id in favoriteIds,
                                        onClick = { onSelectProperty(sim) },
                                        onToggleFavorite = { onToggleFavorite(sim.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSpecBox(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = WarmIvory,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BreakupRow(label: String, amount: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (bold) RoyalNavy else SlateMuted
        )
        Text(
            text = amount,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) BurnishedGold else RoyalNavy,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun QuickBuyLeadDialog(
    property: Property,
    onDismiss: () -> Unit,
    onSubmit: (Lead) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("Interested in site visit & floor plan.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Request Site Visit / Callback", color = RoyalNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(property.title, style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { if (it.length <= 15) mobile = it },
                    label = { Text("Mobile Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Message (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        Lead(
                            name = name,
                            mobile = mobile,
                            type = "buy",
                            propertyId = property.id,
                            propertyTitle = property.title,
                            area = property.location,
                            notes = notes
                        )
                    )
                },
                enabled = name.trim().length >= 2 && mobile.trim().length >= 10,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy, contentColor = BrightGold)
            ) {
                Text("Submit Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
