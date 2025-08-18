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
            // FIXED: Enhanced validation for custom schedules
            val validationResult = validateTimeSlot(
                selectedDate = selectedDateFinal!!,
                timeString = timeString,
                doctorSchedule = doctorSchedule,
                doctorTransactions = doctorTransactions,
                userTransactions = userTransactions
            )

            if (!validationResult.isValid) {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    validationResult.errorMessage
                )
                return
            }

            // Slot is available, proceed with order submission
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

    // NEW: Comprehensive validation result class
    data class TimeSlotValidationResult(
        val isValid: Boolean,
        val errorMessage: String = ""
    )

    // NEW: Enhanced validation function that properly handles custom schedules
    private fun validateTimeSlot(
        selectedDate: Calendar,
        timeString: String,
        doctorSchedule: List<ScheduleDay>,
        doctorTransactions: List<OrderDTO>?,
        userTransactions: List<OrderDTO>?
    ): TimeSlotValidationResult {
        // 1. Check if time has passed
        if (isTimePassed(selectedDate, timeString)) {
            return TimeSlotValidationResult(false, "Waktu yang dipilih sudah terlewat.")
        }

        // 2. Check doctor's availability for this specific date and time
        val doctorAvailableHours = getDoctorAvailableHoursForDate(selectedDate, doctorSchedule)
        if (!doctorAvailableHours.contains(timeString)) {
            return TimeSlotValidationResult(false, "Dokter tidak tersedia pada jam tersebut.")
        }

        // 3. Check if slot is already booked
        val bookedSlots = getBookedSlots(doctorTransactions)
        val selectedDateKey = getDateKey(selectedDate)
        val bookedTimes = bookedSlots[selectedDateKey] ?: emptySet()

        if (bookedTimes.contains(timeString)) {
            return TimeSlotValidationResult(false, "Slot waktu sudah terisi.")
        }

        // 4. Check user-specific restrictions (multiple appointments on same day)
        val lastUserAppointment = getLastUserAppointment(userTransactions)
        if (isTimeDisabledForUser(selectedDate, timeString, lastUserAppointment)) {
            return TimeSlotValidationResult(false, "Anda tidak dapat membuat appointment pada waktu ini karena sudah memiliki appointment aktif.")
        }

        return TimeSlotValidationResult(true)
    }

    @SuppressLint("DefaultLocale")
    fun getBookedSlots(transactions: List<OrderDTO>?): Map<String, Set<String>> {
        val bookedSlots = mutableMapOf<String, MutableSet<String>>()

        transactions?.forEach { order ->
            // FIXED: Only consider active orders (not cancelled/rejected/completed)
            if (order.orderStatus in listOf(OrderStatus.UNPAID, OrderStatus.ONGOING)) {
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

    // FIXED: Enhanced to properly handle custom schedules
    fun getDoctorAvailableHoursForDate(date: Calendar, doctorSchedule: List<ScheduleDay>): List<String> {
        val dayName = getDayNameInIndonesian(date)
        val scheduleDay = doctorSchedule.find { it.day == dayName }

        return when {
            scheduleDay == null -> {
                // No schedule found for this day - not available
                emptyList()
            }
            scheduleDay.fullDayOff -> {
                // Full day off - not available
                emptyList()
            }
            !scheduleDay.workingDay -> {
                // Not a working day - not available
                emptyList()
            }
            scheduleDay.availableHours.isEmpty() -> {
                // Working day but no available hours specified - not available
                emptyList()
            }
            else -> {
                // FIXED: Return the exact custom hours from the schedule
                // This ensures that only the doctor's specified hours are available
                scheduleDay.availableHours.sorted() // Sort to ensure consistent ordering
            }
        }
    }

    fun getLastUserAppointment(userTransactions: List<OrderDTO>?): Pair<Calendar, String>? {
        return userTransactions
            ?.filter { it.orderStatus == OrderStatus.ONGOING } // Consider only ongoing appointments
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

        return appointmentTime.before(currentTime) || appointmentTime == currentTime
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

    // FIXED: Enhanced slot finding with proper custom schedule validation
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
            // FIXED: Get available hours using the enhanced function
            val doctorAvailableHours = getDoctorAvailableHoursForDate(searchCalendar, doctorSchedule)

            // Skip if doctor is not available on this day
            if (doctorAvailableHours.isEmpty()) {
                searchCalendar.add(Calendar.DAY_OF_YEAR, 1)
                return@repeat
            }

            val dateKey = getDateKey(searchCalendar)
            val bookedTimes = bookedSlots[dateKey] ?: emptySet()

            val timesToCheck = if (dayOffset == 0 && startFromTime != null) {
                // If it's the same day as the original selection, start from the selected time
                val startIndex = doctorAvailableHours.indexOf(startFromTime)
                if (startIndex != -1) doctorAvailableHours.drop(startIndex) else doctorAvailableHours
            } else {
                doctorAvailableHours
            }

            timesToCheck.forEach { time ->
                // FIXED: Use the comprehensive validation
                val validationResult = validateTimeSlot(
                    selectedDate = searchCalendar,
                    timeString = time,
                    doctorSchedule = doctorSchedule,
                    doctorTransactions = null, // We already have bookedSlots
                    userTransactions = userTransactions
                )

                // Additional check for booked slots since we're not passing doctorTransactions
                if (validationResult.isValid && !bookedTimes.contains(time)) {
                    return Pair(
                        Calendar.getInstance().apply {
                            timeInMillis = searchCalendar.timeInMillis
                        },
                        time
                    )
                }
            }

            searchCalendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return null
    }

    // NEW: Utility function to get all available time slots for a specific date
    fun getAvailableTimeSlotsForDate(
        date: Calendar,
        doctorSchedule: List<ScheduleDay>,
        doctorTransactions: List<OrderDTO>?,
        userTransactions: List<OrderDTO>?
    ): List<String> {
        val allAvailableHours = getDoctorAvailableHoursForDate(date, doctorSchedule)
        val bookedSlots = getBookedSlots(doctorTransactions)
        val dateKey = getDateKey(date)
        val bookedTimes = bookedSlots[dateKey] ?: emptySet()
        val lastUserAppointment = getLastUserAppointment(userTransactions)

        return allAvailableHours.filter { time ->
            !bookedTimes.contains(time) &&
                    !isTimeDisabledForUser(date, time, lastUserAppointment) &&
                    !isTimePassed(date, time)
        }
    }

    // NEW: Debug function to help troubleshoot schedule issues
    fun debugScheduleInfo(
        date: Calendar,
        doctorSchedule: List<ScheduleDay>
    ): String {
        val dayName = getDayNameInIndonesian(date)
        val scheduleDay = doctorSchedule.find { it.day == dayName }

        return buildString {
            appendLine("Debug info for ${dayName} (${getDateKey(date)}):")
            appendLine("Schedule found: ${scheduleDay != null}")
            scheduleDay?.let {
                appendLine("Working day: ${it.workingDay}")
                appendLine("Full day off: ${it.fullDayOff}")
                appendLine("Available hours: ${it.availableHours}")
                appendLine("Is completely off: ${it.isCompletelyOff()}")
                appendLine("Is partially available: ${it.isPartiallyAvailable()}")
            }
        }
    }
}