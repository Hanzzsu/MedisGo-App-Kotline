package org.d3ifcool.medisgo.ui.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.abidzakly.essentials.geolocation.AddressResult
import com.abidzakly.essentials.geolocation.NominatimHelperClient
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.ResponseStatus

// Custom Saver for AddressResult
private val AddressResultSaver = Saver<AddressResult?, Map<String, Any?>>(
    save = { addressResult ->
        if (addressResult != null) {
            mapOf(
                "name" to addressResult.name,
                "displayName" to addressResult.displayName,
                "latitude" to addressResult.latitude,
                "longitude" to addressResult.longitude
            )
        } else {
            emptyMap()
        }
    },
    restore = { savedMap ->
        if (savedMap.isEmpty()) {
            null
        } else {
            AddressResult(
                name = savedMap["name"] as String,
                displayName = savedMap["displayName"] as String,
                latitude = savedMap["latitude"] as Double,
                longitude = savedMap["longitude"] as Double
            )
        }
    }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenMapPage(
    context: Context,
    onNavigateBack: () -> Unit,
    onLocationSelected: (AddressResult) -> Unit,
    initialAddress: AddressResult? = null
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var currentAddress by rememberSaveable(stateSaver = AddressResultSaver) {
        mutableStateOf(initialAddress)
    }
    var selectedLocation by rememberSaveable {
        mutableStateOf(
            initialAddress?.let { Pair(it.latitude, it.longitude) }
        )
    }
    var isGettingCurrentLocation by rememberSaveable { mutableStateOf(false) }
    var isSearching by rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // Initialize NominatimHelperClient
    val nominatimClient = remember { NominatimHelperClient(context) }

    // Clean up client when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            nominatimClient.close()
        }
    }

    // Show bottom sheet when address is found
    LaunchedEffect(currentAddress) {
        if (currentAddress != null) {
            showBottomSheet = true
        }
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top Bar
//                AppTopBar(
//                    modifier = Modifier.padding(horizontal = 16.dp),
//                    imageUrl = "",
//                    state = ResponseStatus.IDLE,
//                    hideUserPicture = true,
//                    title = "Select Location",
//                    onNavigateBack = onNavigateBack
//                )

                // Search bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = "Search",
                            modifier = Modifier.size(20.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium,
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search location...",
                                        color = Color.Gray,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                innerTextField()
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (searchQuery.isNotEmpty()) {
                                        isSearching = true
                                        coroutineScope.launch {
                                            try {
                                                val result = nominatimClient.searchLocationByName(searchQuery)
                                                if (result != null) {
                                                    selectedLocation = Pair(result.latitude, result.longitude)
                                                    currentAddress = result
                                                    searchQuery = result.name
                                                } else {
                                                    FlashMessageHelper.showWarning(
                                                        snackbarHostState, coroutineScope,
                                                        "Location not found"
                                                    )
                                                }
                                            } catch (e: Exception) {
                                                FlashMessageHelper.showWarning(
                                                    snackbarHostState, coroutineScope,
                                                    "Error searching location: ${e.message}"
                                                )
                                            }
                                            isSearching = false
                                        }
                                    }
                                }
                            )
                        )
                        if (isSearching) {
                            Spacer(modifier = Modifier.width(8.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AppToscaColor
                            )
                        }
                    }
                }

                // Full screen map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    OpenStreetMapView(
                        modifier = Modifier.fillMaxSize(),
                        selectedLocation = selectedLocation,
                        onLocationSelected = { lat, lon ->
                            selectedLocation = Pair(lat, lon)
                            coroutineScope.launch {
                                try {
                                    val result = nominatimClient.getAddress(lat, lon)
                                    if (result.isSuccess) {
                                        val addressResult = result.getOrNull()
                                        if (addressResult != null) {
                                            currentAddress = addressResult
                                            searchQuery = addressResult.name
                                        }
                                    }
                                } catch (e: Exception) {
                                    FlashMessageHelper.showWarning(
                                        snackbarHostState, coroutineScope,
                                        "Error getting address: ${e.message}"
                                    )
                                }
                            }
                        }
                    )

                    // Current location button
                    FloatingActionButton(
                        onClick = {
                            if (nominatimClient.areLocationPermissionsGranted()) {
                                isGettingCurrentLocation = true
                                coroutineScope.launch {
                                    try {
                                        val location = nominatimClient.getCurrentLocation()
                                        selectedLocation = location
                                        val result = nominatimClient.getAddress(location.first, location.second)
                                        if (result.isSuccess) {
                                            val addressResult = result.getOrNull()
                                            if (addressResult != null) {
                                                currentAddress = addressResult
                                                searchQuery = addressResult.name
                                            }
                                        }
                                    } catch (e: Exception) {
                                        FlashMessageHelper.showWarning(
                                            snackbarHostState, coroutineScope,
                                            "Error getting current location: ${e.message}"
                                        )
                                    }
                                    isGettingCurrentLocation = false
                                }
                            } else {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Location permission not granted"
                                )
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .size(56.dp),
                        containerColor = AppToscaColor,
                        contentColor = Color.White
                    ) {
                        if (isGettingCurrentLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.my_location),
                                contentDescription = "Current Location",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Modal Bottom Sheet for address details
            if (showBottomSheet && currentAddress != null) {
                ModalBottomSheet(
                    onDismissRequest = {
                        showBottomSheet = false
                    },
                    sheetState = bottomSheetState,
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .width(32.dp)
                                .height(4.dp)
                                .background(
                                    color = Color.Gray.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                    }
                ) {
                    LocationDetailsBottomSheet(
                        address = currentAddress!!,
                        onSaveLocation = { address ->
                            onLocationSelected(address)
                            showBottomSheet = false
                        },
                        onCancel = {
                            showBottomSheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationDetailsBottomSheet(
    address: AddressResult,
    onSaveLocation: (AddressResult) -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        // Title
        AppText.Small15(
            text = "Location Details",
            fontWeight = FontWeight.Bold,
            color = AppToscaColor,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Location Icon and Name
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.location_on),
                contentDescription = "Location",
                tint = AppToscaColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                AppText.Small15(
                    text = address.name,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                AppText.Small15(
                    text = address.displayName,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Coordinates
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.Gray.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                AppText.Small15(
                    text = "Coordinates:",
                    fontWeight = FontWeight.SemiBold,
                    color = AppToscaColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppText.Small15(
                    text = "Latitude: ${String.format("%.6f", address.latitude)}",
                    color = Color.Black
                )
                AppText.Small15(
                    text = "Longitude: ${String.format("%.6f", address.longitude)}",
                    color = Color.Black
                )
            }
        }

        // Buttons
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cancel button
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray.copy(alpha = 0.2f),
                    contentColor = Color.Gray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                AppText.Small15(
                    text = "Cancel",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Save button
            Button(
                onClick = { onSaveLocation(address) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppToscaColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                AppText.Small15(
                    text = "Save Location",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Add some bottom padding for better UX
        Spacer(modifier = Modifier.height(16.dp))
    }
}