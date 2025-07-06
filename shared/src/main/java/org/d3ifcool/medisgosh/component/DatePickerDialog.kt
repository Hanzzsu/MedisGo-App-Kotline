package org.d3ifcool.medisgosh.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Timestamp
import org.d3ifcool.medisgosh.ui.theme.*
import java.time.LocalDate
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
    onDismissRequest: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(0.dp)
            ) {
                // Header with gradient background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    AppBlueColor,
                                    AppLightBlueColor
                                )
                            ),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        )
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select Date",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                    )
                }

                // DatePicker content
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Get current date in milliseconds for date restriction
                    val currentDate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        LocalDate.now().toEpochDay() * 86_400_000L
                    } else {
                        System.currentTimeMillis()
                    }

                    val state = rememberDatePickerState(
                        // Set the date range to allow only dates up to today
                        yearRange = IntRange(1900, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            LocalDate.now().year
                        } else {
                            2024
                        }),
                        // Set initial display date to today
                        initialDisplayedMonthMillis = currentDate,
                        // Custom date validator to prevent future dates
                        selectableDates = object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                                return utcTimeMillis <= currentDate
                            }
                        }
                    )

                    // Custom styled DatePicker
                    DatePicker(
                        state = state,
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.White,
                            titleContentColor = AppDarkBlueColor,
                            headlineContentColor = AppDarkBlueColor,
                            weekdayContentColor = AppGray2Color,
                            subheadContentColor = AppDarkBlueColor,
                            yearContentColor = AppDarkBlueColor,
                            currentYearContentColor = AppBlueColor,
                            selectedYearContentColor = Color.White,
                            selectedYearContainerColor = AppBlueColor,
                            dayContentColor = AppDarkBlueColor,
                            disabledDayContentColor = Color.Gray.copy(alpha = 0.4f), // Grayed out disabled dates
                            selectedDayContentColor = Color.White, // Selected date text color is white
                            disabledSelectedDayContentColor = Color.Gray.copy(alpha = 0.6f),
                            selectedDayContainerColor = AppBlueColor,
                            disabledSelectedDayContainerColor = Color.Gray.copy(alpha = 0.2f), // Grayed out disabled selected container
                            todayContentColor = AppBlueColor,
                            todayDateBorderColor = AppBlueColor,
                            dayInSelectionRangeContainerColor = AppLightBlueColor.copy(alpha = 0.3f),
                            dayInSelectionRangeContentColor = AppDarkBlueColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Cancel button
                        OutlinedButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                AppGray2Color.copy(alpha = 0.5f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AppGray2Color
                            )
                        ) {
                            Text(
                                text = "Cancel",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.2.sp
                                )
                            )
                        }

                        // OK button with gradient background
                        Button(
                            onClick = {
                                val selectedMillis = state.selectedDateMillis
                                if (selectedMillis != null) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        onDateSelected(LocalDate.ofEpochDay(selectedMillis / 86_400_000L))
                                    }
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            AppBlueColor,
                                            AppLightBlueColor
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp)
                        ) {
                            Text(
                                text = "Select",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    letterSpacing = 0.2.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog2(
    startDate: Timestamp? = null,
    endDate: Timestamp? = null,
    isSelectingStartDate: Boolean = true,
    onDismissRequest: () -> Unit,
    onDateSelected: (Timestamp) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(0.dp)
            ) {
                // Header with gradient background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    AppBlueColor,
                                    AppLightBlueColor
                                )
                            ),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        )
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select Date",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                    )
                }

                // DatePicker content
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Get current date in milliseconds for date restriction
                    val currentDate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        LocalDate.now().toEpochDay() * 86_400_000L
                    } else {
                        System.currentTimeMillis()
                    }

                    // Calculate min and max dates based on which date is being selected
                    val minDateMillis = if (isSelectingStartDate) {
                        // When selecting start date, no minimum restriction from existing dates
                        null
                    } else {
                        // When selecting end date, minimum is the start date (if exists)
                        startDate?.toDate()?.time
                    }

                    val maxDateMillis = if (isSelectingStartDate) {
                        // When selecting start date, maximum is the end date (if exists) or current date
                        endDate?.toDate()?.time ?: currentDate
                    } else {
                        // When selecting end date, maximum is current date
                        currentDate
                    }

                    val state = rememberDatePickerState(
                        // Set the date range to allow only dates up to today
                        yearRange = IntRange(1900, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            LocalDate.now().year
                        } else {
                            2024
                        }),
                        // Set initial display date to today
                        initialDisplayedMonthMillis = currentDate,
                        // Custom date validator with improved logic
                        selectableDates = object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                                // Always prevent future dates
                                val isNotFuture = utcTimeMillis <= currentDate

                                // Check minimum date constraint
                                val isAfterMinDate = minDateMillis?.let { utcTimeMillis >= it } ?: true

                                // Check maximum date constraint
                                val isBeforeMaxDate = utcTimeMillis <= maxDateMillis

                                return isNotFuture && isAfterMinDate && isBeforeMaxDate
                            }
                        }
                    )

                    // Custom styled DatePicker
                    DatePicker(
                        state = state,
                        colors = DatePickerDefaults.colors(
                            containerColor = Color.White,
                            titleContentColor = AppDarkBlueColor,
                            headlineContentColor = AppDarkBlueColor,
                            weekdayContentColor = AppGray2Color,
                            subheadContentColor = AppDarkBlueColor,
                            yearContentColor = AppDarkBlueColor,
                            currentYearContentColor = AppBlueColor,
                            selectedYearContentColor = Color.White,
                            selectedYearContainerColor = AppBlueColor,
                            dayContentColor = AppDarkBlueColor,
                            disabledDayContentColor = Color.Gray.copy(alpha = 0.4f),
                            selectedDayContentColor = Color.White,
                            disabledSelectedDayContentColor = Color.Gray.copy(alpha = 0.6f),
                            selectedDayContainerColor = AppBlueColor,
                            disabledSelectedDayContainerColor = Color.Gray.copy(alpha = 0.2f),
                            todayContentColor = AppBlueColor,
                            todayDateBorderColor = AppBlueColor,
                            dayInSelectionRangeContainerColor = AppLightBlueColor.copy(alpha = 0.3f),
                            dayInSelectionRangeContentColor = AppDarkBlueColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Cancel button
                        OutlinedButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                AppGray2Color.copy(alpha = 0.5f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AppGray2Color
                            )
                        ) {
                            Text(
                                text = "Cancel",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.2.sp
                                )
                            )
                        }

                        // OK button with gradient background
                        Button(
                            onClick = {
                                val selectedMillis = state.selectedDateMillis
                                if (selectedMillis != null) {
                                    // Convert milliseconds to Firebase Timestamp
                                    val date = Date(selectedMillis)
                                    val timestamp = Timestamp(date)
                                    onDateSelected(timestamp)
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            AppBlueColor,
                                            AppLightBlueColor
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp)
                        ) {
                            Text(
                                text = "Select",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    letterSpacing = 0.2.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}