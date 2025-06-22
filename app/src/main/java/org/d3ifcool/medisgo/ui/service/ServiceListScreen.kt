package org.d3ifcool.medisgo.ui.service

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgo.model.AddressResult
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue2Color
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue3Color
import org.d3ifcool.medisgosh.ui.theme.AppDoctorTypeColor
import org.d3ifcool.medisgosh.ui.theme.AppLightNavyColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus
import java.text.SimpleDateFormat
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
    addressResult: AddressResult,
    onAddressSynced: () -> Unit,
) {
    val fetchedData by viewModel.fetchedData
    val fetchStatus by viewModel.fetchStatus
    val userProfileData by viewModel.userProfileData
    var filteredData by remember { mutableStateOf(fetchedData) }
    var query by remember { mutableStateOf("") }
    var lastUpdatedTime by remember { mutableStateOf(Date()) }

    // Update timestamp whenever addressResult changes
    LaunchedEffect(addressResult) {
        lastUpdatedTime = Date()
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()
    var showLocationDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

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
                                if (!addressResult.name.isNullOrEmpty())
                                    showLocationDialog = true
                                else
                                    onAddressSynced()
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
                                if (addressResult.name.isNullOrEmpty())
                                    AppText.Small12(
                                        text = "Sesuaikan dengan lokasi anda",
                                        color = AppDarkBlue3Color,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                else
                                    AppText.Small12(
                                        text = addressResult.name,
                                        color = AppDarkBlue3Color,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                Spacer(Modifier)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp)
                            .clickable {
                                onAddressSynced()
                            },
                        horizontalArrangement = Arrangement.End,
                    ) {
                        AppText.Small12(
                            modifier = Modifier.padding(8.dp),
                            text = "Sesuaikan ulang alamat?\ntekan disini...",
                            color = AppDarkBlue2Color,
                            textAlign = TextAlign.End,
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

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
                                            } else {
                                                coroutineScope.launch {
                                                    FlashMessageHelper.showWarning(
                                                        snackbarHostState, coroutineScope,
                                                        "Harap isi data diri kamu dulu, yaa!"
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

@Composable
private fun ItemCard(
    modifier: Modifier = Modifier,
    user: User,
    onDetail: () -> Unit,
    onOrder: () -> Unit
) {
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.65f), // Consistent aspect ratio like WaterResultItem
        colors = cardColors(containerColor = AppLightNavyColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Image section with consistent sizing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Takes available space like WaterResultItem
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = user.photoUrl.toString(),
                    contentDescription = "Doctor's Profile Photo",
                    placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                    error = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                    contentScale = ContentScale.Crop, // Consistent with WaterResultItem
                    onLoading = {
                        imageLoadStatus = ResponseStatus.LOADING
                    },
                    onError = {
                        imageLoadStatus = ResponseStatus.FAILED
                    },
                    onSuccess = {
                        imageLoadStatus = ResponseStatus.SUCCESS
                    }
                )
            }

            // Content section with consistent padding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), // Consistent padding like WaterResultItem
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppText.Regular16(
                    text = user.name ?: "Tenaga Medis",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                AppText.Small14(
                    text = user.employeeData?.type ?: "Dokter",
                    color = AppDoctorTypeColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDetail,
                        modifier = Modifier.weight(1f),
                        colors = buttonColors(containerColor = AppToscaColor),
                        elevation = buttonElevation(defaultElevation = 5.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        AppText.Small12(
                            text = "Detail",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = onOrder,
                        modifier = Modifier.weight(1f),
                        colors = buttonColors(containerColor = AppToscaColor),
                        elevation = buttonElevation(defaultElevation = 5.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        AppText.Small12(
                            text = "Order",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomSearchBar(
    type: String,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val kbController = LocalSoftwareKeyboardController.current

    TextField(
        value = query,
        onValueChange = {
            query = it
            if (it.isEmpty()) {
                onSearch(it)
            }
        },
        placeholder = { Text("Mencari $type") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Icon"
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear search",
                    modifier = Modifier.clickable {
                        query = ""
                        onSearch("")
                    }
                )
            }
        },
        shape = RoundedCornerShape(50),
        colors = TextFieldDefaults.colors(
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch(query)
                kbController?.hide()
            },
        ),
        modifier = modifier
            .scale(.9f)
            .border(
                width = 1.dp,
                color = Color.Black.copy(alpha = 0.2f),
                shape = RoundedCornerShape(50)
            )
    )
}

@Composable
private fun LocationDialog(
    addressResult: AddressResult,
    lastUpdatedTime: Date,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = AppDarkBlue2Color,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lokasi Saat Ini",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppDarkBlue2Color
                )
            }
        },
        text = {
            Column {
                // Status Badge
                Surface(
                    color = AppDarkBlue2Color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.wrapContentWidth()
                ) {
                    Text(
                        text = "LAST-LOCATION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppDarkBlue2Color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Koordinat Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFF8F9FA),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    // Address
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Alamat",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult.displayName ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = AppDarkBlue2Color.copy(alpha = 0.1f)
                    )

                    // Latitude
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Latitude",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult.latitude?.toString() ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = 1.dp,
                        color = AppDarkBlue2Color.copy(alpha = 0.1f)
                    )

                    // Longitude
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Longitude",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkBlue2Color.copy(alpha = 0.7f)
                        )
                        Text(
                            text = addressResult.longitude?.toString() ?: "-",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlue2Color,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Timestamp
                Text(
                    text = "Terakhir diperbarui: ${
                        SimpleDateFormat(
                            "HH:mm:ss",
                            Locale.getDefault()
                        ).format(lastUpdatedTime)
                    }",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = AppDarkBlue2Color.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Tutup",
                    color = AppDarkBlue2Color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}