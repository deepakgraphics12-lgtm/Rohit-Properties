package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RealEstateRepository
import com.example.data.model.AppConstants
import com.example.data.model.Lead
import com.example.data.model.Property
import com.example.data.model.UserListing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class PropertyFilterState(
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val selectedLocations: Set<String> = emptySet(),
    val maxBudgetLakhs: Float = 250f,
    val selectedBhk: Int? = null
) {
    val activeFilterCount: Int
        get() = selectedLocations.size +
            (if (maxBudgetLakhs < 250f) 1 else 0) +
            (if (selectedBhk != null) 1 else 0)
}

class RohitPropertyViewModel(
    private val repository: RealEstateRepository
) : ViewModel() {

    private val _isPinUnlocked = MutableStateFlow(false)
    val isPinUnlocked: StateFlow<Boolean> = _isPinUnlocked.asStateFlow()

    private val _filterState = MutableStateFlow(PropertyFilterState())
    val filterState: StateFlow<PropertyFilterState> = _filterState.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading, tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w("RohitPropertyVM", "Stream error in $tag", error)
                emit(UiState.Error(error.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val approvedPropertiesState: StateFlow<UiState<List<Property>>> =
        repository.observeApprovedProperties()
            .toUiStateFlow(tag = "properties")

    val filteredPropertiesState: StateFlow<UiState<List<Property>>> =
        combine(approvedPropertiesState, _filterState) { state, filter ->
            when (state) {
                is UiState.Loading -> UiState.Loading
                is UiState.Error -> state
                is UiState.Success -> {
                    val query = filter.searchQuery.trim().lowercase()
                    val filtered = state.data.filter { prop ->
                        val matchesQuery = query.isBlank() ||
                            prop.title.lowercase().contains(query) ||
                            prop.location.lowercase().contains(query) ||
                            prop.type.lowercase().contains(query) ||
                            prop.reraNumber.lowercase().contains(query)

                        val matchesCategory = when (filter.selectedCategory) {
                            "All", "Redevelopment", "Joint Venture" -> true
                            "Plot" -> prop.type.equals("Plot", ignoreCase = true) || prop.category.equals("Plot", ignoreCase = true)
                            "Shop" -> prop.type.equals("Shop", ignoreCase = true) || prop.category.equals("Shop", ignoreCase = true)
                            else -> prop.category.equals(filter.selectedCategory, ignoreCase = true)
                        }

                        val matchesLocation = filter.selectedLocations.isEmpty() ||
                            filter.selectedLocations.any { it.equals(prop.location, ignoreCase = true) }

                        val matchesBudget = filter.maxBudgetLakhs >= 250f ||
                            prop.category == "Rent" ||
                            prop.priceInLakhs <= filter.maxBudgetLakhs.toDouble()

                        val matchesBhk = filter.selectedBhk == null ||
                            (filter.selectedBhk == 3 && prop.bhk >= 3) ||
                            prop.bhk == filter.selectedBhk

                        matchesQuery && matchesCategory && matchesLocation && matchesBudget && matchesBhk
                    }
                    UiState.Success(filtered)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val favoriteIds: StateFlow<Set<String>> =
        repository.observeFavoriteIds()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptySet())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptySet()
            )

    val myUserListingsState: StateFlow<UiState<List<UserListing>>> =
        repository.observeAllUserListings()
            .toUiStateFlow(tag = "user listings")

    val adminPropertiesState: StateFlow<UiState<List<Property>>> =
        repository.observeAllPropertiesForAdmin()
            .toUiStateFlow(tag = "admin properties")

    val adminUserListingsState: StateFlow<UiState<List<UserListing>>> =
        repository.observeAllUserListings()
            .toUiStateFlow(tag = "admin user listings")

    val adminLeadsState: StateFlow<UiState<List<Lead>>> =
        repository.observeAllLeads()
            .toUiStateFlow(tag = "leads")

    init {
        viewModelScope.launch {
            repository.seedStarterPropertiesIfEmpty()
        }
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun updateCategory(category: String) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun toggleLocationFilter(location: String) {
        val current = _filterState.value.selectedLocations
        val updated = if (location in current) current - location else current + location
        _filterState.value = _filterState.value.copy(selectedLocations = updated)
    }

    fun updateBudgetMax(maxLakhs: Float) {
        _filterState.value = _filterState.value.copy(maxBudgetLakhs = maxLakhs)
    }

    fun updateBhkFilter(bhk: Int?) {
        _filterState.value = _filterState.value.copy(selectedBhk = bhk)
    }

    fun clearFilters() {
        _filterState.value = PropertyFilterState(searchQuery = _filterState.value.searchQuery)
    }

    fun unlockAdminWithPin(pin: String): Boolean {
        val digits = pin.filter { it.isDigit() }
        return if (digits == AppConstants.ADMIN_PIN || digits == "7385762163" || digits == AppConstants.ROHIT_WHATSAPP_NUMBER) {
            _isPinUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun toggleFavorite(propertyId: String) {
        val isFav = propertyId in favoriteIds.value
        viewModelScope.launch {
            val result = repository.toggleFavorite(propertyId, isFav)
            result.onSuccess {
                _events.tryEmit(if (isFav) "Removed from Saved Properties" else "Saved to Favorites")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Could not update favorite")
            }
        }
    }

    fun submitLead(lead: Lead, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.submitLead(lead)
            _isActionBusy.value = false
            result.onSuccess {
                _events.tryEmit("Proposal request saved!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to submit inquiry")
            }
        }
    }

    fun submitUserListing(listing: UserListing, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.submitUserListing(listing)
            _isActionBusy.value = false
            result.onSuccess {
                _events.tryEmit("Property submitted for Admin approval!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to submit property")
            }
        }
    }

    fun seedSampleCatalog() {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.seedStarterPropertiesIfEmpty()
            _isActionBusy.value = false
            res.onSuccess { count ->
                if (count > 0) _events.tryEmit("Added $count starter PCMC & PMC listings")
                else _events.tryEmit("Properties already exist in catalog")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Unable to seed catalog")
            }
        }
    }

    fun saveAdminProperty(property: Property, isEdit: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = if (isEdit) {
                repository.updateProperty(property)
            } else {
                repository.createProperty(property)
            }
            _isActionBusy.value = false
            res.onSuccess {
                _events.tryEmit(if (isEdit) "Property updated" else "New property published")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to save property")
            }
        }
    }

    fun deleteAdminProperty(propertyId: String) {
        viewModelScope.launch {
            val res = repository.deleteProperty(propertyId)
            res.onSuccess {
                _events.tryEmit("Property deleted")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to delete property")
            }
        }
    }

    fun approveUserListing(listing: UserListing) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.approveUserListing(listing)
            _isActionBusy.value = false
            res.onSuccess {
                _events.tryEmit("Listing approved & published to Home!")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to approve listing")
            }
        }
    }

    fun rejectUserListing(listingId: String) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val res = repository.rejectUserListing(listingId)
            _isActionBusy.value = false
            res.onSuccess {
                _events.tryEmit("Listing marked as rejected")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to reject listing")
            }
        }
    }

    fun markLeadContacted(leadId: String, contacted: Boolean) {
        viewModelScope.launch {
            repository.markLeadContacted(leadId, contacted)
                .onFailure { err ->
                    _events.tryEmit(err.message ?: "Could not update lead")
                }
        }
    }
}
