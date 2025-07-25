package org.d3ifcool.medisgosh.model

import kotlinx.serialization.Serializable

data class Employee(
    val type: String? = null,
    val accountName: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null,
    val strNumber: String? = null,
    val workPlace: String? = null,
    val graduateAt: String? = null,
    val lastDegree: String? = null,
    val experienceYear: String? = null,
    val rating: Double? = 0.0,
    val transactionComplete: Int? = 0,
    val schedule: List<ScheduleDay>? = emptyList(),
) {
    constructor() : this(null)

    companion object {
        const val SUBCOLLECTION = "employee_data"
        const val ROLE = "employee"
        const val SCHEDULE = "employeeData.schedule"

        // Default available days
        val DEFAULT_DAYS = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val DEFAULT_TIME_SLOTS = listOf("09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00")

        // Default working schedule (Monday to Friday, 9 AM to 5 PM)
        fun getDefaultSchedule(): List<ScheduleDay> {
            return DEFAULT_DAYS.map { day ->
                ScheduleDay(
                    day = day,
                    workingDay = day in listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat"),
                    availableHours = if (day in listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat")) {
                        listOf("09:00", "10:00", "13:00", "14:00", "15:00", "16:00", "17:00")
                    } else emptyList(),
                    fullDayOff = day in listOf("Sabtu", "Minggu")
                )
            }
        }
    }
}

@Serializable
data class ScheduleDay(
    val day: String = "",
    val workingDay: Boolean = true,
    val availableHours: List<String> = emptyList(),
    val fullDayOff: Boolean = false
) {
    constructor() : this("", true, emptyList(), false)

    // Helper methods
    fun isPartiallyAvailable(): Boolean = workingDay && availableHours.isNotEmpty() && !fullDayOff
    fun isCompletelyOff(): Boolean = fullDayOff || !workingDay
    fun getTotalWorkingHours(): Int = if (workingDay && !fullDayOff) availableHours.size else 0
}

// Schedule templates for quick setup
@Serializable
data class ScheduleTemplate(
    val id: String = "",
    val name: String,
    val description: String,
    val schedule: List<ScheduleDay>,
    val isCustom: Boolean = false,
) {
    companion object {
        fun getDefaultTemplates(): List<ScheduleTemplate> {
            return listOf(
                ScheduleTemplate(
                    name = "Standar (Sen-Jum)",
                    description = "Senin sampai Jumat, 9 pagi sampai 5 sore",
                    schedule = Employee.getDefaultSchedule()
                ),
                ScheduleTemplate(
                    name = "6 Hari Kerja",
                    description = "Senin sampai Sabtu, dengan jam fleksibel",
                    schedule = Employee.DEFAULT_DAYS.map { day ->
                        ScheduleDay(
                            day = day,
                            workingDay = day != "Minggu",
                            availableHours = if (day != "Minggu") {
                                listOf("09:00", "10:00", "13:00", "14:00", "15:00", "16:00")
                            } else emptyList(),
                            fullDayOff = day == "Minggu"
                        )
                    }
                ),
                ScheduleTemplate(
                    name = "Shift Siang",
                    description = "Semua hari kerja, jam 12 siang sampai 8 malam",
                    schedule = Employee.DEFAULT_DAYS.map { day ->
                        ScheduleDay(
                            day = day,
                            workingDay = true,
                            availableHours = listOf("12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"),
                            fullDayOff = false
                        )
                    }
                )
            )
        }
    }
}