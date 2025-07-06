package org.d3ifcool.medisgo.ui.view_doctor

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.abidzakly.essentials.geolocation.AddressResult
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.ui.theme.AppLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

@Composable
fun ReadOnlyMapScreen(
    context: Context,
    viewModel: ReadOnlyMapViewModel,
    modifier: Modifier = Modifier,
    bottomPadding: Dp,
    showLocationDetails: Boolean = true,
    onNavigateBack: (() -> Unit)? = null
) {
    val data by viewModel.order
    val fetchStatus by viewModel.fetchStatus

    if (data != null)
        AppContainer.Default { innerPadding ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Read-only map view
                ReadOnlyOpenStreetMapView(
                    modifier = Modifier.fillMaxSize(),
                    addressResult = data!!.doctorLocation!!
                )

                // Location details overlay (optional)
                if (showLocationDetails) {
                    LocationDetailsOverlay(
                        address = data!!.doctorLocation!!,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }

                // Back button (optional)
                onNavigateBack?.let { backAction ->
                    Card(
                        onClick = backAction,
                        modifier = Modifier
                            .align(Alignment.TopStart)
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
                            tint = AppToscaColor
                        )
                    }
                }
            }
        }
    else if (fetchStatus == ResponseStatus.LOADING) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            AppLightBlueColor
                        )
                    )
                )
        ) {
            AppCircularLoading(useSpacer = false, color = BackButton)
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            AppLightBlueColor
                        )
                    )
                )
        ) {
            AppText.Regular16(text = "Data kosong", color = BackButton)
        }
    }
}

@Composable
fun ReadOnlyOpenStreetMapView(
    modifier: Modifier = Modifier,
    addressResult: AddressResult,
    zoomLevel: Double = 20.0
) {
    val context = LocalContext.current

    // Remember the MapView instance to avoid recreation
    val mapView = remember {
        // Configure OSMDroid
        Configuration.getInstance().apply {
            setUserAgentValue("MedisGo/1.0")
            // Set cache directory
            osmdroidBasePath = context.getExternalFilesDir(null)
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }

        MapView(context).apply {
            setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
            setMultiTouchControls(true) // Allow zoom and pan for better viewing
            setBuiltInZoomControls(false)

            // Disable scroll during touch to prevent conflicts
            setScrollableAreaLimitDouble(null)

            // Set location from addressResult
            val geoPoint = GeoPoint(addressResult.latitude, addressResult.longitude)
            controller.setCenter(geoPoint)
            controller.setZoom(zoomLevel)

            // Add marker for the address
            val marker = Marker(this).apply {
                position = geoPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = addressResult.name
                snippet = addressResult.displayName
                // Make marker more visible
                icon = context.getDrawable(R.drawable.doctor_holding_stuff)
            }

            overlays.add(marker)

            // Set reasonable zoom limits
            minZoomLevel = 3.0
            maxZoomLevel = 25.0
        }
    }

    // Clean up resources when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            // Update marker if addressResult changes
            map.overlays.removeAll { it is Marker }

            val geoPoint = GeoPoint(addressResult.latitude, addressResult.longitude)
            val marker = Marker(map).apply {
                position = geoPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = addressResult.name
                snippet = addressResult.displayName
                icon = context.getDrawable(R.drawable.doctor_human_pin)
            }

            map.overlays.add(marker)

            // Center map on the location
            map.controller.setCenter(geoPoint)
            if (map.zoomLevelDouble < zoomLevel) {
                map.controller.setZoom(zoomLevel)
            }

            // Refresh the map
            map.invalidate()
        }
    )
}

@Composable
fun MultiLocationReadOnlyMapView(
    modifier: Modifier = Modifier,
    addressResults: List<AddressResult>,
    centerLocation: AddressResult? = null,
    zoomLevel: Double = 12.0
) {
    val context = LocalContext.current

    // Remember the MapView instance to avoid recreation
    val mapView = remember {
        // Configure OSMDroid
        Configuration.getInstance().apply {
            setUserAgentValue("MedisGo/1.0")
            // Set cache directory
            osmdroidBasePath = context.getExternalFilesDir(null)
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }

        MapView(context).apply {
            setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)

            setScrollableAreaLimitDouble(null)

            // Set center location (use first address if centerLocation is null)
            val center = centerLocation ?: addressResults.firstOrNull()
            center?.let { address ->
                val geoPoint = GeoPoint(address.latitude, address.longitude)
                controller.setCenter(geoPoint)
                controller.setZoom(zoomLevel)
            }

            // Set reasonable zoom limits
            minZoomLevel = 3.0
            maxZoomLevel = 20.0
        }
    }

    // Clean up resources when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            // Clear existing markers
            map.overlays.removeAll { it is Marker }

            // Add markers for all addresses
            addressResults.forEach { addressResult ->
                val geoPoint = GeoPoint(addressResult.latitude, addressResult.longitude)
                val marker = Marker(map).apply {
                    position = geoPoint
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = addressResult.name
                    snippet = addressResult.displayName
                    icon = context.getDrawable(R.drawable.location_on)
                }
                map.overlays.add(marker)
            }

            // Set center location
            val center = centerLocation ?: addressResults.firstOrNull()
            center?.let { address ->
                val geoPoint = GeoPoint(address.latitude, address.longitude)
                map.controller.setCenter(geoPoint)
                if (map.zoomLevelDouble < zoomLevel) {
                    map.controller.setZoom(zoomLevel)
                }
            }

            // Refresh the map
            map.invalidate()
        }
    )
}

@Composable
private fun LocationDetailsOverlay(
    address: AddressResult,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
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
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Gray.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    AppText.Small15(
                        text = "Coordinates:",
                        fontWeight = FontWeight.SemiBold,
                        color = AppToscaColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AppText.Small15(
                        text = "Lat: ${String.format("%.6f", address.latitude)}, " +
                                "Lon: ${String.format("%.6f", address.longitude)}",
                        color = Color.Black
                    )
                }
            }
        }
    }
}

// Usage Examples:

// 1. Simple read-only map with single location
@Composable
fun UserLocationDisplayScreen(
    context: Context,
    userAddress: AddressResult,
    onNavigateBack: () -> Unit
) {
//    ReadOnlyMapScreen(
//        context = context,
//        addressResult = userAddress,
//        showLocationDetails = true,
//        onNavigateBack = onNavigateBack,
//        bottomPadding = 0.dp
//    )
}

// 2. Map view without overlay details (just the map)
@Composable
fun SimpleMapView(
    addressResult: AddressResult,
    modifier: Modifier = Modifier
) {
    ReadOnlyOpenStreetMapView(
        modifier = modifier,
        addressResult = addressResult,
        zoomLevel = 16.0
    )
}

// 3. Multiple locations map
@Composable
fun MultipleUsersLocationMap(
    usersAddresses: List<AddressResult>,
    centerOn: AddressResult? = null,
    modifier: Modifier = Modifier
) {
    MultiLocationReadOnlyMapView(
        modifier = modifier,
        addressResults = usersAddresses,
        centerLocation = centerOn,
        zoomLevel = 10.0
    )
}