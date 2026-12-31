package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CoPresent
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserRole
import com.example.ui.components.SmartEduLogo
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SmartEduThemeDefaults

@Composable
fun RoleSelectionScreen(
    schoolName: String,
    schoolLogoPath: String,
    onSelectRole: (UserRole) -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
                .background(Brush.verticalGradient(listOf(tokens.navyDeep, tokens.navyMid)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                SmartEduLogo(sizeDp = 76, customLogoPath = schoolLogoPath)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = schoolName.uppercase(),
                    style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 1.4.sp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Connected school management for every role",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        label = "PHASE 2",
                        containerColor = tokens.gold,
                        contentColor = tokens.onGold
                    )
                    StatusBadge(
                        label = "DEMO DATA INCLUDED",
                        containerColor = Color.White.copy(alpha = 0.14f),
                        contentColor = tokens.goldBright,
                        borderColor = tokens.gold.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.choose_portal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "3 Portals",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.gold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.choose_portal_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                RolePortalCard(
                    title = "Parent",
                    subtitle = "Attendance, fees voucher, results, transport live & alerts",
                    badge = "Email Login",
                    icon = Icons.Rounded.FamilyRestroom,
                    imageRes = R.drawable.img_portal_parent_1798721712283,
                    accentColor = tokens.navyMid,
                    highlightBorder = tokens.goldBorder,
                    testTag = "role_card_parent",
                    onClick = { onSelectRole(UserRole.PARENT) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RolePortalCard(
                    title = "Teacher",
                    subtitle = "Mark attendance, homework, marks, timetable & classes",
                    badge = "Email Login",
                    icon = Icons.Rounded.CoPresent,
                    imageRes = R.drawable.img_portal_teacher,
                    accentColor = tokens.gold,
                    highlightBorder = MaterialTheme.colorScheme.outlineVariant,
                    testTag = "role_card_teacher",
                    onClick = { onSelectRole(UserRole.TEACHER) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                RolePortalCard(
                    title = "Student",
                    subtitle = "My attendance, homework, results, timetable & classes",
                    badge = "Student ID",
                    icon = Icons.Rounded.School,
                    imageRes = R.drawable.img_portal_student,
                    accentColor = tokens.navyDeep,
                    highlightBorder = MaterialTheme.colorScheme.outlineVariant,
                    testTag = "role_card_student",
                    onClick = { onSelectRole(UserRole.STUDENT) }
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = tokens.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "All 3 portals stay synchronized on this device and save data across app restarts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun RolePortalCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    imageRes: Int,
    accentColor: Color,
    highlightBorder: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val tokens = SmartEduThemeDefaults.tokens
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.2.dp, highlightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(66.dp)) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = "$title portal illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp),
                    shape = CircleShape,
                    color = tokens.navyDeep,
                    border = BorderStroke(1.5.dp, tokens.gold)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tokens.goldBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusBadge(
                        label = badge,
                        containerColor = accentColor.copy(alpha = 0.14f),
                        contentColor = if (accentColor == tokens.gold) tokens.onGold else accentColor
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = "Open $title portal",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
