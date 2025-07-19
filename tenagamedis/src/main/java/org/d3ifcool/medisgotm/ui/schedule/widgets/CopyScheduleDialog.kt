package org.d3ifcool.medisgotm.ui.schedule.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.ui.theme.AppBackgroundWhite
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppGreenSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CopyScheduleDialog(
    sourceDaySchedule: ScheduleDay?,
    availableDays: List<String>,
    selectedDays: Set<String>,
    onDaysSelectionChange: (Set<String>) -> Unit,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        containerColor = AppBackgroundWhite,
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Salin Jadwal",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppDarkBlueColor
            )
        },
        text = {
            Column {
                sourceDaySchedule?.let { sourceSchedule ->
                    Text(
                        text = "Salin jadwal dari ${sourceSchedule.day}:",
                        fontSize = 14.sp,
                        color = AppDarkBlueColor.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(8.dp))

                    // Show source schedule details
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = AppDarkBlueColor.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = if (sourceSchedule.workingDay) "Hari Kerja" else "Libur",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sourceSchedule.workingDay) AppGreenSuccess else AppDanger
                            )
                            if (sourceSchedule.workingDay && sourceSchedule.availableHours.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    sourceSchedule.availableHours.forEach { time ->
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = AppDarkBlueColor.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = time,
                                                fontSize = 10.sp,
                                                color = AppDarkBlueColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Pilih hari yang ingin disalin:",
                        fontSize = 14.sp,
                        color = AppDarkBlueColor.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(8.dp))

                    // Day selection checkboxes
                    availableDays.filter { it != sourceSchedule.day }.forEach { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newSelection = if (day in selectedDays) {
                                        selectedDays - day
                                    } else {
                                        selectedDays + day
                                    }
                                    onDaysSelectionChange(newSelection)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = day in selectedDays,
                                onCheckedChange = { isChecked ->
                                    val newSelection = if (isChecked) {
                                        selectedDays + day
                                    } else {
                                        selectedDays - day
                                    }
                                    onDaysSelectionChange(newSelection)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = AppDarkBlueColor,
                                    uncheckedColor = AppDarkBlueColor.copy(alpha = 0.6f)
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = day,
                                fontSize = 14.sp,
                                color = AppDarkBlueColor
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = selectedDays.isNotEmpty()
            ) {
                Text(
                    fontSize = 15.sp,
                    text = "Salin",
                    color = if (selectedDays.isNotEmpty()) AppDarkBlueColor else AppDarkBlueColor.copy(
                        alpha = 0.5f
                    )
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(
                    text = "Batal",
                    color = AppDanger,
                    fontSize = 15.sp,
                )
            }
        }
    )
}