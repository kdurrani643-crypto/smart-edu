package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.UploadFile
import com.example.data.SchoolSettingsEntity
import com.example.data.ThemePreset
import com.example.ui.components.AiAssistantFab
import com.example.ui.components.InAppNotificationBanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AnnouncementEntity
import com.example.data.AttendanceEntity
import com.example.data.FeeVoucherEntity
import com.example.data.MarkEntity
import com.example.data.NotificationEntity
import com.example.data.PaymentProofEntity
import com.example.data.StudentRecordEntity
import com.example.data.TransportBusEntity
import com.example.data.UserProfile
import com.example.data.formatCurrency
import com.example.data.formatTimestamp
import com.example.ui.components.DemoTag
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HubOptionCard
import com.example.ui.components.NavyHeroCard
import com.example.ui.components.PortalTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SmartEduThemeDefaults
import java.io.File

private enum class ParentTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    ATTENDANCE("Attendance", Icons.Rounded.FactCheck, Icons.Outlined.FactCheck),
    FEES("Fees", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    RESULTS("Results", Icons.Rounded.Assessment, Icons.Outlined.Assessment),
    TRANSPORT("Transport", Icons.Rounded.DirectionsBus, Icons.Outlined.DirectionsBus),
    MORE("More", Icons.Rounded.Apps, Icons.Outlined.Apps)
}

private enum class ParentMoreScreen {
    HUB, ANNOUNCEMENTS, NOTIFICATIONS, SETTINGS
}

@Composable
fun ParentPortalScreen(
    user: UserProfile,
    settings: SchoolSettingsEntity,
    childRecord: StudentRecordEntity?,
    attendance: List<AttendanceEntity>,
    feeVouchers: List<FeeVoucherEntity>,
    paymentProofs: List<PaymentProofEntity>,
    marks: List<MarkEntity>,
    announcements: List<AnnouncementEntity>,
    transportBuses: List<TransportBusEntity>,
    notifications: List<NotificationEntity>,
    bannerNotification: NotificationEntity?,
    onDismissBanner: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onSubmitPaymentProof: (
        voucher: FeeVoucherEntity,
        senderName: String,
        senderNumber: String,
        transactionId: String,
        receiptUri: Uri?,
        onDone: (Boolean, String) -> Unit
    ) -> Unit,
    onMarkNotificationRead: (Long) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onRefreshBus: (TransportBusEntity) -> Unit,
    onUpdateSchoolName: (String) -> Unit,
    onUploadLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit,
    onSelectTheme: (ThemePreset) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onLogout: () -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var currentTab by remember { mutableStateOf(ParentTab.ATTENDANCE) }
    var moreScreen by remember { mutableStateOf(ParentMoreScreen.HUB) }
    var activeVoucherForPayment by remember { mutableStateOf<FeeVoucherEntity?>(null) }

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val childName = childRecord?.fullName ?: "Linked Child"
    val childId = childRecord?.studentId ?: user.linkedStudentId
    val childClass = childRecord?.className ?: "Grade 8-A"

    BackHandler(
        enabled = activeVoucherForPayment != null ||
            currentTab != ParentTab.ATTENDANCE ||
            moreScreen != ParentMoreScreen.HUB
    ) {
        when {
            activeVoucherForPayment != null -> activeVoucherForPayment = null
            currentTab == ParentTab.MORE && moreScreen != ParentMoreScreen.HUB -> moreScreen = ParentMoreScreen.HUB
            else -> currentTab = ParentTab.ATTENDANCE
        }
    }

    val topTitle = when {
        activeVoucherForPayment != null -> "Submit Payment Proof"
        currentTab == ParentTab.ATTENDANCE -> "Child Attendance"
        currentTab == ParentTab.FEES -> "Fees Voucher"
        currentTab == ParentTab.RESULTS -> "Results"
        currentTab == ParentTab.TRANSPORT -> "Transport Live"
        moreScreen == ParentMoreScreen.ANNOUNCEMENTS -> "Announcements"
        moreScreen == ParentMoreScreen.NOTIFICATIONS -> "Notifications"
        moreScreen == ParentMoreScreen.SETTINGS -> "Settings"
        else -> settings.schoolName
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { AiAssistantFab(onClick = onOpenAiAssistant) },
        topBar = {
            PortalTopBar(
                title = topTitle,
                subtitle = "$childName  |  $childId",
                user = user,
                schoolLogoPath = settings.logoPath,
                unreadNotifications = unreadCount,
                onOpenNotifications = {
                    activeVoucherForPayment = null
                    currentTab = ParentTab.MORE
                    moreScreen = ParentMoreScreen.NOTIFICATIONS
                },
                onOpenSettings = {
                    activeVoucherForPayment = null
                    currentTab = ParentTab.MORE
                    moreScreen = ParentMoreScreen.SETTINGS
                },
                onLogout = onLogout
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                ParentTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            activeVoucherForPayment = null
                            currentTab = tab
                            if (tab == ParentTab.MORE) moreScreen = ParentMoreScreen.HUB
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
                        modifier = Modifier.testTag("parent_nav_${tab.name.lowercase()}")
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
                    activeVoucherForPayment = null
                    currentTab = ParentTab.MORE
                    moreScreen = ParentMoreScreen.NOTIFICATIONS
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
            if (activeVoucherForPayment != null) {
                PaymentProofFormContent(
                    voucher = activeVoucherForPayment!!,
                    defaultSenderName = user.fullName.replace(" (DEMO)", ""),
                    defaultSenderNumber = user.phone,
                    onBack = { activeVoucherForPayment = null },
                    onSubmit = { name, number, txn, uri, cb ->
                        onSubmitPaymentProof(activeVoucherForPayment!!, name, number, txn, uri) { ok, msg ->
                            cb(ok, msg)
                            if (ok) activeVoucherForPayment = null
                        }
                    }
                )
            } else {
                when (currentTab) {
                    ParentTab.ATTENDANCE -> AttendanceSummaryContent(
                        headerTitle = childName,
                        headerSubtitle = "$childClass  |  Student ID: $childId",
                        records = attendance,
                        isDemoStudent = childRecord?.isDemo ?: true
                    )
                    ParentTab.FEES -> ParentFeesContent(
                        vouchers = feeVouchers,
                        proofs = paymentProofs,
                        onOpenPaymentProof = { activeVoucherForPayment = it }
                    )
                    ParentTab.RESULTS -> ResultsReportContent(
                        studentName = childName,
                        studentId = childId,
                        marks = marks
                    )
                    ParentTab.TRANSPORT -> ParentTransportLiveContent(
                        buses = transportBuses,
                        onRefreshBus = onRefreshBus
                    )
                    ParentTab.MORE -> when (moreScreen) {
                        ParentMoreScreen.HUB -> {
                            NavyHeroCard {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Parent Account",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = tokens.goldBright
                                        )
                                        if (user.isDemo) DemoTag()
                                    }
                                    Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text(
                                        text = "${user.identifier}  |  Child: $childName ($childId)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                }
                            }
                            HubOptionCard(
                                title = "Announcements",
                                subtitle = "Latest school notices and event reminders",
                                icon = Icons.Rounded.Campaign,
                                badgeCount = announcements.size,
                                testTag = "parent_hub_announcements",
                                onClick = { moreScreen = ParentMoreScreen.ANNOUNCEMENTS }
                            )
                            HubOptionCard(
                                title = "Notifications",
                                subtitle = "Attendance alerts, fees updates, and bus notices",
                                icon = Icons.Rounded.Notifications,
                                badgeCount = unreadCount,
                                testTag = "parent_hub_notifications",
                                onClick = { moreScreen = ParentMoreScreen.NOTIFICATIONS }
                            )
                            HubOptionCard(
                                title = "Settings",
                                subtitle = "School name, logo upload, and navy/gold theme",
                                icon = Icons.Rounded.Settings,
                                testTag = "parent_hub_settings",
                                onClick = { moreScreen = ParentMoreScreen.SETTINGS }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("parent_hub_logout"),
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
                        ParentMoreScreen.ANNOUNCEMENTS -> {
                            TextButton(onClick = { moreScreen = ParentMoreScreen.HUB }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Back to More")
                            }
                            AnnouncementsListContent(announcements = announcements)
                        }
                        ParentMoreScreen.NOTIFICATIONS -> {
                            TextButton(onClick = { moreScreen = ParentMoreScreen.HUB }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Back to More")
                            }
                            NotificationsListContent(
                                notifications = notifications,
                                onMarkRead = onMarkNotificationRead,
                                onMarkAllRead = onMarkAllNotificationsRead
                            )
                        }
                        ParentMoreScreen.SETTINGS -> {
                            TextButton(onClick = { moreScreen = ParentMoreScreen.HUB }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Back to More")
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
}
}

@Composable
private fun ParentFeesContent(
    vouchers: List<FeeVoucherEntity>,
    proofs: List<PaymentProofEntity>,
    onOpenPaymentProof: (FeeVoucherEntity) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val totalUnpaid = vouchers.filter { it.status == "UNPAID" }.sumOf { it.amount }
    val pendingCount = vouchers.count { it.status == "PENDING_VERIFICATION" }

    NavyHeroCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Fee Summary", style = MaterialTheme.typography.titleMedium, color = Color.White)
                DemoTag()
            }
            Text(
                text = formatCurrency(totalUnpaid),
                style = MaterialTheme.typography.displaySmall,
                color = tokens.goldBright,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (pendingCount > 0) "Pending verification: $pendingCount voucher(s)" else "Outstanding unpaid balance",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f)
            )
        }
    }

    Text("Fee Vouchers", style = MaterialTheme.typography.titleMedium)

    if (vouchers.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.ReceiptLong,
            title = "No fee vouchers found",
            description = "Monthly tuition and transport vouchers will appear here."
        )
    } else {
        vouchers.forEach { voucher ->
            val latestProof = proofs.firstOrNull { it.voucherId == voucher.id }
            val (badgeBg, badgeFg, statusLabel) = when (voucher.status) {
                "PAID" -> Triple(tokens.successContainer, tokens.success, "PAID")
                "PENDING_VERIFICATION" -> Triple(tokens.warningContainer, tokens.warning, "PENDING")
                "REJECTED" -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, "REJECTED")
                else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, "UNPAID")
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(statusLabel, badgeBg, badgeFg)
                            if (voucher.isDemo) DemoTag()
                        }
                        Text(
                            text = voucher.voucherNo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(voucher.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${voucher.month}  |  Due ${voucher.dueDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = formatCurrency(voucher.amount),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (voucher.status == "REJECTED" && latestProof?.reviewReason?.isNotBlank() == true) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Rejected reason: ${latestProof.reviewReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (voucher.status == "UNPAID" || voucher.status == "REJECTED") {
                        Button(
                            onClick = { onOpenPaymentProof(voucher) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_proof_${voucher.voucherNo}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (voucher.status == "REJECTED") "Re-submit Payment Proof" else "Submit Payment Proof")
                        }
                    } else if (voucher.status == "PENDING_VERIFICATION") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = tokens.warningContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Payment proof uploaded. Waiting for school verification.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.warning,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (voucher.status == "PAID" && latestProof?.reviewReason?.isNotBlank() == true) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = tokens.successContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Approved: ${latestProof.reviewReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.success,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (proofs.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Submitted Payment Proofs", style = MaterialTheme.typography.titleMedium)
        proofs.forEach { proof ->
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
                        Text(
                            text = "Voucher ${proof.voucherNo}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        StatusBadge(
                            label = proof.status,
                            containerColor = when (proof.status) {
                                "APPROVED" -> tokens.successContainer
                                "REJECTED" -> MaterialTheme.colorScheme.errorContainer
                                else -> tokens.warningContainer
                            },
                            contentColor = when (proof.status) {
                                "APPROVED" -> tokens.success
                                "REJECTED" -> MaterialTheme.colorScheme.error
                                else -> tokens.warning
                            }
                        )
                    }
                    Text(
                        text = "Sender: ${proof.senderName} (${proof.senderNumber})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Transaction ID: ${proof.transactionId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (proof.reviewReason.isNotBlank()) {
                        Text(
                            text = "Note: ${proof.reviewReason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (proof.status == "REJECTED") MaterialTheme.colorScheme.error else tokens.success
                        )
                    }
                    Text(
                        text = "Submitted: ${formatTimestamp(proof.submittedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (proof.receiptPhotoPath.isNotBlank()) {
                        val file = remember(proof.receiptPhotoPath) { File(proof.receiptPhotoPath) }
                        if (file.exists()) {
                            AsyncImage(
                                model = file,
                                contentDescription = "Uploaded payment receipt photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentProofFormContent(
    voucher: FeeVoucherEntity,
    defaultSenderName: String,
    defaultSenderNumber: String,
    onBack: () -> Unit,
    onSubmit: (
        senderName: String,
        senderNumber: String,
        transactionId: String,
        receiptUri: Uri?,
        onDone: (Boolean, String) -> Unit
    ) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    var senderName by remember { mutableStateOf(defaultSenderName) }
    var senderNumber by remember { mutableStateOf(defaultSenderNumber) }
    var transactionId by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            formError = null
        }
    }

    TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
        Spacer(modifier = Modifier.width(6.dp))
        Text("Back to Vouchers")
    }

    NavyHeroCard {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(voucher.voucherNo, style = MaterialTheme.typography.labelLarge, color = tokens.goldBright)
                DemoTag()
            }
            Text(voucher.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(
                "${formatCurrency(voucher.amount)}  |  Due ${voucher.dueDate}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (formError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = senderName,
                onValueChange = { senderName = it; formError = null },
                label = { Text("Sender Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payment_sender_name_input")
            )
            OutlinedTextField(
                value = senderNumber,
                onValueChange = { senderNumber = it; formError = null },
                label = { Text("Sender Phone / Account Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payment_sender_number_input")
            )
            OutlinedTextField(
                value = transactionId,
                onValueChange = { transactionId = it; formError = null },
                label = { Text("Transaction ID (TXN)") },
                placeholder = { Text("e.g. TXN-9845123") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("payment_txn_id_input")
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("payment_upload_photo_button"),
                border = BorderStroke(1.2.dp, tokens.gold)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (selectedImageUri == null) "Upload Receipt Photo" else "Change Receipt Photo")
            }

            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Selected payment receipt preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else {
                Text(
                    text = "Attach a clear screenshot or photo of your bank/wallet receipt using the Android Photo Picker.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    when {
                        senderName.isBlank() -> formError = "Please enter the sender name."
                        senderNumber.isBlank() -> formError = "Please enter the sender number."
                        transactionId.isBlank() -> formError = "Please enter the transaction ID."
                        else -> {
                            isSubmitting = true
                            onSubmit(senderName, senderNumber, transactionId, selectedImageUri) { ok, msg ->
                                isSubmitting = false
                                if (!ok) formError = msg
                            }
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("payment_confirm_submit_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isSubmitting) "Submitting..." else "Submit Payment Proof")
            }
        }
    }
}

@Composable
private fun ParentTransportLiveContent(
    buses: List<TransportBusEntity>,
    onRefreshBus: (TransportBusEntity) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val context = LocalContext.current
    val pulse = rememberInfiniteTransition(label = "busPulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    if (buses.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Rounded.DirectionsBus,
            title = "No bus routes assigned",
            description = "School transport routes will appear here once assigned."
        )
        return
    }

    buses.forEach { bus ->
        val stops = remember(bus.stopSequenceCsv) {
            bus.stopSequenceCsv.split("|").filter { it.isNotBlank() }
        }

        NavyHeroCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(tokens.goldBright.copy(alpha = pulseAlpha))
                        )
                        Text(
                            text = bus.status.replace('_', ' '),
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.goldBright
                        )
                    }
                    DemoTag()
                }
                Text(
                    text = "${bus.routeName} (${bus.busNumber})",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Stop", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                        Text(bus.currentStop, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("ETA to Campus", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                        Text(
                            text = if (bus.etaMinutes == 0) "Arrived" else "${bus.etaMinutes} min",
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.goldBright
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    Text(
                        text = "${bus.speedKmh} km/h  |  Updated ${formatTimestamp(bus.lastUpdatedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Route Progress Canvas Tracker
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Live Route Stops (DEMO)", style = MaterialTheme.typography.titleMedium)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                ) {
                    val count = stops.size.coerceAtLeast(2)
                    val startX = 24f
                    val endX = size.width - 24f
                    val cy = size.height / 2f
                    val step = (endX - startX) / (count - 1)
                    val activeX = startX + step * bus.activeStopIndex.coerceIn(0, count - 1)

                    drawLine(
                        color = Color(0xFFD5DCEB),
                        start = Offset(startX, cy),
                        end = Offset(endX, cy),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFC9972C),
                        start = Offset(startX, cy),
                        end = Offset(activeX, cy),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    for (i in 0 until count) {
                        val x = startX + step * i
                        val reached = i <= bus.activeStopIndex
                        drawCircle(
                            color = if (i == bus.activeStopIndex) Color(0xFF0D2149) else if (reached) Color(0xFFC9972C) else Color(0xFFCBD4E4),
                            radius = if (i == bus.activeStopIndex) 16f else 10f,
                            center = Offset(x, cy)
                        )
                        if (i == bus.activeStopIndex) {
                            drawCircle(
                                color = Color(0xFFF3CF6B),
                                radius = 7f,
                                center = Offset(x, cy)
                            )
                        }
                    }
                }

                stops.forEachIndexed { idx, stop ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stop,
                            style = if (idx == bus.activeStopIndex) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
                            color = if (idx == bus.activeStopIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (idx == bus.activeStopIndex) FontWeight.Bold else FontWeight.Normal
                        )
                        StatusBadge(
                            label = when {
                                idx < bus.activeStopIndex -> "Passed"
                                idx == bus.activeStopIndex -> "Here Now"
                                else -> "Upcoming"
                            },
                            containerColor = when {
                                idx == bus.activeStopIndex -> tokens.goldContainer
                                idx < bus.activeStopIndex -> tokens.successContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = when {
                                idx == bus.activeStopIndex -> tokens.onGold
                                idx < bus.activeStopIndex -> tokens.success
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (idx < stops.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        // Driver Card + Actions
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Driver Details", style = MaterialTheme.typography.titleMedium)
                Text("${bus.driverName}  |  ${bus.driverPhone}", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onRefreshBus(bus) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("transport_refresh_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refresh Live")
                    }
                    OutlinedButton(
                        onClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${bus.driverPhone}"))
                            context.startActivity(dialIntent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        border = BorderStroke(1.dp, tokens.gold)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Driver")
                    }
                }
            }
        }
    }
}
