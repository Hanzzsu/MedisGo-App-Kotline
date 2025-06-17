package org.d3ifcool.medisgo.ui.order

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
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.CardDefaults.outlinedCardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseUser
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser?,
    topPadding: Dp,
    bottomPadding: Dp,
    navController: NavHostController,
    viewModel: OrderViewModel,
) {
    val originalFetchedOrders by viewModel.originalFetchedOrders.collectAsState()
    val fetchedData by viewModel.fetchedOrders.collectAsState()
    val fetchStatus by viewModel.fetchStatus
    val submissionStatus by viewModel.submissionStatus
    val submitFeedback by viewModel.submitFeedback

    var showCancelDialog by remember { mutableStateOf(false) }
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
                                                order = order
                                            ) {
                                                selectedOrder = order
                                                showFeedbackDialog = true
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(bottomPadding))
                                } else {
                                    // Use LazyColumn for other tabs
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .height(600.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Top,
                                        contentPadding = PaddingValues(bottom = 86.dp, top = 16.dp)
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
                                                    }
                                                )
                                                Spacer(Modifier.height(bottomPadding))
                                            }
                                        }
                                    }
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
                                            text = "Belum ada Antrian",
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
                                        text = "Belum ada Antrian",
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
                                        text = "Belum ada Antrian",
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
    submissionStatus: ResponseStatus = ResponseStatus.IDLE,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
) {
    val context = LocalContext.current

    OutlinedCard(
        enabled = showOutline,
        modifier = modifier.fillMaxSize(),
        onClick = {},
        colors = outlinedCardColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent
        ),
        border = BorderStroke(
            2.dp,
            if (showOutline) Color.Black.copy(alpha = .5f) else Color.Transparent
        )
    ) {
        var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    model = order.doctor?.photoUrl.toString(),
                    contentDescription = "Doctor's Profile Photo",
                    placeholder = painterResource(R.drawable.profilephoto),
                    error = painterResource(R.drawable.profilephoto),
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
                Spacer(Modifier.width(12.dp))
                Column {
                    Column(
                        modifier = Modifier.width(IntrinsicSize.Max),
                    ) {
                        AppText.Large24(
                            text = order.doctor?.name ?: "-",
                            color = BackButton,
                            fontWeight = FontWeight.SemiBold
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            thickness = 2.dp,
                            color = BackButton
                        )
                        AppText.Semi20(
                            text = order.doctor?.employeeData?.type ?: "-",
                            color = AppMediumLightBlueColor
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            if (order.paymentStatus != null && order.paymentStatus!! != PaymentStatus.PLACEHOLDER) {
                AppLabel.WithTextData(
                    label = "Status Pembayaran:",
                    textData = order.paymentStatus?.label ?: "-"
                )
            }
            if (!order.paymentMethod.isNullOrEmpty()) {
                AppLabel.WithTextData(
                    label = "Metode Pembayaran:",
                    textData = order.paymentMethod ?: "-"
                )
            }
            AppLabel.WithTextData(
                label = "Keluhan:",
                textData = order.description ?: "-"
            )
            AppLabel.WithTextData(
                label = "Alamat:",
                textData = order.client?.address ?: "-"
            )
            AppLabel.WithTextData(
                label = "No Telfon",
                textData = order.client?.phoneNumber ?: "-"
            )
            AppLabel.WithTextData(
                label = "Waktu Janji",
                textData = AppHelper.completeFormat(order.appointmentTime)
            )
            if (showOutline) {
                AppLabel.Default(
                    label = "Foto Keluhan:",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(13.dp))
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
                        model = order.supportingImageUrl.toString(),
                        contentDescription = "Client's Supporting Image",
                        placeholder = painterResource(R.drawable.loading_img),
                        error = painterResource(R.drawable.baseline_broken_image_24),
                    )
                    Image(
                        painter = painterResource(R.drawable.doctor_holding_stuff),
                        contentDescription = null
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (order.orderStatus) {
                        OrderStatus.UNPAID -> {
                            Button(
                                onClick = onCancelOrder,
                                colors = buttonColors(containerColor = AppToscaColor),
                                elevation = buttonElevation(
                                    defaultElevation = 4.dp
                                )
                            ) {
                                if (submissionStatus == ResponseStatus.LOADING) {
                                    AppCircularLoading(useSpacer = false)
                                } else {
                                    AppText.Small15(
                                        text = "Batalkan",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.width(24.dp))
                            Button(
                                onClick = {
                                    onSubmitPayment()
                                },
                                colors = buttonColors(containerColor = AppToscaColor),
                                elevation = buttonElevation(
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
                                onClick = {
                                    onMarkAsDone()
                                },
                                colors = buttonColors(containerColor = AppToscaColor),
                                elevation = buttonElevation(
                                    defaultElevation = 4.dp
                                )
                            ) {
                                if (submissionStatus == ResponseStatus.LOADING) {
                                    AppCircularLoading(useSpacer = false)
                                } else {
                                    AppText.Small15(
                                        text = "Confirm",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        else -> null
                    }
                }
            } else {
                if (imageLoadStatus == ResponseStatus.LOADING) {
                    AppCircularLoading(
                        color = Color.Black,
                        size = 30.dp,
                        useSpacer = false,
                    )
                } else if (imageLoadStatus == ResponseStatus.FAILED) {
                    Image(
                        modifier = Modifier.size(100.dp),
                        painter = painterResource(R.drawable.baseline_broken_image_24),
                        contentDescription = "Image Load Failed Placeholder",
                    )
                }
                AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(13.dp))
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
                    model = order.supportingImageUrl.toString(),
                    contentDescription = "Client's Supporting Image",
                    contentScale = ContentScale.FillBounds,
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
                Spacer(Modifier.height(12.dp))
                AppText.Regular16(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Rincian Pembayaran",
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AppText.Small14(
                        text = "Subtotal untuk Transportasi : ",
                        color = AppDarkGreenColor,
                        fontWeight = FontWeight.Medium,
                    )
                    AppText.Small14(
                        text = "Harga ditentukan oleh\nTenaga medis di tempat",
                        color = AppDarkGreenColor,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AppText.Small14(
                        text = "Biaya Obat : ",
                        color = AppDarkGreenColor,
                        fontWeight = FontWeight.Medium,
                    )
                    AppText.Small14(
                        text = "Harga ditentukan oleh\nTenaga medis di tempat",
                        color = AppDarkGreenColor,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AppText.Small14(
                        text = "Subtotal jasa Homecare :",
                        color = AppDarkGreenColor,
                        fontWeight = FontWeight.Medium,
                    )
                    AppText.Small14(
                        text = formatToRupiah(order.amount ?: 0),
                        color = AppBrightRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(
                    color = Color.White,
                    thickness = 3.dp,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(
                            RoundedCornerShape(15.dp)
                        )
                        .background(Color.White)
                        .padding(15.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AppText.Small14(
                            text = "Jumlah yang\nharus dibayar",
                            color = AppDarkGreenColor,
                            fontWeight = FontWeight.Medium,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppText.Small14(
                                text = formatToRupiah(order.amount ?: 0),
                                color = AppBrightRed,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(Modifier.width(10.dp))
                            Button(
                                enabled = !isSubmitPaymentDisabled,
                                onClick = {
                                    onSubmitPayment()
                                },
                                colors = buttonColors(containerColor = AppToscaColor),
                                elevation = buttonElevation(
                                    defaultElevation = 4.dp
                                )
                            ) {
                                if (submissionStatus == ResponseStatus.LOADING)
                                    AppCircularLoading(useSpacer = false)
                                else
                                    AppText.Small15(
                                        text = if (!isSubmitPaymentDisabled) "Bayar" else "Menunggu Pembayaran",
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
}

@Composable
private fun ItemCard(
    modifier: Modifier = Modifier,
    order: OrderDTO,
    onFeedback: () -> Unit,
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
                    text = order?.doctor?.employeeData?.type ?: "Dokter",
                    color = AppDoctorTypeColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))
                ReadOnlyStarRatingFloat(
                    rating = order.rating?.toFloat() ?: 0f
                )
                if (order.feedback.isNullOrEmpty()) {
                    Spacer(Modifier.height(8.dp))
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
                }
            }
        }
    }
}