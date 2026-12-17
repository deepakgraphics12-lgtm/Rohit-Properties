package com.example.data.model

import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToLong

object AppConstants {
    const val ROHIT_PHONE = "+91 7385762163"
    const val ROHIT_WHATSAPP_NUMBER = "917385762163"
    const val ADMIN_PIN = "8390"

    val PCMC_PMC_LOCATIONS = listOf(
        "Wakad",
        "Hinjewadi",
        "Pimpri",
        "Chinchwad",
        "Moshi",
        "Ravet",
        "Punawale",
        "Tathawade",
        "Baner",
        "Balewadi",
        "Aundh",
        "Bavdhan",
        "Kothrud",
        "Hadapsar",
        "Wagholi"
    )

    val HOME_CATEGORIES = listOf(
        "All",
        "Buy",
        "Rent",
        "Plot",
        "Shop",
        "Redevelopment",
        "Joint Venture"
    )

    val PROPERTY_TYPES = listOf("Flat", "Plot", "Shop")
    val LISTING_CATEGORIES = listOf("Buy", "Rent", "Plot", "Shop")
    val USER_LISTING_CATEGORIES = listOf("Buy", "Rent")
    val FURNISHED_OPTIONS = listOf("Unfurnished", "Semi-Furnished", "Fully Furnished", "N/A")
}

data class Property(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val priceInLakhs: Double = 0.0,
    val priceDisplay: String = "",
    val location: String = "",
    val bhk: Int = 2,
    val carpetAreaSqFt: Int = 0,
    val type: String = "Flat",
    val category: String = "Buy",
    val floor: String = "1st Floor",
    val facing: String = "East",
    val furnished: String = "Semi-Furnished",
    val parking: String = "1 Covered",
    val reraNumber: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val verified: Boolean = true,
    val featured: Boolean = false,
    val status: String = "approved",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class UserListing(
    val id: String = UUID.randomUUID().toString(),
    val ownerName: String = "",
    val mobile: String = "",
    val type: String = "Flat",
    val category: String = "Buy",
    val priceInLakhs: Double = 0.0,
    val location: String = "",
    val bhk: Int = 2,
    val areaSqFt: Int = 0,
    val description: String = "",
    val images: List<String> = emptyList(),
    val status: String = "pending",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toProperty(): Property {
        val normalizedCategory = when (type) {
            "Plot" -> "Plot"
            "Shop" -> "Shop"
            else -> category
        }
        return Property(
            title = if (bhk > 0 && type == "Flat") "$bhk BHK $type in $location" else "$type in $location",
            priceInLakhs = priceInLakhs,
            priceDisplay = formatPriceFromLakhs(priceInLakhs, normalizedCategory),
            location = location,
            bhk = bhk,
            carpetAreaSqFt = areaSqFt,
            type = type,
            category = normalizedCategory,
            floor = if (type == "Plot") "Open Plot" else "Mid Floor",
            facing = "East",
            furnished = if (type == "Plot") "N/A" else "Semi-Furnished",
            parking = if (type == "Plot") "Open Space" else "1 Covered",
            reraNumber = "Owner Listed",
            description = description.ifBlank { "Verified owner-listed $type in $location submitted via Rohit Property." },
            images = images.ifEmpty { listOf("drawable:img_prop_luxury_flat") },
            verified = true,
            featured = false,
            status = "approved"
        )
    }
}

data class Lead(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val mobile: String = "",
    val type: String = "buy",
    val propertyId: String = "",
    val propertyTitle: String = "",
    val societyName: String = "",
    val area: String = "",
    val totalFlats: Int = 0,
    val plotSizeSqFt: Int = 0,
    val roadWidth: String = "",
    val notes: String = "",
    val contacted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class PriceBreakup(
    val agreementValue: Long,
    val stampDuty: Long,
    val registrationFee: Long,
    val gstAmount: Long,
    val totalCost: Long
)

fun calculatePriceBreakup(priceInLakhs: Double, category: String): PriceBreakup {
    val agreement = (priceInLakhs * 100_000.0).roundToLong()
    if (category == "Rent") {
        val deposit = agreement * 3
        return PriceBreakup(
            agreementValue = agreement,
            stampDuty = 0L,
            registrationFee = 1500L,
            gstAmount = 0L,
            totalCost = deposit
        )
    }
    val stampDuty = (agreement * 0.07).roundToLong()
    val registration = 30_000L
    val gst = if (category == "Plot") 0L else (agreement * 0.05).roundToLong()
    return PriceBreakup(
        agreementValue = agreement,
        stampDuty = stampDuty,
        registrationFee = registration,
        gstAmount = gst,
        totalCost = agreement + stampDuty + registration + gst
    )
}

data class EmiResult(
    val monthlyEmi: Long,
    val totalInterest: Long,
    val totalPayable: Long
)

fun calculateMonthlyEmi(principalRupees: Double, annualRatePercent: Double, years: Int): EmiResult {
    val months = (years.coerceAtLeast(1)) * 12
    val monthlyRate = annualRatePercent / 12.0 / 100.0
    if (principalRupees <= 0.0) return EmiResult(0L, 0L, 0L)
    if (monthlyRate <= 0.0) {
        val emi = (principalRupees / months).roundToLong()
        return EmiResult(emi, 0L, principalRupees.roundToLong())
    }
    val factor = (1.0 + monthlyRate).pow(months)
    val emi = (principalRupees * monthlyRate * factor) / (factor - 1.0)
    val totalPayable = (emi * months).roundToLong()
    val totalInterest = (totalPayable - principalRupees.roundToLong()).coerceAtLeast(0L)
    return EmiResult(
        monthlyEmi = emi.roundToLong(),
        totalInterest = totalInterest,
        totalPayable = totalPayable
    )
}

fun formatPriceFromLakhs(lakhs: Double, category: String = "Buy"): String {
    if (category == "Rent") {
        val thousands = (lakhs * 100).roundToLong()
        return "₹${formatIndianNumber(thousands)}/mo"
    }
    return when {
        lakhs >= 100.0 -> {
            val cr = lakhs / 100.0
            val formatted = if (cr % 1.0 == 0.0) cr.toInt().toString() else String.format(Locale.US, "%.2f", cr).trimEnd('0').trimEnd('.')
            "₹$formatted Cr"
        }
        else -> {
            val formatted = if (lakhs % 1.0 == 0.0) lakhs.toInt().toString() else String.format(Locale.US, "%.1f", lakhs)
            "₹$formatted L"
        }
    }
}

fun formatIndianCurrency(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    return "₹${formatter.format(amount)}"
}

fun formatIndianNumber(value: Long): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(value)
}

object StarterCatalog {
    fun sampleProperties(): List<Property> {
        val now = System.currentTimeMillis()
        return listOf(
            Property(
                id = "sample_wakad_3bhk",
                title = "Royal Crest 3 BHK Sky Residence",
                priceInLakhs = 115.0,
                priceDisplay = "₹1.15 Cr",
                location = "Wakad",
                bhk = 3,
                carpetAreaSqFt = 1240,
                type = "Flat",
                category = "Buy",
                floor = "11th of 18 Floors",
                facing = "East",
                furnished = "Semi-Furnished",
                parking = "2 Covered",
                reraNumber = "P52100048912",
                description = "Corner luxury 3 BHK near Wakad-Hinjewadi Flyover with club house, modular kitchen, and unobstructed green views.",
                images = listOf("drawable:img_prop_luxury_flat", "drawable:img_banner_pcmc"),
                verified = true,
                featured = true,
                status = "approved",
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            Property(
                id = "sample_baner_3bhk",
                title = "Emerald Towers 3 BHK Penthouse View",
                priceInLakhs = 148.0,
                priceDisplay = "₹1.48 Cr",
                location = "Baner",
                bhk = 3,
                carpetAreaSqFt = 1420,
                type = "Flat",
                category = "Buy",
                floor = "14th of 20 Floors",
                facing = "North-East",
                furnished = "Fully Furnished",
                parking = "2 Covered",
                reraNumber = "P52100051204",
                description = "Signature Baner High Street address with designer interiors, Italian marble lobby, and infinity pool access.",
                images = listOf("drawable:img_prop_modern_villa", "drawable:img_prop_luxury_flat"),
                verified = true,
                featured = true,
                status = "approved",
                createdAtMillis = now - 1000,
                updatedAtMillis = now - 1000
            ),
            Property(
                id = "sample_hinjewadi_shop",
                title = "Grand Plaza Commercial Retail Shop",
                priceInLakhs = 88.0,
                priceDisplay = "₹88 L",
                location = "Hinjewadi",
                bhk = 0,
                carpetAreaSqFt = 640,
                type = "Shop",
                category = "Shop",
                floor = "Ground Floor",
                facing = "North",
                furnished = "Unfurnished",
                parking = "Visitor Parking",
                reraNumber = "P52100047311",
                description = "High-visibility main-road retail showroom in Hinjewadi Phase 1 IT corridor with 14ft ceiling height.",
                images = listOf("drawable:img_prop_commercial_plot"),
                verified = true,
                featured = true,
                status = "approved",
                createdAtMillis = now - 2000,
                updatedAtMillis = now - 2000
            ),
            Property(
                id = "sample_balewadi_rent",
                title = "2 BHK Executive Flat Near High Street",
                priceInLakhs = 0.34,
                priceDisplay = "₹34,000/mo",
                location = "Balewadi",
                bhk = 2,
                carpetAreaSqFt = 890,
                type = "Flat",
                category = "Rent",
                floor = "6th of 12 Floors",
                facing = "East",
                furnished = "Fully Furnished",
                parking = "1 Covered",
                reraNumber = "Verified Rental",
                description = "Ready-to-move furnished 2 BHK ideal for families & IT professionals with AC, modular kitchen, and 24x7 security.",
                images = listOf("drawable:img_prop_luxury_flat"),
                verified = true,
                featured = false,
                status = "approved",
                createdAtMillis = now - 3000,
                updatedAtMillis = now - 3000
            ),
            Property(
                id = "sample_ravet_plot",
                title = "PMRDA Sanctioned NA Corner Bungalow Plot",
                priceInLakhs = 78.0,
                priceDisplay = "₹78 L",
                location = "Ravet",
                bhk = 0,
                carpetAreaSqFt = 2400,
                type = "Plot",
                category = "Plot",
                floor = "Open Plot",
                facing = "East",
                furnished = "N/A",
                parking = "Private Driveway",
                reraNumber = "PMRDA-NA-2026-88",
                description = "Clear-title NA residential plot near Mukai Chowk & Mumbai-Pune Expressway with 12m concrete road and water line.",
                images = listOf("drawable:img_banner_pcmc"),
                verified = true,
                featured = false,
                status = "approved",
                createdAtMillis = now - 4000,
                updatedAtMillis = now - 4000
            ),
            Property(
                id = "sample_pimpri_2bhk",
                title = "2 BHK Metro-Walk Smart Home",
                priceInLakhs = 68.0,
                priceDisplay = "₹68 L",
                location = "Pimpri",
                bhk = 2,
                carpetAreaSqFt = 825,
                type = "Flat",
                category = "Buy",
                floor = "5th of 11 Floors",
                facing = "West",
                furnished = "Semi-Furnished",
                parking = "1 Covered",
                reraNumber = "P52100044019",
                description = "5 minutes walk to Pimpri Metro Station & Finolex Chowk, featuring solar water heating and rooftop garden.",
                images = listOf("drawable:img_prop_modern_villa"),
                verified = true,
                featured = false,
                status = "approved",
                createdAtMillis = now - 5000,
                updatedAtMillis = now - 5000
            ),
            Property(
                id = "sample_kothrud_3bhk",
                title = "Heritage Enclave Spacious 3 BHK",
                priceInLakhs = 165.0,
                priceDisplay = "₹1.65 Cr",
                location = "Kothrud",
                bhk = 3,
                carpetAreaSqFt = 1360,
                type = "Flat",
                category = "Buy",
                floor = "4th of 9 Floors",
                facing = "East",
                furnished = "Semi-Furnished",
                parking = "2 Covered",
                reraNumber = "P52100050122",
                description = "Peaceful prime Kothrud lane near Paud Road metro with wide balconies, EV charging, and Vaastu-compliant plan.",
                images = listOf("drawable:img_prop_luxury_flat"),
                verified = true,
                featured = true,
                status = "approved",
                createdAtMillis = now - 6000,
                updatedAtMillis = now - 6000
            ),
            Property(
                id = "sample_punawale_1bhk",
                title = "1 BHK Starter Home Near Expressway",
                priceInLakhs = 42.0,
                priceDisplay = "₹42 L",
                location = "Punawale",
                bhk = 1,
                carpetAreaSqFt = 540,
                type = "Flat",
                category = "Buy",
                floor = "8th of 15 Floors",
                facing = "North",
                furnished = "Unfurnished",
                parking = "1 Open",
                reraNumber = "P52100046280",
                description = "High-rental-yield 1 BHK in gated Punawale township with gym, children play park, and quick Hinjewadi access.",
                images = listOf("drawable:img_prop_modern_villa"),
                verified = true,
                featured = false,
                status = "approved",
                createdAtMillis = now - 7000,
                updatedAtMillis = now - 7000
            )
        )
    }
}
