package org.d3ifcool.medisgosh.util

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppHelper {
    companion object {
        @SuppressLint("ServiceCast")
        fun isInternetAvailable(context: Context): Boolean {
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork ?: return false
            val networkCapabilities =
                connectivityManager.getNetworkCapabilities(network) ?: return false
            return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        fun toastGenerator(context: Context, intMessage: Int? = null, strMessage: String? = null) {
            return if (intMessage != null) {
                Toast.makeText(
                    context,
                    context.getString(intMessage),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (strMessage != null) {
                Toast.makeText(
                    context,
                    strMessage,
                    Toast.LENGTH_SHORT
                ).show()
            } else {
            }
        }

        fun navigate(
            navController: NavHostController,
            route: String,
        ) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }

        fun getShortUUID(): String {
            return UUID.randomUUID().toString().substring(0, 8)
        }

        fun calculateAge(dateOfBirth: String): Int {
            // Define the formatter for parsing the date string
            val formatter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                DateTimeFormatter.ofPattern("yyyy-MM-dd")
            } else {
                return 0
            }
            val birthDate = LocalDate.parse(dateOfBirth, formatter) // Parse the date string
            val currentDate = LocalDate.now() // Get the current date

            // Calculate the period between birth date and current date
            return Period.between(birthDate, currentDate).years
        }

        fun stripeFormat(timestamp: Timestamp?): String? {
            if (timestamp != null) {
                val date = timestamp.toDate()
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                return dateFormat.format(date)
            } else {
                return null
            }
        }

        fun hhmmFormat(timestamp: Timestamp?): String? {
            if (timestamp != null) {
                // Convert Firebase Timestamp to Date
                val date = timestamp.toDate()

                // Create time formatter for just the hour
                val hourFormatter = SimpleDateFormat("HH.mm", Locale("id", "ID"))
                val formattedHour = hourFormatter.format(date)
                return formattedHour
            } else {
                return ""
            }
        }

        fun completeFormat(timestamp: Timestamp?): String {
            if (timestamp != null) {
                // Convert Firebase Timestamp to Date
                val date = timestamp.toDate()

                // Create date formatter for Indonesian locale
                val dateFormatter = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
                val formattedDate = dateFormatter.format(date)

                // Create time formatter
                val timeFormatter = SimpleDateFormat("HH:mm", Locale("id", "ID"))
                val formattedTime = timeFormatter.format(date)

                // Combine date and time
                return "$formattedDate, pukul $formattedTime WIB"
            }
            return ""
        }

        fun openWhatsAppWithTemplate(context: Context, phoneNumber: String, message: String) {
            try {
                Toast.makeText(context, "Waiting..", Toast.LENGTH_SHORT).show()
                // Format the phone number for WhatsApp (including country code, no '+' or leading zeroes)
                val formattedNumber = if (phoneNumber.startsWith("0")) {
                    "62" + phoneNumber.substring(1)
                } else {
                    phoneNumber.replace(Regex("[^\\d]"), "")
                }

                // Encode the message to make it URL-safe
                val encodedMessage = Uri.encode(message)

                // Create the intent with a template message
                val uri = Uri.parse("https://wa.me/$formattedNumber?text=$encodedMessage")

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = uri
                }
                intent.setPackage("com.whatsapp")
                val chooser = Intent.createChooser(intent, "Open with:")
                context.startActivity(chooser)
            } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
                Log.e("WhatsAppIntent", "Unexpected error: ${e.message}")
                Toast.makeText(context, "An unexpected error occurred", Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * Format timestamp to readable date format
         */
        fun dateFormat(timestamp: Timestamp): String {
            return try {
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                sdf.format(timestamp.toDate())
            } catch (e: Exception) {
                "Invalid Date"
            }
        }

        /**
         * Calculate age from date of birth timestamp
         */
        fun calculateAge(dateOfBirth: Timestamp): Int {
            return try {
                val birthDate = Calendar.getInstance().apply {
                    time = dateOfBirth.toDate()
                }
                val today = Calendar.getInstance()

                var age = today.get(Calendar.YEAR) - birthDate.get(Calendar.YEAR)

                if (today.get(Calendar.DAY_OF_YEAR) < birthDate.get(Calendar.DAY_OF_YEAR)) {
                    age--
                }

                age
            } catch (e: Exception) {
                0
            }
        }

        /**
         * Create timestamp from date components
         */
        fun createTimestamp(year: Int, month: Int, day: Int): Timestamp {
            val calendar = Calendar.getInstance().apply {
                set(year, month, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return Timestamp(calendar.time)
        }

        /**
         * Get start of day timestamp
         */
        fun getStartOfDay(timestamp: Timestamp): Timestamp {
            val calendar = Calendar.getInstance().apply {
                time = timestamp.toDate()
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return Timestamp(calendar.time)
        }

        /**
         * Get end of day timestamp
         */
        fun getEndOfDay(timestamp: Timestamp): Timestamp {
            val calendar = Calendar.getInstance().apply {
                time = timestamp.toDate()
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            return Timestamp(calendar.time)
        }

        // Add this function to your activity/fragment or create a utility class
        fun openGoogleMaps(context: Context, addressResult: AddressResult) {
            val latitude = addressResult.latitude
            val longitude = addressResult.longitude
            val label = addressResult.displayName.ifEmpty { addressResult.name }

            // Create the Google Maps URI
            val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(label)})")

            // Create the intent
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            mapIntent.setPackage("com.google.android.apps.maps")

            // Check if Google Maps is installed
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                // Fallback to web browser if Google Maps app is not installed
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
                val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                context.startActivity(webIntent)
            }
        }

        // Alternative function if you want to open with navigation mode
        fun openGoogleMapsWithNavigation(context: Context, addressResult: AddressResult) {
            val latitude = addressResult.latitude
            val longitude = addressResult.longitude

            // Create URI for navigation
            val uri = Uri.parse("google.navigation:q=$latitude,$longitude")

            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                // Fallback to regular maps view
                openGoogleMaps(context, addressResult)
            }
        }
    }
}