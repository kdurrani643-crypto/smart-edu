package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AcademicDefaults
import com.example.data.AppScreen
import com.example.data.SchoolSettingsEntity
import com.example.data.ThemePreset
import com.example.ui.AiAssistantViewModel
import com.example.ui.SmartEduViewModel
import com.example.ui.components.SmartEduLogo
import com.example.ui.screens.AiAssistantBottomSheet
import com.example.ui.screens.ParentPortalScreen
import com.example.ui.screens.RoleAuthScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.screens.StudentPortalScreen
import com.example.ui.screens.TeacherPortalScreen
import com.example.ui.theme.SmartEduTheme
import com.example.ui.theme.SmartEduThemeDefaults
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            SmartEduAppRoot()
        }
    }
}

@Composable
private fun SmartEduAppRoot(
    viewModel: SmartEduViewModel = viewModel(),
    aiViewModel: AiAssistantViewModel = viewModel()
) {
    val isBootstrapping by viewModel.isBootstrapping.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val students by viewModel.students.collectAsStateWithLifecycle()
    val schoolClasses by viewModel.schoolClasses.collectAsStateWithLifecycle()
    val schoolSettings by viewModel.schoolSettings.collectAsStateWithLifecycle()
    val allAttendance by viewModel.allAttendance.collectAsStateWithLifecycle()
    val homeworkList by viewModel.homeworkList.collectAsStateWithLifecycle()
    val allMarks by viewModel.allMarks.collectAsStateWithLifecycle()
    val timetable by viewModel.timetable.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val onlineClasses by viewModel.onlineClasses.collectAsStateWithLifecycle()
    val transportBuses by viewModel.transportBuses.collectAsStateWithLifecycle()

    val activeStudentRecord by viewModel.activeStudentRecord.collectAsStateWithLifecycle()
    val studentAttendance by viewModel.studentAttendance.collectAsStateWithLifecycle()
    val studentMarks by viewModel.studentMarks.collectAsStateWithLifecycle()
    val completedHomeworkIds by viewModel.completedHomeworkIds.collectAsStateWithLifecycle()
    val feeVouchers by viewModel.feeVouchers.collectAsStateWithLifecycle()
    val paymentProofs by viewModel.paymentProofs.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
    val aiSending by aiViewModel.isSending.collectAsStateWithLifecycle()

    val effectiveSettings = schoolSettings ?: SchoolSettingsEntity()
    val activeTheme = remember(effectiveSettings.themePreset) {
        ThemePreset.fromDb(effectiveSettings.themePreset)
    }
    val availableClasses = remember(schoolClasses) {
        schoolClasses.map { it.className }.ifEmpty { AcademicDefaults.classes }
    }

    var showAiSheet by remember { mutableStateOf(false) }
    var dismissedBannerIds by remember { mutableStateOf(emptySet<Long>()) }

    val activePortalRole = when (val s = currentScreen) {
        is AppScreen.ParentPortal -> s.user.role
        is AppScreen.TeacherPortal -> s.user.role
        is AppScreen.StudentPortal -> s.user.role
        else -> null
    }

    val bannerNotification = remember(notifications, dismissedBannerIds, activePortalRole) {
        if (activePortalRole == null) {
            null
        } else {
            notifications.firstOrNull {
                !it.isRead &&
                    it.id !in dismissedBannerIds &&
                    (it.recipientRole == "ALL" || it.recipientRole == activePortalRole.name)
            }
        }
    }

    val dismissCurrentBanner: () -> Unit = {
        bannerNotification?.let { notif ->
            dismissedBannerIds = dismissedBannerIds + notif.id
        }
    }

    LaunchedEffect(bannerNotification?.id) {
        val currentId = bannerNotification?.id ?: return@LaunchedEffect
        delay(6000L)
        dismissedBannerIds = dismissedBannerIds + currentId
    }

    LaunchedEffect(activePortalRole) {
        if (activePortalRole == null) {
            showAiSheet = false
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    SmartEduTheme(preset = activeTheme) {
        if (isBootstrapping) {
            val tokens = SmartEduThemeDefaults.tokens
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.navyDeep),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SmartEduLogo(sizeDp = 82, customLogoPath = effectiveSettings.logoPath)
                    Text(
                        text = effectiveSettings.schoolName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = tokens.goldBright,
                        strokeWidth = 2.5.dp
                    )
                }
            }
            return@SmartEduTheme
        }

        Crossfade(targetState = currentScreen, label = "screenTransition") { screen ->
            when (screen) {
                AppScreen.RoleSelection -> RoleSelectionScreen(
                    schoolName = effectiveSettings.schoolName,
                    schoolLogoPath = effectiveSettings.logoPath,
                    onSelectRole = { role -> viewModel.selectRole(role) }
                )
                is AppScreen.RoleAuth -> RoleAuthScreen(
                    role = screen.role,
                    schoolName = effectiveSettings.schoolName,
                    schoolLogoPath = effectiveSettings.logoPath,
                    availableClasses = availableClasses,
                    isLoading = authLoading,
                    errorMessage = authError,
                    onBack = { viewModel.backToRoleSelection() },
                    onClearError = { viewModel.clearAuthError() },
                    onLogin = { identifier, password ->
                        viewModel.login(screen.role, identifier, password)
                    },
                    onSignUp = { name, id, detail, phone, childId, pass, confirm ->
                        viewModel.signUp(
                            role = screen.role,
                            fullName = name,
                            identifier = id,
                            detail = detail,
                            phone = phone,
                            linkedStudentId = childId,
                            password = pass,
                            confirmPassword = confirm
                        )
                    }
                )
                is AppScreen.ParentPortal -> ParentPortalScreen(
                    user = screen.user,
                    settings = effectiveSettings,
                    childRecord = activeStudentRecord,
                    attendance = studentAttendance,
                    feeVouchers = feeVouchers,
                    paymentProofs = paymentProofs,
                    marks = studentMarks,
                    announcements = announcements,
                    transportBuses = transportBuses,
                    notifications = notifications,
                    bannerNotification = bannerNotification,
                    onDismissBanner = dismissCurrentBanner,
                    snackbarHostState = snackbarHostState,
                    onSubmitPaymentProof = { voucher, senderName, senderNumber, txnId, receiptUri, onDone ->
                        viewModel.submitPaymentProof(
                            voucher = voucher,
                            parentId = screen.user.id,
                            senderName = senderName,
                            senderNumber = senderNumber,
                            transactionId = txnId,
                            receiptUri = receiptUri,
                            onDone = onDone
                        )
                    },
                    onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                    onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead(screen.user.role) },
                    onRefreshBus = { viewModel.refreshTransportBus(it) },
                    onUpdateSchoolName = { viewModel.updateSchoolName(it) },
                    onUploadLogo = { viewModel.updateSchoolLogo(it) },
                    onResetLogo = { viewModel.resetSchoolLogo() },
                    onSelectTheme = { viewModel.updateThemePreset(it) },
                    onOpenAiAssistant = { showAiSheet = true },
                    onLogout = { viewModel.logout() }
                )
                is AppScreen.TeacherPortal -> TeacherPortalScreen(
                    user = screen.user,
                    settings = effectiveSettings,
                    availableClasses = availableClasses,
                    students = students,
                    allAttendance = allAttendance,
                    homeworkList = homeworkList,
                    allMarks = allMarks,
                    timetable = timetable,
                    announcements = announcements,
                    onlineClasses = onlineClasses,
                    notifications = notifications,
                    bannerNotification = bannerNotification,
                    onDismissBanner = dismissCurrentBanner,
                    snackbarHostState = snackbarHostState,
                    onSaveAttendance = { cls, date, statuses ->
                        viewModel.saveAttendance(cls, date, statuses, screen.user.fullName)
                    },
                    onAddHomework = { title, subject, cls, due, desc ->
                        viewModel.addHomework(title, subject, cls, due, desc, screen.user.fullName)
                    },
                    onDeleteHomework = { viewModel.deleteHomework(it) },
                    onSaveMarks = { exam, subject, total, entries ->
                        viewModel.saveMarks(exam, subject, total, entries, screen.user.fullName)
                    },
                    onAddTimetable = { day, start, end, subject, cls, room ->
                        viewModel.addTimetableEntry(day, start, end, subject, cls, room, screen.user.fullName)
                    },
                    onDeleteTimetable = { viewModel.deleteTimetableEntry(it) },
                    onPostAnnouncement = { title, message, target, cls ->
                        viewModel.postAnnouncement(title, message, target, cls, screen.user.fullName)
                    },
                    onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) },
                    onAddOnlineClass = { title, subject, cls, schedule, code, status ->
                        viewModel.addOnlineClass(title, subject, cls, schedule, code, status, screen.user.fullName)
                    },
                    onToggleOnlineClassStatus = { session ->
                        val next = if (session.status == "LIVE") "COMPLETED" else "LIVE"
                        viewModel.updateOnlineClassStatus(session.id, next)
                    },
                    onDeleteOnlineClass = { viewModel.deleteOnlineClass(it) },
                    onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                    onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead(screen.user.role) },
                    onUpdateSchoolName = { viewModel.updateSchoolName(it) },
                    onUploadLogo = { viewModel.updateSchoolLogo(it) },
                    onResetLogo = { viewModel.resetSchoolLogo() },
                    onSelectTheme = { viewModel.updateThemePreset(it) },
                    onOpenAiAssistant = { showAiSheet = true },
                    onCopyMessage = { viewModel.showMessage(it) },
                    onLogout = { viewModel.logout() }
                )
                is AppScreen.StudentPortal -> StudentPortalScreen(
                    user = screen.user,
                    settings = effectiveSettings,
                    studentRecord = activeStudentRecord,
                    attendance = studentAttendance,
                    homeworkList = homeworkList,
                    completedHomeworkIds = completedHomeworkIds,
                    marks = studentMarks,
                    timetable = timetable,
                    announcements = announcements,
                    onlineClasses = onlineClasses,
                    notifications = notifications,
                    bannerNotification = bannerNotification,
                    onDismissBanner = dismissCurrentBanner,
                    snackbarHostState = snackbarHostState,
                    onToggleHomeworkComplete = { hwId, done ->
                        viewModel.toggleHomeworkCompletion(screen.user.identifier, hwId, done)
                    },
                    onMarkNotificationRead = { viewModel.markNotificationRead(it) },
                    onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead(screen.user.role) },
                    onUpdateSchoolName = { viewModel.updateSchoolName(it) },
                    onUploadLogo = { viewModel.updateSchoolLogo(it) },
                    onResetLogo = { viewModel.resetSchoolLogo() },
                    onSelectTheme = { viewModel.updateThemePreset(it) },
                    onOpenAiAssistant = { showAiSheet = true },
                    onCopyMessage = { viewModel.showMessage(it) },
                    onLogout = { viewModel.logout() }
                )
            }
        }

        if (showAiSheet && activePortalRole != null) {
            AiAssistantBottomSheet(
                role = activePortalRole,
                schoolName = effectiveSettings.schoolName,
                messages = aiMessages,
                isSending = aiSending,
                onSendMessage = { prompt ->
                    aiViewModel.sendMessage(prompt, activePortalRole, effectiveSettings.schoolName)
                },
                onClearChat = { aiViewModel.clearChat() },
                onDismiss = { showAiSheet = false }
            )
        }
    }
}
