package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.model.AppConstants
import com.example.data.model.Property
import java.net.URLEncoder

object IntentActions {
    fun dialNumber(context: Context, phone: String = AppConstants.ROHIT_PHONE) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, message: String, phoneWithCountryCode: String = AppConstants.ROHIT_WHATSAPP_NUMBER) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val waUri = Uri.parse("https://wa.me/$phoneWithCountryCode?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            shareText(context, message)
        }
    }

    fun shareProperty(context: Context, property: Property) {
        val message = buildString {
            append("Check out this verified property on Rohit Property (PCMC & PMC):\n\n")
            append("${property.title}\n")
            append("Price: ${property.priceDisplay}\n")
            append("Location: ${property.location}, Pune\n")
            if (property.bhk > 0) append("Config: ${property.bhk} BHK | ")
            append("Area: ${property.carpetAreaSqFt} sq.ft\n")
            if (property.reraNumber.isNotBlank()) append("RERA: ${property.reraNumber}\n")
            append("\nCall / WhatsApp Rohit: ${AppConstants.ROHIT_PHONE}")
        }
        shareText(context, message)
    }

    fun shareText(context: Context, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Share via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "No sharing app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMapLocation(context: Context, location: String) {
        val query = Uri.encode("$location, Pune, Maharashtra")
        val mapUri = Uri.parse("geo:0,0?q=$query")
        val intent = Intent(Intent.ACTION_VIEW, mapUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val webUri = Uri.parse("https://maps.google.com/?q=$query")
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open maps", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
