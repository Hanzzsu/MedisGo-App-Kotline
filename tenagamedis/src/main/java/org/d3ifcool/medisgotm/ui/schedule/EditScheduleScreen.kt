package org.d3ifcool.medisgotm.ui.schedule

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.model.Employee
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.model.ScheduleTemplate
import org.d3ifcool.medisgosh.ui.theme.AppBackgroundWhite
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppSoftWhite
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.LocalSnackbarHostState
import org.d3ifcool.medisgotm.R
import org.d3ifcool.medisgotm.ui.profile.ProfileViewModel
import org.d3ifcool.medisgotm.ui.schedule.widgets.CopyScheduleDialog
import org.d3ifcool.medisgotm.ui.schedule.widgets.CustomTimeInputDialog
import org.d3ifcool.medisgotm.ui.schedule.widgets.DayScheduleCard
import org.d3ifcool.medisgotm.ui.schedule.widgets.SaveTemplateDialog
import org.d3ifcool.medisgotm.ui.schedule.widgets.TemplateSelectionDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditScheduleScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel,
    navController: NavHostController,
) {
    val fetchedData by viewModel.profileData
    val updateStatus by viewModel.updateScheduleStatus

    // State management
    var currentSchedule by remember { mutableStateOf(Employee.getDefaultSchedule()) }
    var originalSchedule by remember { mutableStateOf(Employee.getDefaultSchedule()) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf<ScheduleTemplate?>(null) }
    var showCustomTimeDialog by remember { mutableStateOf(false) }
    var targetDayForCustomTime by remember { mutableStateOf("") }
    var showCopyDialog by remember { mutableStateOf(false) }
    var sourceDayForCopy by remember { mutableStateOf("") }
    var targetDaysForCopy by remember { mutableStateOf(setOf<String>()) }
    var showUnsavedChangesDialog by remember { mutableStateOf(false) }
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var showUpdateTemplateDialog by remember { mutableStateOf(false) }
    var showDeleteTemplateDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var templateName by remember { mutableStateOf("") }
    var templateDescription by remember { mutableStateOf("") }
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()
    // Derived state for validation
    val isScheduleValid by remember {
        derivedStateOf {
            currentSchedule.any { it.workingDay && it.availableHours.isNotEmpty() }
        }
    }

    val totalWorkingHours by remember {
        derivedStateOf {
            currentSchedule.sumOf { it.getTotalWorkingHours() }
        }
    }

    // Check for unsaved changes
    val hasUnsavedChanges by remember {
        derivedStateOf {
            currentSchedule != originalSchedule
        }
    }

    // Initialize data from current profile
    LaunchedEffect(fetchedData) {
        fetchedData?.employeeData?.schedule?.let { existingSchedule ->
            if (existingSchedule.isNotEmpty()) {
                currentSchedule = existingSchedule
                originalSchedule = existingSchedule
            }
        }
    }

    // Handle update status
    LaunchedEffect(updateStatus) {
        if (updateStatus == ResponseStatus.SUCCESS) {
            viewModel.resetUpdateScheduleStatus()
            navController.popBackStack()
        }
    }

    // Handle back button press
    BackHandler {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog = true
        } else {
            navController.popBackStack()
        }
    }

    // Update schedule helper
    fun updateScheduleDay(day: String, updater: (ScheduleDay) -> ScheduleDay) {
        currentSchedule = currentSchedule.map { scheduleDay ->
            if (scheduleDay.day == day) updater(scheduleDay) else scheduleDay
        }
    }

    // Handle navigation back
    fun handleBackNavigation() {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog = true
        } else {
            navController.popBackStack()
        }
    }

    // Dialogs
    if (showUnsavedChangesDialog) {
        AlertDialog(
            containerColor = AppBackgroundWhite,
            onDismissRequest = { showUnsavedChangesDialog = false },
            title = {
                Text(
                    text = "Perubahan Belum Disimpan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor
                )
            },
            text = {
                Text(
                    text = "Anda memiliki perubahan yang belum disimpan. Apakah Anda yakin ingin keluar?",
                    fontSize = 14.sp,
                    color = AppDarkBlueColor.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnsavedChangesDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text(
                        text = "Keluar",
                        color = AppDanger,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnsavedChangesDialog = false }
                ) {
                    Text(
                        text = "Batal",
                        color = AppDarkBlueColor,
                        fontSize = 14.sp,
                    )
                }
            }
        )
    }

    if (showConfirmDialog) {
        AppPopUp.CustomDialog(
            onDismissRequest = { showConfirmDialog = false },
            label = "Apakah Anda yakin ingin menyimpan perubahan jadwal?",
            negativeLabel = "Batal",
            positiveLabel = "Simpan",
            submissionStatus = updateStatus
        ) {
            showConfirmDialog = false
            viewModel.updateSchedule(currentSchedule)
        }
    }

    if (showResetDialog) {
        AppPopUp.CustomDialog(
            onDismissRequest = { showResetDialog = false },
            label = "Apakah Anda yakin ingin Pulihkan jadwal kerja sebelum diedit?",
            negativeLabel = "Batal",
            positiveLabel = "Ya, Reset",
            submissionStatus = updateStatus
        ) {
            showResetDialog = false
            currentSchedule = originalSchedule
        }
    }

    if (showDeleteTemplateDialog) {
        AppPopUp.CustomDialog(
            onDismissRequest = { showDeleteTemplateDialog = false },
            label = "Apakah Anda yakin ingin menghapus template?",
            negativeLabel = "Hapus",
            positiveLabel = "Batal",
            submissionStatus = updateStatus,
            onNegativeClicked = {
                if (selectedTemplate != null)
                    viewModel.deleteCustomTemplate(selectedTemplate!!.id)
            },
            onPositiveClicked = {
                showDeleteTemplateDialog = false
            }
        )
    }

    if (showTemplateDialog) {
        TemplateSelectionDialog(
            onDismissRequest = { showTemplateDialog = false },
            onTemplateSelected = { template ->
                currentSchedule = template.schedule
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    "Template diterapkan"
                )
                showTemplateDialog = false
            },
            onSaveAsTemplate = {
                showSaveTemplateDialog = true
            },
            onUpdateTemplate = {
                selectedTemplate = it
                templateName = it.name
                templateDescription = it.description
                showUpdateTemplateDialog = true
            },
            onDeleteTemplate = {
                selectedTemplate = it
                showDeleteTemplateDialog = true
            },
            viewModel = viewModel
        )
    }

    if (showSaveTemplateDialog || showUpdateTemplateDialog) {
        SaveTemplateDialog(
            templateName = templateName,
            templateDescription = templateDescription,
            onTemplateNameChange = { templateName = it },
            onTemplateDescriptionChange = { templateDescription = it },
            onDismissRequest = {
                showSaveTemplateDialog = false
                showUpdateTemplateDialog = false
                templateName = ""
                templateDescription = ""
            },
            onSaveTemplate = {
                if (templateName.isNotBlank()) {
                    if (!showUpdateTemplateDialog) {
                        val newTemplate = ScheduleTemplate(
                            id = System.currentTimeMillis().toString(),
                            name = templateName,
                            description = templateDescription.ifBlank { "Template kustom" },
                            schedule = currentSchedule,
                            isCustom = true
                        )
                        viewModel.saveCustomTemplate(newTemplate)
                        showSaveTemplateDialog = false
                        templateName = ""
                        templateDescription = ""
                    } else {
                        val newTemplate = selectedTemplate?.copy(
                            name = templateName,
                            description = templateDescription.ifBlank { "Template kustom" },
                            isCustom = true
                        )
                        if (newTemplate != null) {
                            viewModel.updateCustomTemplate(newTemplate)
                        }
                        showUpdateTemplateDialog = false
                        templateName = ""
                        templateDescription = ""
                    }
                }
            }
        )
    }

    if (showCustomTimeDialog) {
        CustomTimeInputDialog(
            onDismissRequest = {
                showCustomTimeDialog = false
                targetDayForCustomTime = ""
            },
            onConfirm = { hour, minute ->
                val formattedTime = String.format("%02d:%02d", hour, minute)
                updateScheduleDay(targetDayForCustomTime) { scheduleDay ->
                    if (!scheduleDay.availableHours.contains(formattedTime)) {
                        scheduleDay.copy(
                            availableHours = (scheduleDay.availableHours + formattedTime).distinct()
                                .sorted()
                        )
                    } else {
                        scheduleDay.copy(
                            availableHours = (scheduleDay.availableHours - formattedTime).distinct()
                                .sorted()
                        )
                    }
                }
                showCustomTimeDialog = false
                targetDayForCustomTime = ""
            }
        )
    }

    if (showCopyDialog) {
        CopyScheduleDialog(
            sourceDaySchedule = currentSchedule.find { it.day == sourceDayForCopy },
            availableDays = currentSchedule.map { it.day },
            selectedDays = targetDaysForCopy,
            onDaysSelectionChange = { targetDaysForCopy = it },
            onDismissRequest = {
                showCopyDialog = false
                sourceDayForCopy = ""
                targetDaysForCopy = emptySet()
            },
            onConfirm = {
                val sourceSchedule = currentSchedule.find { it.day == sourceDayForCopy }
                if (sourceSchedule != null) {
                    currentSchedule = currentSchedule.map { scheduleDay ->
                        if (scheduleDay.day in targetDaysForCopy) {
                            scheduleDay.copy(
                                workingDay = sourceSchedule.workingDay,
                                availableHours = sourceSchedule.availableHours,
                                fullDayOff = sourceSchedule.fullDayOff
                            )
                        } else scheduleDay
                    }
                }
                showCopyDialog = false
                sourceDayForCopy = ""
                targetDaysForCopy = emptySet()
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { handleBackNavigation() }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = AppDarkBlueColor
                    )
                }
                Text(
                    text = "Edit Jadwal Kerja",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor
                )
                Row {
                    // Templates button
                    IconButton(
                        onClick = { showTemplateDialog = true }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.save_add_svgrepo_com),
                            contentDescription = "Templates",
                            tint = AppDarkBlueColor
                        )
                    }
                }
            }

            // Unsaved changes indicator
            if (hasUnsavedChanges) {
                Spacer(Modifier.height(8.dp))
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
                            text = "Anda memiliki perubahan yang belum disimpan",
                            fontSize = 12.sp,
                            color = Color(0xFF856404),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        // Schedule Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = AppDarkBlueColor.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Jam Kerja/Minggu",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$totalWorkingHours jam",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppDarkBlueColor
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            val workingDays =
                                currentSchedule.count { it.workingDay && !it.fullDayOff }
                            Text(
                                text = "Hari Kerja",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$workingDays hari",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppDarkBlueColor
                            )
                        }
                    }

                    if (!isScheduleValid) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "⚠️ Setidaknya satu hari harus memiliki jam kerja",
                            fontSize = 12.sp,
                            color = AppDanger,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = AppDanger.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        // Instruction
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0F8FF)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = AppDarkBlueColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Atur jadwal kerja Anda untuk setiap hari. Aktifkan 'Hari Kerja' lalu pilih jam yang tersedia.",
                        fontSize = 14.sp,
                        color = AppDarkBlueColor.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        if (hasUnsavedChanges)
        // Reset Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Card(
                        onClick = {
                            showResetDialog = true
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = AppSoftWhite,
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Reset",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }

        // Daily Schedule Settings
        items(currentSchedule) { scheduleDay ->
            DayScheduleCard(
                scheduleDay = scheduleDay,
                onScheduleChange = { updatedSchedule ->
                    updateScheduleDay(scheduleDay.day) { updatedSchedule }
                },
                onAddCustomTime = { day ->
                    targetDayForCustomTime = day
                    showCustomTimeDialog = true
                },
                onCopySchedule = { day ->
                    sourceDayForCopy = day
                    showCopyDialog = true
                }
            )
        }

        // Save Button
        item {
            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    showConfirmDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppDarkBlueColor
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = isScheduleValid && updateStatus != ResponseStatus.LOADING
            ) {
                if (updateStatus == ResponseStatus.LOADING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Simpan Jadwal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
