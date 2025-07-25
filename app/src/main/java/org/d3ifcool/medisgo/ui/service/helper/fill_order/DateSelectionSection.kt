package org.d3ifcool.medisgo.ui.service.helper.fill_order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getBookedSlots
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDateKey
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDayNameInIndonesian
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getLastUserAppointment
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimeDisabledForUser
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimePassed
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import java.util.Calendar

@Composable
fun DateSelectionSection(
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
