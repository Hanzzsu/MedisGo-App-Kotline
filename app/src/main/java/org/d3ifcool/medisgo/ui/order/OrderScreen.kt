package org.d3ifcool.medisgo.ui.order

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.CardDefaults.outlinedCardColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.ui.component.FeedbackDialog
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppLabel
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppBrightRed
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkGreenColor
import org.d3ifcool.medisgosh.ui.theme.AppDoctorTypeColor
import org.d3ifcool.medisgosh.ui.theme.AppGrayColor
import org.d3ifcool.medisgosh.ui.theme.AppLightNavyColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.DateFormatter.Companion.formatToRupiah
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.PaymentStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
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

    LaunchedEffect(selectedTabIndex, originalFetchedOrders) {
        viewModel.filterData(selectedTabIndex)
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

    if (showCancelDialog) {
        AppPopUp.CustomDialog(
            label = "Apakah anda yakin\n" +
                    "ingin membatalkan pesanan anda?",
            positiveLabel = "Ya",
            negativeLabel = "Tidak",
            submissionStatus = submissionStatus,
            onDismissRequest = {
                showCancelDialog = false
            },
            onPositiveClicked = {
                if (selectedOrder != null) {
                    viewModel.cancelOrder(selectedOrder?.id ?: "")
                }
            }
        )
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
                            .padding(top = 8.dp)
                            .padding(horizontal = 40.dp),
                        containerColor = Color.Transparent,
                        indicator =
                        { tabPositions ->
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
                                    text = "Belum dibayar",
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
                                    text = "Sedang Dilayani",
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
                item {
                    when (fetchStatus) {
                        ResponseStatus.LOADING -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .height(600.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AppCircularLoading(
                                    color = AppDarkBlueColor,
                                    size = 30.dp,
                                    useSpacer = false
                                )
                            }
                        }

                        ResponseStatus.SUCCESS -> {
                            if (!fetchedData.isNullOrEmpty()) {
                                // Use LazyVerticalGrid for "Selesai" tab (selectedTabIndex == 2)
                                if (selectedTabIndex == 2) {
                                    LazyVerticalGrid(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(
                                                // Calculate height based on grid items and aspect ratio
                                                ((fetchedData!!.size + 1) / 2) * 350.dp
                                            ),
                                        columns = GridCells.Fixed(2),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(16.dp),
                                        userScrollEnabled = false
                                    ) {
                                        items(fetchedData!!) { order ->
                                            ItemCard(
                                                order = order,
                                                onClick = {
                                                    AppHelper.navigate(
                                                        navController = navController,
                                                        Screen.Client.ServiceDetail.withData(id = order.doctor?.id!!)
                                                    )
                                                }
                                            ) {
                                                selectedOrder = order
                                                showFeedbackDialog = true
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(bottomPadding))
                                } else {
                                    val configuration = LocalConfiguration.current
                                    val screenHeight = configuration.screenHeightDp.dp
                                    val itemCount = fetchedData!!.size + 1

                                    val estimatedHeight = screenHeight * itemCount * .85f
                                    // Use LazyColumn for other tabs
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(
                                                // Calculate height based on grid items and aspect ratio
                                                estimatedHeight
                                            ),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Top,
                                        contentPadding = PaddingValues(bottom = 86.dp, top = 16.dp),
                                        userScrollEnabled = false
                                    ) {
                                        items(fetchedData!!) { order ->
                                            Box(
                                                modifier = Modifier.padding(24.dp)
                                            ) {
                                                OrderCard(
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
                                                            Screen.Map.ReadOnly.withId(
                                                                order.id!!
                                                            )
                                                        )
                                                    },
                                                    coroutineScope = coroutineScope,
                                                    snackbarHostState = snackbarHostState,
                                                )
                                                Spacer(Modifier.height(bottomPadding))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(bottomPadding + 24.dp))
                                }
                            } else {
                                // Empty state
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .height(600.dp),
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
                        }

                        ResponseStatus.FAILED -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .height(600.dp),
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

                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .height(600.dp),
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
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    isSubmitPaymentDisabled: Boolean = false,
    modifier: Modifier = Modifier,
    order: OrderDTO,
    showOutline: Boolean = true,
    bottomPadding: Dp = 0.dp,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    submissionStatus: ResponseStatus = ResponseStatus.IDLE,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    val context = LocalContext.current
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = bottomPadding),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (showOutline) Color.White else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (showOutline) 8.dp else 4.dp
        ),
        border = if (showOutline) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Doctor Info Section
            DoctorInfoSection(
                order = order,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Order Details Section
            OrderDetailsSection(order = order)

            Spacer(modifier = Modifier.height(20.dp))

            if (showOutline) {
                // Full View Layout
                FullViewLayout(
                    order = order,
                    context = context,
                    submissionStatus = submissionStatus,
                    onCancelOrder = onCancelOrder,
                    onSubmitPayment = onSubmitPayment,
                    onMarkAsDone = onMarkAsDone,
                    onArrived = onArrived,
                    onNavigateMap = onNavigateMap,
                    snackbarHostState = snackbarHostState,
                    coroutineScope = coroutineScope,
                )
            } else {
                // Compact View Layout
                CompactViewLayout(
                    order = order,
                    context = context,
                    imageLoadStatus = imageLoadStatus,
                    isSubmitPaymentDisabled = isSubmitPaymentDisabled,
                    submissionStatus = submissionStatus,
                    onSubmitPayment = onSubmitPayment,
                    onImageStatusChange = { imageLoadStatus = it },
                )
            }
        }
    }
}

@Composable
private fun DoctorInfoSection(
    order: OrderDTO,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Doctor Profile Picture
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(20.dp)),
                model = order.doctor?.photoUrl.toString(),
                contentDescription = "Doctor's Profile Photo",
                placeholder = painterResource(R.drawable.profilephoto),
                error = painterResource(R.drawable.profilephoto),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Doctor Info
        Column(
            modifier = Modifier.weight(1f)
        ) {
            AppText.Large24(
                text = order.doctor?.name ?: "Nama Dokter",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AppMediumLightBlueColor.copy(alpha = 0.1f)
            ) {
                AppText.Semi20(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    text = order.doctor?.employeeData?.type ?: "Spesialis",
                    color = AppMediumLightBlueColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun OrderDetailsSection(order: OrderDTO) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (order.paymentStatus != null && order.paymentStatus!! != PaymentStatus.PLACEHOLDER) {
            DetailItem(
                label = "Status Pembayaran",
                value = order.paymentStatus?.label ?: "-",
                valueColor = when (order.paymentStatus) {
                    PaymentStatus.SUCCESS -> Color(0xFF4CAF50)
                    PaymentStatus.PENDING -> Color(0xFFFF9800)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        if (!order.paymentMethod.isNullOrEmpty()) {
            DetailItem(
                label = "Metode Pembayaran",
                value = order.paymentMethod ?: "-"
            )
        }

        DetailItem(
            label = "Keluhan",
            value = order.description ?: "-",
            maxLines = 3
        )

        DetailItem(
            label = "Alamat",
            value = order.client?.address ?: "-",
            maxLines = 2
        )

        DetailItem(
            label = "No Telepon",
            value = order.client?.phoneNumber ?: "-"
        )

        DetailItem(
            label = "Waktu Janji",
            value = AppHelper.completeFormat(order.appointmentTime),
            valueColor = AppToscaColor
        )
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        AppText.Small14(
            text = label,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        AppText.Regular16(
            text = value,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FullViewLayout(
    order: OrderDTO,
    context: Context,
    submissionStatus: ResponseStatus,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    Column {
        // Supporting Image Section
        AppText.Regular16(
            text = "Foto Keluhan",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                SubcomposeAsyncImage(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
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
                    model = order.supportingImageUrl.toString(),
                    contentDescription = "Client's Supporting Image",
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_broken_image_24),
                                contentDescription = "Error loading image",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }

            Image(
                modifier = Modifier.size(120.dp),
                painter = painterResource(R.drawable.doctor_holding_stuff),
                contentDescription = null,
                alpha = 0.8f
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        // Supporting Image Section
        AppText.Regular16(
            text = "Foto Rumah Anda",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                SubcomposeAsyncImage(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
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
                    model = order.homeImageUrl.toString(),
                    contentDescription = "Client's Supporting Image",
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_broken_image_24),
                                contentDescription = "Error loading image",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }

            Image(
                modifier = Modifier.size(120.dp),
                painter = painterResource(R.drawable.doctor_holding_stuff),
                contentDescription = null,
                alpha = 0.8f
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        ActionButtonsSection(
            order = order,
            submissionStatus = submissionStatus,
            onCancelOrder = onCancelOrder,
            onSubmitPayment = onSubmitPayment,
            onMarkAsDone = onMarkAsDone,
            onArrived = onArrived,
            onNavigateMap = onNavigateMap,
            snackbarHostState = snackbarHostState,
            coroutineScope = coroutineScope,
        )
    }
}

@Composable
private fun CompactViewLayout(
    order: OrderDTO,
    context: Context,
    imageLoadStatus: ResponseStatus,
    isSubmitPaymentDisabled: Boolean,
    submissionStatus: ResponseStatus,
    onSubmitPayment: () -> Unit,
    onImageStatusChange: (ResponseStatus) -> Unit
) {
    Column {
        // Supporting Image
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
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
                model = ImageRequest.Builder(LocalContext.current)
                    .data(order.supportingImageUrl.toString())
                    .crossfade(true)
                    .build(),
                contentDescription = "Client's Supporting Image",
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        AppCircularLoading(
                            color = AppToscaColor,
                            size = 40.dp,
                            useSpacer = false
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_broken_image_24),
                            contentDescription = "Error loading image",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                onLoading = {
                    Log.w(TAG, "(loading) content log: $it")
                    onImageStatusChange(ResponseStatus.LOADING)
                },
                onError = {
                    Log.w(TAG, "(error) content log: $it")
                    onImageStatusChange(ResponseStatus.FAILED)
                },
                onSuccess = {
                    Log.w(TAG, "(success) content log: $it")
                    onImageStatusChange(ResponseStatus.SUCCESS)
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payment Details Section
        PaymentDetailsSection(
            order = order,
            isSubmitPaymentDisabled = isSubmitPaymentDisabled,
            submissionStatus = submissionStatus,
            onSubmitPayment = onSubmitPayment
        )
    }
}

@Composable
private fun PaymentDetailsSection(
    order: OrderDTO,
    isSubmitPaymentDisabled: Boolean,
    submissionStatus: ResponseStatus,
    onSubmitPayment: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            AppText.Regular16(
                text = "Rincian Pembayaran",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            PaymentDetailRow(
                label = "Subtotal Transportasi",
                value = "Ditentukan di tempat",
                isVariable = true
            )

            PaymentDetailRow(
                label = "Biaya Obat",
                value = "Ditentukan di tempat",
                isVariable = true
            )

            PaymentDetailRow(
                label = "Jasa Homecare",
                value = formatToRupiah(order.amount ?: 0),
                isHighlighted = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Final Payment Section
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        AppText.Small14(
                            text = "Total Pembayaran",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                        AppText.Regular16(
                            text = formatToRupiah(order.amount ?: 0),
                            color = AppBrightRed,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        enabled = !isSubmitPaymentDisabled && submissionStatus != ResponseStatus.LOADING,
                        onClick = onSubmitPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppToscaColor,
                            disabledContainerColor = AppToscaColor.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        if (submissionStatus == ResponseStatus.LOADING) {
                            AppCircularLoading(useSpacer = false)
                        } else {
                            AppText.Small15(
                                text = if (!isSubmitPaymentDisabled) "Bayar Sekarang" else "Menunggu",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentDetailRow(
    label: String,
    value: String,
    isVariable: Boolean = false,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        AppText.Small14(
            text = "$label:",
            color = if (isHighlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium
        )

        AppText.Small14(
            text = value,
            color = if (isVariable) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            else if (isHighlighted) AppBrightRed
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.End,
            style = if (isVariable) TextStyle(fontStyle = FontStyle.Italic) else LocalTextStyle.current
        )
    }
}

@Composable
private fun ActionButtonsSection(
    order: OrderDTO,
    submissionStatus: ResponseStatus,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (order.orderStatus) {
            OrderStatus.ACCEPTED -> {
                OutlinedButton(
                    onClick = onCancelOrder,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (submissionStatus == ResponseStatus.LOADING) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        AppText.Small15(
                            text = "Batalkan",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = onSubmitPayment,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppToscaColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    if (submissionStatus == ResponseStatus.LOADING) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        AppText.Small15(
                            text = "Administrasi",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            OrderStatus.DOCTOR_COMPLETE -> {
                Button(
                    onClick = onMarkAsDone,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    if (submissionStatus == ResponseStatus.LOADING) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AppText.Small15(
                                text = "Konfirmasi",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            OrderStatus.UNPAID -> {
                Column {
                    DetailItem(
                        label = "Status Order",
                        value = "Menunggu Persetujuan Dokter",
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(
                            onClick = onCancelOrder,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                AppText.Small15(
                                    text = "Batalkan",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            OrderStatus.ON_THE_WAY -> {
                Column {
                    DetailItem(
                        label = "Status Order",
                        value = "Tenaga medis sedang menuju rumah anda",
                        maxLines = Int.MAX_VALUE,
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (order.doctorLocation != null)
                                    onNavigateMap()
                                else
                                    FlashMessageHelper.showWarning(
                                        snackbarHostState, coroutineScope,
                                        "Data lokasi doktor belum tersedia, coba lagi nanti yaa"
                                    )
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = BackButton
                            ),
                            border = BorderStroke(1.dp, BackButton),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                AppText.Small15(
                                    text = "Lihat posisi dokter",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onArrived,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 4.dp
                            )
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AppText.Small15(
                                        text = "Tandai telah tiba",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> null
        }
    }
}

@Composable
private fun ItemCard(
    modifier: Modifier = Modifier,
    order: OrderDTO,
    onClick: () -> Unit,
    onFeedback: () -> Unit,
) {
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    Card(
        onClick = onClick,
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
                    model = order.doctor?.photoUrl.toString(),
                    contentDescription = "Doctor's Profile Photo",
                    placeholder = painterResource(R.drawable.profilephoto),
                    error = painterResource(R.drawable.profilephoto),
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
                    text = order.doctor?.name ?: "Tenaga Medis",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                AppText.Small14(
                    text = order.doctor?.employeeData?.type ?: "Dokter",
                    color = AppDoctorTypeColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (order.feedback.isNullOrEmpty())
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onFeedback,
                        colors = buttonColors(containerColor = AppToscaColor),
                        elevation = buttonElevation(defaultElevation = 5.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        AppText.Small12(
                            text = "Tulis Ulasan",
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                else {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        ReadOnlyStarRatingFloat(
                            rating = order.rating!!.toFloat().roundUpTwoDecimals(),
                            starSize = 26.dp,
                        )
                    }
                }
            }
        }
    }
}