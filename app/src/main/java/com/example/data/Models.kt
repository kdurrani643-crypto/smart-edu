package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class UserRole(val dbValue: String, val displayName: String) {
    PARENT("PARENT", "Parent"),
    TEACHER("TEACHER", "Teacher"),
    STUDENT("STUDENT", "Student");

    companion object {
        fun fromDb(value: String): UserRole =
            entries.firstOrNull { it.dbValue == value } ?: STUDENT
    }
}

enum class ThemePreset(val dbValue: String, val label: String, val subtitle: String) {
    NAVY_GOLD("NAVY_GOLD", "Navy & Gold", "Classic deep navy with metallic gold accents"),
    ROYAL_GOLD("ROYAL_GOLD", "Royal Navy", "Brighter royal blue-navy with warm gold"),
    MIDNIGHT_GOLD("MIDNIGHT_GOLD", "Midnight Gold", "Dark executive navy with glowing gold");

    companion object {
        fun fromDb(value: String): ThemePreset =
            entries.firstOrNull { it.dbValue == value } ?: NAVY_GOLD
    }
}

sealed interface AppScreen {
    data object RoleSelection : AppScreen
    data class RoleAuth(val role: UserRole) : AppScreen
    data class ParentPortal(val user: UserProfile) : AppScreen
    data class TeacherPortal(val user: UserProfile) : AppScreen
    data class StudentPortal(val user: UserProfile) : AppScreen
}

sealed interface AuthResult {
    data class Success(val user: UserProfile) : AuthResult
    data class Error(val message: String) : AuthResult
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["identifier", "role"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String,
    val identifier: String,
    val fullName: String,
    val detail: String,
    val phone: String = "",
    val linkedStudentId: String = "",
    val passwordSalt: String,
    val passwordHash: String,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class UserProfile(
    val id: Long,
    val role: UserRole,
    val identifier: String,
    val fullName: String,
    val detail: String,
    val phone: String,
    val linkedStudentId: String,
    val isDemo: Boolean,
    val createdAt: Long
)

fun UserEntity.toProfile(): UserProfile = UserProfile(
    id = id,
    role = UserRole.fromDb(role),
    identifier = identifier,
    fullName = fullName,
    detail = detail,
    phone = phone,
    linkedStudentId = linkedStudentId,
    isDemo = isDemo,
    createdAt = createdAt
)

@Entity(tableName = "student_records")
data class StudentRecordEntity(
    @PrimaryKey val studentId: String,
    val fullName: String,
    val className: String,
    val rollNo: String,
    val parentEmail: String = "",
    val isDemo: Boolean = false
)

@Entity(tableName = "teacher_records")
data class TeacherRecordEntity(
    @PrimaryKey val teacherId: String,
    val fullName: String,
    val email: String,
    val subject: String,
    val assignedClass: String,
    val phone: String = "",
    val isDemo: Boolean = false
)

@Entity(tableName = "school_classes")
data class SchoolClassEntity(
    @PrimaryKey val className: String,
    val section: String,
    val homeroomTeacher: String,
    val room: String,
    val isDemo: Boolean = false
)

@Entity(tableName = "school_settings")
data class SchoolSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val schoolName: String = "SMART EDU",
    val logoPath: String = "",
    val themePreset: String = ThemePreset.NAVY_GOLD.dbValue
)

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["studentId", "date"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val studentId: String,
    val className: String,
    val date: String,
    val status: String, // "PRESENT" or "ABSENT"
    val markedByName: String,
    val isDemo: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "homework")
data class HomeworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val className: String,
    val description: String,
    val dueDate: String,
    val teacherName: String,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "homework_completions",
    primaryKeys = ["studentId", "homeworkId"]
)
data class HomeworkCompletionEntity(
    val studentId: String,
    val homeworkId: Long,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "marks",
    indices = [Index(value = ["studentId", "subject", "examTitle"], unique = true)]
)
data class MarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val studentId: String,
    val subject: String,
    val examTitle: String,
    val obtainedMarks: Int,
    val totalMarks: Int,
    val grade: String,
    val teacherName: String,
    val isDemo: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "timetable")
data class TimetableEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayOfWeek: String, // "Mon", "Tue", "Wed", "Thu", "Fri"
    val startTime: String,
    val endTime: String,
    val subject: String,
    val teacherName: String,
    val className: String,
    val room: String,
    val isDemo: Boolean = false
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val message: String,
    val authorName: String,
    val targetRole: String, // "ALL", "PARENT", "STUDENT", "TEACHER"
    val className: String,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "online_classes")
data class OnlineClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val className: String,
    val teacherName: String,
    val scheduleTime: String,
    val meetingCode: String,
    val status: String, // "LIVE", "UPCOMING", "COMPLETED"
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fee_vouchers")
data class FeeVoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val voucherNo: String,
    val studentId: String,
    val title: String,
    val month: String,
    val amount: Double,
    val dueDate: String,
    val status: String, // "UNPAID", "PENDING_VERIFICATION", "PAID", "REJECTED"
    val isDemo: Boolean = false
)

@Entity(tableName = "payment_proofs")
data class PaymentProofEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val voucherId: Long,
    val voucherNo: String,
    val studentId: String,
    val parentId: Long,
    val senderName: String,
    val senderNumber: String,
    val transactionId: String,
    val receiptPhotoPath: String,
    val status: String = "SUBMITTED", // "SUBMITTED", "APPROVED", "REJECTED"
    val reviewReason: String = "",
    val reviewedAt: Long = 0L,
    val submittedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val recipientRole: String, // "ALL", "PARENT", "STUDENT", "TEACHER"
    val title: String,
    val body: String,
    val category: String, // "ATTENDANCE", "FEES", "HOMEWORK", "RESULTS", "TRANSPORT", "CLASS", "GENERAL"
    val isRead: Boolean = false,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transport_buses")
data class TransportBusEntity(
    @PrimaryKey val routeId: String,
    val routeName: String,
    val busNumber: String,
    val driverName: String,
    val driverPhone: String,
    val currentStop: String,
    val nextStop: String,
    val etaMinutes: Int,
    val speedKmh: Int,
    val status: String, // "EN_ROUTE", "ARRIVING", "AT_SCHOOL"
    val stopSequenceCsv: String,
    val activeStopIndex: Int,
    val lastUpdatedAt: Long = System.currentTimeMillis(),
    val isDemo: Boolean = true
)

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

object AcademicDefaults {
    val classes = listOf("Grade 8-A", "Grade 9-A")
    val subjects = listOf("Mathematics", "Science", "English", "Computer Science", "History")
    val exams = listOf("Midterm Exam", "Quiz 1", "Final Term")
    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri")

    const val DEMO_PARENT_EMAIL = "parent@smartedu.demo"
    const val DEMO_TEACHER_EMAIL = "teacher@smartedu.demo"
    const val DEMO_STUDENT_ID = "SE-2026-001"
    const val DEMO_PASSWORD_VALUE = "demo1234"
}

fun calculateLetterGrade(obtained: Int, total: Int): String {
    if (total <= 0) return "-"
    val pct = (obtained.toFloat() / total.toFloat()) * 100f
    return when {
        pct >= 90f -> "A+"
        pct >= 80f -> "A"
        pct >= 70f -> "B"
        pct >= 60f -> "C"
        pct >= 50f -> "D"
        else -> "F"
    }
}

fun todayDateKey(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun offsetDateKey(dateKey: String, deltaDays: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(dateKey) ?: Date()
    cal.add(Calendar.DAY_OF_YEAR, deltaDays)
    return sdf.format(cal.time)
}

fun formatReadableDate(dateKey: String): String {
    val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val outFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
    return try {
        val parsed = inFmt.parse(dateKey) ?: return dateKey
        outFmt.format(parsed)
    } catch (_: Exception) {
        dateKey
    }
}

fun formatTimestamp(epochMs: Long): String {
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
    return fmt.format(Date(epochMs))
}

fun formatCurrency(amount: Double): String {
    return String.format(Locale.US, "Rs. %,.0f", amount)
}
