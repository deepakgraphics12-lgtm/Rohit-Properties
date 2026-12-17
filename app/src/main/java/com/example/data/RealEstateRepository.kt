package com.example.data

import com.example.data.local.FavoriteEntity
import com.example.data.local.LeadEntity
import com.example.data.local.PropertyEntity
import com.example.data.local.RealEstateDao
import com.example.data.local.UserListingEntity
import com.example.data.model.Lead
import com.example.data.model.Property
import com.example.data.model.StarterCatalog
import com.example.data.model.UserListing
import com.example.data.model.formatPriceFromLakhs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RealEstateRepository(
    private val dao: RealEstateDao
) {
    fun observeApprovedProperties(): Flow<List<Property>> =
        dao.observeApprovedProperties().map { list -> list.map { it.toDomain() } }

    fun observeAllPropertiesForAdmin(): Flow<List<Property>> =
        dao.observeAllProperties().map { list -> list.map { it.toDomain() } }

    fun observeFavoriteIds(): Flow<Set<String>> =
        dao.observeFavoriteIds().map { it.toSet() }

    fun observeAllUserListings(): Flow<List<UserListing>> =
        dao.observeAllUserListings().map { list -> list.map { it.toDomain() } }

    fun observeAllLeads(): Flow<List<Lead>> =
        dao.observeAllLeads().map { list -> list.map { it.toDomain() } }

    suspend fun seedStarterPropertiesIfEmpty(): Result<Int> = try {
        if (dao.propertyCount() > 0) {
            Result.success(0)
        } else {
            val samples = StarterCatalog.sampleProperties()
            dao.insertProperties(samples.map { PropertyEntity.fromDomain(it) })
            Result.success(samples.size)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun toggleFavorite(propertyId: String, currentlyFavorite: Boolean): Result<Unit> = try {
        require(propertyId.isNotBlank()) { "Invalid property ID" }
        if (currentlyFavorite) {
            dao.removeFavorite(propertyId)
        } else {
            dao.addFavorite(FavoriteEntity(propertyId))
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitLead(lead: Lead): Result<Unit> = try {
        require(lead.name.trim().length in 2..80) { "Please enter your full name (2-80 chars)" }
        require(lead.mobile.trim().length in 10..15) { "Please enter a valid 10-digit mobile number" }
        dao.insertLead(LeadEntity.fromDomain(lead.copy(createdAtMillis = System.currentTimeMillis())))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitUserListing(listing: UserListing): Result<Unit> = try {
        require(listing.ownerName.trim().length in 2..80) { "Owner name must be 2-80 characters" }
        require(listing.mobile.trim().length in 10..15) { "Enter a valid mobile number" }
        require(listing.priceInLakhs > 0.0) { "Enter a valid price" }
        require(listing.areaSqFt >= 50) { "Area must be at least 50 sq.ft" }
        require(listing.location.trim().length >= 2) { "Select a property location" }
        val now = System.currentTimeMillis()
        dao.insertUserListing(
            UserListingEntity.fromDomain(
                listing.copy(status = "pending", createdAtMillis = now, updatedAtMillis = now)
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createProperty(property: Property): Result<Unit> = try {
        require(property.title.trim().length in 3..120) { "Title must be 3-120 characters" }
        require(property.priceInLakhs > 0.0) { "Price must be greater than 0" }
        require(property.carpetAreaSqFt >= 50) { "Area must be at least 50 sq.ft" }
        val now = System.currentTimeMillis()
        val display = property.priceDisplay.ifBlank {
            formatPriceFromLakhs(property.priceInLakhs, property.category)
        }
        dao.insertProperty(
            PropertyEntity.fromDomain(
                property.copy(
                    priceDisplay = display,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateProperty(property: Property): Result<Unit> = try {
        require(property.id.isNotBlank()) { "Missing property ID" }
        require(property.title.trim().length in 3..120) { "Title must be 3-120 characters" }
        require(property.priceInLakhs > 0.0) { "Price must be greater than 0" }
        require(property.carpetAreaSqFt >= 50) { "Area must be at least 50 sq.ft" }
        val display = property.priceDisplay.ifBlank {
            formatPriceFromLakhs(property.priceInLakhs, property.category)
        }
        dao.insertProperty(
            PropertyEntity.fromDomain(
                property.copy(
                    priceDisplay = display,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteProperty(propertyId: String): Result<Unit> = try {
        require(propertyId.isNotBlank()) { "Missing property ID" }
        dao.deletePropertyById(propertyId)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun approveUserListing(listing: UserListing): Result<Unit> = try {
        require(listing.id.isNotBlank()) { "Missing listing ID" }
        val now = System.currentTimeMillis()
        dao.insertProperty(PropertyEntity.fromDomain(listing.toProperty()))
        dao.updateUserListingStatus(listing.id, "approved", now)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun rejectUserListing(listingId: String): Result<Unit> = try {
        require(listingId.isNotBlank()) { "Missing listing ID" }
        dao.updateUserListingStatus(listingId, "rejected", System.currentTimeMillis())
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun markLeadContacted(leadId: String, contacted: Boolean): Result<Unit> = try {
        require(leadId.isNotBlank()) { "Missing lead ID" }
        dao.updateLeadContacted(leadId, contacted)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
