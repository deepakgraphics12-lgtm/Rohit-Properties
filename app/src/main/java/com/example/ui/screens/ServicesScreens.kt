package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConstants
import com.example.data.model.Lead
import com.example.data.model.UserListing
import com.example.ui.components.PropertyImage
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ImageCompressor
import com.example.util.IntentActions
import kotlinx.coroutines.launch

@Composable
fun RedevelopmentScreen(
    isBusy: Boolean,
    onSubmitLead: (Lead, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var societyName by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var totalFlats by remember { mutableStateOf("") }
    var plotArea by remember { mutableStateOf("") }
    var location by remember { mutableStateOf(AppConstants.PCMC_PMC_LOCATIONS.first()) }
    var yourName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var submittedSummary by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalNavy, RoyalNavyLight)))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = BurnishedGold, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "SOCIETY REDEVELOPMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Transform Your Old Society Into a Modern Landmark",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold
                )
                Text(
                    text = "Trusted PCMC & PMC redevelopment advisory with transparent feasibility reports and top-tier builders.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f)
                )
            }
        }

        // Benefits Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Key Society Benefits", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BenefitCard(Icons.Filled.Description, "Free Proposal", "Detailed feasibility & FSI report", Modifier.weight(1f))
                    BenefitCard(Icons.Filled.Apartment, "Extra Carpet Area", "Up to 35% additional living space", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BenefitCard(Icons.Filled.Verified, "Zero Cost to Society", "No upfront expense for members", Modifier.weight(1f))
                    BenefitCard(Icons.Filled.CurrencyRupee, "New Flat + Corpus", "Modern amenities & corpus fund", Modifier.weight(1f))
                }
            }
        }

        if (submittedSummary != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmIvory),
                    border = BorderStroke(1.5.dp, BurnishedGold)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = WhatsAppGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Proposal Request Received!", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                        }
                        Text(
                            text = "Your society inquiry has been saved. Tap below to send your society details directly to Rohit on WhatsApp for priority review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                        Button(
                            onClick = { IntentActions.openWhatsApp(context, submittedSummary!!) },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Details on WhatsApp")
                        }
                    }
                }
            }
        }

        // Form Card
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
                    Text("Request Free Redevelopment Proposal", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                    OutlinedTextField(
                        value = societyName,
                        onValueChange = { societyName = it },
                        label = { Text("Society Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LocationDropdown(selectedLocation = location, onLocationSelected = { location = it })
                    OutlinedTextField(
                        value = area,
                        onValueChange = { area = it },
                        label = { Text("Landmark / Road") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = totalFlats,
                            onValueChange = { totalFlats = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Total Flats") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = plotArea,
                            onValueChange = { plotArea = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Plot Area (sq.ft)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = yourName,
                        onValueChange = { yourName = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { if (it.length <= 15) mobile = it.filter { ch -> ch.isDigit() || ch == '+' } },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val flatsCount = totalFlats.toIntOrNull() ?: 0
                            val plotSqFt = plotArea.toIntOrNull() ?: 0
                            val summary = "Hi Rohit, I need a Free Redevelopment Proposal:\nSociety: $societyName\nLocation: $location ($area)\nTotal Flats: $flatsCount | Plot: $plotSqFt sq.ft\nName: $yourName | Mobile: $mobile"
                            val lead = Lead(
                                name = yourName,
                                mobile = mobile,
                                type = "redevelopment",
                                societyName = societyName,
                                area = "$location - $area".trim(' ', '-'),
                                totalFlats = flatsCount,
                                plotSizeSqFt = plotSqFt,
                                notes = "Redevelopment proposal inquiry"
                            )
                            onSubmitLead(lead) {
                                submittedSummary = summary
                                societyName = ""
                                area = ""
                                totalFlats = ""
                                plotArea = ""
                            }
                        },
                        enabled = !isBusy && societyName.trim().length >= 2 && yourName.trim().length >= 2 && mobile.trim().length >= 10,
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("redev_submit_button")
                    ) {
                        if (isBusy) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = RoyalNavy)
                        else Text("Get Free Proposal", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JointVentureScreen(
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitLead: (Lead, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var plotLocation by remember { mutableStateOf(AppConstants.PCMC_PMC_LOCATIONS.first()) }
    var plotSize by remember { mutableStateOf("") }
    var roadWidth by remember { mutableStateOf("") }
    var yourName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var submittedSummary by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Joint Venture (JV)", color = BrightGold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("jv_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalNavy)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftSurface)
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(RoyalNavy, RoyalNavyLight)))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = BurnishedGold, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "LAND & PLOT JOINT VENTURE",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalNavy,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Partner With Your Plot — Get New Flats + Cash",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrightGold
                    )
                    Text(
                        text = "Turn your residential or commercial land in PCMC & PMC into high-value completed flats plus upfront cash.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }

            // How it works
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("How Joint Venture Works", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                    HowItWorksStep("1", "Share Your Plot", "Provide plot location, size, and road width details.")
                    HowItWorksStep("2", "We Develop the Building", "Design, RERA approvals, and turnkey construction handled.")
                    HowItWorksStep("3", "Receive Flats + Cash", "Get agreed brand-new flats plus upfront JV consideration.")
                }
            }

            if (submittedSummary != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmIvory),
                        border = BorderStroke(1.5.dp, BurnishedGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("JV Proposal Request Logged!", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                            Button(
                                onClick = { IntentActions.openWhatsApp(context, submittedSummary!!) },
                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Discuss JV on WhatsApp")
                            }
                        }
                    }
                }
            }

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
                        Text("Submit Plot Details", style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                        LocationDropdown(selectedLocation = plotLocation, onLocationSelected = { plotLocation = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = plotSize,
                                onValueChange = { plotSize = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Plot Size (sq.ft)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = roadWidth,
                                onValueChange = { roadWidth = it },
                                label = { Text("Road Width (e.g. 12m)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = yourName,
                            onValueChange = { yourName = it },
                            label = { Text("Your Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { if (it.length <= 15) mobile = it.filter { ch -> ch.isDigit() || ch == '+' } },
                            label = { Text("Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val sqFt = plotSize.toIntOrNull() ?: 0
                                val summary = "Hi Rohit, I want a JV Proposal:\nPlot Location: $plotLocation\nPlot Size: $sqFt sq.ft | Road: $roadWidth\nName: $yourName | Mobile: $mobile"
                                val lead = Lead(
                                    name = yourName,
                                    mobile = mobile,
                                    type = "jv",
                                    area = plotLocation,
                                    plotSizeSqFt = sqFt,
                                    roadWidth = roadWidth,
                                    notes = "Joint Venture plot proposal"
                                )
                                onSubmitLead(lead) {
                                    submittedSummary = summary
                                    plotSize = ""
                                    roadWidth = ""
                                }
                            },
                            enabled = !isBusy && plotSize.isNotBlank() && yourName.trim().length >= 2 && mobile.trim().length >= 10,
                            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("jv_submit_button")
                        ) {
                            if (isBusy) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = RoyalNavy)
                            else Text("Get JV Proposal", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListPropertyScreen(
    isBusy: Boolean,
    onSubmitListing: (UserListing, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var type by remember { mutableStateOf("Flat") }
    var category by remember { mutableStateOf("Buy") }
    var priceLakhsText by remember { mutableStateOf("") }
    var location by remember { mutableStateOf(AppConstants.PCMC_PMC_LOCATIONS.first()) }
    var bhk by remember { mutableIntStateOf(2) }
    var areaSqFtText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<String>>(emptyList()) }
    var customImageUrl by remember { mutableStateOf("") }
    var isCompressing by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isCompressing = true
                val compressed = uris.mapNotNull { ImageCompressor.compressUriToDataUri(context, it) }
                selectedImages = (selectedImages + compressed).take(5)
                isCompressing = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalNavy, RoyalNavyLight)))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(color = BurnishedGold, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "ZERO BROKERAGE LISTING",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalNavy,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "List Your Property FREE",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold
                )
                Text(
                    text = "Post your Flat, Plot, or Shop for Buy or Rent. After quick Admin verification, your property goes live on Home.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f)
                )
            }
        }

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
                    Text("Property Type", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppConstants.PROPERTY_TYPES.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = {
                                    type = t
                                    if (t != "Flat") bhk = 0 else if (bhk == 0) bhk = 2
                                },
                                label = { Text(t) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalNavy,
                                    selectedLabelColor = BrightGold
                                )
                            )
                        }
                    }

                    Text("Listing For", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppConstants.USER_LISTING_CATEGORIES.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalNavy,
                                    selectedLabelColor = BrightGold
                                )
                            )
                        }
                    }

                    LocationDropdown(selectedLocation = location, onLocationSelected = { location = it })

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = priceLakhsText,
                            onValueChange = { priceLakhsText = it },
                            label = { Text(if (category == "Rent") "Rent (₹ Lakhs e.g. 0.25)" else "Price (₹ Lakhs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = areaSqFtText,
                            onValueChange = { areaSqFtText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Area (sq.ft)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (type == "Flat") {
                        Text("BHK Configuration", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4).forEach { count ->
                                FilterChip(
                                    selected = bhk == count,
                                    onClick = { bhk = count },
                                    label = { Text("$count BHK") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalNavy,
                                        selectedLabelColor = BrightGold
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Highlights / Amenities (Optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Photos Upload (Max 5)
                    Text("Property Photos (${selectedImages.size}/5)", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = selectedImages.size < 5 && !isCompressing,
                            border = BorderStroke(1.dp, BurnishedGold),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = RoyalNavy)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isCompressing) "Processing..." else "Pick Photos", color = RoyalNavy)
                        }
                    }

                    if (selectedImages.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(selectedImages) { idx, img ->
                                Box(modifier = Modifier.size(84.dp)) {
                                    PropertyImage(
                                        imageRef = img,
                                        contentDescription = "Selected photo ${idx + 1}",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, BurnishedGold, RoundedCornerShape(10.dp))
                                    )
                                    Surface(
                                        color = RoyalNavy.copy(alpha = 0.85f),
                                        shape = CircleShape,
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        IconButton(
                                            onClick = { selectedImages = selectedImages.filterIndexed { i, _ -> i != idx } }
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Remove photo", tint = PureWhite, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = customImageUrl,
                            onValueChange = { customImageUrl = it },
                            label = { Text("Or Paste Image URL (Optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val trimmed = customImageUrl.trim()
                                if (trimmed.startsWith("http") && selectedImages.size < 5) {
                                    selectedImages = selectedImages + trimmed
                                    customImageUrl = ""
                                }
                            },
                            enabled = customImageUrl.trim().startsWith("http") && selectedImages.size < 5,
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Add")
                        }
                    }

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("Owner Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { if (it.length <= 15) mobile = it.filter { ch -> ch.isDigit() || ch == '+' } },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val parsedPrice = priceLakhsText.toDoubleOrNull() ?: 0.0
                    val parsedArea = areaSqFtText.toIntOrNull() ?: 0
                    Button(
                        onClick = {
                            val listing = UserListing(
                                ownerName = ownerName,
                                mobile = mobile,
                                type = type,
                                category = category,
                                priceInLakhs = parsedPrice,
                                location = location,
                                bhk = if (type == "Flat") bhk else 0,
                                areaSqFt = parsedArea,
                                description = description,
                                images = selectedImages
                            )
                            onSubmitListing(listing) {
                                priceLakhsText = ""
                                areaSqFtText = ""
                                description = ""
                                selectedImages = emptyList()
                            }
                        },
                        enabled = !isBusy && !isCompressing && parsedPrice > 0.0 && parsedArea >= 50 && ownerName.trim().length >= 2 && mobile.trim().length >= 10,
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("list_property_submit_button")
                    ) {
                        if (isBusy) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = RoyalNavy)
                        else Text("Submit Property FREE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDropdown(
    selectedLocation: String,
    onLocationSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedLocation,
            onValueChange = {},
            readOnly = true,
            label = { Text("Location (PCMC / PMC)") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppConstants.PCMC_PMC_LOCATIONS.forEach { loc ->
                DropdownMenuItem(
                    text = { Text(loc) },
                    onClick = {
                        onLocationSelected(loc)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BenefitCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BurnishedGold)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
        }
    }
}

@Composable
private fun HowItWorksStep(step: String, title: String, desc: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BurnishedGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = RoyalNavy,
                shape = CircleShape,
                border = BorderStroke(1.dp, BurnishedGold),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(step, style = MaterialTheme.typography.titleSmall, color = BrightGold)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
            }
        }
    }
}
