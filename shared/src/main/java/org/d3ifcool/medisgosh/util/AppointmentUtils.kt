package org.d3ifcool.medisgosh.util

import com.google.firebase.Timestamp
import org.d3ifcool.medisgosh.model.OrderDTO
import java.util.Calendar

object AppointmentUtils {

    /**
     * Check if a specific date-time slot is available
     */
    fun isSlotAvailable(
        dateMillis: Long,
        timeString: String,
        doctorTransactions: List<OrderDTO>?
    ): Boolean {
        if (doctorTransactions.isNullOrEmpty()) return true

        val targetCalendar = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            val timeParts = timeString.split(":")
            set(Calendar.HOUR_OF_DAY, timeParts[0].toInt())
            set(Calendar.MINUTE, timeParts[1].toInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return doctorTransactions.none { order ->
            order.appointmentTime?.let { appointmentTime ->
                val appointmentCalendar = Calendar.getInstance().apply {
                    time = appointmentTime.toDate()
                }
                appointmentCalendar.timeInMillis == targetCalendar.timeInMillis
            } ?: false
        }
    }

    /**
     * Check if user can book appointment at specific date-time
     * (must be after their latest appointment with the same doctor)
     */
    fun canUserBookSlot(
        dateMillis: Long,
        timeString: String,
        userLatestAppointment: Timestamp?
    ): Boolean {
        if (userLatestAppointment == null) return true

        val targetCalendar = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            val timeParts = timeString.split(":")
            set(Calendar.HOUR_OF_DAY, timeParts[0].toInt())
            set(Calendar.MINUTE, timeParts[1].toInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val latestAppointmentTime = userLatestAppointment.toDate().time
        return targetCalendar.timeInMillis > latestAppointmentTime
    }

    /**
     * Get occupied time slots for a specific date
     */
    fun getOccupiedSlotsForDate(
        dateMillis: Long,
        doctorTransactions: List<OrderDTO>?
    ): Set<String> {
        if (doctorTransactions.isNullOrEmpty()) return emptySet()

        val targetDate = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val occupiedSlots = mutableSetOf<String>()

        doctorTransactions.forEach { order ->
            order.appointmentTime?.let { appointmentTime ->
                val appointmentCalendar = Calendar.getInstance().apply {
                    time = appointmentTime.toDate()
                }

                // Check if appointment is on the same date
                if (isSameDate(targetDate, appointmentCalendar)) {
                    val timeString = String.format(
                        "%02d:%02d",
                        appointmentCalendar.get(Calendar.HOUR_OF_DAY),
                        appointmentCalendar.get(Calendar.MINUTE)
                    )
                    occupiedSlots.add(timeString)
                }
            }
        }

        return occupiedSlots
    }

    /**
     * Check if all time slots are occupied for a specific date
     */
    fun isDateFullyBooked(
        dateMillis: Long,
        availableTimeSlots: List<String>,
        doctorTransactions: List<OrderDTO>?
    ): Boolean {
        val occupiedSlots = getOccupiedSlotsForDate(dateMillis, doctorTransactions)
        return availableTimeSlots.all { time -> occupiedSlots.contains(time) }
    }

    /**
     * Check if date is before user's latest appointment
     */
    fun isDateBeforeLatestAppointment(
        dateMillis: Long,
        userLatestAppointment: Timestamp?
    ): Boolean {
        if (userLatestAppointment == null) return false

        val targetDate = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            // Set to start of day for date-only comparison
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val latestAppointmentDate = Calendar.getInstance().apply {
            time = userLatestAppointment.toDate()
            // Set to start of day for date-only comparison
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return targetDate.timeInMillis <= latestAppointmentDate.timeInMillis
    }

    /**
     * Check if time is before user's latest appointment on the same date
     */
    fun isTimeBeforeLatestAppointment(
        dateMillis: Long,
        timeString: String,
        userLatestAppointment: Timestamp?
    ): Boolean {
        if (userLatestAppointment == null) return false

        val latestAppointmentCalendar = Calendar.getInstance().apply {
            time = userLatestAppointment.toDate()
        }

        val targetCalendar = Calendar.getInstance().apply {
            timeInMillis = dateMillis
        }

        // Only check time constraint if it's the same date as latest appointment
        if (!isSameDate(targetCalendar, latestAppointmentCalendar)) {
            return false
        }

        val timeParts = timeString.split(":")
        val targetTimeInMinutes = timeParts[0].toInt() * 60 + timeParts[1].toInt()
        val latestTimeInMinutes = latestAppointmentCalendar.get(Calendar.HOUR_OF_DAY) * 60 +
                latestAppointmentCalendar.get(Calendar.MINUTE)

        return targetTimeInMinutes <= latestTimeInMinutes
    }

    /**
     * Check if two calendars represent the same date (ignoring time)
     */
    private fun isSameDate(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * Get user's latest appointment with specific doctor
     */
    fun getUserLatestAppointment(userTransactions: List<OrderDTO>?): Timestamp? {
        return userTransactions?.maxByOrNull {
            it.appointmentTime?.toDate()?.time ?: 0L
        }?.appointmentTime
    }
}

    /**
     * Validate appointment booking constraints
     */
//    fun validateAppointmentBooking(
//        dateMillis: Long,
//        timeString: String,
//        userTransactions: List<OrderDTO>?,
//        doctorTransactions: List<OrderDTO>?
//    ): AppointmentValidationResult {
//        val userLatestAppointment = getUserLatestAppointment(user