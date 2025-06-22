package org.d3ifcool.medisgosh.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.d3ifcool.medisgosh.ui.theme.*
import java.time.LocalDate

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
                    val state = rememberDatePickerState()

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
                            disabledDayContentColor = AppGray2Color.copy(alpha = 0.5f),
                            selectedDayContentColor = Color.White,
                            disabledSelectedDayContentColor = AppGray2Color.copy(alpha = 0.5f),
                            selectedDayContainerColor = AppBlueColor,
                            disabledSelectedDayContainerColor = AppGray2Color.copy(alpha = 0.3f),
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