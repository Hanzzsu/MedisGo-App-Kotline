package org.d3ifcool.medisgotm.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput.Companion.DateRangePickerDialog
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FilterOption
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgotm.ui.component.OrderCard
import org.d3ifcool.medisgotm.ui.component.OrderDialog
import org.d3ifcool.medisgotm.util.OrderDialogType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser?,
    navController: NavHostController,
    viewModel: OrderViewModel,
    onLogout: () -> Unit,
    onOrderStarted: (String) -> Unit = {},
) {
    val fetchedProfileData by viewModel.profileData
    val fetchedData by viewModel.fetchedOrders.collectAsState()
    val fetchStatus by viewModel.fetchStatus
    val submissionStatus by viewModel.submissionStatus
    val onTheWayOrderIds by viewModel.onTheWayOrderIds.collectAsState()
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

    // Sort orders to pin active ones at the top
    val sortedOrders = remember(fetchedData, onTheWayOrderIds) {
        fetchedData?.sortedWith { order1, order2 ->
            val isOrder1Active = onTheWayOrderIds.contains(order1.id)
            val isOrder2Active = onTheWayOrderIds.contains(order2.id)

            when {
                isOrder1Active && !isOrder2Active -> -1 // order1 comes first
                !isOrder1Active && isOrder2Active -> 1  // order2 comes first
                else -> 0 // maintain original order for same priority
            }
        }
    }

    LaunchedEffect(fetchedData) {
        selectedOrder = fetchedData?.firstOrNull { it.id == selectedOrder?.id } ?: selectedOrder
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
            dialogType = OrderDialogType.ACTIVE_ORDER,
            onTheWayOrderIds = onTheWayOrderIds,
            onDismissRequest = {
                showOrderDialog = false
            },
            order = selectedOrder!!,
            submissionStatus = submissionStatus
        ) {
            if (selectedOrder?.orderStatus == OrderStatus.ONGOING) {
                onOrderStarted(selectedOrder!!.id!!)
                viewModel.setLoading(true)
            }
            else
                viewModel.markAsDone(
                    selectedOrder?.id ?: "",
                    it,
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

    LaunchedEffect(selectedOrder) {
        if (selectedOrder?.orderStatus == OrderStatus.ON_THE_WAY) {
            viewModel.setLoading(false)
        }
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
        onLogout = onLogout,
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
                    verticalArrangement = if (fetchStatus == ResponseStatus.SUCCESS && sortedOrders?.isNotEmpty() == true) Arrangement.Top else Arrangement.Center,
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    when (fetchStatus) {
                        ResponseStatus.LOADING -> {
                            item {
                                AppCircularLoading(color = AppDarkBlueColor, useSpacer = false)
                            }
                        }

                        ResponseStatus.SUCCESS -> {
                            if (!sortedOrders.isNullOrEmpty())
                                items(sortedOrders!!) {
                                    OrderCard(
                                        orderDialogType = OrderDialogType.ACTIVE_ORDER,
                                        isCurrentlyActive = onTheWayOrderIds.isNotEmpty() && onTheWayOrderIds.contains(it.id),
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

                        else -> {}
                    }
                }
            }
        }
    }
}