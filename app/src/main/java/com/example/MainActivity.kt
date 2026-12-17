package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddHomeWork
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddHomeWork
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.RealEstateRepository
import com.example.data.local.RealEstateDatabase
import com.example.ui.components.SplashOverlay
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JointVentureScreen
import com.example.ui.screens.ListPropertyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.screens.RedevelopmentScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RohitPropertyTheme
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.RohitPropertyViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIST_PROPERTY = "list_property"
    const val REDEVELOPMENT = "redevelopment"
    const val PROFILE = "profile"
    const val DETAIL = "detail/{propertyId}"
    const val JOINT_VENTURE = "joint_venture"
    const val ADMIN = "admin"

    fun detailRoute(propertyId: String) = "detail/$propertyId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_TABS = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.SEARCH, "Search", Icons.Filled.Search, Icons.Outlined.Search),
    BottomNavTab(Routes.LIST_PROPERTY, "List Free", Icons.Filled.AddHomeWork, Icons.Outlined.AddHomeWork),
    BottomNavTab(Routes.REDEVELOPMENT, "Redev", Icons.Filled.Apartment, Icons.Outlined.Apartment),
    BottomNavTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RohitPropertyTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1100L)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MainAppContent()
        SplashOverlay(visible = showSplash)
    }
}

@Composable
private fun MainAppContent() {
    val viewModel: RohitPropertyViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dao = RealEstateDatabase.getInstance(app).realEstateDao()
                RohitPropertyViewModel(
                    repository = RealEstateRepository(dao)
                )
            }
        }
    )

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomNav = currentRoute in MAIN_TABS.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val approvedPropertiesState by viewModel.approvedPropertiesState.collectAsStateWithLifecycle()
    val filteredPropertiesState by viewModel.filteredPropertiesState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val myListingsState by viewModel.myUserListingsState.collectAsStateWithLifecycle()
    val isPinUnlocked by viewModel.isPinUnlocked.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()
    val adminPropertiesState by viewModel.adminPropertiesState.collectAsStateWithLifecycle()
    val adminListingsState by viewModel.adminUserListingsState.collectAsStateWithLifecycle()
    val adminLeadsState by viewModel.adminLeadsState.collectAsStateWithLifecycle()

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp && showBottomNav

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomNav && !useRail) {
                    NavigationBar(
                        containerColor = RoyalNavy,
                        contentColor = BrightGold
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalNavy,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = PureWhite.copy(alpha = 0.72f),
                                    unselectedTextColor = PureWhite.copy(alpha = 0.72f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = RoyalNavy,
                        contentColor = BrightGold
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalNavy,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = BurnishedGold,
                                    unselectedIconColor = PureWhite.copy(alpha = 0.72f),
                                    unselectedTextColor = PureWhite.copy(alpha = 0.72f)
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            propertiesState = filteredPropertiesState,
                            filterState = filterState,
                            favoriteIds = favoriteIds,
                            isAdmin = true,
                            onSearchBarClick = { navigateTab(Routes.SEARCH) },
                            onCategorySelected = viewModel::updateCategory,
                            onToggleLocation = viewModel::toggleLocationFilter,
                            onBudgetChange = viewModel::updateBudgetMax,
                            onBhkSelect = viewModel::updateBhkFilter,
                            onClearFilters = viewModel::clearFilters,
                            onOpenRedevelopment = { navigateTab(Routes.REDEVELOPMENT) },
                            onOpenJointVenture = { navController.navigate(Routes.JOINT_VENTURE) },
                            onPropertyClick = { prop ->
                                navController.navigate(Routes.detailRoute(prop.id))
                            },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSeedSampleCatalog = viewModel::seedSampleCatalog
                        )
                    }

                    composable(Routes.SEARCH) {
                        SearchScreen(
                            propertiesState = filteredPropertiesState,
                            filterState = filterState,
                            favoriteIds = favoriteIds,
                            onQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::updateCategory,
                            onToggleLocation = viewModel::toggleLocationFilter,
                            onBudgetChange = viewModel::updateBudgetMax,
                            onBhkSelect = viewModel::updateBhkFilter,
                            onClearFilters = viewModel::clearFilters,
                            onPropertyClick = { prop ->
                                navController.navigate(Routes.detailRoute(prop.id))
                            },
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }

                    composable(Routes.LIST_PROPERTY) {
                        ListPropertyScreen(
                            isBusy = isBusy,
                            onSubmitListing = viewModel::submitUserListing
                        )
                    }

                    composable(Routes.REDEVELOPMENT) {
                        RedevelopmentScreen(
                            isBusy = isBusy,
                            onSubmitLead = viewModel::submitLead
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            isPinUnlocked = isPinUnlocked,
                            propertiesState = approvedPropertiesState,
                            favoriteIds = favoriteIds,
                            myListingsState = myListingsState,
                            onVerifyPin = viewModel::unlockAdminWithPin,
                            onOpenAdminPanel = { navController.navigate(Routes.ADMIN) },
                            onOpenJointVenture = { navController.navigate(Routes.JOINT_VENTURE) },
                            onPropertyClick = { prop ->
                                navController.navigate(Routes.detailRoute(prop.id))
                            },
                            onToggleFavorite = viewModel::toggleFavorite
                        )
                    }

                    composable(Routes.DETAIL) { backStackEntry ->
                        val propertyId = backStackEntry.arguments?.getString("propertyId").orEmpty()
                        val allProps = (approvedPropertiesState as? UiState.Success)?.data ?: emptyList()
                        val property = allProps.firstOrNull { it.id == propertyId }
                        if (property != null) {
                            val similar = allProps.filter {
                                it.id != property.id &&
                                    (it.location == property.location || it.category == property.category)
                            }.take(5)
                            PropertyDetailScreen(
                                property = property,
                                similarProperties = similar,
                                favoriteIds = favoriteIds,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onSelectProperty = { next ->
                                    navController.navigate(Routes.detailRoute(next.id))
                                },
                                onSubmitBuyLead = { lead -> viewModel.submitLead(lead) }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = "Property unavailable or removed.",
                                    color = SlateMuted,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    }

                    composable(Routes.JOINT_VENTURE) {
                        JointVentureScreen(
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onSubmitLead = viewModel::submitLead
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminPanelScreen(
                            adminPropertiesState = adminPropertiesState,
                            adminListingsState = adminListingsState,
                            adminLeadsState = adminLeadsState,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onSaveProperty = viewModel::saveAdminProperty,
                            onDeleteProperty = viewModel::deleteAdminProperty,
                            onApproveListing = viewModel::approveUserListing,
                            onRejectListing = viewModel::rejectUserListing,
                            onMarkLeadContacted = viewModel::markLeadContacted,
                            onSeedSamples = viewModel::seedSampleCatalog
                        )
                    }
                }
            }
        }
    }
}
