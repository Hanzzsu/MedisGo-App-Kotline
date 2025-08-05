package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.ui.component.FeedbackDialog
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppGray2Color
import org.d3ifcool.medisgosh.ui.theme.AppGrayColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientOrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser?,
    topPadding: Dp,
    bottomPadding: Dp,
    navController: NavHostController,
    viewModel: OrderViewModel,
    onNavigateMap: (AddressResult) -> Unit,
) {
    val originalFetchedOrders by viewModel.originalFetchedOrders.collectAsState()
    val fetchedData by viewModel.fetchedOrders.collectAsState()
    val fetchStatus by viewModel.fetchStatus
    val submissionStatus by viewModel.submissionStatus
    val submitFeedback by viewModel.submitFeedback

    var showRejectionField by remember { mutableStateOf(false) }
    var rejectionReason by remember { mutableStateOf("") }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showConfirmArrivedDialog by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedOrder by remember { mutableStateOf<OrderDTO?>(null) }
    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(300)
            viewModel.observeOrders()
            isRefreshing = false
        }
    }
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
    var showFeedbackDialog by remember { mutableStateOf(false) }

    if (showCancelDialog) {
        AppPopUp.CustomDialog(
            label = "Apakah anda yakin\n" +
                    "ingin membatalkan pesanan anda?",
            positiveLabel = if (showRejectionField && rejectionReason.isNotBlank()) "Konfirmasi Batal" else "Ya",
            negativeLabel = "Tidak",
            submissionStatus = submissionStatus,
            onDismissRequest = {
                showCancelDialog = false
                showRejectionField = false
                rejectionReason = ""
            },
            onPositiveClicked = {
                if (selectedOrder != null) {
                    if (showRejectionField && rejectionReason.isNotBlank()) {
                        viewModel.cancelOrder(selectedOrder?.id ?: "", rejectionReason)
                        showRejectionField = false
                        rejectionReason = ""
                    } else {
                        showRejectionField = true
                    }
                }
            },
            // Add custom content for rejection field
            newContent = {
                if (showRejectionField) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                        ,
                    ) {
                        OutlinedTextField(
                            value = rejectionReason,
                            onValueChange = { rejectionReason = it },
                            label = { Text("Alasan Pembatalan") },
                            placeholder = {
                                Text(
                                    "Berikan alasan pembatalan...",
                                    color = AppGray2Color,
                                    fontSize = 14.sp
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.error,
                                focusedLabelColor = MaterialTheme.colorScheme.error,
                            ),
                            maxLines = 3
                        )
                    }
                }
            }
        )
    }

    LaunchedEffect(selectedTabIndex, originalFetchedOrders) {
        viewModel.filterData(selectedTabIndex)
    }

    LaunchedEffect(fetchedData) {
        selectedOrder = fetchedData?.firstOrNull { it.id == selectedOrder?.id } ?: selectedOrder
    }

    LaunchedEffect(submitFeedback) {
        when (submitFeedback) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    submitFeedback.message ?: "Berhasil"
                )
                showFeedbackDialog = false
                viewModel.reset()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    submitFeedback.message ?: "Gagal"
                )
                if (showCancelDialog) {
                    showCancelDialog = false
                }
                if (showConfirmArrivedDialog) {
                    showConfirmArrivedDialog = false
                }
                showFeedbackDialog = false
                viewModel.reset()
            }

            else -> {}
        }
    }

    LaunchedEffect(submissionStatus) {
        when (submissionStatus) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    submissionStatus.message ?: "Berhasil"
                )
                if (showCancelDialog) {
                    showCancelDialog = false
                } else if (showConfirmArrivedDialog) {
                    showConfirmArrivedDialog = false
                } else {
                    selectedTabIndex = 1
                }
                viewModel.reset()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    submissionStatus.message ?: "Gagal"
                )
                if (showCancelDialog) {
                    showCancelDialog = false
                }
                if (showConfirmArrivedDialog) {
                    showConfirmArrivedDialog = false
                }
                viewModel.reset()
            }

            else -> {}
        }
    }

    if (showConfirmArrivedDialog) {
        AppPopUp.CustomDialog(
            label = "Apakah dokter\n" +
                    "sudah tiba?",
            positiveLabel = "Ya",
            negativeLabel = "Tidak",
            submissionStatus = submissionStatus,
            onDismissRequest = {
                showConfirmArrivedDialog = false
            },
            onPositiveClicked = {
                if (selectedOrder != null) {
                    viewModel.markAsArrived(selectedOrder?.id ?: "")
                }
            }
        )
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            isLoading = submitFeedback == ResponseStatus.LOADING,
            doctorData = selectedOrder?.doctor,
            snackbarHostState = snackbarHostState,
            onDismiss = {
                showFeedbackDialog = false
            },
            onSubmitFeedback = { rating, feedback, bitmap ->
                val order = Order(
                    orderId = selectedOrder?.id,
                    rating = rating,
                    feedback = feedback,
                )
                viewModel.submitFeedback(order = order, bitmap = bitmap)
            }
        )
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
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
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
                    AppText.Semi20(
                        text = "Pesanan Saya",
                        fontWeight = FontWeight.Bold,
                        color = AppGrayColor
                    )
                    Spacer(Modifier.height(12.dp))
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        modifier = Modifier
                            .padding(top = 8.dp),
                        containerColor = Color.Transparent,
                        indicator = { tabPositions ->
                            if (selectedTabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(
                                        tabPositions[selectedTabIndex]
                                    ),
                                    color = AppBlueColor
                                )
                            }
                        },
                        divider = {
                            HorizontalDivider(
                                color = Color.Transparent
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            text = {
                                AppText.Regular16(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = "Pembayaran",
                                    color = if (selectedTabIndex == 0) AppBlueColor else AppGrayColor,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            },
                            selectedContentColor = AppBlueColor
                        )
                        Tab(
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            text = {
                                AppText.Regular16(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = "Pelayanan",
                                    color = if (selectedTabIndex == 1) AppBlueColor else AppGrayColor,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            },
                            selectedContentColor = AppBlueColor
                        )
                        Tab(
                            selected = selectedTabIndex == 2,
                            onClick = { selectedTabIndex = 2 },
                            text = {
                                AppText.Regular16(
                                    modifier = Modifier.fillMaxWidth(),
                                    text = "Selesai",
                                    color = if (selectedTabIndex == 2) AppBlueColor else AppGrayColor,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            },
                            selectedContentColor = AppBlueColor
                        )
                    }
                }

                when (fetchStatus) {
                    ResponseStatus.LOADING -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(400.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AppCircularLoading(
                                    color = AppDarkBlueColor,
                                    size = 30.dp,
                                    useSpacer = false
                                )
                            }
                        }
                    }

                    ResponseStatus.SUCCESS -> {
                        if (!fetchedData.isNullOrEmpty()) {
                            if (selectedTabIndex == 2) {
                                // For "Selesai" tab, display items in a grid-like layout using regular composables
                                items(fetchedData!!.chunked(2)) { rowItems ->
                                    GridRow(
                                        modifier = Modifier.padding(
                                            horizontal = 16.dp,
                                            vertical = 4.dp
                                        ),
                                        items = rowItems,
                                        onItemClick = { order ->
                                            AppHelper.navigate(
                                                navController = navController,
                                                Screen.Client.ServiceDetail.withData(id = order.doctor?.id!!)
                                            )
                                        },
                                        onFeedbackClick = { order ->
                                            selectedOrder = order
                                            showFeedbackDialog = true
                                        }
                                    )
                                }
                            } else {
                                // For other tabs, display items in a regular list
                                items(fetchedData!!) { order ->
                                    PatientOrderCard(
                                        modifier = Modifier.padding(
                                            horizontal = 24.dp,
                                            vertical = 12.dp
                                        ),
                                        order = order,
                                        submissionStatus = submissionStatus,
                                        onCancelOrder = {
                                            selectedOrder = order
                                            showCancelDialog = true
                                        },
                                        onSubmitPayment = {
                                            navController.navigate(
                                                Screen.Client.OrderDetail.withId(
                                                    order.id ?: ""
                                                )
                                            )
                                        },
                                        onMarkAsDone = {
                                            viewModel.markAsDone(order.id!!)
                                        },
                                        onArrived = {
                                            selectedOrder = order
                                            showConfirmArrivedDialog = true
                                        },
                                        onNavigateMap = {
                                            navController.navigate(
                                                Screen.General.ReadOnly.withId(
                                                    order.id!!
                                                )
                                            )
                                        },
                                        coroutineScope = coroutineScope,
                                        snackbarHostState = snackbarHostState,
                                    )
                                }
                            }
                        } else {
                            item {
                                EmptyState()
                            }
                        }
                    }

                    ResponseStatus.FAILED -> {
                        item {
                            EmptyState()
                        }
                    }

                    else -> {
                        item {
                            EmptyState()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridRow(
    modifier: Modifier = Modifier,
    items: List<OrderDTO>,
    onItemClick: (OrderDTO) -> Unit,
    onFeedbackClick: (OrderDTO) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { order ->
            Box(
                modifier = Modifier.weight(1f)
            ) {
                ItemCard(
                    order = order,
                    onClick = { onItemClick(order) },
                    onFeedback = { onFeedbackClick(order) }
                )
            }
        }

        // Fill remaining space if there's only one item in the row
        if (items.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.order_empty_illustration),
                contentDescription = null,
            )
            Spacer(Modifier.height(52.dp))
            AppText.Large24(
                text = "Belum ada pesanan",
                fontWeight = FontWeight.Medium
            )
        }
    }
}