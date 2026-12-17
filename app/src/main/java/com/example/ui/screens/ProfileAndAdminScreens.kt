package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConstants
import com.example.data.model.Lead
import com.example.data.model.Property
import com.example.data.model.UserListing
import com.example.data.model.formatPriceFromLakhs
import com.example.ui.components.PropertyCard
import com.example.ui.components.PropertyImage
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavyLight
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftGoldTint
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.UiState
import com.example.util.ImageCompressor
import com.example.util.IntentActions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    isPinUnlocked: Boolean,
    propertiesState: UiState<List<Property>>,
    favoriteIds: Set<String>,
    myListingsState: UiState<List<UserListing>>,
    onVerifyPin: (String) -> Boolean,
    onOpenAdminPanel: () -> Unit,
    onOpenJointVenture: () -> Unit,
    onPropertyClick: (Property) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }

    if (showPinDialog) {
        AdminPinDialog(
            onDismiss = { showPinDialog = false },
            onVerify = { pin ->
                val ok = onVerifyPin(pin)
                if (ok) {
                    showPinDialog = false
                    onOpenAdminPanel()
                }
                ok
            }
        )
    }

    val savedProperties = remember(propertiesState, favoriteIds) {
        if (propertiesState is UiState.Success) {
            propertiesState.data.filter { it.id in favoriteIds }
        } else {
            emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(RoyalNavy, RoyalNavyLight)))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BurnishedGold,
                        shape = CircleShape,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Rohit Property Client",
                            style = MaterialTheme.typography.titleLarge,
                            color = BrightGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "PCMC & PMC Real Estate • Call ${AppConstants.ROHIT_PHONE}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Joint Venture Shortcut Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenJointVenture)
                    .testTag("profile_jv_card"),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BurnishedGold)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = SoftGoldTint, shape = CircleShape, modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, tint = RoyalNavy)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Plot Joint Venture (JV)", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                        Text("Give your plot, get new flats + cash proposal", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                    Text("Explore", style = MaterialTheme.typography.labelLarge, color = BurnishedGold)
                }
            }
        }

        // Admin Panel Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalNavy),
                border = BorderStroke(1.5.dp, BurnishedGold)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = BrightGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rohit Admin Panel (Owner)",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                    }
                    Text(
                        text = "Add, edit, or delete properties, approve user listings, and call leads directly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.85f)
                    )
                    Button(
                        onClick = {
                            if (isPinUnlocked) onOpenAdminPanel() else showPinDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_admin_panel_button")
                    ) {
                        Text(if (isPinUnlocked) "Open Admin Dashboard" else "Unlock Rohit Admin Panel", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Saved Favorite Properties
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Saved Properties (${savedProperties.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
            }
        }

        if (savedProperties.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "Tap the heart icon on any property to save it here for quick comparison.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(savedProperties, key = { "fav_${it.id}" }) { property ->
                PropertyCard(
                    property = property,
                    isFavorite = true,
                    onClick = { onPropertyClick(property) },
                    onToggleFavorite = { onToggleFavorite(property.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // My Submitted Free Listings
        item {
            Text(
                text = "My Submitted Property Ads",
                style = MaterialTheme.typography.titleMedium,
                color = RoyalNavy,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        when (myListingsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BurnishedGold, modifier = Modifier.size(24.dp))
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(myListingsState.message, color = ErrorCrimson, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
            is UiState.Success -> {
                val listings = myListingsState.data
                if (listings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = "You haven't submitted any free property listings yet. Use the List Property tab to post yours!",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(listings, key = { it.id }) { listing ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, BurnishedGold)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${listing.type} in ${listing.location} (${listing.category})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RoyalNavy
                                    )
                                    Text(
                                        text = "${formatPriceFromLakhs(listing.priceInLakhs, listing.category)} • ${listing.areaSqFt} sq.ft",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted
                                    )
                                }
                                StatusBadge(listing.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPinDialog(
    onDismiss: () -> Unit,
    onVerify: (String) -> Boolean
) {
    var pin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Rohit Owner Verification", color = RoyalNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter Owner PIN (8390) or Owner Mobile (7385762163) to open the Admin Dashboard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter { ch -> ch.isDigit() }
                        showError = false
                    },
                    label = { Text("Owner PIN / Mobile") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = showError,
                    modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                )
                if (showError) {
                    Text("Invalid PIN. Hint: 8390", style = MaterialTheme.typography.labelSmall, color = ErrorCrimson)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!onVerify(pin)) showError = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy, contentColor = BrightGold),
                modifier = Modifier.testTag("admin_pin_unlock_button")
            ) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    adminPropertiesState: UiState<List<Property>>,
    adminListingsState: UiState<List<UserListing>>,
    adminLeadsState: UiState<List<Lead>>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveProperty: (Property, Boolean, () -> Unit) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onApproveListing: (UserListing) -> Unit,
    onRejectListing: (String) -> Unit,
    onMarkLeadContacted: (String, Boolean) -> Unit,
    onSeedSamples: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProperty by remember { mutableStateOf<Property?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }

    val properties = (adminPropertiesState as? UiState.Success)?.data ?: emptyList()
    val listings = (adminListingsState as? UiState.Success)?.data ?: emptyList()
    val leads = (adminLeadsState as? UiState.Success)?.data ?: emptyList()
    val pendingListingsCount = listings.count { it.status == "pending" }

    if (showAddEditDialog) {
        AdminPropertyEditorDialog(
            initial = editingProperty,
            isBusy = isBusy,
            onDismiss = { showAddEditDialog = false },
            onSave = { prop, isEdit ->
                onSaveProperty(prop, isEdit) { showAddEditDialog = false }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rohit Admin Panel", color = BrightGold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalNavy)
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingProperty = null
                        showAddEditDialog = true
                    },
                    containerColor = BurnishedGold,
                    contentColor = RoyalNavy,
                    modifier = Modifier.testTag("admin_add_property_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Property")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftSurface)
                .padding(innerPadding)
        ) {
            // KPI Dashboard Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavy)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiTile("Properties", "${properties.size}", Modifier.weight(1f))
                AdminKpiTile("Total Leads", "${leads.size}", Modifier.weight(1f))
                AdminKpiTile("Pending Ads", "$pendingListingsCount", Modifier.weight(1f))
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                contentColor = RoyalNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = BurnishedGold
                    )
                }
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Properties") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Approvals ($pendingListingsCount)") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Leads (${leads.size})") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (properties.isEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, BurnishedGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("No properties in database yet.", style = MaterialTheme.typography.titleSmall, color = RoyalNavy)
                                        Button(
                                            onClick = onSeedSamples,
                                            colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy)
                                        ) {
                                            Text("Load Sample PCMC & PMC Listings")
                                        }
                                    }
                                }
                            }
                        }
                        items(properties, key = { it.id }) { prop ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BurnishedGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PropertyImage(
                                        imageRef = prop.images.firstOrNull().orEmpty(),
                                        contentDescription = prop.title,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prop.title, style = MaterialTheme.typography.titleSmall, color = RoyalNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${prop.priceDisplay} • ${prop.location}", style = MaterialTheme.typography.bodySmall, color = BurnishedGold, fontWeight = FontWeight.Bold)
                                        Text("${prop.type} • ${prop.carpetAreaSqFt} sq.ft", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                    }
                                    IconButton(
                                        onClick = {
                                            editingProperty = prop
                                            showAddEditDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit property", tint = RoyalNavy)
                                    }
                                    IconButton(onClick = { onDeleteProperty(prop.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete property", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (listings.isEmpty()) {
                            item {
                                Text("No user-submitted property ads yet.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            }
                        }
                        items(listings, key = { it.id }) { item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BurnishedGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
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
                                            text = "${if (item.bhk > 0) "${item.bhk} BHK " else ""}${item.type} in ${item.location}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RoyalNavy
                                        )
                                        StatusBadge(item.status)
                                    }
                                    Text(
                                        text = "${formatPriceFromLakhs(item.priceInLakhs, item.category)} (${item.category}) • ${item.areaSqFt} sq.ft",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BurnishedGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Owner: ${item.ownerName} • ${item.mobile}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted
                                    )
                                    if (item.images.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            itemsIndexed(item.images) { idx, img ->
                                                PropertyImage(
                                                    imageRef = img,
                                                    contentDescription = "Listing photo ${idx + 1}",
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { IntentActions.dialNumber(context, item.mobile) },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Call")
                                        }
                                        if (item.status == "pending") {
                                            Button(
                                                onClick = { onApproveListing(item) },
                                                enabled = !isBusy,
                                                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = PureWhite),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Approve")
                                            }
                                            OutlinedButton(
                                                onClick = { onRejectListing(item.id) },
                                                enabled = !isBusy,
                                                border = BorderStroke(1.dp, ErrorCrimson),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Reject", color = ErrorCrimson)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (leads.isEmpty()) {
                            item {
                                Text("No customer inquiries or proposals received yet.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            }
                        }
                        items(leads, key = { it.id }) { lead ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, BurnishedGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(color = RoyalNavy, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = lead.type.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrightGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = dateFmt.format(Date(lead.createdAtMillis)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted
                                        )
                                    }

                                    Text(lead.name, style = MaterialTheme.typography.titleMedium, color = RoyalNavy)
                                    Text("Mobile: ${lead.mobile}", style = MaterialTheme.typography.bodySmall, color = BurnishedGold, fontWeight = FontWeight.Bold)

                                    if (lead.propertyTitle.isNotBlank()) {
                                        Text("Property: ${lead.propertyTitle}", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                                    }
                                    if (lead.societyName.isNotBlank()) {
                                        Text("Society: ${lead.societyName} (${lead.totalFlats} flats, ${lead.plotSizeSqFt} sq.ft)", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                                    }
                                    if (lead.type == "jv") {
                                        Text("Plot: ${lead.area} • ${lead.plotSizeSqFt} sq.ft • Road: ${lead.roadWidth}", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                                    } else if (lead.area.isNotBlank()) {
                                        Text("Area: ${lead.area}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Contacted", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Switch(
                                                checked = lead.contacted,
                                                onCheckedChange = { onMarkLeadContacted(lead.id, it) },
                                                colors = SwitchDefaults.colors(checkedThumbColor = BrightGold, checkedTrackColor = RoyalNavy)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { IntentActions.dialNumber(context, lead.mobile) },
                                                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = RoyalNavy),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call")
                                            }
                                            Button(
                                                onClick = {
                                                    val clean = lead.mobile.filter { it.isDigit() }
                                                    val wa = if (clean.length == 10) "91$clean" else clean
                                                    IntentActions.openWhatsApp(context, "Hello ${lead.name}, this is Rohit Property regarding your ${lead.type} inquiry.", wa)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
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
private fun AdminKpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = RoyalNavyLight,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BurnishedGold)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = BrightGold, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = PureWhite)
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "approved" -> VerifiedEmerald.copy(alpha = 0.14f) to VerifiedEmerald
        "rejected" -> ErrorCrimson.copy(alpha = 0.14f) to ErrorCrimson
        else -> SoftGoldTint to RoyalNavy
    }
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun AdminPropertyEditorDialog(
    initial: Property?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (Property, Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEdit = initial != null

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var priceLakhs by remember { mutableStateOf(initial?.priceInLakhs?.toString() ?: "") }
    var location by remember { mutableStateOf(initial?.location?.ifBlank { AppConstants.PCMC_PMC_LOCATIONS.first() } ?: AppConstants.PCMC_PMC_LOCATIONS.first()) }
    var type by remember { mutableStateOf(initial?.type ?: "Flat") }
    var category by remember { mutableStateOf(initial?.category ?: "Buy") }
    var bhk by remember { mutableStateOf((initial?.bhk ?: 2).toString()) }
    var areaSqFt by remember { mutableStateOf((initial?.carpetAreaSqFt ?: 1050).toString()) }
    var floor by remember { mutableStateOf(initial?.floor ?: "5th Floor") }
    var facing by remember { mutableStateOf(initial?.facing ?: "East") }
    var furnished by remember { mutableStateOf(initial?.furnished ?: "Semi-Furnished") }
    var parking by remember { mutableStateOf(initial?.parking ?: "1 Covered") }
    var rera by remember { mutableStateOf(initial?.reraNumber ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var verified by remember { mutableStateOf(initial?.verified ?: true) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var images by remember { mutableStateOf(initial?.images ?: listOf("drawable:img_prop_luxury_flat")) }
    var imageUrlInput by remember { mutableStateOf("") }
    var isCompressing by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isCompressing = true
                val compressed = uris.mapNotNull { ImageCompressor.compressUriToDataUri(context, it) }
                images = (images.filterNot { it.startsWith("drawable:") } + compressed).take(5)
                isCompressing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (isEdit) "Edit Property" else "Add New Property", color = RoyalNavy) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Property Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LocationDropdown(selectedLocation = location, onLocationSelected = { location = it })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceLakhs,
                        onValueChange = { priceLakhs = it },
                        label = { Text("Price (₹ Lakhs)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = areaSqFt,
                        onValueChange = { areaSqFt = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Area (sq.ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Type", style = MaterialTheme.typography.labelMedium, color = RoyalNavy)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppConstants.PROPERTY_TYPES.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalNavy, selectedLabelColor = BrightGold)
                        )
                    }
                }

                Text("Category", style = MaterialTheme.typography.labelMedium, color = RoyalNavy)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppConstants.LISTING_CATEGORIES.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalNavy, selectedLabelColor = BrightGold)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bhk,
                        onValueChange = { bhk = it.filter { ch -> ch.isDigit() } },
                        label = { Text("BHK") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = floor,
                        onValueChange = { floor = it },
                        label = { Text("Floor") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = facing, onValueChange = { facing = it }, label = { Text("Facing") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = parking, onValueChange = { parking = it }, label = { Text("Parking") }, singleLine = true, modifier = Modifier.weight(1f))
                }

                Text("Furnished", style = MaterialTheme.typography.labelMedium, color = RoyalNavy)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AppConstants.FURNISHED_OPTIONS) { f ->
                        FilterChip(
                            selected = furnished == f,
                            onClick = { furnished = f },
                            label = { Text(f) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalNavy, selectedLabelColor = BrightGold)
                        )
                    }
                }

                OutlinedTextField(value = rera, onValueChange = { rera = it }, label = { Text("RERA Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                // Photos
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !isCompressing,
                    border = BorderStroke(1.dp, BurnishedGold),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCompressing) "Processing..." else "Upload Photos (${images.size}/5)")
                }

                if (images.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(images) { idx, img ->
                            Box(modifier = Modifier.size(64.dp)) {
                                PropertyImage(
                                    imageRef = img,
                                    contentDescription = "Photo ${idx + 1}",
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                )
                                IconButton(
                                    onClick = { images = images.filterIndexed { i, _ -> i != idx } },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = imageUrlInput,
                        onValueChange = { imageUrlInput = it },
                        label = { Text("Or Photo URL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val u = imageUrlInput.trim()
                            if (u.startsWith("http") && images.size < 5) {
                                images = images + u
                                imageUrlInput = ""
                            }
                        }
                    ) { Text("Add") }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Verified Golden Badge", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                    Switch(checked = verified, onCheckedChange = { verified = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Featured on Home", style = MaterialTheme.typography.bodySmall, color = RoyalNavy)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
            }
        },
        confirmButton = {
            val parsedPrice = priceLakhs.toDoubleOrNull() ?: 0.0
            val parsedArea = areaSqFt.toIntOrNull() ?: 0
            Button(
                onClick = {
                    val prop = Property(
                        id = initial?.id ?: "",
                        title = title.trim(),
                        priceInLakhs = parsedPrice,
                        priceDisplay = formatPriceFromLakhs(parsedPrice, category),
                        location = location,
                        bhk = bhk.toIntOrNull() ?: 0,
                        carpetAreaSqFt = parsedArea,
                        type = type,
                        category = category,
                        floor = floor,
                        facing = facing,
                        furnished = furnished,
                        parking = parking,
                        reraNumber = rera,
                        description = description,
                        images = images.ifEmpty { listOf("drawable:img_prop_luxury_flat") },
                        verified = verified,
                        featured = featured,
                        status = "approved",
                        createdAtMillis = initial?.createdAtMillis ?: System.currentTimeMillis()
                    )
                    onSave(prop, isEdit)
                },
                enabled = !isBusy && !isCompressing && title.trim().length >= 3 && parsedPrice > 0.0 && parsedArea >= 50,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy, contentColor = BrightGold)
            ) {
                Text(if (isEdit) "Update" else "Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
