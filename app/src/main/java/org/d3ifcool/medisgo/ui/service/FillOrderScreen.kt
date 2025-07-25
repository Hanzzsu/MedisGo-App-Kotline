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

@Composable
private fun HeaderSection(navController: NavHostController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(AppToscaColor, AppMediumLightBlueColor)
                        ),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(org.d3ifcool.medisgo.R.drawable.back_big),
                    contentDescription = "Back Button",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = "Buat Janji Temu",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton
            )
        }
    }
}

@Composable
private fun DoctorInfoSection(fetchedDoctor: User?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = fetchedDoctor?.photoUrl.toString(),
                    contentDescription = "Doctor's Profile Photo",
                    placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                    error = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fetchedDoctor?.name ?: "Dr. Unknown",
                    fontSize = 20.sp,
                    color = BackButton,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(
                    thickness = 2.dp,
                    color = AppToscaColor.copy(alpha = 0.3f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = fetchedDoctor?.employeeData?.type ?: "Specialist",
                    fontSize = 14.sp,
                    color = AppMediumLightBlueColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DateSelectionSection(
    dates: List<Long>,
    selectedDate: MutableState<Long?>,
    onDateSelected: (Long, Calendar) -> Unit,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    userTransactions: List<OrderDTO>?,
    doctorTransactions: List<OrderDTO>?,
    doctorSchedule: List<ScheduleDay>
) {
    val bookedSlots = getBookedSlots(doctorTransactions)
    val lastUserAppointment = getLastUserAppointment(userTransactions)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            Text(
                text = "Pilih Tanggal",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton,
                modifier = Modifier.padding(bottom = 12.dp).padding(horizontal = 20.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                item {
                    Spacer(Modifier.width(20.dp))
                }
                items(dates) { dateMillis ->
                    val date = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    val isSelected = selectedDate.value == dateMillis

                    val dayOfWeekInIndonesian = getDayNameInIndonesian(date)
                    val scheduleForDay = doctorSchedule.find { it.day == dayOfWeekInIndonesian }

                    val isCompletelyOff = scheduleForDay?.isCompletelyOff() ?: true // Default to off if schedule not found
                    val doctorAvailableHours = if (scheduleForDay?.isPartiallyAvailable() == true) {
                        scheduleForDay.availableHours
                    } else {
                        emptyList()
                    }

                    // Check if date is before last user appointment
                    val isBeforeLastAppointment = lastUserAppointment?.let { (lastApptCal, _) ->
                        val currentDate = Calendar.getInstance().apply {
                            timeZone = java.util.TimeZone.getTimeZone("Asia/Jakarta")
                            timeInMillis = dateMillis
                        }

                        // Only disable dates BEFORE the last appointment date, not the same date
                        currentDate.get(Calendar.YEAR) < lastApptCal.get(Calendar.YEAR) ||
                                (currentDate.get(Calendar.YEAR) == lastApptCal.get(Calendar.YEAR) &&
                                        currentDate.get(Calendar.DAY_OF_YEAR) < lastApptCal.get(
                                    Calendar.DAY_OF_YEAR
                                ))
                    } ?: false

                    // Check if all available time slots are booked or disabled for user
                    val dateKey = getDateKey(date)
                    val bookedTimes = bookedSlots[dateKey] ?: emptySet()
                    val availableTimesForUserConsideringDoctorSchedule = doctorAvailableHours.filter { time ->
                        !bookedTimes.contains(time) && !isTimeDisabledForUser(
                            date,
                            time,
                            lastUserAppointment
                        ) && !isTimePassed(date, time)
                    }
                    val isFullyBookedOrUnavailable = availableTimesForUserConsideringDoctorSchedule.isEmpty()

                    DateCard(
                        date = date,
                        isSelected = isSelected,
                        isDisabled = isBeforeLastAppointment || isFullyBookedOrUnavailable || isCompletelyOff,
                        onClick = {
                            when {
                                isCompletelyOff -> {
                                    FlashMessageHelper.showError(
                                        snackbarHostState, coroutineScope,
                                        "Dokter tidak tersedia pada hari ini."
                                    )
                                }
                                isBeforeLastAppointment -> {
                                    FlashMessageHelper.showError(
                                        snackbarHostState, coroutineScope,
                                        "Tidak dapat membuat janji sebelum tanggal appointment terakhir Anda"
                                    )
                                }

                                isFullyBookedOrUnavailable -> {
                                    FlashMessageHelper.showError(
                                        snackbarHostState, coroutineScope,
                                        "Semua slot waktu pada tanggal ini sudah terisi atau tidak tersedia."
                                    )
                                }

                                else -> {
                                    onDateSelected(dateMillis, date)
                                }
                            }
                        }
                    )
                }
                item {
                    Spacer(Modifier.width(20.dp))
                }
            }
        }
    }
}


@Composable
private fun DateCard(
    date: Calendar,
    isSelected: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isDisabled -> Brush.linearGradient(
            listOf(
                Color.Gray.copy(alpha = 0.3f),
                Color.Gray.copy(alpha = 0.2f)
            )
        )

        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = if (isSelected) Color.White else if (isDisabled) Color.Gray else Color.Black

    Card(
        modifier = Modifier
            .size(70.dp)
            .clickable(enabled = !isDisabled) { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
                        ?: "?",
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = textColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = date.get(Calendar.DAY_OF_MONTH).toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun TimeSelectionSection(
    selectedTime: MutableState<String?>,
    onTimeSelected: (String) -> Unit,
    selectedDate: MutableState<Long?>,
    doctorTransactions: List<OrderDTO>?,
    userTransactions: List<OrderDTO>?,
    doctorSchedule: List<ScheduleDay>
) {
    val bookedSlots = getBookedSlots(doctorTransactions)
    val lastUserAppointment = getLastUserAppointment(userTransactions)

    val selectedDateCalendar = selectedDate.value?.let { dateMillis ->
        Calendar.getInstance().apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Jakarta")
            timeInMillis = dateMillis
        }
    }

    val selectedDateKey = selectedDateCalendar?.let { getDateKey(it) }
    val bookedTimesForSelectedDate = selectedDateKey?.let { bookedSlots[it] } ?: emptySet()

    val timesForSelectedDate = selectedDateCalendar?.let {
        getDoctorAvailableHoursForDate(it, doctorSchedule)
    } ?: emptyList()


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            Text(
                text = "Pilih Waktu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton,
                modifier = Modifier.padding(bottom = 12.dp).padding(horizontal = 20.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                item {
                    Spacer(Modifier.width(20.dp))
                }
                items(timesForSelectedDate) { time ->
                    val isSelected = selectedTime.value == time
                    val isBooked = bookedTimesForSelectedDate.contains(time)
                    val isDisabledForUser =
                        selectedDateCalendar?.let { isTimeDisabledForUser(it, time, lastUserAppointment) } ?: true
                    val isTimePassed = selectedDateCalendar?.let { isTimePassed(it, time) } ?: true

                    TimeCard(
                        time = time,
                        isSelected = isSelected,
                        isBooked = isBooked,
                        isDisabledForUser = isDisabledForUser || isTimePassed,
                        onClick = {
                            if (!isBooked && !isDisabledForUser && !isTimePassed) {
                                onTimeSelected(time)
                            }
                        }
                    )
                }
                item {
                    Spacer(Modifier.width(20.dp))
                }
            }
            if (selectedDateCalendar != null && timesForSelectedDate.isEmpty()) {
                Text(
                    text = "Tidak ada slot waktu tersedia untuk tanggal ini.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center
                )
            } else if (selectedDateCalendar == null) {
                Text(
                    text = "Silakan pilih tanggal terlebih dahulu.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TimeCard(
    time: String,
    isSelected: Boolean,
    isBooked: Boolean,
    isDisabledForUser: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isBooked || isDisabledForUser -> Brush.linearGradient(
            listOf(
                Color.Gray.copy(alpha = 0.3f),
                Color.Gray.copy(alpha = 0.2f)
            )
        )

        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = when {
        isSelected -> Color.White
        isBooked || isDisabledForUser -> Color.Gray
        else -> BackButton
    }

    val displayText = when {
        isBooked -> "$time (Terisi)"
        isDisabledForUser -> "$time (Tidak tersedia)"
        else -> time
    }

    Card(
        modifier = Modifier
            .clickable(enabled = !isBooked && !isDisabledForUser) { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        border = if (!isSelected && !isBooked && !isDisabledForUser) BorderStroke(
            1.dp,
            AppToscaColor.copy(alpha = 0.3f)
        ) else null
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
        }
    }
}

@Composable
private fun ComplaintInputSection(
    textKeluhan: String,
    onTextChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Keluhan Anda",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                TextField(
                    value = textKeluhan,
                    onValueChange = onTextChange,
                    placeholder = {
                        Text(
                            text = "Ceritakan keluhan Anda secara singkat...",
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = AppBlueColor,
                        selectionColors = TextSelectionColors(
                            handleColor = AppBlueColor,
                            backgroundColor = AppBlueColor.copy(alpha = 0.4f)
                        )
                    ),
                    textStyle = TextStyle(fontSize = 16.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }
        }
    }
}

@Composable
private fun ImageUploadSection(
    bitmap: Bitmap?,
    onImagePick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Foto Pendukung",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2D3748)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable { onImagePick() }, // Simplified onClick
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (bitmap != null) Color.Transparent else Color(0xFFF7FAFC)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Uploaded photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Overlay for re-upload
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color.Black.copy(alpha = 0.3f),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Tap untuk mengubah",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        AppToscaColor.copy(alpha = 0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddCircle,
                                    contentDescription = null,
                                    tint = AppToscaColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Tambahkan Foto",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF2D3748)
                                )
                                Text(
                                    text = "Tap untuk memilih dari galeri atau kamera",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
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
private fun HomeImageUploadSection(
    bitmap: Bitmap?,
    onImagePick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Foto Rumah Anda",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2D3748)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable { onImagePick() }, // Simplified onClick
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (bitmap != null) Color.Transparent else Color(0xFFF7FAFC)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Uploaded photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Overlay for re-upload
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color.Black.copy(alpha = 0.3f),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "Tap untuk mengubah",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        AppToscaColor.copy(alpha = 0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddCircle,
                                    contentDescription = null,
                                    tint = AppToscaColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Tambahkan Foto",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF2D3748)
                                )
                                Text(
                                    text = "Tap untuk memilih dari galeri atau kamera",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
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
private fun SubmitButtonSection(
    enabled: Boolean,
    submitStatus: ResponseStatus,
    onSubmit: () -> Unit,
    selectedDateFinal: Calendar?,
    timeString: String,
    textKeluhan: String,
    bitmap: Bitmap?,
    homeBitmap: Bitmap?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val missingFieldsText = getMissingFieldsText(
            selectedDateFinal, timeString, textKeluhan, bitmap, homeBitmap
        )

        if (missingFieldsText != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3CD)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF856404),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = missingFieldsText,
                        fontSize = 12.sp,
                        color = Color(0xFF856404),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = onSubmit,
            enabled = submitStatus != ResponseStatus.LOADING && enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(8.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppToscaColor,
            )
        ) {
            if (submitStatus == ResponseStatus.LOADING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "BUAT JANJI TEMU",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

private fun getMissingFieldsText(
    selectedDateFinal: Calendar?,
    timeString: String,
    textKeluhan: String,
    bitmap: Bitmap?,
    homeBitmap: Bitmap?
): String? {
    val missingFields = mutableListOf<String>()

    if (selectedDateFinal == null) missingFields.add("tanggal appointment")
    if (timeString.isEmpty()) missingFields.add("jam appointment")
    if (textKeluhan.isEmpty()) missingFields.add("keluhan")
    if (bitmap == null) missingFields.add("foto pendukung")
    if (homeBitmap == null) missingFields.add("foto rumah")

    return if (missingFields.isNotEmpty()) {
        when (missingFields.size) {
            1 -> "Harap isi ${missingFields[0]} terlebih dahulu"
            2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu"
            else -> "Harap isi ${missingFields.dropLast(1).joinToString(", ")} dan ${missingFields.last()} terlebih dahulu"
        }
    } else null
}

private fun handleSubmit(
    addressResult: AddressResult?,
    selectedDateFinal: Calendar?,
    timeString: String,
    textKeluhan: String,
    bitmap: Bitmap?,
    homeBitmap: Bitmap?,
    user: FirebaseUser,
    fetchedDoctor: User?,
    viewModel: FillOrderViewModel,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    doctorTransactions: List<OrderDTO>?,
    userTransactions: List<OrderDTO>?,
    doctorSchedule: List<ScheduleDay>
) {
    val missingFields = mutableListOf<String>()

    if (selectedDateFinal == null) missingFields.add("tanggal appointment")
    if (timeString.isEmpty()) missingFields.add("jam appointment")
    if (textKeluhan.isEmpty()) missingFields.add("keluhan")
    if (bitmap == null) missingFields.add("foto pendukung")
    if (homeBitmap == null) missingFields.add("foto rumah anda")

    if (missingFields.isEmpty()) {
        // Check if the selected slot is still available
        val bookedSlots = getBookedSlots(doctorTransactions)
        val selectedDateKey = getDateKey(selectedDateFinal!!)
        val bookedTimes = bookedSlots[selectedDateKey] ?: emptySet()
        val lastUserAppointment = getLastUserAppointment(userTransactions)
        val doctorAvailableHours = getDoctorAvailableHoursForDate(selectedDateFinal, doctorSchedule)


        if (bookedTimes.contains(timeString) ||
            isTimeDisabledForUser(selectedDateFinal, timeString, lastUserAppointment) ||
            !doctorAvailableHours.contains(timeString) ||
            isTimePassed(selectedDateFinal, timeString)
        ) {
            FlashMessageHelper.showError(
                snackbarHostState, coroutineScope,
                "Slot waktu sudah terisi atau tidak tersedia. Silakan pilih slot lain."
            )
        } else {
            // Slot is available, proceed normally
            viewModel.submitOrder(
                order = Order(
                    emailPasien = user.email,
                    patientLocation = addressResult,
                    emailTenagaMedis = fetchedDoctor?.email ?: "",
                    description = textKeluhan,
                    supportingImageUrl = "",
                    orderStatus = OrderStatus.UNPAID,
                    appointmentTime = DateFormatter.combineDateAndTime(
                        selectedDate = selectedDateFinal,
                        timeString = timeString
                    ),
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                ),
                bitmap = bitmap!!,
                homeBitmap = homeBitmap!!,
            )
        }
    } else {
        val message = when (missingFields.size) {
            1 -> "Harap isi ${missingFields[0]} terlebih dahulu!"
            2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu!"
            else -> "Harap isi ${
                missingFields.dropLast(1).joinToString(", ")
            } dan ${missingFields.last()} terlebih dahulu!"
        }

        FlashMessageHelper.showError(
            snackbarHostState, coroutineScope,
            message,
        )
    }
}


// Add these helper functions at the top of your FillOrderScreen file

@SuppressLint("DefaultLocale")
private fun getBookedSlots(transactions: List<OrderDTO>?): Map<String, Set<String>> {
    val bookedSlots = mutableMapOf<String, MutableSet<String>>()

    transactions?.forEach { order ->
        order.appointmentTime?.let { timestamp ->
            val calendar = Calendar.getInstance().apply {
                timeInMillis = timestamp.toDate().time
            }
            val dateKey = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}-${
                calendar.get(Calendar.DAY_OF_MONTH)
            }"
            val timeKey = String.format("%02d:00", calendar.get(Calendar.HOUR_OF_DAY))

            bookedSlots.getOrPut(dateKey) { mutableSetOf() }.add(timeKey)
        }
    }

    return bookedSlots
}

private fun getDateKey(calendar: Calendar): String {
    return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}-${calendar.get(Calendar.DAY_OF_MONTH)}"
}

private fun getDayNameInIndonesian(calendar: Calendar): String {
    return when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "Minggu"
        Calendar.MONDAY -> "Senin"
        Calendar.TUESDAY -> "Selasa"
        Calendar.WEDNESDAY -> "Rabu"
        Calendar.THURSDAY -> "Kamis"
        Calendar.FRIDAY -> "Jumat"
        Calendar.SATURDAY -> "Sabtu"
        else -> ""
    }
}

private fun getDoctorAvailableHoursForDate(date: Calendar, doctorSchedule: List<ScheduleDay>): List<String> {
    val dayName = getDayNameInIndonesian(date)
    val scheduleDay = doctorSchedule.find { it.day == dayName }
    return if (scheduleDay?.workingDay == true && !scheduleDay.fullDayOff) {
        scheduleDay.availableHours
    } else {
        emptyList()
    }
}

private fun getLastUserAppointment(userTransactions: List<OrderDTO>?): Pair<Calendar, String>? {
    return userTransactions
        ?.filter { it.orderStatus == OrderStatus.ONGOING } // Consider only relevant statuses
        ?.mapNotNull { order ->
            order.appointmentTime?.let { timestamp ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = timestamp.toDate().time
                }
                val timeString = String.format("%02d:00", calendar.get(Calendar.HOUR_OF_DAY))
                Pair(calendar, timeString)
            }
        }
        ?.maxByOrNull { it.first.timeInMillis }
}

private fun isTimePassed(date: Calendar, time: String): Boolean {
    val currentTime = Calendar.getInstance()
    val appointmentTime = Calendar.getInstance().apply {
        timeInMillis = date.timeInMillis
        val hour = time.split(":")[0].toInt()
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return appointmentTime.before(currentTime)
}

private fun isTimeDisabledForUser(
    selectedDate: Calendar?,
    time: String,
    lastUserAppointment: Pair<Calendar, String>?
): Boolean {
    if (selectedDate == null || lastUserAppointment == null) return false

    val lastAppointmentDate = lastUserAppointment.first
    val lastAppointmentTime = lastUserAppointment.second

    val selectedDateKey = getDateKey(selectedDate)
    val lastAppointmentDateKey = getDateKey(lastAppointmentDate)

    // If it's the same date as the last appointment
    if (selectedDateKey == lastAppointmentDateKey) {
        val timeHour = time.split(":")[0].toInt()
        val lastAppointmentHour = lastAppointmentTime.split(":")[0].toInt()

        // Disable times that are earlier than or equal to the last appointment time
        return timeHour <= lastAppointmentHour
    }

    // If it's before the last appointment date, disable all times
    return selectedDate.timeInMillis < lastAppointmentDate.timeInMillis
}

private fun findNextAvailableSlot(
    bookedSlots: Map<String, Set<String>>,
    doctorSchedule: List<ScheduleDay>,
    userTransactions: List<OrderDTO>?,
    startFromDate: Calendar = Calendar.getInstance(),
    startFromTime: String? = null
): Pair<Calendar, String>? {
    val searchCalendar = Calendar.getInstance().apply {
        timeInMillis = startFromDate.timeInMillis
    }

    val lastUserAppointment = getLastUserAppointment(userTransactions)

    // Search for next 30 days
    repeat(30) { dayOffset ->
        val currentDayName = getDayNameInIndonesian(searchCalendar)
        val scheduleForDay = doctorSchedule.find { it.day == currentDayName }

        if (scheduleForDay?.isCompletelyOff() == false) { // Only consider working days
            val dateKey = getDateKey(searchCalendar)
            val bookedTimes = bookedSlots[dateKey] ?: emptySet()
            val doctorAvailableHours = scheduleForDay.availableHours

            val timesToCheck = if (dayOffset == 0 && startFromTime != null) {
                // If it's the same day as the original selection, start from the selected time
                // and only consider doctor's available hours that are after or equal to startFromTime
                val startIndex = doctorAvailableHours.indexOf(startFromTime)
                if (startIndex != -1) doctorAvailableHours.drop(startIndex) else doctorAvailableHours
            } else {
                doctorAvailableHours
            }

            timesToCheck.forEach { time ->
                if (!bookedTimes.contains(time) &&
                    !isTimeDisabledForUser(searchCalendar, time, lastUserAppointment) &&
                    !isTimePassed(searchCalendar, time)
                ) {
                    return Pair(
                        Calendar.getInstance().apply {
                            timeInMillis = searchCalendar.timeInMillis
                        },
                        time
                    )
                }
            }
        }
        searchCalendar.add(Calendar.DAY_OF_YEAR, 1)
    }

    return null
}
