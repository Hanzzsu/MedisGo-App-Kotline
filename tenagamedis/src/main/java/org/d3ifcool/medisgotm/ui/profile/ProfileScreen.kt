package org.d3ifcool.medisgotm.ui.profile

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppInput
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.component.TooltipComponent
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppGreenSuccess
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppSoftWhite
import org.d3ifcool.medisgosh.ui.theme.Archivo
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel,
    navController: NavHostController
) {
    val fetchedData by viewModel.profileData
    val reviews by viewModel.reviews
    var showLogoutDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val state = rememberPullToRefreshState()
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(1000)
            viewModel.observeProfileData()
            isRefreshing = false
        }
    }
    val context = LocalContext.current
    var showImagePicker by remember { mutableStateOf(false) }
    val changePfpStatus by viewModel.changePfpStatus // Add this to ProfileViewModel
// Add these state variables after the existing state declarations
    var previewImageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var showPreviewDialog by remember { mutableStateOf(false) }

// Modify the existing imagePickerLauncher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { selectedUri ->
            try {
                val inputStream = context.contentResolver.openInputStream(selectedUri)
                val bytes = inputStream?.readBytes()
                bytes?.let { imageBytes ->
                    previewImageBytes = imageBytes
                    showPreviewDialog = true
                }
                inputStream?.close()
            } catch (e: Exception) {
                Log.e("ProfileScreen", "Error processing selected image: ${e.message}")
            }
        }
    }

    if (showLogoutDialog) {
        AppPopUp.CustomDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            label = "Apakah anda yakin ingin keluar?",
            negativeLabel = "Tidak",
            positiveLabel = "Ya",
            submissionStatus = ResponseStatus.IDLE,
        ) {
            viewModel.logout()
        }
    }

    if (showPreviewDialog && previewImageBytes != null) {
        AppPopUp.CustomDialog(
            onDismissRequest = {
                showPreviewDialog = false
                previewImageBytes = null
            },
            label = "Konfirmasi Foto Profil",
            negativeLabel = "Batal",
            positiveLabel = "Ya",
            submissionStatus = changePfpStatus,
            newContent = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Apakah Anda yakin ingin menggunakan foto ini sebagai foto profil?",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Preview image
                    AsyncImage(
                        model = previewImageBytes,
                        contentDescription = "Preview Profile Photo",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        ) {
            previewImageBytes?.let { bytes ->
                viewModel.changePfp(bytes)
                showPreviewDialog = false
                previewImageBytes = null
            }
        }
    }

    // Replace with this new LaunchedEffect
    LaunchedEffect(showImagePicker) {
        if (showImagePicker) {
            imagePickerLauncher.launch("image/*")
            showImagePicker = false
        }
    }

    // Add LaunchedEffect to handle successful profile picture change
    LaunchedEffect(changePfpStatus) {
        if (changePfpStatus == ResponseStatus.SUCCESS) {
            // Refresh profile data to get the updated photo URL
            viewModel.observeProfileData()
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
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            contentPadding = PaddingValues(top = 32.dp, bottom = 24.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(
                        modifier = Modifier.size(50.dp),
                        onClick = {
                           showLogoutDialog = true
                        }) {
                        Icon(
                            painter = painterResource(R.drawable.exit_svgrepo_com),
                            contentDescription = "Logout Button",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            // Bagian Profil - Updated with clickable profile picture
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(42.dp))
                            .clickable { showImagePicker = true }
                    ) {
                        if (fetchedData != null && !fetchedData!!.photoUrl.isNullOrEmpty()) {
                            AsyncImage(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                model = fetchedData?.photoUrl.toString(),
                                contentDescription = "User's Profile Photo",
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Image(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                                painter = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                                contentDescription = "Profile Tenaga Medis",
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Camera overlay icon
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AppDarkToscaColor)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (changePfpStatus == ResponseStatus.LOADING) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.camera),
                                    contentDescription = "Change Profile Picture",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = fetchedData?.name ?: "-",
                        fontSize = 36.sp,
                        color = BackButton,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = fetchedData?.employeeData?.type ?: "-",
                        fontSize = 20.sp,
                        color = AppMediumLightBlueColor,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 21.sp
                    )

                    // Show success/error message for profile picture change
                    if (changePfpStatus == ResponseStatus.SUCCESS) {
                        LaunchedEffect(changePfpStatus) {
                            delay(2000)
                            viewModel.resetChangePfpStatus()
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = changePfpStatus.message ?: "-",
                            color = AppGreenSuccess,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    } else if (changePfpStatus == ResponseStatus.FAILED) {
                        LaunchedEffect(changePfpStatus) {
                            delay(3000)
                            viewModel.resetChangePfpStatus()
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = changePfpStatus.message ?: "-",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(34.dp))
            }

            // Bagian Spesialis
            item {
                Text(
                    text = "Spesialis",
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(15.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(AppDarkToscaColor)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = fetchedData?.employeeData?.type ?: "-",
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(42.dp))
            }

            // Bagian STR
            item {
                Text(
                    text = "STR (Surat Tanda Registrasi)",
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        modifier = Modifier.size(33.dp),
                        painter = painterResource(org.d3ifcool.medisgosh.R.drawable.garuda),
                        contentDescription = "Garuda",
                    )
                    Text(
                        text = fetchedData?.employeeData?.strNumber ?: "-",
                        fontSize = 20.sp
                    )
                }
                Spacer(Modifier.height(42.dp))
            }

            // Bagian Jadwal Ketersediaan - Updated for new ScheduleDay structure
            item {
                val schedule = fetchedData?.employeeData?.schedule ?: emptyList()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jadwal Ketersediaan",
                        fontSize = 20.sp
                    )
                    IconButton(
                        onClick = {
                            // Navigate to EditScheduleScreen
                            navController.navigate(Screen.Employee.EditSchedule.route)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Schedule",
                            tint = AppDarkBlueColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                // Display schedule overview
                if (schedule.isNotEmpty()) {
                    // Weekly schedule cards
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 4,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        schedule.forEach { scheduleDay ->
                            val color = when {
                                scheduleDay.isCompletelyOff() -> AppDanger.copy(alpha = 0.7f)
                                scheduleDay.isPartiallyAvailable() -> AppGreenSuccess
                                else -> AppDarkToscaColor.copy(alpha = 0.5f)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp, 30.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(color),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = scheduleDay.day,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Show available hours indicator
                                if (scheduleDay.isPartiallyAvailable()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        scheduleDay.availableHours.take(3).forEach { _ ->
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .background(
                                                        color = AppDarkBlueColor,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                        if (scheduleDay.availableHours.size > 3) {
                                            Text(
                                                text = "...",
                                                fontSize = 8.sp,
                                                color = AppDarkBlueColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Schedule summary card
                    Spacer(Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = AppDarkBlueColor.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Total Jam Kerja/Minggu",
                                        fontSize = 12.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "${schedule.sumOf { it.getTotalWorkingHours() }} jam",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppDarkBlueColor
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "Hari Kerja",
                                        fontSize = 12.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "${schedule.count { it.workingDay && !it.isCompletelyOff() }} hari",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AppDarkBlueColor
                                    )
                                }
                            }
                        }
                    }

                    // Detailed schedule breakdown
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = AppSoftWhite,
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Detail Jadwal:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppDarkBlueColor
                            )
                            Spacer(Modifier.height(8.dp))

                            schedule.filter { it.isPartiallyAvailable() }.forEach { scheduleDay ->
                                TooltipComponent(
                                    text = "${scheduleDay.day}\n${
                                        scheduleDay.availableHours.joinToString(
                                            ", "
                                        )
                                    }"
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = scheduleDay.day,
                                            fontSize = 11.sp,
                                            color = AppDarkBlueColor.copy(alpha = 0.8f)
                                        )

                                        Text(
                                            text = "${scheduleDay.availableHours.size} jam tersedia",
                                            fontSize = 11.sp,
                                            color = AppDarkBlueColor.copy(alpha = 0.8f),
                                            fontStyle = FontStyle.Italic
                                        )
                                    }
                                }

                                // Show first few time slots
                                if (scheduleDay.availableHours.isNotEmpty()) {
                                    Text(
                                        text = scheduleDay.availableHours.take(5)
                                            .joinToString(", ") +
                                                if (scheduleDay.availableHours.size > 5) "..." else "",
                                        fontSize = 10.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }

                                if (scheduleDay != schedule.last { it.isPartiallyAvailable() }) {
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                } else {
                    // No schedule set - show default message
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFFF8F00),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Jadwal belum diatur. Klik tombol edit untuk mengatur jadwal kerja Anda.",
                                fontSize = 14.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(42.dp))
            }
            // Bagian Informasi Profesional
            item {
                var isEditingProfessional by remember { mutableStateOf(false) }
                var tempWorkPlace by remember {
                    mutableStateOf(
                        fetchedData?.employeeData?.workPlace ?: ""
                    )
                }
                var tempGraduateAt by remember {
                    mutableStateOf(
                        fetchedData?.employeeData?.graduateAt ?: ""
                    )
                }
                var tempExperienceYear by remember {
                    mutableStateOf(
                        fetchedData?.employeeData?.experienceYear ?: ""
                    )
                }
                var tempLastDegree by remember {
                    mutableStateOf(
                        fetchedData?.employeeData?.lastDegree ?: ""
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Informasi Profesional",
                        fontSize = 20.sp
                    )
                    IconButton(
                        onClick = {
                            if (isEditingProfessional) {
                                // Save changes - you'll need to call your viewModel save method here
                                // viewModel.updateProfessionalInfo(tempWorkPlace, tempGraduateAt, tempExperienceYear, tempLastDegree)
                            }
                            isEditingProfessional = !isEditingProfessional
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isEditingProfessional) "Save Professional Info" else "Edit Professional Info",
                            tint = AppDarkBlueColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                if (isEditingProfessional) {
                    // Edit Mode
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppInput.WithLabel(

                            imeAction = ImeAction.Next,
                            label = "Tempat Kerja",
                            value = tempWorkPlace,
                            placeHolder = "Masukkan tempat kerja",
                            testTag = "workplace_input",
                            onValueChange = { tempWorkPlace = it }
                        )

                        AppInput.WithLabel(
                            imeAction = ImeAction.Next,
                            label = "Universitas Lulusan",
                            value = tempGraduateAt,
                            placeHolder = "Masukkan universitas lulusan",
                            testTag = "graduate_input",
                            onValueChange = { tempGraduateAt = it }
                        )

                        AppInput.WithLabel(
                            imeAction = ImeAction.Next,
                            label = "Pengalaman Kerja",
                            value = tempExperienceYear,
                            placeHolder = "Contoh: 5 tahun",
                            testTag = "experience_input",
                            onValueChange = { tempExperienceYear = it }
                        )

                        AppInput.WithLabel(
                            imeAction = ImeAction.Done,
                            label = "Gelar Terakhir",
                            value = tempLastDegree,
                            placeHolder = "Contoh: S1 Kedokteran",
                            testTag = "degree_input",
                            onValueChange = { tempLastDegree = it }
                        )

                        // Save/Cancel buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    // Reset to original values
                                    tempWorkPlace = fetchedData?.employeeData?.workPlace ?: ""
                                    tempGraduateAt = fetchedData?.employeeData?.graduateAt ?: ""
                                    tempExperienceYear =
                                        fetchedData?.employeeData?.experienceYear ?: ""
                                    tempLastDegree = fetchedData?.employeeData?.lastDegree ?: ""
                                    isEditingProfessional = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = AppDarkBlueColor
                                ),
                                border = BorderStroke(1.dp, AppDarkBlueColor)
                            ) {
                                Text(
                                    text = "Batal",
                                    color = AppDarkBlueColor,
                                    fontSize = 14.sp
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.updateProfessionalInfo(
                                        tempWorkPlace,
                                        tempGraduateAt,
                                        tempExperienceYear,
                                        tempLastDegree
                                    )
                                    isEditingProfessional = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppDarkToscaColor
                                )
                            ) {
                                Text(
                                    text = "Simpan",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    // Display Mode
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = AppSoftWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Tempat Kerja
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tempat Kerja:",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = fetchedData?.employeeData?.workPlace?.takeIf { it.isNotEmpty() }
                                        ?: "-",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            // Universitas Lulusan
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Lulusan:",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = fetchedData?.employeeData?.graduateAt?.takeIf { it.isNotEmpty() }
                                        ?: "-",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            // Pengalaman
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Pengalaman:",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = fetchedData?.employeeData?.experienceYear?.takeIf { it.isNotEmpty() }
                                        ?: "-",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            // Gelar Terakhir
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Gelar Terakhir:",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = fetchedData?.employeeData?.lastDegree?.takeIf { it.isNotEmpty() }
                                        ?: "-",
                                    fontSize = 14.sp,
                                    color = AppDarkBlueColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(42.dp))
            }
            // Bagian Rating
            item {
                Text(
                    text = "Rating",
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(8.dp))
                if ((fetchedData?.employeeData?.transactionComplete ?: 0) > 0) {
                    Text(
                        text = "${fetchedData?.employeeData?.transactionComplete} transaksi diselesaikan",
                        fontSize = 15.sp
                    )
                    if (!reviews.isNullOrEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${reviews?.size} ulasan",
                            fontSize = 15.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals()
                        .toString()
                        .replace('.', ','),
                    fontSize = 96.sp,
                    fontFamily = Archivo,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xff2D3962),
                )
                ReadOnlyStarRatingFloat(
                    rating = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals()
                        ?: 0f,
                    maxRating = 5,
                )

                // Button to navigate to ratings screen
                if (!reviews.isNullOrEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    TextButton(
                        onClick = {
                            navController.navigate(Screen.Employee.Reviews.route)
                        }
                    ) {
                        Text(
                            text = "Lihat ulasan",
                            color = AppDarkBlueColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppDarkBlueColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(42.dp))
            }

            // Logout Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            showLogoutDialog = true
                        },
                        colors = buttonColors(containerColor = AppDanger),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        AppText.Small15(
                            text = "Log-Out",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}