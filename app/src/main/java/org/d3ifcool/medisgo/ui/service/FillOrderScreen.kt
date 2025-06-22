package org.d3ifcool.medisgo.ui.service

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.Order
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

@Composable
fun FillOrderScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser,
    navController: NavHostController,
    viewModel: FillOrderViewModel,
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
    var textKeluhan by remember { mutableStateOf("") }
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    val fetchedDoctor by viewModel.fetchedDoctor
    val submitStatus by viewModel.submitStatus
    val selectedDate = remember { mutableStateOf<Long?>(null) }
    val selectedTime = remember { mutableStateOf<String?>(null) }

    // Image picker launcher
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        bitmap = MediaUtils.getCroppedImage(context.contentResolver, it)
    }

    // Generate dates for the next 7 days
    val dates = remember {
        (0..6).map { offset ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }.timeInMillis
        }
    }

    // Available time slots
    val times = remember { listOf("09:00", "10:00", "13:00", "15:00", "17:00") }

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

    AppContainer.Default(
        modifier = modifier,
        snackbarHost = { FlashMessageHelper.FlashMessageHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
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
                    },
                    snackbarHostState = snackbarHostState,
                    coroutineScope = coroutineScope
                )
            }

            // Time Selection Section
            item {
                TimeSelectionSection(
                    times = times,
                    selectedTime = selectedTime,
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

            // Submit Button Section
            item {
                SubmitButtonSection(
                    submitStatus = submitStatus,
                    onSubmit = {
                        handleSubmit(
                            selectedDateFinal = selectedDateFinal,
                            timeString = timeString,
                            textKeluhan = textKeluhan,
                            bitmap = bitmap,
                            user = user,
                            fetchedDoctor = fetchedDoctor,
                            viewModel = viewModel,
                            snackbarHostState = snackbarHostState,
                            coroutineScope = coroutineScope
                        )
                    }
                )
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
                    painter = painterResource(R.drawable.back_big),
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
    snackbarHostState: Any,
    coroutineScope: Any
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
                text = "Pilih Tanggal",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(dates) { dateMillis ->
                    val date = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    val isSelected = selectedDate.value == dateMillis
                    val dayOfWeek = date.get(Calendar.DAY_OF_WEEK)
                    val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY

                    DateCard(
                        date = date,
                        isSelected = isSelected,
                        isWeekend = isWeekend,
                        onClick = {
                            if (isWeekend) {
                                // Handle weekend selection error
                            } else {
                                onDateSelected(dateMillis, date)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DateCard(
    date: Calendar,
    isSelected: Boolean,
    isWeekend: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isWeekend -> Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.3f), Color.Gray.copy(alpha = 0.2f)))
        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = if (isSelected) Color.White else if (isWeekend) Color.Gray else Color.Black

    Card(
        modifier = Modifier
            .size(70.dp)
            .clickable(enabled = !isWeekend) { onClick() },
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
                    text = date.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH) ?: "?",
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
    times: List<String>,
    selectedTime: MutableState<String?>,
    onTimeSelected: (String) -> Unit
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
                text = "Pilih Waktu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BackButton,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(times) { time ->
                    val isSelected = selectedTime.value == time

                    TimeCard(
                        time = time,
                        isSelected = isSelected,
                        onClick = { onTimeSelected(time) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeCard(
    time: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
    } else {
        Brush.linearGradient(listOf(Color.White, Color.White))
    }

    Card(
        modifier = Modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        border = if (!isSelected) BorderStroke(1.dp, AppToscaColor.copy(alpha = 0.3f)) else null
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = time,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) Color.White else BackButton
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
            modifier = Modifier.fillMaxWidth().padding(20.dp),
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
                    .clickable {
                        val options = CropImageContractOptions(
                            null, CropImageOptions(
                                imageSourceIncludeGallery = true,
                                imageSourceIncludeCamera = true,
                                fixAspectRatio = true,
                                outputCompressQuality = 50,
                            )
                        )
                        onImagePick()
                    },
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
                            bitmap = bitmap!!.asImageBitmap(),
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
    submitStatus: ResponseStatus,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onSubmit,
            enabled = submitStatus != ResponseStatus.LOADING,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(8.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppToscaColor,
                disabledContainerColor = AppToscaColor.copy(alpha = 0.6f)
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

private fun handleSubmit(
    selectedDateFinal: Calendar?,
    timeString: String,
    textKeluhan: String,
    bitmap: Bitmap?,
    user: FirebaseUser,
    fetchedDoctor: User?,
    viewModel: FillOrderViewModel,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
) {
    val missingFields = mutableListOf<String>()

    if (selectedDateFinal == null) missingFields.add("tanggal appointment")
    if (timeString.isEmpty()) missingFields.add("jam appointment")
    if (textKeluhan.isEmpty()) missingFields.add("keluhan")
    if (bitmap == null) missingFields.add("foto pendukung")

    if (missingFields.isEmpty()) {
        viewModel.submitOrder(
            order = Order(
                emailPasien = user.email,
                emailTenagMedis = fetchedDoctor?.email ?: "",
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
            bitmap = bitmap!!
        )
    } else {
        val message = when (missingFields.size) {
            1 -> "Harap isi ${missingFields[0]} terlebih dahulu!"
            2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu!"
            else -> "Harap isi ${missingFields.dropLast(1).joinToString(", ")} dan ${missingFields.last()} terlebih dahulu!"
        }

        FlashMessageHelper.showSuccess(
            snackbarHostState, coroutineScope,
            message,
        )
    }
}