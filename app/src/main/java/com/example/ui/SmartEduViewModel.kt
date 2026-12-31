package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicDefaults
import com.example.data.AnnouncementEntity
import com.example.data.AppScreen
import com.example.data.AttendanceEntity
import com.example.data.AuthResult
import com.example.data.FeeVoucherEntity
import com.example.data.HomeworkEntity
import com.example.data.MarkEntity
import com.example.data.NotificationEntity
import com.example.data.OnlineClassEntity
import com.example.data.PaymentProofEntity
import com.example.data.ReceiptStorage
import com.example.data.SchoolClassEntity
import com.example.data.SchoolSettingsEntity
import com.example.data.SessionPreferences
import com.example.data.SmartEduDatabase
import com.example.data.SmartEduRepository
import com.example.data.StudentRecordEntity
import com.example.data.TeacherRecordEntity
import com.example.data.ThemePreset
import com.example.data.TimetableEntity
import com.example.data.TransportBusEntity
import com.example.data.UserProfile
import com.example.data.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SmartEduViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SmartEduRepository(
        dao = SmartEduDatabase.getInstance(application).smartEduDao(),
        sessionPrefs = SessionPreferences(application)
    )

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.RoleSelection)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _activeStudentId = MutableStateFlow(AcademicDefaults.DEMO_STUDENT_ID)
    private val _activeRole = MutableStateFlow(UserRole.PARENT)

    // Shared school-wide reactive flows
    val students: StateFlow<List<StudentRecordEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<TeacherRecordEntity>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schoolClasses: StateFlow<List<SchoolClassEntity>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schoolSettings: StateFlow<SchoolSettingsEntity?> = repository.schoolSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAttendance: StateFlow<List<AttendanceEntity>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homeworkList: StateFlow<List<HomeworkEntity>> = repository.allHomework
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMarks: StateFlow<List<MarkEntity>> = repository.allMarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetable: StateFlow<List<TimetableEntity>> = repository.allTimetable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val onlineClasses: StateFlow<List<OnlineClassEntity>> = repository.allOnlineClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transportBuses: StateFlow<List<TransportBusEntity>> = repository.allTransportBuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFeeVouchers: StateFlow<List<FeeVoucherEntity>> = repository.allFeeVouchers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentProofs: StateFlow<List<PaymentProofEntity>> = repository.allPaymentProofs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active student / child scoped flows
    val activeStudentRecord: StateFlow<StudentRecordEntity?> = _activeStudentId
        .flatMapLatest { id -> if (id.isBlank()) flowOf(null) else repository.observeStudentById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val studentAttendance: StateFlow<List<AttendanceEntity>> = _activeStudentId
        .flatMapLatest { id -> repository.observeAttendanceForStudent(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentMarks: StateFlow<List<MarkEntity>> = _activeStudentId
        .flatMapLatest { id -> repository.observeMarksForStudent(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedHomeworkIds: StateFlow<List<Long>> = _activeStudentId
        .flatMapLatest { id -> repository.observeCompletedHomeworkIds(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feeVouchers: StateFlow<List<FeeVoucherEntity>> = _activeStudentId
        .flatMapLatest { id -> repository.observeFeeVouchersForStudent(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentProofs: StateFlow<List<PaymentProofEntity>> = _activeStudentId
        .flatMapLatest { id -> repository.observePaymentProofsForStudent(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = _activeRole
        .flatMapLatest { role -> repository.observeNotificationsForRole(role) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val restored = repository.restoreSession()
            if (restored != null) {
                routeToPortal(restored)
            }
            _isBootstrapping.value = false
        }
    }

    private fun routeToPortal(user: UserProfile) {
        _activeRole.value = user.role
        _activeStudentId.value = when (user.role) {
            UserRole.PARENT -> user.linkedStudentId.ifBlank { AcademicDefaults.DEMO_STUDENT_ID }
            UserRole.STUDENT -> user.identifier
            UserRole.TEACHER -> AcademicDefaults.DEMO_STUDENT_ID
        }
        _currentScreen.value = when (user.role) {
            UserRole.PARENT -> AppScreen.ParentPortal(user)
            UserRole.TEACHER -> AppScreen.TeacherPortal(user)
            UserRole.STUDENT -> AppScreen.StudentPortal(user)
        }
    }

    fun selectRole(role: UserRole) {
        _authError.value = null
        _currentScreen.value = AppScreen.RoleAuth(role)
    }

    fun backToRoleSelection() {
        _authError.value = null
        _currentScreen.value = AppScreen.RoleSelection
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun login(role: UserRole, identifier: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            when (val res = repository.login(role, identifier, password)) {
                is AuthResult.Success -> routeToPortal(res.user)
                is AuthResult.Error -> _authError.value = res.message
            }
            _authLoading.value = false
        }
    }

    fun signUp(
        role: UserRole,
        fullName: String,
        identifier: String,
        detail: String,
        phone: String,
        linkedStudentId: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            when (val res = repository.signUp(
                role = role,
                fullName = fullName,
                rawIdentifier = identifier,
                detail = detail,
                phone = phone,
                linkedStudentId = linkedStudentId,
                password = password,
                confirmPassword = confirmPassword
            )) {
                is AuthResult.Success -> {
                    _snackbarMessage.value = "Account created successfully."
                    routeToPortal(res.user)
                }
                is AuthResult.Error -> _authError.value = res.message
            }
            _authLoading.value = false
        }
    }

    fun logout() {
        repository.logout()
        _authError.value = null
        _currentScreen.value = AppScreen.RoleSelection
        _snackbarMessage.value = "Logged out safely."
    }

    // Settings mutations
    fun updateSchoolName(name: String) {
        viewModelScope.launch {
            repository.updateSchoolName(name)
            _snackbarMessage.value = "School name updated."
        }
    }

    fun updateSchoolLogo(uri: Uri) {
        viewModelScope.launch {
            val res = ReceiptStorage.copySchoolLogo(getApplication(), uri)
            res.onSuccess { path ->
                repository.updateSchoolLogo(path)
                _snackbarMessage.value = "School logo saved."
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Unable to update logo."
            }
        }
    }

    fun resetSchoolLogo() {
        viewModelScope.launch {
            repository.updateSchoolLogo("")
            _snackbarMessage.value = "Default SMART EDU logo restored."
        }
    }

    fun updateThemePreset(preset: ThemePreset) {
        viewModelScope.launch {
            repository.updateThemePreset(preset)
            _snackbarMessage.value = "Theme updated to ${preset.label}."
        }
    }

    // School record mutations
    fun saveStudentRecord(student: StudentRecordEntity) {
        viewModelScope.launch {
            repository.saveStudentRecord(student)
            _snackbarMessage.value = "Student ${student.fullName} saved."
        }
    }

    fun deleteStudentRecord(studentId: String) {
        viewModelScope.launch {
            repository.deleteStudentRecord(studentId)
            _snackbarMessage.value = "Student removed."
        }
    }

    fun saveTeacherRecord(teacher: TeacherRecordEntity) {
        viewModelScope.launch {
            repository.saveTeacherRecord(teacher)
            _snackbarMessage.value = "Teacher ${teacher.fullName} saved."
        }
    }

    fun deleteTeacherRecord(teacherId: String) {
        viewModelScope.launch {
            repository.deleteTeacherRecord(teacherId)
            _snackbarMessage.value = "Teacher removed."
        }
    }

    fun saveSchoolClass(schoolClass: SchoolClassEntity) {
        viewModelScope.launch {
            repository.saveSchoolClass(schoolClass)
            _snackbarMessage.value = "Class ${schoolClass.className} saved."
        }
    }

    fun deleteSchoolClass(className: String) {
        viewModelScope.launch {
            repository.deleteSchoolClass(className)
            _snackbarMessage.value = "Class removed."
        }
    }

    fun createFeeVoucher(studentId: String, title: String, month: String, amount: Double, dueDate: String) {
        viewModelScope.launch {
            repository.createFeeVoucher(studentId, title, month, amount, dueDate)
            _snackbarMessage.value = "Fee voucher issued for $studentId."
        }
    }

    fun approvePaymentProof(proof: PaymentProofEntity, reason: String) {
        viewModelScope.launch {
            repository.approvePaymentProof(proof, reason)
            _snackbarMessage.value = "Approved voucher ${proof.voucherNo}."
        }
    }

    fun rejectPaymentProof(proof: PaymentProofEntity, reason: String) {
        viewModelScope.launch {
            repository.rejectPaymentProof(proof, reason)
            _snackbarMessage.value = "Rejected voucher ${proof.voucherNo}."
        }
    }

    // Teacher mutations
    fun saveAttendance(
        className: String,
        date: String,
        statuses: Map<String, String>,
        teacherName: String
    ) {
        viewModelScope.launch {
            repository.saveAttendance(className, date, statuses, teacherName)
            _snackbarMessage.value = "Attendance saved for $className."
        }
    }

    fun addHomework(
        title: String,
        subject: String,
        className: String,
        dueDate: String,
        description: String,
        teacherName: String
    ) {
        viewModelScope.launch {
            repository.addHomework(title, subject, className, dueDate, description, teacherName)
            _snackbarMessage.value = "Homework added for $className."
        }
    }

    fun deleteHomework(id: Long) {
        viewModelScope.launch {
            repository.deleteHomework(id)
            _snackbarMessage.value = "Homework removed."
        }
    }

    fun toggleHomeworkCompletion(studentId: String, homeworkId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleHomeworkCompletion(studentId, homeworkId, completed)
        }
    }

    fun saveMarks(
        examTitle: String,
        subject: String,
        totalMarks: Int,
        entries: Map<String, Int>,
        teacherName: String
    ) {
        viewModelScope.launch {
            repository.saveMarksForSubject(examTitle, subject, totalMarks, entries, teacherName)
            _snackbarMessage.value = "$subject marks saved for $examTitle."
        }
    }

    fun addTimetableEntry(
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        subject: String,
        className: String,
        room: String,
        teacherName: String
    ) {
        viewModelScope.launch {
            repository.addTimetableEntry(dayOfWeek, startTime, endTime, subject, className, room, teacherName)
            _snackbarMessage.value = "Timetable period added."
        }
    }

    fun deleteTimetableEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteTimetableEntry(id)
            _snackbarMessage.value = "Period removed."
        }
    }

    fun postAnnouncement(
        title: String,
        message: String,
        targetRole: String,
        className: String,
        authorName: String
    ) {
        viewModelScope.launch {
            repository.postAnnouncement(title, message, targetRole, className, authorName)
            _snackbarMessage.value = "Announcement published."
        }
    }

    fun deleteAnnouncement(id: Long) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id)
            _snackbarMessage.value = "Announcement deleted."
        }
    }

    fun addOnlineClass(
        title: String,
        subject: String,
        className: String,
        scheduleTime: String,
        meetingCode: String,
        status: String,
        teacherName: String
    ) {
        viewModelScope.launch {
            repository.addOnlineClass(title, subject, className, scheduleTime, meetingCode, status, teacherName)
            _snackbarMessage.value = "Online class scheduled."
        }
    }

    fun updateOnlineClassStatus(id: Long, status: String) {
        viewModelScope.launch {
            repository.updateOnlineClassStatus(id, status)
            _snackbarMessage.value = "Class status updated to $status."
        }
    }

    fun deleteOnlineClass(id: Long) {
        viewModelScope.launch {
            repository.deleteOnlineClass(id)
            _snackbarMessage.value = "Online class removed."
        }
    }

    // Parent mutations
    fun submitPaymentProof(
        voucher: FeeVoucherEntity,
        parentId: Long,
        senderName: String,
        senderNumber: String,
        transactionId: String,
        receiptUri: Uri?,
        onDone: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val savedPath = if (receiptUri != null) {
                val copyResult = ReceiptStorage.copyReceiptImage(getApplication(), receiptUri)
                copyResult.getOrElse { err ->
                    onDone(false, err.message ?: "Unable to save receipt image.")
                    return@launch
                }
            } else {
                ""
            }
            repository.submitPaymentProof(
                voucher = voucher,
                parentId = parentId,
                senderName = senderName,
                senderNumber = senderNumber,
                transactionId = transactionId,
                receiptPhotoPath = savedPath
            )
            _snackbarMessage.value = "Payment proof submitted for ${voucher.voucherNo}."
            onDone(true, "Submitted")
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead(role: UserRole) {
        viewModelScope.launch {
            repository.markAllNotificationsRead(role)
            _snackbarMessage.value = "All notifications marked as read."
        }
    }

    fun refreshTransportBus(bus: TransportBusEntity) {
        viewModelScope.launch {
            repository.refreshTransportBus(bus)
            _snackbarMessage.value = "Live bus location refreshed (DEMO)."
        }
    }
}
