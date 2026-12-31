package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcademicDefaults
import com.example.data.AnnouncementEntity
import com.example.data.AttendanceEntity
import com.example.data.MarkEntity
import com.example.data.OnlineClassEntity
import com.example.data.TimetableEntity
import com.example.data.calculateLetterGrade
import com.example.data.formatReadableDate
import com.example.data.formatTimestamp
import com.example.ui.components.DemoTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SmartEduThemeDefaults

@Composable
fun AttendanceSummaryContent(
    headerTitle: String,
    headerSubtitle: String,
    records: List<AttendanceEntity>,
    isDemoStudent: Boolean
) {
    val tokens = SmartEduThemeDefaults.tokens
    val present = records.count { it.status == "PRESENT" }
    val absent = records.count { it.status == "ABSENT" }
    val total = records.size
    val pct = if (total > 0) (present * 100) / total else 0

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NavyHeroCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = headerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    if (isDemoStudent) DemoTag()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.displaySmall,
                            color = tokens.goldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Overall Attendance",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$present",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Present",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF86EFAC)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$absent",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Absent",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFCA5A5)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = tokens.goldBright,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }

        Text(
            text = "Attendance Log",
            style = MaterialTheme.typography.titleMedium
        )

        if (records.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.CalendarMonth,
                title = "No attendance records yet",
                description = "Attendance marked by teachers will appear here automatically."
            )
        } else {
            records.forEach { record ->
                val isPresent = record.status == "PRESENT"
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = if (isPresent) tokens.successContainer else MaterialTheme.colorScheme.errorContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPresent) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = record.status,
                                        tint = if (isPresent) tokens.success else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = formatReadableDate(record.date),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Marked by ${record.markedByName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (record.isDemo) DemoTag()
                            StatusBadge(
                                label = if (isPresent) "PRESENT" else "ABSENT",
                                containerColor = if (isPresent) tokens.successContainer else MaterialTheme.colorScheme.errorContainer,
                                contentColor = if (isPresent) tokens.success else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultsReportContent(
    studentName: String,
    studentId: String,
    marks: List<MarkEntity>
) {
    val tokens = SmartEduThemeDefaults.tokens
    val availableExams = remember(marks) {
        val fromData = marks.map { it.examTitle }.distinct()
        if (fromData.isEmpty()) AcademicDefaults.exams else fromData
    }
    var selectedExam by remember(availableExams) { mutableStateOf(availableExams.first()) }
    val filtered = remember(marks, selectedExam) { marks.filter { it.examTitle == selectedExam } }

    val totalObtained = filtered.sumOf { it.obtainedMarks }
    val totalPossible = filtered.sumOf { it.totalMarks }
    val percentage = if (totalPossible > 0) (totalObtained * 100f) / totalPossible else 0f
    val overallGrade = calculateLetterGrade(totalObtained, totalPossible)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NavyHeroCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = studentName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "ID: $studentId  |  $selectedExam",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.gold,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = overallGrade,
                                style = MaterialTheme.typography.titleLarge,
                                color = tokens.onGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (totalPossible > 0) "$totalObtained / $totalPossible Marks" else "No marks yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Text(
                        text = if (totalPossible > 0) String.format("%.1f%%", percentage) else "0.0%",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.goldBright
                    )
                }
                LinearProgressIndicator(
                    progress = { (percentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = tokens.goldBright,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }

        // Exam Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableExams.forEach { exam ->
                val selected = exam == selectedExam
                FilterChip(
                    selected = selected,
                    onClick = { selectedExam = exam },
                    label = { Text(exam) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.School,
                title = "No marks published for $selectedExam",
                description = "Once your teacher enters exam marks, your subject grades will appear here."
            )
        } else {
            filtered.forEach { mark ->
                val pct = if (mark.totalMarks > 0) mark.obtainedMarks.toFloat() / mark.totalMarks else 0f
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = mark.subject,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (mark.isDemo) DemoTag()
                                }
                                Text(
                                    text = "Entered by ${mark.teacherName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${mark.obtainedMarks}/${mark.totalMarks}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                StatusBadge(
                                    label = mark.grade,
                                    containerColor = if (mark.grade.startsWith("A")) tokens.successContainer else tokens.goldContainer,
                                    contentColor = if (mark.grade.startsWith("A")) tokens.success else tokens.onGold
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { pct.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimetableListContent(
    entries: List<TimetableEntity>,
    canDelete: Boolean = false,
    onDelete: ((Long) -> Unit)? = null
) {
    val tokens = SmartEduThemeDefaults.tokens
    var selectedDay by remember { mutableStateOf("Mon") }
    val filtered = remember(entries, selectedDay) { entries.filter { it.dayOfWeek == selectedDay } }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AcademicDefaults.weekDays.forEach { day ->
                val selected = day == selectedDay
                FilterChip(
                    selected = selected,
                    onClick = { selectedDay = day },
                    label = { Text(day) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.Schedule,
                title = "No periods scheduled on $selectedDay",
                description = "Add timetable periods or switch to another weekday above."
            )
        } else {
            filtered.forEach { slot ->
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.navyDeep,
                            modifier = Modifier.width(88.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = slot.startTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.goldBright
                                )
                                Text(
                                    text = slot.endTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = slot.subject,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (slot.isDemo) DemoTag()
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = slot.teacherName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MeetingRoom,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${slot.className}  |  ${slot.room}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (canDelete && onDelete != null) {
                            IconButton(onClick = { onDelete(slot.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete period",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementsListContent(
    announcements: List<AnnouncementEntity>,
    canDelete: Boolean = false,
    onDelete: ((Long) -> Unit)? = null
) {
    val tokens = SmartEduThemeDefaults.tokens

    if (announcements.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.Campaign,
            title = "No announcements yet",
            description = "School updates and important notices will appear here."
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        announcements.forEach { item ->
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
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusBadge(
                                    label = item.targetRole,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                                StatusBadge(
                                    label = item.className,
                                    containerColor = tokens.goldContainer,
                                    contentColor = tokens.onGold
                                )
                                if (item.isDemo) DemoTag()
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (canDelete && onDelete != null) {
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete announcement",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${item.authorName}  |  ${formatTimestamp(item.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun OnlineClassesListContent(
    classes: List<OnlineClassEntity>,
    isTeacher: Boolean,
    onJoinClass: (OnlineClassEntity) -> Unit,
    onToggleStatus: ((OnlineClassEntity) -> Unit)? = null,
    onDelete: ((Long) -> Unit)? = null
) {
    val tokens = SmartEduThemeDefaults.tokens

    if (classes.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.Videocam,
            title = "No online classes scheduled",
            description = "Live and upcoming virtual sessions will appear here."
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        classes.forEach { session ->
            val isLive = session.status == "LIVE"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    if (isLive) 1.5.dp else 1.dp,
                    if (isLive) tokens.live.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                label = if (isLive) "LIVE NOW" else session.status,
                                containerColor = if (isLive) tokens.live else tokens.goldContainer,
                                contentColor = if (isLive) Color.White else tokens.onGold
                            )
                            Text(
                                text = session.subject,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (session.isDemo) DemoTag()
                        }
                        if (isTeacher && onDelete != null) {
                            IconButton(onClick = { onDelete(session.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete class",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${session.teacherName}  |  ${session.className}  |  ${session.scheduleTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Meeting Code: ${session.meetingCode}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onJoinClass(session) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLive) tokens.navyDeep else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isLive) "Join Live" else "Open Room")
                        }
                        if (isTeacher && onToggleStatus != null) {
                            OutlinedButton(
                                onClick = { onToggleStatus(session) },
                                border = BorderStroke(1.dp, tokens.gold)
                            ) {
                                Text(if (isLive) "End Live" else "Go Live")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsListContent(
    notifications: List<com.example.data.NotificationEntity>,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val unreadCount = notifications.count { !it.isRead }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (unreadCount > 0) "$unreadCount Unread Alerts" else "All caught up",
                style = MaterialTheme.typography.titleMedium
            )
            if (unreadCount > 0) {
                OutlinedButton(onClick = onMarkAllRead) {
                    Text("Mark All Read")
                }
            }
        }

        if (notifications.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.Notifications,
                title = "No notifications yet",
                description = "Updates about attendance, fees, homework, and results will appear here."
            )
        } else {
            notifications.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isRead) MaterialTheme.colorScheme.surface else tokens.goldContainer.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (item.isRead) MaterialTheme.colorScheme.outlineVariant else tokens.goldBorder
                    ),
                    onClick = { if (!item.isRead) onMarkRead(item.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    label = item.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                                if (!item.isRead) {
                                    StatusBadge(
                                        label = "NEW",
                                        containerColor = tokens.gold,
                                        contentColor = tokens.onGold
                                    )
                                }
                                if (item.isDemo) DemoTag()
                            }
                            Text(
                                text = formatTimestamp(item.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
