package org.d3ifcool.medisgo.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.d3ifcool.medisgo.R
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import java.io.File

@Composable
fun OpenStreetMapView(
    modifier: Modifier = Modifier,
    selectedLocation: Pair<Double, Double>?,
    onLocationSelected: (Double, Double) -> Unit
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

            // Disable scroll during touch to prevent conflicts
            setScrollableAreaLimitDouble(null)

            // Set default location (Jakarta, Indonesia)
            val defaultLocation = GeoPoint(-6.2088, 106.8456)
            controller.setCenter(defaultLocation)
            controller.setZoom(10.0)

            // Create a custom overlay for handling taps
            val tapOverlay = object : Overlay() {
                override fun onSingleTapConfirmed(
                    e: android.view.MotionEvent,
                    mapView: MapView
                ): Boolean {
                    // Only handle tap if it's not on UI elements
                    val projection = mapView.projection
                    val geoPoint = projection.fromPixels(
                        e.x.toInt(),
                        e.y.toInt()
                    ) as GeoPoint

                    // Add a small delay to ensure the tap is intentional
                    post {
                        onLocationSelected(geoPoint.latitude, geoPoint.longitude)
                    }
                    return true
                }

                override fun onLongPress(
                    e: android.view.MotionEvent,
                    mapView: MapView
                ): Boolean {
                    // Handle long press for more precise location selection
                    val projection = mapView.projection
                    val geoPoint = projection.fromPixels(
                        e.x.toInt(),
                        e.y.toInt()
                    ) as GeoPoint

                    onLocationSelected(geoPoint.latitude, geoPoint.longitude)
                    return true
                }
            }

            overlays.add(tapOverlay)

            // Set minimum zoom to prevent over-zooming out
            minZoomLevel = 3.0
            maxZoomLevel = 20.0
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            // Clear existing markers
            map.overlays.removeAll { it is Marker }

            // Add new marker if location is selected
            selectedLocation?.let { (lat, lon) ->
                val geoPoint = GeoPoint(lat, lon)
                val marker = Marker(map).apply {
                    position = geoPoint
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Selected Location"
                    // Make marker more visible
                    icon = context.getDrawable(org.d3ifcool.medisgosh.R.drawable.location_on)
                }

                map.overlays.add(marker)

                // Animate to the selected location
                map.controller.animateTo(geoPoint)
                if (map.zoomLevelDouble < 15.0) {
                    map.controller.setZoom(15.0)
                }
            }

            // Ensure the map is refreshed
            map.invalidate()
        }
    )
}