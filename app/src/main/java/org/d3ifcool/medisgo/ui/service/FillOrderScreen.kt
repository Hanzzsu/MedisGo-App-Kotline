package org.d3ifcool.medisgo.ui.service

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.abidzakly.essentials.geolocation.AddressResult
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.ui.service.helper.fill_order.ComplaintInputSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.DateSelectionSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.DoctorInfoSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.findNextAvailableSlot
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getBookedSlots
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDateKey
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDoctorAvailableHoursForDate
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getLastUserAppointment
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.handleSubmit
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimeDisabledForUser
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimePassed
import org.d3ifcool.medisgo.ui.service.helper.fill_order.HeaderSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.HomeImageUploadSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.ImageUploadSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.SubmitButtonSection
import org.d3ifcool.medisgo.ui.service.helper.fill_order.TimeSelectionSection
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.DateFormatter
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FillOrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser,
    navController: NavHostController,
    viewModel: FillOrderViewModel,
    addressResult: AddressResult?,
    topPadding: Dp,
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()

    // State variables
    var selectedDateFinal by remember { mutableStateOf<Calendar?>(null) }
    var timeString by remember { mutableStateOf("") }
    var bitmap: Bitmap? by remember { mutableStateOf(null) }
    var homeBitmap: Bitmap? by remember { mutableStateOf(null) }
    var textKeluhan by remember { mutableStateOf("") }
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    val fetchedDoctor by viewModel.fetchedDoctor
    val submitStatus by viewModel.submitStatus
    val fetchedUserTransactions by viewModel.fetchedUserTransactions
    val fetchedDoctorTransactions by viewModel.fetchedDoctorTransactions
    val selectedDate = remember { mutableStateOf<Long?>(null) }
    val selectedTime = remember { mutableStateOf<String?>(null) }
    val state = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(300)
            viewModel.getDoctorById()
            isRefreshing = false
        }
    }

    // Image picker launcher
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        bitmap = MediaUtils.getCroppedImage(context.contentResolver, it)
    }

    // Image picker launcher
    val launcherHome = rememberLauncherForActivityResult(CropImageContract()) {
        homeBitmap = MediaUtils.getCroppedImage(context.contentResolver, it)
    }

    // Generate dates for the next 30 days (excluding past dates)
    val dates = remember(fetchedDoctor?.employeeData?.schedule) {
        val currentTime = Calendar.getInstance()
        (0..29).mapNotNull { offset ->
            val dateCandidate = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }

            // Only include dates that haven't passed yet
            if (dateCandidate.get(Calendar.YEAR) > currentTime.get(Calendar.YEAR) ||
                (dateCandidate.get(Calendar.YEAR) == currentTime.get(Calendar.YEAR) &&
                        dateCandidate.get(Calendar.DAY_OF_YEAR) >= currentTime.get(Calendar.DAY_OF_YEAR))
            ) {
                dateCandidate.timeInMillis
            } else null
        }
    }

    val doctorSchedule = fetchedDoctor?.employeeData?.schedule ?: emptyList()

    // Handle submit status changes
    LaunchedEffect(submitStatus) {
        when (submitStatus) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    submitStatus.message ?: "Janji telah dibuat"
                )
                AppHelper.navigate(navController, Screen.Client.Orders.route)
                viewModel.reset()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    submitStatus.message ?: "Terjadi kesalahan"
                )
                viewModel.reset()
            }

            else -> Unit
        }
    }

    LaunchedEffect(fetchedDoctorTransactions, fetchedUserTransactions, selectedDate.value, selectedTime.value, fetchedDoctor?.employeeData?.schedule) {
        val currentSelectedDate = selectedDate.value
        val currentSelectedTime = selectedTime.value

        if (currentSelectedDate != null && currentSelectedTime != null) {
            val selectedCalendar = Calendar.getInstance().apply {
                timeInMillis = currentSelectedDate
            }

            val doctorAvailableTimes = getDoctorAvailableHoursForDate(selectedCalendar, doctorSchedule)

            val bookedSlots = getBookedSlots(fetchedDoctorTransactions)
            val selectedDateKey = getDateKey(selectedCalendar)
            val bookedTimes = bookedSlots[selectedDateKey] ?: emptySet()
            val lastUserAppointment = getLastUserAppointment(fetchedUserTransactions)

            // Check if current selection is still valid
            val isCurrentSlotTaken = bookedTimes.contains(currentSelectedTime)
            val isCurrentSlotDisabledForUser =
                isTimeDisabledForUser(selectedCalendar, currentSelectedTime, lastUserAppointment)
            val isCurrentSlotPassed = isTimePassed(selectedCalendar, currentSelectedTime)
            val isCurrentSlotUnavailableByDoctor = !doctorAvailableTimes.contains(currentSelectedTime)


            if (isCurrentSlotTaken || isCurrentSlotDisabledForUser || isCurrentSlotPassed || isCurrentSlotUnavailableByDoctor) {
                // Find next available slot
                val nextAvailable = findNextAvailableSlot(
                    bookedSlots = bookedSlots,
                    doctorSchedule = doctorSchedule,
                    userTransactions = fetchedUserTransactions,
                    startFromDate = selectedCalendar,
                    startFromTime = currentSelectedTime
                )

                if (nextAvailable != null) {
                    val (newDate, newTime) = nextAvailable

                    // Update selected date and time
                    selectedDate.value = newDate.timeInMillis
                    selectedTime.value = newTime
                    selectedDateFinal = newDate
                    timeString = newTime

                    // Show notification to user
                    val dateFormat = java.text.SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                    val formattedDate = dateFormat.format(newDate.time)

                    FlashMessageHelper.showInfo(
                        snackbarHostState, coroutineScope,
                        "Slot waktu Anda dipindahkan ke $formattedDate pukul $newTime karena slot sebelumnya sudah terisi atau tidak tersedia."
                    )
                } else {
                    // No available slots, clear selections
                    selectedDate.value = null
                    selectedTime.value = null
                    selectedDateFinal = null
                    timeString = ""

                    FlashMessageHelper.showError(
                        snackbarHostState, coroutineScope,
                        "Maaf, tidak ada slot waktu yang tersedia untuk 30 hari ke depan. Silakan coba lagi nanti."
                    )
                }
            }
        }
    }

    AppContainer.Default(
        modifier = modifier,
        snackbarHost = { FlashMessageHelper.FlashMessageHost(snackbarHostState) }
    ) { paddingValues ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            state = state,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Bar Section
                item {
                    Spacer(Modifier.height(topPadding))
                    AppTopBar(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        imageUrl = user.photoUrl.toString(),
                        state = imageLoadStatus,
                        onStateChange = { imageLoadStatus = it }
                    ) {
                        AppHelper.navigate(navController, Screen.General.Profile.route)
                    }
                }

                // Header with Back Button
                item {
                    HeaderSection(navController = navController)
                }

                // Doctor Information Section
                item {
                    DoctorInfoSection(fetchedDoctor = fetchedDoctor)
                }

                // Date Selection Section
                item {
                    DateSelectionSection(
                        dates = dates,
                        selectedDate = selectedDate,
                        onDateSelected = { dateMillis, calendar ->
                            selectedDate.value = dateMillis
                            selectedDateFinal = calendar
                            selectedTime.value = null
                        },
                        snackbarHostState = snackbarHostState,
                        userTransactions = fetchedUserTransactions,
                        doctorTransactions = fetchedDoctorTransactions,
                        doctorSchedule = doctorSchedule,
                        coroutineScope = coroutineScope
                    )
                }

                // Time Selection Section
                item {
                    TimeSelectionSection(
                        selectedTime = selectedTime,
                        selectedDate = selectedDate,
                        doctorTransactions = fetchedDoctorTransactions,
                        userTransactions = fetchedUserTransactions,
                        doctorSchedule = doctorSchedule,
                        onTimeSelected = { time ->
                            selectedTime.value = time
                            timeString = time
                        }
                    )
                }

                // Complaint Input Section
                item {
                    ComplaintInputSection(
                        textKeluhan = textKeluhan,
                        onTextChange = { textKeluhan = it }
                    )
                }

                // Image Upload Section
                item {
                    ImageUploadSection(
                        bitmap = bitmap,
                        onImagePick = {
                            val options = CropImageContractOptions(
                                null, CropImageOptions(
                                    imageSourceIncludeGallery = true,
                                    imageSourceIncludeCamera = true,
                                    fixAspectRatio = true,
                                    outputCompressQuality = 80
                                )
                            )
                            launcher.launch(options)
                        }
                    )
                }

                // Home Image Upload Section
                item {
                    HomeImageUploadSection(
                        bitmap = homeBitmap,
                        onImagePick = {
                            val options = CropImageContractOptions(
                                null, CropImageOptions(
                                    imageSourceIncludeGallery = true,
                                    imageSourceIncludeCamera = true,
                                    fixAspectRatio = true,
                                    outputCompressQuality = 80
                                )
                            )
                            launcherHome.launch(options)
                        }
                    )
                }

                // Submit Button Section
                // Submit Button Section
                item {
                    SubmitButtonSection(
                        enabled = run {
                            val missingFields = mutableListOf<String>()

                            if (selectedDateFinal == null) missingFields.add("tanggal appointment")
                            if (timeString.isEmpty()) missingFields.add("jam appointment")
                            if (textKeluhan.isEmpty()) missingFields.add("keluhan")
                            if (bitmap == null) missingFields.add("foto pendukung")
                            if (homeBitmap == null) missingFields.add("foto rumah anda")

                            missingFields.isEmpty()
                        },
                        submitStatus = submitStatus,
                        onSubmit = {
                            handleSubmit(
                                addressResult = addressResult,
                                selectedDateFinal = selectedDateFinal,
                                timeString = timeString,
                                textKeluhan = textKeluhan,
                                bitmap = bitmap,
                                homeBitmap = homeBitmap,
                                user = user,
                                fetchedDoctor = fetchedDoctor,
                                viewModel = viewModel,
                                snackbarHostState = snackbarHostState,
                                doctorTransactions = fetchedDoctorTransactions,
                                userTransactions = fetchedUserTransactions,
                                doctorSchedule = doctorSchedule,
                                coroutineScope = coroutineScope
                            )
                        },
                        selectedDateFinal = selectedDateFinal,
                        timeString = timeString,
                        textKeluhan = textKeluhan,
                        bitmap = bitmap,
                        homeBitmap = homeBitmap
                    )
                }
            }
        }
    }
}
