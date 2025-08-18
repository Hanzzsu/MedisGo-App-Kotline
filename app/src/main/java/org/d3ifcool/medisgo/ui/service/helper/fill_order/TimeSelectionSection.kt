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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getAvailableTimeSlotsForDate
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getBookedSlots
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDateKey
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getDoctorAvailableHoursForDate
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.getLastUserAppointment
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimeDisabledForUser
import org.d3ifcool.medisgo.ui.service.helper.fill_order.FillOrderHelper.isTimePassed
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.ui.theme.BackButton
import java.util.Calendar

@Composable
fun TimeSelectionSection(
    selectedTime: MutableState<String?>,
    onTimeSelected: (String) -> Unit,
    selectedDate: MutableState<Long?>,
    doctorTransactions: List<OrderDTO>?,
    userTransactions: List<OrderDTO>?,
    doctorSchedule: List<ScheduleDay>
) {
    val selectedDateCalendar = selectedDate.value?.let { dateMillis ->
        Calendar.getInstance().apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Jakarta")
            timeInMillis = dateMillis
        }
    }

    // FIXED: Use the enhanced helper function to get comprehensive validation
    val timeSlotStates = remember(selectedDate.value, doctorTransactions, userTransactions, doctorSchedule) {
        selectedDateCalendar?.let { calendar ->
            calculateTimeSlotStates(
                calendar = calendar,
                doctorTransactions = doctorTransactions,
                userTransactions = userTransactions,
                doctorSchedule = doctorSchedule
            )
        } ?: emptyMap()
    }

    val allDoctorTimesForDate = selectedDateCalendar?.let {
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
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .padding(horizontal = 20.dp)
            )

            if (selectedDateCalendar != null && allDoctorTimesForDate.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    item {
                        Spacer(Modifier.width(20.dp))
                    }

                    // FIXED: Display ALL doctor's available hours, not just the available ones
                    items(allDoctorTimesForDate.sorted()) { time ->
                        val timeState = timeSlotStates[time] ?: TimeSlotState()

                        TimeCard(
                            time = time,
                            isSelected = selectedTime.value == time,
                            isBooked = timeState.isBooked,
                            isDisabledForUser = timeState.isDisabledForUser || timeState.isTimePassed || !timeState.isAvailableByDoctor,
                            onClick = {
                                // FIXED: Only allow selection if slot is truly available
                                if (timeState.isClickable) {
                                    onTimeSelected(time)
                                }
                            }
                        )
                    }

                    item {
                        Spacer(Modifier.width(20.dp))
                    }
                }
            } else {
                // Show appropriate message
                val message = when {
                    selectedDateCalendar == null -> "Silakan pilih tanggal terlebih dahulu."
                    allDoctorTimesForDate.isEmpty() -> "Dokter tidak tersedia pada tanggal ini."
                    else -> "Tidak ada slot waktu tersedia untuk tanggal ini."
                }

                Text(
                    text = message,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// NEW: Data class to represent the state of each time slot
data class TimeSlotState(
    val isAvailableByDoctor: Boolean = true,
    val isBooked: Boolean = false,
    val isDisabledForUser: Boolean = false,
    val isTimePassed: Boolean = false
) {
    val isClickable: Boolean
        get() = isAvailableByDoctor && !isBooked && !isDisabledForUser && !isTimePassed
}

// NEW: Helper function to calculate the state of all time slots for a given date
private fun calculateTimeSlotStates(
    calendar: Calendar,
    doctorTransactions: List<OrderDTO>?,
    userTransactions: List<OrderDTO>?,
    doctorSchedule: List<ScheduleDay>
): Map<String, TimeSlotState> {

    // Get all doctor's scheduled hours for this date (from their custom schedule)
    val allDoctorHours = getDoctorAvailableHoursForDate(calendar, doctorSchedule)

    // Get booked slots
    val bookedSlots = getBookedSlots(doctorTransactions)
    val dateKey = getDateKey(calendar)
    val bookedTimes = bookedSlots[dateKey] ?: emptySet()

    // Get user appointment restrictions
    val lastUserAppointment = getLastUserAppointment(userTransactions)

    // Calculate state for each hour
    val timeStates = mutableMapOf<String, TimeSlotState>()

    allDoctorHours.forEach { time ->
        val isBooked = bookedTimes.contains(time)
        val isDisabledForUser = isTimeDisabledForUser(calendar, time, lastUserAppointment)
        val isTimePassed = isTimePassed(calendar, time)
        val isAvailableByDoctor = true // Since we're iterating through doctor's available hours

        timeStates[time] = TimeSlotState(
            isAvailableByDoctor = isAvailableByDoctor,
            isBooked = isBooked,
            isDisabledForUser = isDisabledForUser,
            isTimePassed = isTimePassed
        )
    }

    return timeStates
}