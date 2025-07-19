package org.d3ifcool.medisgotm.ui.schedule.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgosh.model.Employee
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.ui.theme.AppBackgroundWhite
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppGreenSuccess
import org.d3ifcool.medisgotm.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DayScheduleCard(
    scheduleDay: ScheduleDay,
    onScheduleChange: (ScheduleDay) -> Unit,
    onAddCustomTime: (String) -> Unit,
    onCopySchedule: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = if (scheduleDay.workingDay) {
                AppBackgroundWhite
            } else {
                AppBackgroundWhite
            }
        ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Day header with working day toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = scheduleDay.day,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (scheduleDay.workingDay) AppDarkBlueColor else AppDanger
                    )
                    Text(
                        text = when {
                            scheduleDay.fullDayOff -> "Libur penuh"
                            scheduleDay.workingDay -> "${scheduleDay.availableHours.size} jam tersedia"
                            else -> "Tidak bekerja"
                        },
                        fontSize = 12.sp,
                        color = if (scheduleDay.workingDay) AppDarkBlueColor.copy(alpha = 0.7f) else AppDanger.copy(
                            alpha = 0.7f
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (scheduleDay.workingDay) {
                        IconButton(
                            onClick = { onCopySchedule(scheduleDay.day) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.content_copy),
                                contentDescription = "Copy schedule",
                                tint = AppDarkBlueColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Switch(
                        checked = !scheduleDay.fullDayOff,
                        onCheckedChange = { isWorking ->
                            onScheduleChange(
                                scheduleDay.copy(
                                    workingDay = isWorking,
                                    fullDayOff = !isWorking,
                                    availableHours = if (isWorking) scheduleDay.availableHours else emptyList()
                                )
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppGreenSuccess,
                            checkedTrackColor = AppGreenSuccess.copy(alpha = 0.5f),
                            uncheckedThumbColor = AppDanger,
                            uncheckedTrackColor = AppDanger.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            // Time selection (only show if it's a working day)
            AnimatedVisibility(
                visible = scheduleDay.workingDay,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))

                    // Legend Section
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
                                text = "Keterangan:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppDarkBlueColor
                            )
                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Available time legend
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(12.dp),
                                        color = Color.Transparent,
                                        shape = CircleShape,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            AppDarkBlueColor.copy(alpha = 0.5f)
                                        )
                                    ) {}
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Tersedia",
                                        fontSize = 10.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.8f)
                                    )
                                }

                                // Selected time legend
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(12.dp),
                                        color = AppDarkBlueColor,
                                        shape = CircleShape
                                    ) {}
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Jam kerja anda",
                                        fontSize = 10.sp,
                                        color = AppDarkBlueColor.copy(alpha = 0.8f)
                                    )
                                }

                                // Custom time legend (only show if there are custom times)
                                val hasCustomTimes = scheduleDay.availableHours.any {
                                    it !in Employee.DEFAULT_TIME_SLOTS
                                }
                                if (hasCustomTimes) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(12.dp),
                                            color = AppDarkToscaColor,
                                            shape = CircleShape
                                        ) {}
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Kustom",
                                            fontSize = 10.sp,
                                            color = AppDarkBlueColor.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jam Kerja Tersedia",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppDarkBlueColor
                        )
                        TextButton(
                            onClick = { onAddCustomTime(scheduleDay.day) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Quick preset times
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 4,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Employee.DEFAULT_TIME_SLOTS.forEach { time ->
                            val isSelected = scheduleDay.availableHours.contains(time)

                            FilterChip(
                                onClick = {
                                    val newHours = if (isSelected) {
                                        scheduleDay.availableHours - time
                                    } else {
                                        (scheduleDay.availableHours + time).distinct().sorted()
                                    }
                                    onScheduleChange(
                                        scheduleDay.copy(availableHours = newHours)
                                    )
                                },
                                label = {
                                    Text(
                                        text = time,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else Color.Unspecified
                                    )
                                },
                                selected = isSelected,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppDarkBlueColor,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.Transparent,
                                    labelColor = AppDarkBlueColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = AppDarkBlueColor.copy(alpha = 0.5f),
                                    selectedBorderColor = AppDarkBlueColor,
                                    enabled = true,
                                    selected = isSelected,
                                )
                            )
                        }
                    }

                    // Custom times (if any)
                    val customTimes =
                        scheduleDay.availableHours.filter { it !in Employee.DEFAULT_TIME_SLOTS }
                    if (customTimes.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Waktu Kustom",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppDarkToscaColor
                        )
                        Spacer(Modifier.height(4.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = 4,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            customTimes.forEach { time ->
                                FilterChip(
                                    onClick = {
                                        onScheduleChange(
                                            scheduleDay.copy(
                                                availableHours = scheduleDay.availableHours - time
                                            )
                                        )
                                    },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = time,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove",
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    },
                                    selected = true,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AppDarkToscaColor,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.Transparent,
                                        labelColor = AppDarkToscaColor
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        borderColor = AppDarkToscaColor.copy(alpha = 0.5f),
                                        selectedBorderColor = AppDarkToscaColor,
                                        enabled = true,
                                        selected = true,
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}