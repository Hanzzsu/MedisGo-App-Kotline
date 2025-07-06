package org.d3ifcool.medisgo.ui.profile

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.abidzakly.essentials.geolocation.NominatimHelperClient
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.model.AddressResult
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.osmdroid.config.Configuration
import java.io.File

enum class PagesStep {
    firstPage,
    secondPage,
    thirdPage,
    fourthPage,
    lastPage,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileOnboardingScreen(
    context: Context,
    profileData: User? = null,
    modifier: Modifier = Modifier,
    topPadding: Dp,
    bottomPadding: Dp,
    navController: NavHostController,
    isLoading: Boolean,
    viewModel: ProfileViewModel,
) {
    var currentPage by rememberSaveable { mutableStateOf(PagesStep.firstPage) }
    val state = rememberPullToRefreshState()
    val coroutineScope = rememberCoroutineScope()
    var bitmap: Bitmap? by rememberSaveable { mutableStateOf(null) }
    val submissionStatus by viewModel.submissionStatus

    var isRefreshing by rememberSaveable { mutableStateOf(false) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(300)
            isRefreshing = false
        }
    }

    var finalName by rememberSaveable { mutableStateOf("") }
    var finalDate by rememberSaveable { mutableStateOf("") }
    var finalGender by rememberSaveable { mutableStateOf("") }
    var finalContact by rememberSaveable { mutableStateOf("") }
    var finalAddress by rememberSaveable { mutableStateOf<AddressResult?>(null) }

    val snackbarHostState = rememberSnackbarHostState()

    LaunchedEffect(profileData) {
        if (profileData != null) {
            finalName = profileData.name ?: ""
        }
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = state,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                item {
                    AppTopBar(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        imageUrl = "",
                        state = ResponseStatus.IDLE,
                        hideUserPicture = true,
                    )
                }
                item {
                    if (currentPage != PagesStep.thirdPage)
                        Spacer(Modifier.height(100.dp))
                    else
                        Spacer(Modifier.height(20.dp))
                }
                item {
                    when (currentPage) {
                        PagesStep.firstPage -> {
                            FirstPage {
                                currentPage = PagesStep.secondPage
                            }
                        }

                        PagesStep.secondPage -> {
                            SecondPage(
                                finalName = finalName,
                                finalDate = finalDate,
                                context = context,
                                bitmap = bitmap,
                                snackbarHostState = snackbarHostState,
                                coroutineScope = coroutineScope,
                                onBitmapChanged = { bitmap = it },
                            ) { name, selectedDate ->
                                currentPage = PagesStep.thirdPage
                                finalName = name
                                finalDate = selectedDate
                            }
                        }

                        PagesStep.thirdPage -> {
                            ThirdPage(
                                snackbarHostState = snackbarHostState,
                                coroutineScope = coroutineScope,
                                context = context,
                                bitmap = bitmap,
                                address = finalAddress,
                                onBitmapChanged = { bitmap = it },
                                onBack = { address ->
                                    currentPage = PagesStep.secondPage
                                    finalAddress = address

                                }
                            ) { address ->
                                currentPage = PagesStep.fourthPage
                                finalAddress = address
                            }
                        }

                        PagesStep.fourthPage -> {
                            FourthPage(
                                snackbarHostState = snackbarHostState,
                                coroutineScope = coroutineScope,
                                finalGender = finalGender,
                                finalContact = finalContact,
                                context = context,
                                bitmap = bitmap,
                                onBitmapChanged = { bitmap = it },
                                onBack = { gender, contact ->
                                    currentPage = PagesStep.thirdPage
                                    finalGender = gender
                                    finalContact = contact
                                }
                            ) { gender, contact ->
                                currentPage = PagesStep.lastPage
                                finalGender = gender
                                finalContact = contact
                            }
                        }

                        PagesStep.lastPage -> {
                            LastPage(
                                isLoading = submissionStatus == ResponseStatus.LOADING,
                            ) {
                                val userData = User(
                                    name = finalName,
                                    dateOfBirth = finalDate,
                                    address = finalAddress?.displayName,
                                    gender = finalGender,
                                    phoneNumber = finalContact,
                                    role = User.CLIENT_ROLE,
                                    employeeData = null,
                                    hasDoneOnboarding = true,
                                )
                                viewModel.editProfile(userData, bitmap)
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(bottomPadding + 24.dp))
                }
            }
        }
    }
}

@Composable
private fun FirstPage(onNextPage: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = Modifier.size(307.dp),
            painter = painterResource(org.d3ifcool.medisgo.R.drawable.doctor_illustration),
            contentDescription = null,
        )
        Spacer(Modifier.height(32.dp))
        AppText.Small15(
            text = "Untuk menggunakan fitur ini, pastikan data profil Anda sudah lengkap. Yuk, lengkapi sekarang agar pengalaman Anda lebih optimal!",
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        CustomBerikutnyaButton(
            isCentered = true
        ) {
            onNextPage()
        }
    }
}

@Composable
private fun SecondPage(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    finalName: String,
    finalDate: String,
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
    onNextPage: (String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(finalName) }
    var selectedDate by rememberSaveable { mutableStateOf(finalDate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Profile section
        CustomProfileSection(
            context = context,
            bitmap = bitmap,
            onBitmapChanged = onBitmapChanged
        )

        Spacer(Modifier.height(20.dp))

        // Name and Date inputs
        AppInput.WithLabel(
            isTextOnly = true,
            isRequired = true,
            imeAction = ImeAction.Next,
            label = "Name",
            value = name,
            placeHolder = "Your Name",
            placeHolderColor = Color.Gray.copy(alpha = .8f),
        ) {
            name = it
        }

        Spacer(Modifier.height(12.dp))

        AppInput.DatePicker(
            isRequired = true,
            label = "Date of Birth",
            value = selectedDate,
            placeHolder = "Select Date",
            testTag = "",
            placeHolderColor = Color.Gray.copy(alpha = .8f),
        ) {
            selectedDate = it
        }

        Spacer(Modifier.height(20.dp))

        // Continue button
        CustomBerikutnyaButton(
            isEnabled = name.isNotEmpty() && selectedDate.isNotEmpty(),
            isCentered = true,
        ) {
            if (name.isNotEmpty() && selectedDate.isNotEmpty()) {
                onNextPage(name, selectedDate)
            } else {
                showWarningFlash(snackbarHostState, coroutineScope)
            }
        }
    }
}

@Composable
private fun CustomProfileSection(
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        onBitmapChanged(MediaUtils.getCroppedImage(context.contentResolver, it))
    }

    if (bitmap != null)
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
        )
    else Image(
        modifier = Modifier.size(100.dp),
        imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
        contentDescription = null
    )
    IconButton(
        onClick = {
            val options = CropImageContractOptions(
                null, CropImageOptions(
                    imageSourceIncludeGallery = true,
                    imageSourceIncludeCamera = false,
                    fixAspectRatio = true,
                    outputCompressQuality = 50,
                )
            )
            launcher.launch(options)
        }
    ) {
        Icon(
            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.camera),
            contentDescription = "Avatar Option Button",
            tint = Color.Gray,
        )
    }
}

@Composable
private fun OpenStreetMapView(
    modifier: Modifier = Modifier,
    selectedLocation: Pair<Double, Double>?,
    onLocationSelected: (Double, Double) -> Unit
) {
    AndroidView(
        factory = { context ->
            // Configure OSMDroid
            Configuration.getInstance().apply {
                setUserAgentValue("MedisGo/1.0")
                // Set cache directory
                osmdroidBasePath = context.getExternalFilesDir(null)
                osmdroidTileCache = File(osmdroidBasePath, "tiles")
            }

            org.osmdroid.views.MapView(context).apply {
                setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                setBuiltInZoomControls(false)

                // Set default location (Jakarta, Indonesia)
                val defaultLocation = org.osmdroid.util.GeoPoint(-6.2088, 106.8456)
                controller.setCenter(defaultLocation)
                controller.setZoom(10.0)

                // Handle map tap
                overlays.add(object : org.osmdroid.views.overlay.Overlay() {
                    override fun onSingleTapConfirmed(
                        e: android.view.MotionEvent,
                        mapView: org.osmdroid.views.MapView
                    ): Boolean {
                        val projection = mapView.projection
                        val geoPoint = projection.fromPixels(
                            e.x.toInt(),
                            e.y.toInt()
                        ) as org.osmdroid.util.GeoPoint
                        onLocationSelected(geoPoint.latitude, geoPoint.longitude)
                        return true
                    }
                })
                post {
                    invalidate()
                }
            }
        },
        modifier = modifier,
        update = { mapView ->
            mapView.overlays.removeAll { it is org.osmdroid.views.overlay.Marker }

            selectedLocation?.let { (lat, lon) ->
                val geoPoint = org.osmdroid.util.GeoPoint(lat, lon)
                val marker = org.osmdroid.views.overlay.Marker(mapView).apply {
                    position = geoPoint
                    setAnchor(
                        org.osmdroid.views.overlay.Marker.ANCHOR_CENTER,
                        org.osmdroid.views.overlay.Marker.ANCHOR_BOTTOM
                    )
                    title = "Selected Location"
                }
                mapView.overlays.add(marker)
                mapView.controller.animateTo(geoPoint)
                mapView.controller.setZoom(15.0)
            }

            mapView.invalidate()
        }
    )
}

@Composable
private fun ThirdPage(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    context: Context,
    address: AddressResult?,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
    onBack: (AddressResult?) -> Unit,
    onNextPage: (AddressResult?) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var currentAddress by rememberSaveable { mutableStateOf(address) }
    var selectedLocation by rememberSaveable { mutableStateOf<Pair<Double, Double>?>(null) }
    var isGettingCurrentLocation by rememberSaveable { mutableStateOf(false) }
    var isSearching by rememberSaveable { mutableStateOf(false) }

    // Initialize NominatimHelperClient
    val nominatimClient = remember { NominatimHelperClient(context) }

    // Clean up client when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            nominatimClient.close()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Map section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Gray.copy(alpha = 0.1f))
        ) {
            // Search bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .zIndex(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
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
                                            val result =
                                                nominatimClient.searchLocationByName(searchQuery)
                                            if (result != null) {
                                                selectedLocation =
                                                    Pair(result.latitude, result.longitude)
                                                currentAddress = AddressResult(
                                                    name = result.name,
                                                    displayName = result.displayName,
                                                    latitude = result.latitude,
                                                    longitude = result.longitude,
                                                )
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

            // OpenStreetMap View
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
                                    currentAddress = AddressResult(
                                        name = addressResult.name,
                                        displayName = addressResult.displayName,
                                        latitude = addressResult.latitude,
                                        longitude = addressResult.longitude,
                                    )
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
                                val result =
                                    nominatimClient.getAddress(location.first, location.second)
                                if (result.isSuccess) {
                                    val addressResult = result.getOrNull()
                                    if (addressResult != null) {
                                        currentAddress = AddressResult(
                                            name = addressResult.name,
                                            displayName = addressResult.displayName,
                                            latitude = addressResult.latitude,
                                            longitude = addressResult.longitude,
                                        )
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
                    .size(48.dp),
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

        // Address display
        if (currentAddress != null) {
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    AppText.Small15(
                        text = "Selected Location:",
                        fontWeight = FontWeight.Bold,
                        color = AppToscaColor
                    )
                    Spacer(Modifier.height(8.dp))
                    AppText.Small15(
                        text = currentAddress?.displayName ?: "-",
                        color = Color.Black
                    )
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        CustomBerikutnyaButton(
            isEnabled = currentAddress != null,
            useBackButton = true,
            onBack = { onBack(currentAddress) },
        ) {
            onNextPage(currentAddress)
        }
    }
}

@Composable
private fun FourthPage(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    finalGender: String,
    finalContact: String,
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
    onBack: (String, String) -> Unit,
    onNextPage: (String, String) -> Unit
) {
    var selectedGender by rememberSaveable { mutableStateOf(finalGender) }
    var contact by rememberSaveable { mutableStateOf(finalContact) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CustomFormWithProfile(
            enabled = selectedGender.isNotEmpty() && contact.isNotEmpty(),
            useBackButton = true,
            context = context,
            bitmap = bitmap,
            onBitmapChanged = onBitmapChanged,
            onBack = {
                onBack(selectedGender, contact)
            },
            onNextPage = {
                onNextPage(selectedGender, contact)
            }
        ) {
            AppInput.Dropdown(
                isRequired = true,
                label = "Gender",
                initialValue = selectedGender,
                dropdownItems = listOf("Male", "Female"),
                placeHolder = "Your Gender",
            ) {
                selectedGender = it
            }
            AppInput.IsDigitOnly(
                isRequired = true,
                imeAction = ImeAction.Done,
                label = "Contact",
                value = contact,
                placeHolder = "Phone Number",
                placeHolderColor = Color.Gray.copy(alpha = .8f),
            ) {
                contact = it
            }
        }
    }
}

@Composable
private fun LastPage(
    isLoading: Boolean = false,
    onNextPage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = Modifier.size(198.dp),
            painter = painterResource(R.drawable.checklist_blue),
            contentDescription = null,
        )
        Spacer(Modifier.height(32.dp))
        AppText.Small15(
            text = "Yeay! Biodata Anda berhasil disimpan. Terima kasih sudah melengkapi data Anda!",
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        CustomBerikutnyaButton(
            isLoading = isLoading,
            isCentered = true,
        ) {
            onNextPage()
        }
    }
}

@Composable
private fun CustomFormWithProfile(
    context: Context,
    bitmap: Bitmap? = null,
    useBackButton: Boolean = false,
    enabled: Boolean = false,
    onBitmapChanged: (Bitmap?) -> Unit,
    onBack: () -> Unit = {},
    onNextPage: () -> Unit,
    forms: @Composable () -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        onBitmapChanged(MediaUtils.getCroppedImage(context.contentResolver, it))
    }
    if (bitmap != null)
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
        )
    else Image(
        modifier = Modifier.size(100.dp),
        imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
        contentDescription = null
    )
    IconButton(
        onClick = {
            val options = CropImageContractOptions(
                null, CropImageOptions(
                    imageSourceIncludeGallery = true,
                    imageSourceIncludeCamera = false,
                    fixAspectRatio = true,
                    outputCompressQuality = 50,
                )
            )
            launcher.launch(options)
        }
    ) {
        Icon(
            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.camera),
            contentDescription = "Avatar Option Button",
            tint = Color.Gray,
        )
    }
    Spacer(Modifier.height(32.dp))
    forms()
    Spacer(Modifier.height(32.dp))
    CustomBerikutnyaButton(
        isEnabled = enabled,
        useBackButton = useBackButton,
        onBack = onBack,
    ) {
        onNextPage()
    }
}

// Modified Continue button to support enabled state
@Composable
private fun CustomBerikutnyaButton(
    isLoading: Boolean = false,
    useBackButton: Boolean = false,
    isCentered: Boolean = false,
    isEnabled: Boolean = true,
    onBack: () -> Unit = {},
    onNextPage: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCentered && !useBackButton) Arrangement.Center else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (useBackButton) {
            Button(
                modifier = Modifier.width(130.dp),
                onClick = onBack,
                colors = buttonColors(containerColor = AppToscaColor),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                AppText.Small15(
                    text = "Kembali",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(20.dp))
        }
        Button(
            modifier = Modifier.width(130.dp),
            onClick = onNextPage,
            enabled = isEnabled,
            colors = buttonColors(
                containerColor = if (isEnabled) AppToscaColor else Color.Gray,
                disabledContainerColor = Color.Gray
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            if (isLoading)
                AppCircularLoading(useSpacer = false)
            else
                AppText.Small15(
                    text = "Lanjutkan",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
        }
    }
}

private fun showWarningFlash(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope
) {
    FlashMessageHelper.showWarning(
        snackbarHostState, coroutineScope,
        "Harap lengkapi semua data.",
    )
}