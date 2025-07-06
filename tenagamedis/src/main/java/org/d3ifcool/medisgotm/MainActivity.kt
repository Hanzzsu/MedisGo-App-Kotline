package org.d3ifcool.medisgotm

import android.graphics.Color
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.abidzakly.essentials.geolocation.AddressResult
import com.abidzakly.essentials.geolocation.LocationTrackingManager
import com.abidzakly.essentials.geolocation.LocationUpdate
import com.abidzakly.essentials.geolocation.observeLocationUpdates
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.d3ifcool.medisgosh.ui.theme.MedisGoShTheme
import org.d3ifcool.medisgotm.ui.app.EmployeeApp
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.util.OrderStatus

class MainActivity : ComponentActivity() {

    private lateinit var locationTrackingManager: LocationTrackingManager
    private val db = FirebaseFirestore.getInstance()
    private var currentOrderId: String? = null
    private var orderStatusListener: ListenerRegistration? = null

    // Permission launcher
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineLocationGranted && coarseLocationGranted) {
            startLocationTracking(currentOrderId!!)
        } else {
            Toast.makeText(this, "Location permissions are required", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationTrackingManager = LocationTrackingManager(this)
        // Set up location update listener
        setupLocationUpdateListener()

        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MedisGoShTheme {
                EmployeeApp() {
                    currentOrderId = it
                    checkPermissionsAndStartTracking(it)
                }
            }
        }
    }

    private fun setupLocationUpdateListener() {
        // Option 1: Using extension function
        observeLocationUpdates { locationUpdate ->
            handleLocationUpdate(locationUpdate)
        }

        // Option 2: Using LocationUpdateManager (alternative approach)
        // val locationUpdateManager = LocationUpdateManager()
        // locationUpdateManager.setLocationUpdateListener(this, object : LocationUpdateListener {
        //     override fun onLocationUpdate(locationUpdate: LocationUpdate) {
        //         handleLocationUpdate(locationUpdate)
        //     }
        // })
    }

    private fun handleLocationUpdate(locationUpdate: LocationUpdate) {
        val location = locationUpdate.location
        val address = locationUpdate.address

        // Update UI with new location
        updateLocationUI(location, address)

        // Save location to Firebase if we have an active order
        currentOrderId?.let { orderId ->
            address?.let { addressResult ->
                saveLocationToFirebase(orderId, addressResult)
            }
        }

        // Log location for debugging
        Log.d("MainActivity","Location Update: Lat=${location.latitude}, Lng=${location.longitude}")
        address?.let {
            Log.d("MainActivity","Address: ${it.displayName}")
        }
    }

    private fun saveLocationToFirebase(orderId: String, address: AddressResult) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get the current order document
                val orderDoc = db.collection(Order.COLLECTION).document(orderId).get().await()
                val order = orderDoc.toObject(Order::class.java)

                order?.let {
                    // Update the order with the new doctor location
                    db.collection(Order.COLLECTION).document(orderId)
                        .update(
                            mapOf(
                                Order.DOCTOR_LOCATION_DATA to address,
                                Order.UPDATED_AT to Timestamp.now(),
                                Order.ORDER_STATUS to OrderStatus.ON_THE_WAY,
                            )
                        ).await()

                    Log.d("MainActivity", "Doctor location updated successfully for order: $orderId")
                    Log.d("MainActivity", "Location: ${address.displayName}")
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error saving location to Firebase: ${e.message}", e)
            }
        }
    }

    private fun updateLocationUI(location: android.location.Location, address: AddressResult?) {
        // Update your UI elements here
        // For example:
        // binding.textLatitude.text = "Latitude: ${location.latitude}"
        // binding.textLongitude.text = "Longitude: ${location.longitude}"
        // binding.textAddress.text = address?.displayName ?: "Getting address..."

        // You can also update maps, save to database, etc.
    }

    private fun checkPermissionsAndStartTracking(orderId: String) {
        when {
            hasLocationPermissions() -> {
                startLocationTracking(orderId)
            }
            else -> {
                requestLocationPermissions()
            }
        }
    }

    private fun hasLocationPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun startLocationTracking(orderId: String) {
        currentOrderId = orderId // Store the current order ID
        locationTrackingManager.startTracking()

        // Start monitoring order status changes
        startOrderStatusMonitoring(orderId)

        Toast.makeText(this, "Location tracking started for order: $orderId", Toast.LENGTH_SHORT).show()
        Log.d("MainActivity", "Started tracking for order: $orderId")
    }

    private fun startOrderStatusMonitoring(orderId: String) {
        // Remove any existing listener first
        orderStatusListener?.remove()

        // Set up real-time listener for order status changes
        orderStatusListener = db.collection(Order.COLLECTION)
            .document(orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("MainActivity", "Error listening to order status: ${error.message}", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val order = snapshot.toObject(Order::class.java)
                    order?.let {
                        val currentStatus = it.orderStatus
                        Log.d("MainActivity", "Order status changed to: ${currentStatus?.label}")

                        // Auto-stop tracking when status changes to ARRIVED
                        if (currentStatus == OrderStatus.ARRIVED) {
                            Log.d("MainActivity", "Order status is ARRIVED - automatically stopping location tracking")
                            stopLocationTrackingInternal()
                            Toast.makeText(this@MainActivity, "Tracking stopped - Doctor has arrived", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
    }

    private fun stopLocationTracking() {
        // Check current order status before stopping and revert if needed
        currentOrderId?.let { orderId ->
            revertOrderStatusIfNeeded(orderId)
        }

        stopLocationTrackingInternal()
    }

    private fun stopLocationTrackingInternal() {
        // Remove the order status listener
        orderStatusListener?.remove()
        orderStatusListener = null

        currentOrderId = null // Clear the current order ID
        locationTrackingManager.stopTracking()
        Log.d("MainActivity", "Location tracking stopped")
    }

    private fun revertOrderStatusIfNeeded(orderId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get the current order document
                val orderDoc = db.collection(Order.COLLECTION).document(orderId).get().await()
                val order = orderDoc.toObject(Order::class.java)

                order?.let {
                    // Get current status from the order
                    val currentStatus = it.orderStatus

                    // Only revert to ONGOING if current status is not ARRIVED
                    if (currentStatus != OrderStatus.ARRIVED) {
                        db.collection(Order.COLLECTION).document(orderId)
                            .update(
                                mapOf(
                                    Order.ORDER_STATUS to OrderStatus.ONGOING,
                                    Order.UPDATED_AT to Timestamp.now()
                                )
                            ).await()

                        Log.d("MainActivity", "Order status reverted to ONGOING for order: $orderId")
                        Log.d("MainActivity", "Previous status was: ${currentStatus?.label}")
                    } else {
                        Log.d("MainActivity", "Order status not reverted - already ARRIVED for order: $orderId")
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error reverting order status: ${e.message}", e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop tracking when app is destroyed and revert status if needed
        stopLocationTracking()
    }

    // Optional: Methods to control tracking from UI
    fun onStartTrackingClicked(orderId: String) {
        if (hasLocationPermissions()) {
            startLocationTracking(orderId)
        } else {
            requestLocationPermissions()
        }
    }

    fun onStopTrackingClicked() {
        stopLocationTracking()
    }
}