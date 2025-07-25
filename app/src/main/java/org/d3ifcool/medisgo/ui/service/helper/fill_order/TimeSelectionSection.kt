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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .padding(horizontal = 20.dp)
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
                        selectedDateCalendar?.let {
                            isTimeDisabledForUser(
                                it,
                                time,
                                lastUserAppointment
                            )
                        } ?: true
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    textAlign = TextAlign.Center
                )
            } else if (selectedDateCalendar == null) {
                Text(
                    text = "Silakan pilih tanggal terlebih dahulu.",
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
