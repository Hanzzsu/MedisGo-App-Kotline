package org.d3ifcool.medisgo.ui.service

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue2Color
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue3Color
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ServiceListScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser?,
    topPadding: Dp,
    bottomPadding: Dp,
    navController: NavHostController,
    viewModel: ServiceListViewModel,
    locationVm: LocationViewModel,
    addressResult: AddressResult? = null,
    hasPermission: Boolean,
    onPermissionChanged: (Boolean) -> Unit = {},
    onAddressSynced: () -> Unit = {},
) {
    val context = LocalContext.current
//    var hasPermission by remember {
//        mutableStateOf(
//            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
//                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
//        )
//    }
    val fetchedData by viewModel.fetchedData
    val fetchStatus by viewModel.fetchStatus
    val userProfileData by viewModel.userProfileData

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()
    var showLocationDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    var filteredData by remember { mutableStateOf(fetchedData) }
    var isAbleToSync by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var lastUpdatedTime by remember { mutableStateOf(Date()) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        val arePermissionsGranted = permissionsMap.values.reduce { acc, next ->
            acc && next
        }

        if (arePermissionsGranted) {
            onPermissionChanged(true)
            if (isAbleToSync) {
                onAddressSynced()
                isAbleToSync = false
            }
        } else {
            onPermissionChanged(true)
        }
    }

    // Update timestamp whenever addressResult changes
    LaunchedEffect(addressResult) {
        lastUpdatedTime = Date()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && addressResult?.name.isNullOrEmpty()) {
            onAddressSynced()
        }
    }

    LaunchedEffect(isAbleToSync) {
        if (!isAbleToSync) {
            delay(1000L)
            isAbleToSync = true
        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(300)
            viewModel.observeList()
            isRefreshing = false
        }
    }
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    if (showLocationDialog) {
        LocationDialog(
            addressResult = addressResult,
            lastUpdatedTime = lastUpdatedTime,
            onDismiss = { showLocationDialog = false }
        )
    }

    LaunchedEffect(fetchedData, selectedTabIndex, query) {
        if (!fetchedData.isNullOrEmpty()) {
            val baseFiltered = when (selectedTabIndex) {
                0 -> fetchedData?.filter {
                    it.employeeData?.type?.lowercase(Locale.getDefault())
                        ?.contains("dokter") == true
                }

                1 -> fetchedData?.filter {
                    it.employeeData?.type?.lowercase(Locale.getDefault())
                        ?.contains("perawat") == true
                }

                2 -> fetchedData?.filter {
                    it.employeeData?.type?.lowercase(Locale.getDefault())
                        ?.contains("fisioterapi") == true
                }

                3 -> fetchedData?.filter {
                    it.employeeData?.type?.lowercase(Locale.getDefault())?.contains("bidan") == true
                }

                else -> fetchedData
            }

            filteredData = baseFiltered?.filter {
                val name = it.name?.lowercase(Locale.getDefault()) ?: ""
                val type = it.employeeData?.type?.lowercase(Locale.getDefault()) ?: ""
                val queryLower = query.lowercase(Locale.getDefault())
                name.contains(queryLower) || type.contains(queryLower)
            }
            if (filteredData?.isEmpty() == true) {
                val type = when (selectedTabIndex) {
                    0 -> "Dokter Spesialis"
                    1 -> "Perawat"
                    2 -> "Dokter Fisioterapi"
                    3 -> "Bidan"
                    else -> ""
                }
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    "$type tidak ditemukan",
                )
            }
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
                .padding(top = innerPadding.calculateTopPadding()),
            state = state,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                // Header Section
                item {
                    AppTopBar(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        imageUrl = user?.photoUrl.toString(),
                        state = imageLoadStatus,
                        onStateChange = { imageLoadStatus = it }
                    ) {
                        AppHelper.navigate(navController, Screen.General.Profile.route)
                    }
                }
                item {
                    Spacer(Modifier.height(30.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppText.Medium18(
                            text = "KATEGORI TENAGA\nMEDIS",
                            fontWeight = FontWeight.ExtraBold,
                            color = AppDarkBlue2Color
                        )
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (!addressResult?.name.isNullOrEmpty())
                                    navController.navigate(Screen.Map.ROUTE)
//                                    showLocationDialog = true
                                else
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                            },
                            border = BorderStroke(width = 2.dp, color = AppDarkBlue3Color)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(org.d3ifcool.medisgosh.R.drawable.logos_google_maps),
                                    contentDescription = null,
                                    tint = Color.Unspecified
                                )
                                if (addressResult?.name.isNullOrEmpty())
                                    AppText.Small12(
                                        text = "Sesuaikan dengan lokasi anda",
                                        color = AppDarkBlue3Color,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                else
                                    AppText.Small12(
                                        text = addressResult?.name ?: "-",
                                        color = AppDarkBlue3Color,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                Spacer(Modifier)
                            }
                        }
                    }
//                    Spacer(Modifier.height(8.dp))
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 15.dp)
//                            .then(if (isAbleToSync) Modifier.clickable {
//                                locationPermissionLauncher.launch(
//                                    arrayOf(
//                                        Manifest.permission.ACCESS_FINE_LOCATION,
//                                        Manifest.permission.ACCESS_COARSE_LOCATION
//                                    )
//                                )
//                            } else Modifier),
//                        horizontalArrangement = Arrangement.End,
//                    ) {
//                        AppText.Small12(
//                            modifier = Modifier.padding(8.dp),
//                            text = "Sesuaikan ulang alamat?\ntekan disini...",
//                            color = AppDarkBlue2Color,
//                            textAlign = TextAlign.End,
//                        )
//                    }
                    Spacer(Modifier.height(20.dp))
                }
                if (!hasPermission) {
                    item {
                        Box(
                            modifier = Modifier
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppText.Small14(
                                text = "Anda belum mengaktifkan izin lokasi.\nKlik pada tombol 'Sesuaikan dengan lokasi anda' untuk melanjutkan",
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    // Tabs Section
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(4) { index ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(if (selectedTabIndex == index) AppToscaColor else Color.White)
                                ) {
                                    Tab(
                                        selected = selectedTabIndex == index,
                                        onClick = { selectedTabIndex = index },
                                        text = {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    painter = when (index) {
                                                        0 -> painterResource(R.drawable.dokter_category)
                                                        1 -> painterResource(R.drawable.perawat_category)
                                                        2 -> painterResource(R.drawable.fisioterapi_category)
                                                        3 -> painterResource(R.drawable.bidan_category)
                                                        else -> painterResource(R.drawable.perawat_category)
                                                    },
                                                    contentDescription = null,
                                                    tint = Color.Unspecified
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                AppText.Custom(
                                                    fontSize = 14.sp,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    text = when (index) {
                                                        0 -> "DOKTER"
                                                        1 -> "PERAWAT"
                                                        2 -> "FISIOTERAPI"
                                                        3 -> "BIDAN"
                                                        else -> ""
                                                    },
                                                    color = AppDarkBlue2Color,
                                                    fontWeight = FontWeight.Black,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        },
                                        selectedContentColor = if (index == 0) AppToscaColor else AppBlueColor
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    // Search Bar Section
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            CustomSearchBar(
                                type = when (selectedTabIndex) {
                                    0 -> "Dokter Spesialis"
                                    1 -> "Perawat"
                                    2 -> "Dokter Fisioterapi"
                                    3 -> "Bidan"
                                    else -> ""
                                },
                                onSearch = {
                                    query = it
                                }
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    // Content Section
                    item {
                        when (fetchStatus) {
                            ResponseStatus.LOADING -> {
                                AppCircularLoading(
                                    color = Color.Black,
                                    useSpacer = false
                                )
                            }

                            ResponseStatus.SUCCESS -> {
                                if (!filteredData.isNullOrEmpty()) {
                                    LazyVerticalGrid(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(
                                                // Calculate height based on grid items and aspect ratio
                                                ((filteredData!!.size + 1) / 2) * 350.dp
                                            ),
                                        columns = GridCells.Fixed(2),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(8.dp),
                                        userScrollEnabled = false
                                    ) {
                                        items(filteredData!!) {
                                            ItemCard(user = it, onDetail = {
                                                AppHelper.navigate(
                                                    navController = navController,
                                                    Screen.Client.ServiceDetail.withData(id = it.id!!)
                                                )
                                            }) {
                                                if (userProfileData?.hasDoneOnboarding == true) {
                                                    AppHelper.navigate(
                                                        navController = navController,
                                                        Screen.Client.FillOrder.withData(id = it.id!!)
                                                    )
                                                } else if (addressResult == null || (addressResult?.latitude
                                                        ?: 0.0) < 0.0 && (addressResult?.longitude
                                                        ?: 0.0) < 0.0
                                                ) {
                                                    coroutineScope.launch {
                                                        FlashMessageHelper.showWarning(
                                                            snackbarHostState, coroutineScope,
                                                            "Harap pilih alamat dulu, yaa!"
                                                        )
                                                        delay(1000L)
                                                        AppHelper.navigate(
                                                            navController,
                                                            Screen.Map.ROUTE
                                                        )
                                                    }
                                                } else {
                                                    coroutineScope.launch {
                                                        FlashMessageHelper.showWarning(
                                                            snackbarHostState, coroutineScope,
                                                            "Harap isi data diri kamu dulu, yaa!"
                                                        )
                                                        delay(1000L)
                                                        AppHelper.navigate(
                                                            navController,
                                                            Screen.General.Profile.route
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(50.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        AppText.Regular16(
                                            text = "Daftar tenaga medis masih kosong",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            ResponseStatus.FAILED -> {
                                AppText.Large24(text = "Daftar tenaga medis masih kosong")
                            }

                            else -> null
                        }
                    }

                    item {
                        Spacer(Modifier.height(bottomPadding))
                    }
                }
            }

        }
    }
}


