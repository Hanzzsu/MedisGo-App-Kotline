package org.d3ifcool.medisgo.ui.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.abidzakly.essentials.geolocation.AddressResult
import com.abidzakly.essentials.geolocation.NominatimHelperClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.FlashMessageHelper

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

// Custom Saver for List<AddressResult>
private val AddressResultListSaver = Saver<List<AddressResult>, List<Map<String, Any?>>>(
    save = { addressResults ->
        addressResults.map { addressResult ->
            mapOf(
                "name" to addressResult.name,
                "displayName" to addressResult.displayName,
                "latitude" to addressResult.latitude,
                "longitude" to addressResult.longitude
            )
        }
    },
    restore = { savedMaps ->
        savedMaps.map { savedMap ->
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
fun MapPickerScreen(
    context: Context,
    onNavigateBack: () -> Unit,
    onLocationSelected: (AddressResult) -> Unit,
    initialAddress: AddressResult? = null,
    modifier: Modifier = Modifier,
    bottomPadding: Dp,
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
    var searchResults by rememberSaveable(stateSaver = AddressResultListSaver) {
        mutableStateOf(emptyList<AddressResult>())
    }
    var showSearchDropdown by rememberSaveable { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val keyboardController = LocalSoftwareKeyboardController.current

    // Initialize NominatimHelperClient
    val nominatimClient = remember { NominatimHelperClient(context) }

    // Debounced search job
    var searchJob by remember { mutableStateOf<Job?>(null) }

    // Clean up client when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            searchJob?.cancel()
            nominatimClient.close()
        }
    }

    // Show bottom sheet when address is found
    LaunchedEffect(currentAddress) {
        if (currentAddress != null) {
            showBottomSheet = true
        }
    }

    // Debounced search effect
    LaunchedEffect(searchQuery) {
        searchJob?.cancel()

        if (searchQuery.length >= 3) {
            searchJob = coroutineScope.launch {
                delay(500) // Wait for 500ms after user stops typing

                isSearching = true
                try {
                    val results = nominatimClient.searchLocationsByName(searchQuery)
                    searchResults = results
                    showSearchDropdown = results.isNotEmpty()
                } catch (e: Exception) {
                    searchResults = emptyList()
                    showSearchDropdown = false
                } finally {
                    isSearching = false
                }
            }
        } else {
            searchResults = emptyList()
            showSearchDropdown = false
            isSearching = false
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
            // Full screen map - positioned at the bottom of the stack
            OpenStreetMapView(
                modifier = Modifier.fillMaxSize(),
                selectedLocation = selectedLocation,
                onLocationSelected = { lat, lon ->
                    selectedLocation = Pair(lat, lon)
                    showSearchDropdown = false
                    coroutineScope.launch {
                        try {
                            val result = nominatimClient.getAddress(lat, lon)
                            if (result.isSuccess) {
                                val addressResult = result.getOrNull()
                                if (addressResult != null) {
                                    currentAddress = addressResult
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

            // Search section with dropdown - positioned on top with proper z-index
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .zIndex(100f) // High z-index to ensure it's on top
            ) {
                // Search bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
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
                            onValueChange = { query ->
                                searchQuery = query
                                // Cancel previous search job when user types
                                searchJob?.cancel()
                            },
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
                                    keyboardController?.hide()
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

                // Search dropdown - positioned below search bar
                if (showSearchDropdown) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 72.dp), // Adjusted to position below search bar
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(8.dp)
                        ) {
                            if (searchResults.isNotEmpty())
                                items(searchResults.take(10)) { result ->
                                    SearchResultItem(
                                        result = result,
                                        onClick = {
                                            selectedLocation =
                                                Pair(result.latitude, result.longitude)
                                            currentAddress = result
                                            showSearchDropdown = false
                                            keyboardController?.hide()
                                        }
                                    )
                                }
                            else
                                item {
                                    SearchResultItem(
                                        result = null,
                                        onClick = {

                                        }
                                    )
                                }
                        }
                    }
                }
            }
            Card(
                onClick = onNavigateBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(y = 75.dp)
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = "Back",
                    modifier = Modifier
                        .padding(12.dp)
                        .size(24.dp),
                    tint = BackButton
                )
            }
            // Current location button - positioned with proper z-index
            FloatingActionButton(
                onClick = {
                    if (nominatimClient.areLocationPermissionsGranted()) {
                        isGettingCurrentLocation = true
                        coroutineScope.launch {
                            try {
                                val location = nominatimClient.getCurrentLocation()
                                selectedLocation = location
                                val result =
                                    nominatimClient.getAddress(location.first, location.second)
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
                    .size(56.dp)
                    .zIndex(50f), // Ensure it's above the map but below search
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
                    },
                    modifier = Modifier.zIndex(200f) // Highest z-index for modal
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
private fun SearchResultItem(
    result: AddressResult? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (result != null) {
                Icon(
                    painter = painterResource(R.drawable.location_on),
                    contentDescription = "Location",
                    tint = AppToscaColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    AppText.Small15(
                        text = result.name,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    AppText.Small15(
                        text = result.displayName,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    AppText.Small15(
                        text = "Alamat tidak ditemukan.",
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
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