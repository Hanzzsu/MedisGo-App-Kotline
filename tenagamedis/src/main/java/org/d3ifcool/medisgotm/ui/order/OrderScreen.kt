package org.d3ifcool.medisgotm.ui.order

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput.Companion.DateRangePickerDialog
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppLightNavyColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.AppHelper.Companion.openGoogleMaps
import org.d3ifcool.medisgosh.util.AppHelper.Companion.openGoogleMapsWithNavigation
import org.d3ifcool.medisgosh.util.AppHelper.Companion.openWhatsAppWithTemplate
import org.d3ifcool.medisgosh.util.FilterOption
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser?,
    navController: NavHostController,
    viewModel: OrderViewModel,
    onOrderStarted: (String) -> Unit = {},
) {
    val fetchedProfileData by viewModel.profileData
    val fetchedData by viewModel.fetchedOrders.collectAsState()
    val fetchStatus by viewModel.fetchStatus
    val submissionStatus by viewModel.submissionStatus
    val isOngoingOrderExist by viewModel.isOngoingOrderExist
    val filterOption by viewModel.filterOption.collectAsState()
    val customDateRange by viewModel.customDateRange.collectAsState()

    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }
    var showOrderDialog by remember { mutableStateOf(false) }
    var showFilterDropdown by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }

    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        val arePermissionsGranted = permissionsMap.values.reduce { acc, next ->
            acc && next
        }

        if (arePermissionsGranted) {

        } else {

        }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(1000)
            viewModel.observeOrders()
            viewModel.observeProfileData()
            isRefreshing = false
        }
    }

    if (showOrderDialog && selectedOrder != null) {
        OrderDialog(
            isOngoingOrderExist = isOngoingOrderExist,
            onDismissRequest = {
                showOrderDialog = false
            },
            order = selectedOrder!!,
            submissionStatus = submissionStatus
        ) {
            if (selectedOrder?.orderStatus == OrderStatus.ONGOING)
                onOrderStarted(selectedOrder!!.id!!)
            else
                viewModel.markAsDone(
                    selectedOrder?.id ?: "",
                )
        }
    }

    if (showDateRangePicker) {
        DateRangePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            initialStartDate = customDateRange?.first,
            initialEndDate = customDateRange?.second,
            onDateRangeSelected = { startDate, endDate ->
                viewModel.setCustomDateRange(startDate, endDate)
                showDateRangePicker = false
            }
        )
    }

    LaunchedEffect(submissionStatus) {
        when (submissionStatus) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    submissionStatus.message ?: "Berhasil",
                )
                if (showOrderDialog) {
                    showOrderDialog = false
                }
                viewModel.reset()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    submissionStatus.message ?: "Gagal",
                )
                if (showOrderDialog) {
                    showOrderDialog = false
                }
                viewModel.reset()
            }

            else -> {}
        }
    }

    AppContainer.WithTopBar(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        modifier = modifier,
        profileImageUrl = fetchedProfileData?.photoUrl ?: user?.photoUrl.toString(),
        onProfileClick = {
            AppHelper.navigate(navController, Screen.General.Profile.route)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Header
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AppText.Semi20(
                            text = "Filter Pesanan",
                            color = AppDarkBlueColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText.Small15(
                            text = when (filterOption) {
                                FilterOption.THIS_WEEK -> "Minggu Ini"
                                FilterOption.THIS_MONTH -> "Bulan Ini"
                                FilterOption.CUSTOM -> {
                                    if (customDateRange != null) {
                                        "${AppHelper.dateFormat(customDateRange!!.first)} - ${
                                            AppHelper.dateFormat(
                                                customDateRange!!.second
                                            )
                                        }"
                                    } else {
                                        "Pilih rentang tanggal"
                                    }
                                }

                                FilterOption.ALL -> "Semua waktu"
                            },
                            color = AppMediumLightBlueColor
                        )
                    }

                    Box {
                        OutlinedButton(
                            onClick = { showFilterDropdown = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AppDarkBlueColor
                            ),
                            border = BorderStroke(1.dp, AppDarkBlueColor)
                        ) {
                            AppText.Small15(
                                text = "Filter",
                                color = AppDarkBlueColor
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(
                                    if (showFilterDropdown) R.drawable.baseline_keyboard_arrow_up_24
                                    else R.drawable.baseline_keyboard_arrow_down_24
                                ),
                                contentDescription = "Filter Options",
                                tint = AppDarkBlueColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            containerColor = Color.White,
                            expanded = showFilterDropdown,
                            onDismissRequest = { showFilterDropdown = false }
                        ) {
                            FilterOption.entries.forEach { option ->
                                val isSelected = option == filterOption
                                DropdownMenuItem(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSelected) AppToscaColor.copy(alpha = 0.1f)
                                            else Color.Transparent
                                        ),
                                    text = {
                                        AppText.Small15(
                                            text = when (option) {
                                                FilterOption.ALL -> "Semua waktu"
                                                FilterOption.THIS_WEEK -> "Minggu Ini"
                                                FilterOption.THIS_MONTH -> "Bulan Ini"
                                                FilterOption.CUSTOM -> "Pilih rentang tanggal"
                                            },
                                            color = if (isSelected) AppToscaColor else Color.Black
                                        )
                                    },
                                    onClick = {
                                        if (option == FilterOption.CUSTOM) {
                                            showDateRangePicker = true
                                        } else {
                                            viewModel.setFilterOption(option)
                                        }
                                        showFilterDropdown = false
                                    },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = AppToscaColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }

            PullToRefreshBox(
                modifier = Modifier
                    .fillMaxSize(),
                state = state,
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (fetchStatus == ResponseStatus.SUCCESS && fetchedData?.isNotEmpty() == true) Arrangement.Top else Arrangement.Center,
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    when (fetchStatus) {
                        ResponseStatus.LOADING -> {
                            item {
                                AppCircularLoading(color = AppDarkBlueColor, useSpacer = false)
                            }
                        }

                        ResponseStatus.SUCCESS -> {
                            if (!fetchedData.isNullOrEmpty())
                                items(fetchedData!!) {
                                    OrderCard(
                                        isOngoingOrderExist = isOngoingOrderExist,
                                        order = it
                                    ) {
                                        selectedOrder = it
                                        showOrderDialog = true
                                    }
                                }
                            else
                                item {
                                    Image(
                                        modifier = Modifier.size(60.dp),
                                        painter = painterResource(org.d3ifcool.medisgotm.R.drawable.order_empty_illustration),
                                        contentDescription = null,
                                    )
                                    Spacer(Modifier.height(52.dp))
                                    AppText.Regular16(
                                        text = "Belum ada pesanan",
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                        }

                        ResponseStatus.FAILED -> {
                            item {
                                Image(
                                    modifier = Modifier.size(60.dp),
                                    painter = painterResource(org.d3ifcool.medisgotm.R.drawable.order_empty_illustration),
                                    contentDescription = null,
                                )
                                Spacer(Modifier.height(52.dp))
                                AppText.Regular16(
                                    text = "Belum ada pesanan",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        else -> null
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    isOngoingOrderExist: Boolean,
    modifier: Modifier = Modifier,
    order: OrderDTO,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            onClick = onClick,
            colors = cardColors(
                containerColor = AppLightNavyColor
            ),
            shape = RoundedCornerShape(15.dp)
        ) {
            var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (order.client?.photoUrl != null && order.client?.photoUrl!!.isEmpty() || imageLoadStatus == ResponseStatus.FAILED) {
                        Image(
                            imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
                            contentDescription = null
                        )
                    } else {
                        if (imageLoadStatus == ResponseStatus.LOADING) {
                            AppCircularLoading(color = Color.White, size = 30.dp)
                        }
                        AsyncImage(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            model = order.client?.photoUrl.toString(),
                            contentDescription = "User's Profile Photo",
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
                    Spacer(Modifier.width(14.dp))
                    Column {
                        AppText.Small15(
                            text = order.client?.name ?: "",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText.Small15(
                            text = AppHelper.hhmmFormat(order.appointmentTime) ?: "",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText.Small15(
                            text = AppHelper.stripeFormat(order.appointmentTime) ?: "",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(10.dp))
                        AppText.Small15(
                            text = "Pesanan diterima pada:",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText.Small15(
                            text = AppHelper.completeFormat(order.updatedAt) ?: "-",
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
                Icon(
                    modifier = Modifier.size(30.dp),
                    painter = painterResource(org.d3ifcool.medisgotm.R.drawable.order_illustration),
                    contentDescription = null,
                    tint = Color.Unspecified,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun OrderDialog(
    isOngoingOrderExist: Boolean,
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    order: OrderDTO,
    submissionStatus: ResponseStatus,
    onMarkAsDone: () -> Unit,
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .clickable(enabled = false) { }, // Prevent card from being clickable
            shape = RoundedCornerShape(24.dp), // More rounded corners
            colors = cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppText.Large24(
                            text = "Detail Pesanan",
                            color = BackButton,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    Color.Gray.copy(alpha = 0.1f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.Gray
                            )
                        }
                    }
                }

                // Client Profile Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Profile Image with better loading states
                            Box(
                                modifier = Modifier.size(80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    order.client?.photoUrl.isNullOrEmpty() || imageLoadStatus == ResponseStatus.FAILED -> {
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .background(
                                                    AppToscaColor.copy(alpha = 0.1f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
                                                contentDescription = null,
                                                tint = AppToscaColor,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                    }

                                    imageLoadStatus == ResponseStatus.LOADING -> {
                                        AppCircularLoading(
                                            color = AppToscaColor,
                                            size = 24.dp,
                                            useSpacer = false
                                        )
                                    }

                                    else -> {
                                        AsyncImage(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    2.dp,
                                                    AppToscaColor.copy(alpha = 0.3f),
                                                    CircleShape
                                                ),
                                            model = order.client?.photoUrl.toString(),
                                            contentDescription = "Client's Profile Photo",
                                            contentScale = ContentScale.Crop,
                                            onLoading = {
                                                imageLoadStatus = ResponseStatus.LOADING
                                            },
                                            onError = { imageLoadStatus = ResponseStatus.FAILED },
                                            onSuccess = { imageLoadStatus = ResponseStatus.SUCCESS }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                AppText.Large24(
                                    text = order.client?.name ?: "-",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = AppMediumLightBlueColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    AppText.Semi20(
                                        text = "${
                                            if (order.client?.dateOfBirth != null) AppHelper.calculateAge(
                                                order.client?.dateOfBirth!!
                                            ) else "-"
                                        } Tahun",
                                        color = AppMediumLightBlueColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Information Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EnhancedInfoItem(
                                icon = Icons.Default.Face,
                                label = "Keluhan",
                                value = order.description ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.LocationOn,
                                label = "Alamat",
                                value = order.patientLocation?.displayName ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.Phone,
                                label = "No Telepon",
                                value = order.client?.phoneNumber ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.DateRange,
                                label = "Waktu Janji",
                                value = AppHelper.completeFormat(order.appointmentTime)
                            )
                        }
                    }
                }

                // Supporting Image Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.camera),
                                    contentDescription = null,
                                    tint = AppToscaColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                AppText.Semi20(
                                    text = "Foto Keluhan",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clickable {
                                            MediaUtils.previewFile(
                                                context,
                                                order.supportingImageUrl!!.toString()
                                            ) {
                                                Toast
                                                    .makeText(
                                                        context,
                                                        "No app found to open this file type",
                                                        Toast.LENGTH_SHORT
                                                    )
                                                    .show()
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    AsyncImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = order.supportingImageUrl.toString(),
                                        contentDescription = "Client's Supporting Image",
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(R.drawable.loading_img),
                                        error = painterResource(R.drawable.baseline_broken_image_24)
                                    )
                                }

                                if (imageLoadStatus == ResponseStatus.SUCCESS) {
                                    Image(
                                        painter = painterResource(R.drawable.doctor_holding_stuff),
                                        contentDescription = null,
                                        modifier = Modifier.size(120.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Supporting Image Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.camera),
                                    contentDescription = null,
                                    tint = AppToscaColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                AppText.Semi20(
                                    text = "Foto Rumah Pasien",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clickable {
                                            MediaUtils.previewFile(
                                                context,
                                                order.homeImageUrl!!.toString()
                                            ) {
                                                Toast
                                                    .makeText(
                                                        context,
                                                        "No app found to open this file type",
                                                        Toast.LENGTH_SHORT
                                                    )
                                                    .show()
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    AsyncImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = order.homeImageUrl.toString(),
                                        contentDescription = "Client's Supporting Image",
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(R.drawable.loading_img),
                                        error = painterResource(R.drawable.baseline_broken_image_24)
                                    )
                                }

                                if (imageLoadStatus == ResponseStatus.SUCCESS) {
                                    Image(
                                        painter = painterResource(R.drawable.doctor_holding_stuff),
                                        contentDescription = null,
                                        modifier = Modifier.size(120.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (order.orderStatus == OrderStatus.ONGOING || order.orderStatus == OrderStatus.ARRIVED)
                    if (isOngoingOrderExist)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                AppText.Small14(
                                    text = "Kamu memiliki order yang sedang aktif.\nHarap selesaikan order aktif terlebih dahulu.",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    else
                    // Action Buttons
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    enabled = submissionStatus != ResponseStatus.LOADING,
                                    onClick = onDismissRequest,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AppToscaColor),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = AppToscaColor
                                    )
                                ) {
                                    AppText.Small14(
                                        text = "Tutup",
                                        color = AppToscaColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Button(
                                    enabled = submissionStatus != ResponseStatus.LOADING,
                                    onClick = onMarkAsDone,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = buttonColors(containerColor = AppToscaColor),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 6.dp
                                    )
                                ) {
                                    if (submissionStatus == ResponseStatus.LOADING) {
                                        AppCircularLoading(
                                            useSpacer = false,
                                            color = Color.White,
                                            size = 20.dp
                                        )
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (order.orderStatus == OrderStatus.ARRIVED) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            AppText.Small14(
                                                text = if (order.orderStatus == OrderStatus.ONGOING) "Start Perjalanan" else "Selesai",
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                else
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedButton(
                                enabled = submissionStatus != ResponseStatus.LOADING,
                                onClick = {
                                    openWhatsAppWithTemplate(
                                        context,
                                        order.client!!.phoneNumber!!,
                                        message = "Selamat pagi/siang/sore Pak/Bu. Saya tenaga medis dari MedisGo ingin mengkonfirmasi, apakah alamat sudah sesuai?"
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AppToscaColor),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = AppToscaColor
                                )
                            ) {
                                AppText.Small14(
                                    text = "Hubungi Pasien",
                                    color = AppToscaColor,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    painter = painterResource(R.drawable.whatsapp),
                                    contentDescription = "Open WhatsApp",
                                    tint = Color(0xff25D366),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                enabled = submissionStatus != ResponseStatus.LOADING,
                                onClick = {
                                    val locationToShow =
                                        order?.patientLocation ?: order?.doctorLocation

                                    locationToShow?.let { location ->
                                        openGoogleMapsWithNavigation(context, location)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = buttonColors(containerColor = AppToscaColor),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 6.dp
                                )
                            ) {
                                if (submissionStatus == ResponseStatus.LOADING) {
                                    AppCircularLoading(
                                        useSpacer = false,
                                        color = Color.White,
                                        size = 20.dp
                                    )
                                } else {
                                    AppText.Small14(
                                        text = "Lihat lokasi",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun EnhancedInfoItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppToscaColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            AppText.Small15(
                text = label,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            AppText.Semi20(
                text = value,
                color = BackButton,
                fontWeight = FontWeight.Normal
            )
        }
    }
}