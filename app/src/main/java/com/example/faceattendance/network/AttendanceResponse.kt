data class AttendanceResponse(
    val message: String,
    val date: String,
    val time: String,
    val first_half: String? = null,
    val second_half: String? = null,
    val final_status: String? = null
)
