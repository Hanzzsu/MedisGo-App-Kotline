package org.d3ifcool.medisgo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.abidzakly.ktornominatim.NominatimHelperClient
import com.firebase.ui.auth.AuthUI
import com.midtrans.sdk.corekit.core.MidtransSDK
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.model.AddressResult
import org.d3ifcool.medisgo.network.ApiService
import org.d3ifcool.medisgo.ui.app.ClientApp
import org.d3ifcool.medisgosh.RequestLocationPermissionUsingRememberLauncherForActivityResult
import org.d3ifcool.medisgosh.ui.theme.MedisGoShTheme


class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val api = ApiService.service
        val midtransSDK = MidtransSDK.getInstance()
        val authUi = AuthUI.getInstance()
        val nominatimHelper = NominatimHelperClient(this)
        setContent {
            val navController = rememberNavController()
            // State variables to manage location information and permission result text
            var locationText by remember { mutableStateOf("No location obtained.") }
            var addressResult by remember { mutableStateOf(AddressResult()) }
            var showUi by remember { mutableStateOf(false) }
            var permissionResultText by remember { mutableStateOf("Permission Granted...") }

            // Request location permission using a Compose function
            RequestLocationPermissionUsingRememberLauncherForActivityResult(
                onPermissionGranted = {
                    // Callback when permission is granted
                    showUi = true
                    permissionResultText = "Permission Granted..."
                    lifecycleScope.launch {
                        val result = nominatimHelper.getCurrentLocationAddress()
                        result.onSuccess { address ->
                            locationText = "Location: ${address.displayName}"
                            addressResult = AddressResult(
                                name = address.name,
                                displayName =
                                address.displayName,
                                latitude = address.latitude, longitude = address.longitude,
                            )
                        }
                        result.onFailure { exception ->
                            locationText = exception.localizedMessage ?: "Error getting location"
                        }
                    }
                },
                onPermissionDenied = {
                    // Callback when permission is denied
                    showUi = false
                    permissionResultText =
                        "Permintaan Akses ditolak. Mohon beri izin akses lokasi sebelum menggunakan aplikasi."
                },
            )

            MedisGoShTheme {
                ClientApp(
                    context = this,
                    showUi = showUi,
                    api = api,
                    midtransSDK = midtransSDK,
                    navController = navController,
                    addressResult = addressResult,
                    authUi = authUi,
                    onAddressSynced = {
                        addressResult = AddressResult(
                            name = "Loading...",
                            displayName = "Loading...",
                            latitude = null,
                            longitude = null,
                        )
                        lifecycleScope.launch {
                            val result = nominatimHelper.getCurrentLocationAddress()
                            result.onSuccess { address ->
                                locationText = "Location: ${address.displayName}"
                                addressResult = AddressResult(
                                    name = address.name,
                                    displayName =
                                    address.displayName,
                                    latitude = address.latitude, longitude = address.longitude,
                                )
                            }
                            result.onFailure { exception ->
                                locationText = exception.localizedMessage ?: "Error getting location"
                            }
                        }
                    }
                )
            }
        }
    }
}
