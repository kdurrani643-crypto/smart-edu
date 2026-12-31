package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Grading
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import android.net.Uri
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Videocam
import com.example.data.NotificationEntity
import com.example.data.SchoolSettingsEntity
import com.example.data.ThemePreset
import com.example.ui.components.AiAssistantFab
import com.example.ui.components.InAppNotificationBanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AcademicDefaults
import com.example.data.AnnouncementEntity
import com.example.data.AttendanceEntity
import com.example.data.HomeworkEntity
import com.example.data.MarkEntity
import com.example.data.OnlineClassEntity
import com.example.data.StudentRecordEntity
import com.example.data.TimetableEntity
import com.example.data.UserProfile
import com.example.data.calculateLetterGrade
import com.example.data.formatReadableDate
import com.example.data.offsetDateKey
import com.example.data.todayDateKey
import com.example.ui.components.DemoTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HubOptionCard
import com.example.ui.components.MetricCard
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.OnlineClassRoomDialog
import com.example.ui.components.PortalTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SmartEduThemeDefaults

private enum class TeacherTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    ATTENDANCE("Attendance", Icons.Rounded.FactCheck, Icons.Outlined.FactCheck),
    HOMEWORK("Homework", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    MARKS("Marks", Icons.Rounded.Grading, Icons.Outlined.Grading),
    MORE("More", Icons.Rounded.Apps, Icons.Outlined.Apps)
}

private enum class TeacherMoreScreen {
    HUB, TIMETABLE, ANNOUNCEMENTS, ONLINE_CLASSES, NOTIFICATIONS, SETTINGS
}

@Composable
fun TeacherPortalScreen(
    user: UserProfile,
    settings: SchoolSettingsEntity,
    availableClasses: List<String>,
    students: List<StudentRecordEntity>,
    allAttendance: List<AttendanceEntity>,
    homeworkList: List<HomeworkEntity>,
    allMarks: List<MarkEntity>,
    timetable: List<TimetableEntity>,
    announcements: List<AnnouncementEntity>,
    onlineClasses: List<OnlineClassEntity>,
    notifications: List<NotificationEntity>,
    bannerNotification: NotificationEntity?,
    onDismissBanner: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onSaveAttendance: (String, String, Map<String, String>) -> Unit,
    onAddHomework: (String, String, String, String, String) -> Unit,
    onDeleteHomework: (Long) -> Unit,
    onSaveMarks: (String, String, Int, Map<String, Int>) -> Unit,
    onAddTimetable: (String, String, String, String, String, String) -> Unit,
    onDeleteTimetable: (Long) -> Unit,
    onPostAnnouncement: (String, String, String, String) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit,
    onAddOnlineClass: (String, String, String, String, String, String) -> Unit,
    onToggleOnlineClassStatus: (OnlineClassEntity) -> Unit,
    onDeleteOnlineClass: (Long) -> Unit,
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
    var currentTab by remember { mutableStateOf(TeacherTab.DASHBOARD) }
    var moreScreen by remember { mutableStateOf(TeacherMoreScreen.HUB) }
    var activeClassRoom by remember { mutableStateOf<OnlineClassEntity?>(null) }
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val classOptions = remember(availableClasses) { availableClasses.ifEmpty { AcademicDefaults.classes } }

    BackHandler(enabled = currentTab != TeacherTab.DASHBOARD || moreScreen != TeacherMoreScreen.HUB) {
        if (currentTab == TeacherTab.MORE && moreScreen != TeacherMoreScreen.HUB) {
            moreScreen = TeacherMoreScreen.HUB
        } else {
            currentTab = TeacherTab.DASHBOARD
        }
    }

    val topTitle = when (currentTab) {
        TeacherTab.DASHBOARD -> settings.schoolName
        TeacherTab.ATTENDANCE -> "Mark Attendance"
        TeacherTab.HOMEWORK -> "Homework"
        TeacherTab.MARKS -> "Enter Marks"
        TeacherTab.MORE -> when (moreScreen) {
            TeacherMoreScreen.HUB -> "Faculty Tools"
            TeacherMoreScreen.TIMETABLE -> "Timetable"
            TeacherMoreScreen.ANNOUNCEMENTS -> "Announcements"
            TeacherMoreScreen.ONLINE_CLASSES -> "Online Classes"
            TeacherMoreScreen.NOTIFICATIONS -> "Notifications"
            TeacherMoreScreen.SETTINGS -> "Settings"
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { AiAssistantFab(onClick = onOpenAiAssistant) },
        topBar = {
            PortalTopBar(
                title = topTitle,
                subtitle = user.fullName,
                user = user,
                schoolLogoPath = settings.logoPath,
                unreadNotifications = unreadCount,
                onOpenNotifications = {
                    currentTab = TeacherTab.MORE
                    moreScreen = TeacherMoreScreen.NOTIFICATIONS
                },
                onOpenSettings = {
                    currentTab = TeacherTab.MORE
                    moreScreen = TeacherMoreScreen.SETTINGS
                },
                onLogout = onLogout
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                TeacherTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            currentTab = tab
                            if (tab == TeacherTab.MORE) moreScreen = TeacherMoreScreen.HUB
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
                        modifier = Modifier.testTag("teacher_nav_${tab.name.lowercase()}")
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
                    currentTab = TeacherTab.MORE
                    moreScreen = TeacherMoreScreen.NOTIFICATIONS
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
                    TeacherTab.DASHBOARD -> TeacherDashboardContent(
                        user = user,
                        students = students,
                        allAttendance = allAttendance,
                        homeworkCount = homeworkList.size,
                        onlineClassCount = onlineClasses.count { it.status == "LIVE" || it.status == "UPCOMING" },
                        onNavigateTab = { currentTab = it },
                        onOpenMoreScreen = { target ->
                            moreScreen = target
                            currentTab = TeacherTab.MORE
                        }
                    )
                    TeacherTab.ATTENDANCE -> TeacherAttendanceContent(
                        classOptions = classOptions,
                        students = students,
                        allAttendance = allAttendance,
                        onSaveAttendance = onSaveAttendance
                    )
                    TeacherTab.HOMEWORK -> TeacherHomeworkContent(
                        homeworkList = homeworkList,
                        onAddHomework = onAddHomework,
                        onDeleteHomework = onDeleteHomework
                    )
                    TeacherTab.MARKS -> TeacherMarksContent(
                        classOptions = classOptions,
                        students = students,
                        allMarks = allMarks,
                        onSaveMarks = onSaveMarks
                    )
                    TeacherTab.MORE -> when (moreScreen) {
                        TeacherMoreScreen.HUB -> {
                            HubOptionCard(
                                title = "Timetable",
                                subtitle = "View weekly periods and add new class slots",
                                icon = Icons.Rounded.CalendarMonth,
                                testTag = "teacher_hub_timetable",
                                onClick = { moreScreen = TeacherMoreScreen.TIMETABLE }
                            )
                            HubOptionCard(
                                title = "Announcements",
                                subtitle = "Publish school notices for Parents and Students",
                                icon = Icons.Rounded.Campaign,
                                badgeCount = announcements.size,
                                testTag = "teacher_hub_announcements",
                                onClick = { moreScreen = TeacherMoreScreen.ANNOUNCEMENTS }
                            )
                            HubOptionCard(
                                title = "Online Classes",
                                subtitle = "Schedule live sessions and manage meeting codes",
                                icon = Icons.Rounded.Videocam,
                                badgeCount = onlineClasses.count { it.status == "LIVE" },
                                testTag = "teacher_hub_online_classes",
                                onClick = { moreScreen = TeacherMoreScreen.ONLINE_CLASSES }
                            )
                            HubOptionCard(
                                title = "Notifications",
                                subtitle = "View attendance, roster, and school alerts",
                                icon = Icons.Rounded.Notifications,
                                badgeCount = unreadCount,
                                testTag = "teacher_hub_notifications",
                                onClick = { moreScreen = TeacherMoreScreen.NOTIFICATIONS }
                            )
                            HubOptionCard(
                                title = "Settings",
                                subtitle = "School name, logo upload, and navy/gold theme",
                                icon = Icons.Rounded.Settings,
                                testTag = "teacher_hub_settings",
                                onClick = { moreScreen = TeacherMoreScreen.SETTINGS }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("teacher_hub_logout"),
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
                        TeacherMoreScreen.TIMETABLE -> {
                            TeacherSubHeader("Back to Tools") { moreScreen = TeacherMoreScreen.HUB }
                            TeacherTimetableSection(
                                timetable = timetable,
                                onAddTimetable = onAddTimetable,
                                onDeleteTimetable = onDeleteTimetable
                            )
                        }
                        TeacherMoreScreen.ANNOUNCEMENTS -> {
                            TeacherSubHeader("Back to Tools") { moreScreen = TeacherMoreScreen.HUB }
                            TeacherAnnouncementsSection(
                                announcements = announcements,
                                onPostAnnouncement = onPostAnnouncement,
                                onDeleteAnnouncement = onDeleteAnnouncement
                            )
                        }
                        TeacherMoreScreen.ONLINE_CLASSES -> {
                            TeacherSubHeader("Back to Tools") { moreScreen = TeacherMoreScreen.HUB }
                            TeacherOnlineClassesSection(
                                classes = onlineClasses,
                                onAddOnlineClass = onAddOnlineClass,
                                onToggleStatus = onToggleOnlineClassStatus,
                                onDelete = onDeleteOnlineClass,
                                onJoinClass = { activeClassRoom = it }
                            )
                        }
                        TeacherMoreScreen.NOTIFICATIONS -> {
                            TeacherSubHeader("Back to Tools") { moreScreen = TeacherMoreScreen.HUB }
                            NotificationsListContent(
                                notifications = notifications,
                                onMarkRead = onMarkNotificationRead,
                                onMarkAllRead = onMarkAllNotificationsRead
                            )
                        }
                        TeacherMoreScreen.SETTINGS -> {
                            TeacherSubHeader("Back to Tools") { moreScreen = TeacherMoreScreen.HUB }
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
private fun TeacherSubHeader(label: String, onBack: () -> Unit) {
    TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
        Spacer(modifier = Modifier.width(6.dp))
        Text(label)
    }
}

@Composable
private fun TeacherDashboardContent(
    user: UserProfile,
    students: List<StudentRecordEntity>,
    allAttendance: List<AttendanceEntity>,
    homeworkCount: Int,
    onlineClassCount: Int,
    onNavigateTab: (TeacherTab) -> Unit,
    onOpenMoreScreen: (TeacherMoreScreen) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val today = remember { todayDateKey() }
    val todayRecords = remember(allAttendance, today) { allAttendance.filter { it.date == today } }
    val presentToday = todayRecords.count { it.status == "PRESENT" }

    NavyHeroCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Welcome back",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.goldBright
                )
                DemoTag()
            }
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "${user.detail}  |  ${user.identifier}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(
            label = "Students",
            value = "${students.size}",
            icon = Icons.Rounded.Groups,
            accentColor = tokens.navyMid,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Present Today",
            value = "$presentToday",
            icon = Icons.Rounded.FactCheck,
            accentColor = tokens.success,
            modifier = Modifier.weight(1f)
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(
            label = "Homework",
            value = "$homeworkCount",
            icon = Icons.Rounded.MenuBook,
            accentColor = tokens.gold,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Online Classes",
            value = "$onlineClassCount",
            icon = Icons.Rounded.Videocam,
            accentColor = tokens.live,
            modifier = Modifier.weight(1f)
        )
    }

    Text(
        text = "Quick Actions",
        style = MaterialTheme.typography.titleMedium
    )

    HubOptionCard(
        title = "Mark Attendance",
        subtitle = "Record Present or Absent for Grade 8-A & Grade 9-A",
        icon = Icons.Rounded.FactCheck,
        onClick = { onNavigateTab(TeacherTab.ATTENDANCE) }
    )
    HubOptionCard(
        title = "Add Homework",
        subtitle = "Assign new classwork and manage active list",
        icon = Icons.Rounded.MenuBook,
        onClick = { onNavigateTab(TeacherTab.HOMEWORK) }
    )
    HubOptionCard(
        title = "Enter Marks",
        subtitle = "Record exam scores with automatic grade calculation",
        icon = Icons.Rounded.Grading,
        onClick = { onNavigateTab(TeacherTab.MARKS) }
    )
    HubOptionCard(
        title = "Timetable",
        subtitle = "View and update daily class periods",
        icon = Icons.Rounded.CalendarMonth,
        onClick = { onOpenMoreScreen(TeacherMoreScreen.TIMETABLE) }
    )
    HubOptionCard(
        title = "Announcements",
        subtitle = "Send notices to Parents and Students",
        icon = Icons.Rounded.Campaign,
        onClick = { onOpenMoreScreen(TeacherMoreScreen.ANNOUNCEMENTS) }
    )
    HubOptionCard(
        title = "Online Classes",
        subtitle = "Start live sessions and share meeting codes",
        icon = Icons.Rounded.Videocam,
        onClick = { onOpenMoreScreen(TeacherMoreScreen.ONLINE_CLASSES) }
    )
}

@Composable
private fun TeacherAttendanceContent(
    classOptions: List<String>,
    students: List<StudentRecordEntity>,
    allAttendance: List<AttendanceEntity>,
    onSaveAttendance: (String, String, Map<String, String>) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var selectedClass by remember(classOptions) { mutableStateOf(classOptions.first()) }
    var selectedDate by remember { mutableStateOf(todayDateKey()) }
    val classStudents = remember(students, selectedClass) {
        students.filter { it.className == selectedClass }
    }

    val statusMap = remember { mutableStateMapOf<String, String>() }
    LaunchedEffect(classStudents, allAttendance, selectedDate, selectedClass) {
        statusMap.clear()
        classStudents.forEach { student ->
            val existing = allAttendance.firstOrNull {
                it.studentId == student.studentId && it.date == selectedDate
            }
            statusMap[student.studentId] = existing?.status ?: "PRESENT"
        }
    }

    val presentCount = statusMap.values.count { it == "PRESENT" }
    val absentCount = statusMap.values.count { it == "ABSENT" }

    // Class Selector
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        classOptions.forEach { cls ->
            FilterChip(
                selected = selectedClass == cls,
                onClick = { selectedClass = cls },
                label = { Text(cls) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
        DemoTag()
    }

    // Date Switcher Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { selectedDate = offsetDateKey(selectedDate, -1) }) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatReadableDate(selectedDate),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "$presentCount Present  |  $absentCount Absent",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { selectedDate = offsetDateKey(selectedDate, 1) }) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day")
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Students (${classStudents.size})", style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = {
            classStudents.forEach { statusMap[it.studentId] = "PRESENT" }
        }) {
            Text("Mark All Present")
        }
    }

    if (classStudents.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.Groups,
            title = "No students in $selectedClass",
            description = "Select another class above to mark attendance."
        )
    } else {
        classStudents.forEach { student ->
            val currentStatus = statusMap[student.studentId] ?: "PRESENT"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(student.fullName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${student.studentId}  |  Roll ${student.rollNo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (currentStatus == "PRESENT") tokens.success else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { statusMap[student.studentId] = "PRESENT" }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Present",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (currentStatus == "PRESENT") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (currentStatus == "ABSENT") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { statusMap[student.studentId] = "ABSENT" }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Absent",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (currentStatus == "ABSENT") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onSaveAttendance(selectedClass, selectedDate, statusMap.toMap()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("teacher_save_attendance_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Attendance")
        }
    }
}

@Composable
private fun TeacherHomeworkContent(
    homeworkList: List<HomeworkEntity>,
    onAddHomework: (String, String, String, String, String) -> Unit,
    onDeleteHomework: (Long) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var showAddDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Assigned Homework (${homeworkList.size})", style = MaterialTheme.typography.titleMedium)
        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.testTag("teacher_add_homework_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Homework")
        }
    }

    if (homeworkList.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.MenuBook,
            title = "No homework posted yet",
            description = "Tap Add Homework to assign tasks to your students."
        )
    } else {
        homeworkList.forEach { hw ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            StatusBadge(
                                label = hw.className,
                                containerColor = tokens.goldContainer,
                                contentColor = tokens.onGold
                            )
                            if (hw.isDemo) DemoTag()
                        }
                        IconButton(onClick = { onDeleteHomework(hw.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete homework",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Text(hw.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        hw.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Due: ${hw.dueDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.navyMid
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf(AcademicDefaults.subjects.first()) }
        var className by remember { mutableStateOf(AcademicDefaults.classes.first()) }
        var dueDate by remember { mutableStateOf("15 Jan 2027") }
        var description by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Homework") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AcademicDefaults.classes.forEach { cls ->
                            FilterChip(
                                selected = className == cls,
                                onClick = { className = cls },
                                label = { Text(cls) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text("Due Date") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Instructions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && subject.isNotBlank()) {
                            onAddHomework(title, subject, className, dueDate, description.ifBlank { "Complete and bring to next class." })
                            showAddDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TeacherMarksContent(
    classOptions: List<String>,
    students: List<StudentRecordEntity>,
    allMarks: List<MarkEntity>,
    onSaveMarks: (String, String, Int, Map<String, Int>) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var selectedClass by remember(classOptions) { mutableStateOf(classOptions.first()) }
    var selectedExam by remember { mutableStateOf(AcademicDefaults.exams.first()) }
    var selectedSubject by remember { mutableStateOf(AcademicDefaults.subjects.first()) }
    var totalMarksText by remember { mutableStateOf("100") }

    val classStudents = remember(students, selectedClass) {
        students.filter { it.className == selectedClass }
    }
    val scoreInputs = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(classStudents, allMarks, selectedExam, selectedSubject) {
        scoreInputs.clear()
        classStudents.forEach { st ->
            val existing = allMarks.firstOrNull {
                it.studentId == st.studentId && it.examTitle == selectedExam && it.subject == selectedSubject
            }
            scoreInputs[st.studentId] = existing?.obtainedMarks?.toString() ?: ""
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        classOptions.forEach { cls ->
            FilterChip(
                selected = selectedClass == cls,
                onClick = { selectedClass = cls },
                label = { Text(cls) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
        AcademicDefaults.exams.forEach { exam ->
            FilterChip(
                selected = selectedExam == exam,
                onClick = { selectedExam = exam },
                label = { Text(exam) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tokens.goldContainer,
                    selectedLabelColor = tokens.onGold
                )
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AcademicDefaults.subjects.forEach { subj ->
            FilterChip(
                selected = selectedSubject == subj,
                onClick = { selectedSubject = subj },
                label = { Text(subj) }
            )
        }
    }

    OutlinedTextField(
        value = totalMarksText,
        onValueChange = { totalMarksText = it.filter(Char::isDigit) },
        label = { Text("Total Marks") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    val totalMarks = totalMarksText.toIntOrNull()?.coerceAtLeast(1) ?: 100

    classStudents.forEach { st ->
        val raw = scoreInputs[st.studentId].orEmpty()
        val parsed = raw.toIntOrNull()
        val grade = if (parsed != null) calculateLetterGrade(parsed, totalMarks) else "-"
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${st.studentId}  |  Grade: $grade",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = raw,
                    onValueChange = { value -> scoreInputs[st.studentId] = value.filter(Char::isDigit) },
                    label = { Text("/ $totalMarks") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(108.dp)
                )
            }
        }
    }

    Button(
        onClick = {
            val validEntries = scoreInputs.mapNotNull { (id, txt) ->
                txt.toIntOrNull()?.let { id to it }
            }.toMap()
            if (validEntries.isNotEmpty()) {
                onSaveMarks(selectedExam, selectedSubject, totalMarks, validEntries)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("teacher_save_marks_button"),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Save Marks")
    }
}

@Composable
private fun TeacherTimetableSection(
    timetable: List<TimetableEntity>,
    onAddTimetable: (String, String, String, String, String, String) -> Unit,
    onDeleteTimetable: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Weekly Timetable", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { showAddDialog = true }) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Period")
        }
    }

    TimetableListContent(entries = timetable, canDelete = true, onDelete = onDeleteTimetable)

    if (showAddDialog) {
        var day by remember { mutableStateOf("Mon") }
        var start by remember { mutableStateOf("11:45 AM") }
        var end by remember { mutableStateOf("12:30 PM") }
        var subject by remember { mutableStateOf("Mathematics") }
        var className by remember { mutableStateOf("Grade 8-A") }
        var room by remember { mutableStateOf("Room 204") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Timetable Period") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AcademicDefaults.weekDays.forEach { d ->
                            FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d) })
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time") }, singleLine = true)
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Time") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.isNotBlank()) {
                        onAddTimetable(day, start, end, subject, className, room)
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TeacherAnnouncementsSection(
    announcements: List<AnnouncementEntity>,
    onPostAnnouncement: (String, String, String, String) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Announcements", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { showDialog = true }) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Post Notice")
        }
    }

    AnnouncementsListContent(
        announcements = announcements,
        canDelete = true,
        onDelete = onDeleteAnnouncement
    )

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("ALL") }
        var className by remember { mutableStateOf("All Classes") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("New Announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALL", "PARENT", "STUDENT").forEach { role ->
                            FilterChip(selected = target == role, onClick = { target = role }, label = { Text(role) })
                        }
                    }
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Target Class") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && message.isNotBlank()) {
                        onPostAnnouncement(title, message, target, className)
                        showDialog = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TeacherOnlineClassesSection(
    classes: List<OnlineClassEntity>,
    onAddOnlineClass: (String, String, String, String, String, String) -> Unit,
    onToggleStatus: (OnlineClassEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onJoinClass: (OnlineClassEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Online Classes", style = MaterialTheme.typography.titleMedium)
        Button(onClick = { showDialog = true }) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Schedule")
        }
    }

    OnlineClassesListContent(
        classes = classes,
        isTeacher = true,
        onJoinClass = onJoinClass,
        onToggleStatus = onToggleStatus,
        onDelete = onDelete
    )

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Mathematics") }
        var className by remember { mutableStateOf("Grade 8-A") }
        var schedule by remember { mutableStateOf("Today • 04:00 PM") }
        var code by remember { mutableStateOf("EDU-LIVE-8A") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Schedule Online Class") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Session Title") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule Time") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Meeting Code") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && code.isNotBlank()) {
                        onAddOnlineClass(title, subject, className, schedule, code, "UPCOMING")
                        showDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}
