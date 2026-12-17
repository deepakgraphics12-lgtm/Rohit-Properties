package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.Lead
import com.example.data.model.Property
import com.example.data.model.UserListing
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray

class RoomTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val priceInLakhs: Double,
    val priceDisplay: String,
    val location: String,
    val bhk: Int,
    val carpetAreaSqFt: Int,
    val type: String,
    val category: String,
    val floor: String,
    val facing: String,
    val furnished: String,
    val parking: String,
    val reraNumber: String,
    val description: String,
    val images: List<String>,
    val verified: Boolean,
    val featured: Boolean,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = Property(
        id = id,
        title = title,
        priceInLakhs = priceInLakhs,
        priceDisplay = priceDisplay,
        location = location,
        bhk = bhk,
        carpetAreaSqFt = carpetAreaSqFt,
        type = type,
        category = category,
        floor = floor,
        facing = facing,
        furnished = furnished,
        parking = parking,
        reraNumber = reraNumber,
        description = description,
        images = images,
        verified = verified,
        featured = featured,
        status = status,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    companion object {
        fun fromDomain(p: Property) = PropertyEntity(
            id = p.id,
            title = p.title,
            priceInLakhs = p.priceInLakhs,
            priceDisplay = p.priceDisplay,
            location = p.location,
            bhk = p.bhk,
            carpetAreaSqFt = p.carpetAreaSqFt,
            type = p.type,
            category = p.category,
            floor = p.floor,
            facing = p.facing,
            furnished = p.furnished,
            parking = p.parking,
            reraNumber = p.reraNumber,
            description = p.description,
            images = p.images,
            verified = p.verified,
            featured = p.featured,
            status = p.status,
            createdAtMillis = p.createdAtMillis,
            updatedAtMillis = p.updatedAtMillis
        )
    }
}

@Entity(tableName = "user_listings")
data class UserListingEntity(
    @PrimaryKey val id: String,
    val ownerName: String,
    val mobile: String,
    val type: String,
    val category: String,
    val priceInLakhs: Double,
    val location: String,
    val bhk: Int,
    val areaSqFt: Int,
    val description: String,
    val images: List<String>,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain() = UserListing(
        id = id,
        ownerName = ownerName,
        mobile = mobile,
        type = type,
        category = category,
        priceInLakhs = priceInLakhs,
        location = location,
        bhk = bhk,
        areaSqFt = areaSqFt,
        description = description,
        images = images,
        status = status,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    companion object {
        fun fromDomain(u: UserListing) = UserListingEntity(
            id = u.id,
            ownerName = u.ownerName,
            mobile = u.mobile,
            type = u.type,
            category = u.category,
            priceInLakhs = u.priceInLakhs,
            location = u.location,
            bhk = u.bhk,
            areaSqFt = u.areaSqFt,
            description = u.description,
            images = u.images,
            status = u.status,
            createdAtMillis = u.createdAtMillis,
            updatedAtMillis = u.updatedAtMillis
        )
    }
}

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey val id: String,
    val name: String,
    val mobile: String,
    val type: String,
    val propertyId: String,
    val propertyTitle: String,
    val societyName: String,
    val area: String,
    val totalFlats: Int,
    val plotSizeSqFt: Int,
    val roadWidth: String,
    val notes: String,
    val contacted: Boolean,
    val createdAtMillis: Long
) {
    fun toDomain() = Lead(
        id = id,
        name = name,
        mobile = mobile,
        type = type,
        propertyId = propertyId,
        propertyTitle = propertyTitle,
        societyName = societyName,
        area = area,
        totalFlats = totalFlats,
        plotSizeSqFt = plotSizeSqFt,
        roadWidth = roadWidth,
        notes = notes,
        contacted = contacted,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun fromDomain(l: Lead) = LeadEntity(
            id = l.id,
            name = l.name,
            mobile = l.mobile,
            type = l.type,
            propertyId = l.propertyId,
            propertyTitle = l.propertyTitle,
            societyName = l.societyName,
            area = l.area,
            totalFlats = l.totalFlats,
            plotSizeSqFt = l.plotSizeSqFt,
            roadWidth = l.roadWidth,
            notes = l.notes,
            contacted = l.contacted,
            createdAtMillis = l.createdAtMillis
        )
    }
}

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val propertyId: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface RealEstateDao {
    @Query("SELECT * FROM properties WHERE status = 'approved' ORDER BY featured DESC, createdAtMillis DESC")
    fun observeApprovedProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties ORDER BY createdAtMillis DESC")
    fun observeAllProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun propertyCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: PropertyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperties(properties: List<PropertyEntity>)

    @Query("DELETE FROM properties WHERE id = :propertyId")
    suspend fun deletePropertyById(propertyId: String)

    @Query("SELECT propertyId FROM favorites")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE propertyId = :propertyId")
    suspend fun removeFavorite(propertyId: String)

    @Query("SELECT * FROM user_listings ORDER BY createdAtMillis DESC")
    fun observeAllUserListings(): Flow<List<UserListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserListing(listing: UserListingEntity)

    @Query("UPDATE user_listings SET status = :status, updatedAtMillis = :updatedAt WHERE id = :listingId")
    suspend fun updateUserListingStatus(listingId: String, status: String, updatedAt: Long)

    @Query("SELECT * FROM leads ORDER BY createdAtMillis DESC")
    fun observeAllLeads(): Flow<List<LeadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: LeadEntity)

    @Query("UPDATE leads SET contacted = :contacted WHERE id = :leadId")
    suspend fun updateLeadContacted(leadId: String, contacted: Boolean)
}

@Database(
    entities = [
        PropertyEntity::class,
        UserListingEntity::class,
        LeadEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomTypeConverters::class)
abstract class RealEstateDatabase : RoomDatabase() {
    abstract fun realEstateDao(): RealEstateDao

    companion object {
        @Volatile
        private var INSTANCE: RealEstateDatabase? = null

        fun getInstance(context: Context): RealEstateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RealEstateDatabase::class.java,
                    "rohit_property_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
