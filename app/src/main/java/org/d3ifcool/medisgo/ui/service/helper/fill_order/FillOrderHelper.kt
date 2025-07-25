package org.d3ifcool.medisgo.ui.service.helper.fill_order

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.compose.material3.SnackbarHostState
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CoroutineScope
import org.d3ifcool.medisgo.ui.service.FillOrderViewModel
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.DateFormatter
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.OrderStatus
import java.util.Calendar

object FillOrderHelper {

     fun getMissingFieldsText(
        selectedDateFinal: Calendar?,
        timeString: String,
        textKeluhan: String,
        bitmap: Bitmap?,
        homeBitmap: Bitmap?
    ): String? {
        val missingFields = mutableListOf<String>()

        if (selectedDateFinal == null) missingFields.add("tanggal appointment")
        if (timeString.isEmpty()) missingFields.add("jam appointment")
        if (textKeluhan.isEmpty()) missingFields.add("keluhan")
        if (bitmap == null) missingFields.add("foto pendukung")
        if (homeBitmap == null) missingFields.add("foto rumah")

        return if (missingFields.isNotEmpty()) {
            when (missingFields.size) {
                1 -> "Harap isi ${missingFields[0]} terlebih dahulu"
                2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu"
                else -> "Harap isi ${missingFields.dropLast(1).joinToString(", ")} dan ${missingFields.last()} terlebih dahulu"
            }
        } else null
    }

     fun handleSubmit(
        addressResult: AddressResult?,
        selectedDateFinal: Calendar?,
        timeString: String,
        textKeluhan: String,
        bitmap: Bitmap?,
        homeBitmap: Bitmap?,
        user: FirebaseUser,
        fetchedDoctor: User?,
        viewModel: FillOrderViewModel,
        snackbarHostState: SnackbarHostState,
        coroutineScope: CoroutineScope,
        doctorTransactions: List<OrderDTO>?,
        userTransactions: List<OrderDTO>?,
        doctorSchedule: List<ScheduleDay>
    ) {
        val missingFields = mutableListOf<String>()

        if (selectedDateFinal == null) missingFields.add("tanggal appointment")
        if (timeString.isEmpty()) missingFields.add("jam appointment")
        if (textKeluhan.isEmpty()) missingFields.add("keluhan")
        if (bitmap == null) missingFields.add("foto pendukung")
        if (homeBitmap == null) missingFields.add("foto rumah anda")

        if (missingFields.isEmpty()) {
            // Check if the selected slot is still available
            val bookedSlots = getBookedSlots(doctorTransactions)
            val selectedDateKey = getDateKey(selectedDateFinal!!)
            val bookedTimes = bookedSlots[selectedDateKey] ?: emptySet()
            val lastUserAppointment = getLastUserAppointment(userTransactions)
            val doctorAvailableHours = getDoctorAvailableHoursForDate(selectedDateFinal, doctorSchedule)


            if (bookedTimes.contains(timeString) ||
                isTimeDisabledForUser(selectedDateFinal, timeString, lastUserAppointment) ||
                !doctorAvailableHours.contains(timeString) ||
                isTimePassed(selectedDateFinal, timeString)
            ) {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    "Slot waktu sudah terisi atau tidak tersedia. Silakan pilih slot lain."
                )
            } else {
                // Slot is available, proceed normally
                viewModel.submitOrder(
                    order = Order(
                        emailPasien = user.email,
                        patientLocation = addressResult,
                        emailTenagaMedis = fetchedDoctor?.email ?: "",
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
                    bitmap = bitmap!!,
                    homeBitmap = homeBitmap!!,
                )
            }
        } else {
            val message = when (missingFields.size) {
                1 -> "Harap isi ${missingFields[0]} terlebih dahulu!"
                2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu!"
                else -> "Harap isi ${
                    missingFields.dropLast(1).joinToString(", ")
                } dan ${missingFields.last()} terlebih dahulu!"
            }

            FlashMessageHelper.showError(
                snackbarHostState, coroutineScope,
                message,
            )
        }
    }


// Add these helper functions at the top of your FillOrderScreen file

    @SuppressLint("DefaultLocale")
     fun getBookedSlots(transactions: List<OrderDTO>?): Map<String, Set<String>> {
        val bookedSlots = mutableMapOf<String, MutableSet<String>>()

        transactions?.forEach { order ->
            order.appointmentTime?.let { timestamp ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = timestamp.toDate().time
                }
                val dateKey = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}-${
                    calendar.get(Calendar.DAY_OF_MONTH)
                }"
                val timeKey = String.format("%02d:00", calendar.get(Calendar.HOUR_OF_DAY))

                bookedSlots.getOrPut(dateKey) { mutableSetOf() }.add(timeKey)
            }
        }

        return bookedSlots
    }

     fun getDateKey(calendar: Calendar): String {
        return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH)}-${calendar.get(
            Calendar.DAY_OF_MONTH)}"
    }

     fun getDayNameInIndonesian(calendar: Calendar): String {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Minggu"
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> ""
        }
    }

     fun getDoctorAvailableHoursForDate(date: Calendar, doctorSchedule: List<ScheduleDay>): List<String> {
        val dayName = getDayNameInIndonesian(date)
        val scheduleDay = doctorSchedule.find { it.day == dayName }
        return if (scheduleDay?.workingDay == true && !scheduleDay.fullDayOff) {
            scheduleDay.availableHours
        } else {
            emptyList()
        }
    }

     fun getLastUserAppointment(userTransactions: List<OrderDTO>?): Pair<Calendar, String>? {
        return userTransactions
            ?.filter { it.orderStatus == OrderStatus.ONGOING } // Consider only relevant statuses
            ?.mapNotNull { order ->
                order.appointmentTime?.let { timestamp ->
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = timestamp.toDate().time
                    }
                    val timeString = String.format("%02d:00", calendar.get(Calendar.HOUR_OF_DAY))
                    Pair(calendar, timeString)
                }
            }
            ?.maxByOrNull { it.first.timeInMillis }
    }

     fun isTimePassed(date: Calendar, time: String): Boolean {
        val currentTime = Calendar.getInstance()
        val appointmentTime = Calendar.getInstance().apply {
            timeInMillis = date.timeInMillis
            val hour = time.split(":")[0].toInt()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return appointmentTime.before(currentTime)
    }

     fun isTimeDisabledForUser(
        selectedDate: Calendar?,
        time: String,
        lastUserAppointment: Pair<Calendar, String>?
    ): Boolean {
        if (selectedDate == null || lastUserAppointment == null) return false

        val lastAppointmentDate = lastUserAppointment.first
        val lastAppointmentTime = lastUserAppointment.second

        val selectedDateKey = getDateKey(selectedDate)
        val lastAppointmentDateKey = getDateKey(lastAppointmentDate)

        // If it's the same date as the last appointment
        if (selectedDateKey == lastAppointmentDateKey) {
            val timeHour = time.split(":")[0].toInt()
            val lastAppointmentHour = lastAppointmentTime.split(":")[0].toInt()

            // Disable times that are earlier than or equal to the last appointment time
            return timeHour <= lastAppointmentHour
        }

        // If it's before the last appointment date, disable all times
        return selectedDate.timeInMillis < lastAppointmentDate.timeInMillis
    }

     fun findNextAvailableSlot(
        bookedSlots: Map<String, Set<String>>,
        doctorSchedule: List<ScheduleDay>,
        userTransactions: List<OrderDTO>?,
        startFromDate: Calendar = Calendar.getInstance(),
        startFromTime: String? = null
    ): Pair<Calendar, String>? {
        val searchCalendar = Calendar.getInstance().apply {
            timeInMillis = startFromDate.timeInMillis
        }

        val lastUserAppointment = getLastUserAppointment(userTransactions)

        // Search for next 30 days
        repeat(30) { dayOffset ->
            val currentDayName = getDayNameInIndonesian(searchCalendar)
            val scheduleForDay = doctorSchedule.find { it.day == currentDayName }

            if (scheduleForDay?.isCompletelyOff() == false) { // Only consider working days
                val dateKey = getDateKey(searchCalendar)
                val bookedTimes = bookedSlots[dateKey] ?: emptySet()
                val doctorAvailableHours = scheduleForDay.availableHours

                val timesToCheck = if (dayOffset == 0 && startFromTime != null) {
                    // If it's the same day as the original selection, start from the selected time
                    // and only consider doctor's available hours that are after or equal to startFromTime
                    val startIndex = doctorAvailableHours.indexOf(startFromTime)
                    if (startIndex != -1) doctorAvailableHours.drop(startIndex) else doctorAvailableHours
                } else {
                    doctorAvailableHours
                }

                timesToCheck.forEach { time ->
                    if (!bookedTimes.contains(time) &&
                        !isTimeDisabledForUser(searchCalendar, time, lastUserAppointment) &&
                        !isTimePassed(searchCalendar, time)
                    ) {
                        return Pair(
                            Calendar.getInstance().apply {
                                timeInMillis = searchCalendar.timeInMillis
                            },
                            time
                        )
                    }
                }
            }
            searchCalendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return null
    }

}