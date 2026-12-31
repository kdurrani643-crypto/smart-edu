package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.MenuBook
import android.net.Uri
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Videocam
import com.example.data.NotificationEntity
import com.example.data.SchoolSettingsEntity
import com.example.data.ThemePreset
import com.example.ui.components.AiAssistantFab
import com.example.ui.components.InAppNotificationBanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementEntity
import com.example.data.AttendanceEntity
import com.example.data.HomeworkEntity
import com.example.data.MarkEntity
import com.example.data.OnlineClassEntity
import com.example.data.StudentRecordEntity
import com.example.data.TimetableEntity
import com.example.data.UserProfile
import com.example.ui.components.DemoTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HubOptionCard
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.OnlineClassRoomDialog
import com.example.ui.components.PortalTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SmartEduThemeDefaults

private enum class StudentTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    ATTENDANCE("Attendance", Icons.Rounded.FactCheck, Icons.Outlined.FactCheck),
    HOMEWORK("Homework", Icons.Rounded.Assignment, Icons.Outlined.Assignment),
    RESULTS("Results", Icons.Rounded.Assessment, Icons.Outlined.Assessment),
    TIMETABLE("Timetable", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    MORE("More", Icons.Rounded.Apps, Icons.Outlined.Apps)
}

private enum class StudentMoreScreen {
    HUB, ANNOUNCEMENTS, ONLINE_CLASSES, NOTIFICATIONS, SETTINGS
}

/**
 * Student Portal — strictly excludes fee submission per Phase 1 specification.
 */
@Composable
fun StudentPortalScreen(
    user: UserProfile,
    settings: SchoolSettingsEntity,
    studentRecord: StudentRecordEntity?,
    attendance: List<AttendanceEntity>,
    homeworkList: List<HomeworkEntity>,
    completedHomeworkIds: List<Long>,
    marks: List<MarkEntity>,
    timetable: List<TimetableEntity>,
    announcements: List<AnnouncementEntity>,
    onlineClasses: List<OnlineClassEntity>,
    notifications: List<NotificationEntity>,
    bannerNotification: NotificationEntity?,
    onDismissBanner: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onToggleHomeworkComplete: (Long, Boolean) -> Unit,
    onMarkNotificationRead: (Long) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onUpdateSchoolName: (String) -> Unit,
    onUploadLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit,
    onSelectTheme: (ThemePreset) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onLogout: () -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var currentTab by remember { mutableStateOf(StudentTab.ATTENDANCE) }
    var moreScreen by remember { mutableStateOf(StudentMoreScreen.HUB) }
    var activeClassRoom by remember { mutableStateOf<OnlineClassEntity?>(null) }
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    val studentClass = studentRecord?.className ?: user.detail
    val visibleHomework = remember(homeworkList, studentClass) {
        val matching = homeworkList.filter { it.className.equals(studentClass, ignoreCase = true) }
        matching.ifEmpty { homeworkList }
    }

    BackHandler(enabled = currentTab != StudentTab.ATTENDANCE || moreScreen != StudentMoreScreen.HUB) {
        if (currentTab == StudentTab.MORE && moreScreen != StudentMoreScreen.HUB) {
            moreScreen = StudentMoreScreen.HUB
        } else {
            currentTab = StudentTab.ATTENDANCE
        }
    }

    val topTitle = when (currentTab) {
        StudentTab.ATTENDANCE -> "My Attendance"
        StudentTab.HOMEWORK -> "Homework"
        StudentTab.RESULTS -> "Results"
        StudentTab.TIMETABLE -> "Timetable"
        StudentTab.MORE -> when (moreScreen) {
            StudentMoreScreen.HUB -> settings.schoolName
            StudentMoreScreen.ANNOUNCEMENTS -> "Announcements"
            StudentMoreScreen.ONLINE_CLASSES -> "Online Classes"
            StudentMoreScreen.NOTIFICATIONS -> "Notifications"
            StudentMoreScreen.SETTINGS -> "Settings"
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { AiAssistantFab(onClick = onOpenAiAssistant) },
        topBar = {
            PortalTopBar(
                title = topTitle,
                subtitle = "${user.fullName}  |  ${user.identifier}",
                user = user,
                schoolLogoPath = settings.logoPath,
                unreadNotifications = unreadCount,
                onOpenNotifications = {
                    currentTab = StudentTab.MORE
                    moreScreen = StudentMoreScreen.NOTIFICATIONS
                },
                onOpenSettings = {
                    currentTab = StudentTab.MORE
                    moreScreen = StudentMoreScreen.SETTINGS
                },
                onLogout = onLogout
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                StudentTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            currentTab = tab
                            if (tab == StudentTab.MORE) moreScreen = StudentMoreScreen.HUB
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = tokens.navyDeep,
                            selectedTextColor = tokens.navyDeep,
                            indicatorColor = tokens.goldContainer
                        ),
                        modifier = Modifier.testTag("student_nav_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            InAppNotificationBanner(
                notification = bannerNotification,
                onOpen = {
                    onDismissBanner()
                    currentTab = StudentTab.MORE
                    moreScreen = StudentMoreScreen.NOTIFICATIONS
                },
                onDismiss = onDismissBanner
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            when (currentTab) {
                StudentTab.ATTENDANCE -> AttendanceSummaryContent(
                    headerTitle = user.fullName,
                    headerSubtitle = "$studentClass  |  ID: ${user.identifier}",
                    records = attendance,
                    isDemoStudent = user.isDemo
                )
                StudentTab.HOMEWORK -> StudentHomeworkContent(
                    homeworkList = visibleHomework,
                    completedIds = completedHomeworkIds,
                    onToggleComplete = onToggleHomeworkComplete
                )
                StudentTab.RESULTS -> ResultsReportContent(
                    studentName = user.fullName,
                    studentId = user.identifier,
                    marks = marks
                )
                StudentTab.TIMETABLE -> TimetableListContent(
                    entries = timetable,
                    canDelete = false
                )
                StudentTab.MORE -> when (moreScreen) {
                    StudentMoreScreen.HUB -> {
                        NavyHeroCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Student Account",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.goldBright
                                    )
                                    if (user.isDemo) DemoTag()
                                }
                                Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text(
                                    text = "$studentClass  |  ID: ${user.identifier}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                        HubOptionCard(
                            title = "Announcements",
                            subtitle = "View notices from teachers and school office",
                            icon = Icons.Rounded.Campaign,
                            badgeCount = announcements.size,
                            testTag = "student_hub_announcements",
                            onClick = { moreScreen = StudentMoreScreen.ANNOUNCEMENTS }
                        )
                        HubOptionCard(
                            title = "Online Classes",
                            subtitle = "Join live lectures and check upcoming sessions",
                            icon = Icons.Rounded.Videocam,
                            badgeCount = onlineClasses.count { it.status == "LIVE" },
                            testTag = "student_hub_online_classes",
                            onClick = { moreScreen = StudentMoreScreen.ONLINE_CLASSES }
                        )
                        HubOptionCard(
                            title = "Notifications",
                            subtitle = "Attendance, homework, results, and announcements",
                            icon = Icons.Rounded.Notifications,
                            badgeCount = unreadCount,
                            testTag = "student_hub_notifications",
                            onClick = { moreScreen = StudentMoreScreen.NOTIFICATIONS }
                        )
                        HubOptionCard(
                            title = "Settings",
                            subtitle = "School name, logo upload, and navy/gold theme",
                            icon = Icons.Rounded.Settings,
                            testTag = "student_hub_settings",
                            onClick = { moreScreen = StudentMoreScreen.SETTINGS }
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Note: Fee voucher payments are managed exclusively by Parents in the Parent Portal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("student_hub_logout"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Log Out", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    StudentMoreScreen.ANNOUNCEMENTS -> {
                        TextButton(onClick = { moreScreen = StudentMoreScreen.HUB }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Hub")
                        }
                        AnnouncementsListContent(announcements = announcements)
                    }
                    StudentMoreScreen.ONLINE_CLASSES -> {
                        TextButton(onClick = { moreScreen = StudentMoreScreen.HUB }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Hub")
                        }
                        OnlineClassesListContent(
                            classes = onlineClasses,
                            isTeacher = false,
                            onJoinClass = { activeClassRoom = it }
                        )
                    }
                    StudentMoreScreen.NOTIFICATIONS -> {
                        TextButton(onClick = { moreScreen = StudentMoreScreen.HUB }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Hub")
                        }
                        NotificationsListContent(
                            notifications = notifications,
                            onMarkRead = onMarkNotificationRead,
                            onMarkAllRead = onMarkAllNotificationsRead
                        )
                    }
                    StudentMoreScreen.SETTINGS -> {
                        TextButton(onClick = { moreScreen = StudentMoreScreen.HUB }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Hub")
                        }
                        SchoolSettingsContent(
                            settings = settings,
                            onUpdateSchoolName = onUpdateSchoolName,
                            onUploadLogo = onUploadLogo,
                            onResetLogo = onResetLogo,
                            onSelectTheme = onSelectTheme
                        )
                    }
                }
            }
        }
    }
    }

    activeClassRoom?.let { session ->
        OnlineClassRoomDialog(
            onlineClass = session,
            onDismiss = { activeClassRoom = null },
            onCopied = { onCopyMessage("Meeting code copied: ${session.meetingCode}") }
        )
    }
}

@Composable
private fun StudentHomeworkContent(
    homeworkList: List<HomeworkEntity>,
    completedIds: List<Long>,
    onToggleComplete: (Long, Boolean) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val doneCount = homeworkList.count { completedIds.contains(it.id) }

    NavyHeroCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Homework Progress", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    text = "$doneCount of ${homeworkList.size} completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
            DemoTag()
        }
    }

    if (homeworkList.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.MenuBook,
            title = "No homework assigned",
            description = "Assignments added by your teachers will appear here."
        )
    } else {
        homeworkList.forEach { hw ->
            val isDone = completedIds.contains(hw.id)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isDone) tokens.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(
                                label = hw.subject,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            if (hw.isDemo) DemoTag()
                        }
                        Text(
                            text = "Due: ${hw.dueDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(hw.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        hw.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Assigned by ${hw.teacherName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onToggleComplete(hw.id, !isDone) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDone) tokens.success else MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isDone) "Completed" else "Mark as Done")
                    }
                }
            }
        }
    }
}
