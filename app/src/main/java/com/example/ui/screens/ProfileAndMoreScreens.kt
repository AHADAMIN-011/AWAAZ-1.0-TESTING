package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommunityPostEntity
import com.example.data.ContentReport
import com.example.data.HelpRequestEntity
import com.example.data.LostFoundItemEntity
import com.example.data.StudyResourceEntity
import com.example.data.UserPrivateInfo
import com.example.data.UserProfile
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazUserAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand
import com.example.ui.theme.OutfitFamily
import com.example.viewmodel.AwaazDestination

private val AVATAR_COLOR_PALETTE = listOf(
    0xFFAC4B28L,
    0xFF4F261AL,
    0xFF6B2319L,
    0xFF287D4EL,
    0xFF3E82F7L,
    0xFF7B6356L
)

/**
 * Phase 1 & Phase 5: Unified Profile Screen (merging MoreHubScreen & StudentProfileScreen into ONE screen).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    inspectedProfile: UserProfile,
    privateInfo: UserPrivateInfo?,
    googleEmail: String,
    isCurrentUser: Boolean,
    isBlockedByMe: Boolean,
    isAdmin: Boolean,
    moderationReports: List<ContentReport>,
    userPosts: List<CommunityPostEntity>,
    userLostFound: List<LostFoundItemEntity>,
    userHelpRequests: List<HelpRequestEntity>,
    userResources: List<StudyResourceEntity>,
    onSaveFullProfile: (updatedProfile: UserProfile, updatedPrivateInfo: UserPrivateInfo, pickedAvatarUri: String?) -> Unit,
    onToggleBlockUser: (targetUid: String, targetName: String) -> Unit,
    onAdminDeleteReportedItem: (ContentReport) -> Unit,
    onAdminDismissReport: (String) -> Unit,
    onExportUserDataJson: () -> String,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onNavigateToSection: (AwaazDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteAccountDialog by rememberSaveable { mutableStateOf(false) }
    var showAdminModerationSheet by rememberSaveable { mutableStateOf(false) }
    var activeLegalDialog by rememberSaveable { mutableStateOf<String?>(null) }

    val quickPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && isCurrentUser) {
            onSaveFullProfile(
                inspectedProfile,
                privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                uri.toString()
            )
        }
    }

    val tabs = listOf(
        "My Posts (${userPosts.size})",
        "Lost & Found (${userLostFound.size})",
        "Help (${userHelpRequests.size})",
        "Resources (${userResources.size})"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("unified_profile_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Row
        item {
            AwaazStaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isCurrentUser) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = AwaazDeepChocolate
                                )
                            }
                        }
                        Text(
                            text = if (isCurrentUser) "Profile & Settings" else "Student Profile",
                            style = MaterialTheme.typography.displayMedium,
                            color = AwaazDeepChocolate
                        )
                    }

                    if (isCurrentUser) {
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, AwaazTerracotta),
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = AwaazTerracotta,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile", color = AwaazTerracotta)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                onToggleBlockUser(inspectedProfile.uid, inspectedProfile.name)
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, AwaazDangerRed)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Block,
                                contentDescription = null,
                                tint = AwaazDangerRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBlockedByMe) "Unblock" else "Block",
                                color = AwaazDangerRed
                            )
                        }
                    }
                }
            }
        }

        // Main Profile Hero Card with Unified Circular Avatar
        item {
            AwaazStaggeredReveal(index = 1) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_hero_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = AwaazIvorySurface,
                    border = BorderStroke(1.dp, AwaazSubtleBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                AwaazUserAvatar(
                                    name = inspectedProfile.name,
                                    photoUrl = inspectedProfile.photoUrl,
                                    colorHex = inspectedProfile.avatarColorHex,
                                    size = 74.dp
                                )
                                if (isCurrentUser) {
                                    Surface(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clickable {
                                                quickPhotoPicker.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                                    )
                                                )
                                            },
                                        shape = CircleShape,
                                        color = AwaazTerracotta,
                                        border = BorderStroke(1.5.dp, AwaazIvorySurface)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.PhotoCamera,
                                                contentDescription = "Change Profile Photo",
                                                tint = AwaazIvorySurface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = inspectedProfile.name.ifBlank { "Student" },
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AwaazDeepChocolate
                                )
                                if (inspectedProfile.username.isNotBlank()) {
                                    Text(
                                        text = "@${inspectedProfile.username}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AwaazMutedBrown
                                    )
                                }
                                if (isCurrentUser || inspectedProfile.showDepartment) {
                                    Text(
                                        text = "${inspectedProfile.department} • ${inspectedProfile.semester}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AwaazTerracotta,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (inspectedProfile.rollNumber.isNotBlank() && (isCurrentUser || inspectedProfile.showProfile)) {
                                    Text(
                                        text = "Roll No: ${inspectedProfile.rollNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AwaazMutedBrown
                                    )
                                }
                            }
                        }

                        if (inspectedProfile.bio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = inspectedProfile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AwaazDeepChocolate
                            )
                        }

                        if (inspectedProfile.interests.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                inspectedProfile.interests.forEach { interest ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = AwaazPeachSurface,
                                        border = BorderStroke(0.8.dp, AwaazSoftPeach)
                                    ) {
                                        Text(
                                            text = interest,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AwaazEspresso,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = AwaazSubtleBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStatColumn("Posts", userPosts.size.toString())
                            ProfileStatColumn("Lost/Found", userLostFound.size.toString())
                            ProfileStatColumn("Help Req.", userHelpRequests.size.toString())
                            ProfileStatColumn("Notes", userResources.size.toString())
                        }
                    }
                }
            }
        }

        // Activity Tabs (My Posts, Lost & Found, Help, Resources)
        item {
            AwaazStaggeredReveal(index = 2) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        AwaazCategoryChip(
                            label = tabs[idx],
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx }
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (userPosts.isEmpty()) {
                    item {
                        Text(
                            text = "No community posts published yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    items(userPosts, key = { it.id }) { post ->
                        ProfileActivityRow(
                            badge = post.category,
                            title = post.title,
                            subtitle = "${post.likesCount} likes • ${formatRelativeTime(post.createdAtMillis)}",
                            onClick = { onNavigateToSection(AwaazDestination.COMMUNITY) }
                        )
                    }
                }
            }
            1 -> {
                if (userLostFound.isEmpty()) {
                    item {
                        Text(
                            text = "No lost or found listings reported yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    items(userLostFound, key = { it.id }) { item ->
                        ProfileActivityRow(
                            badge = "${item.type} • ${if (item.resolved) "Resolved" else "Active"}",
                            title = item.title,
                            subtitle = "${item.location} • ${item.dateString}",
                            onClick = { onNavigateToSection(AwaazDestination.LOST_FOUND) }
                        )
                    }
                }
            }
            2 -> {
                if (userHelpRequests.isEmpty()) {
                    item {
                        Text(
                            text = "No help requests submitted yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    items(userHelpRequests, key = { it.id }) { req ->
                        ProfileActivityRow(
                            badge = "${req.category} • ${req.status}",
                            title = req.title,
                            subtitle = "${req.offersCount} peer assistance offers",
                            onClick = { onNavigateToSection(AwaazDestination.HELP) }
                        )
                    }
                }
            }
            3 -> {
                if (userResources.isEmpty()) {
                    item {
                        Text(
                            text = "No study materials uploaded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    items(userResources, key = { it.id }) { res ->
                        ProfileActivityRow(
                            badge = "${res.category} • ${res.semester}",
                            title = res.title,
                            subtitle = "${res.subject} • ${res.fileName}",
                            onClick = { onNavigateToSection(AwaazDestination.STUDY_MATERIALS) }
                        )
                    }
                }
            }
        }

        // Own Profile Details, Privacy Toggles, App Settings, Moderation & Account Management
        if (isCurrentUser) {
            item {
                AwaazStaggeredReveal(index = 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Account & Private Info",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AwaazDeepChocolate
                        )

                        ProfileOptionRowCard(
                            icon = Icons.Outlined.Email,
                            label = "Google Account Email (Read-only)",
                            value = privateInfo?.email?.ifBlank { googleEmail } ?: googleEmail
                        )

                        ProfileOptionRowCard(
                            icon = Icons.Outlined.Phone,
                            label = "Phone & Private Emergency Contact",
                            value = buildString {
                                val phone = privateInfo?.phone.orEmpty()
                                val emName = privateInfo?.emergencyContactName.orEmpty()
                                val emPhone = privateInfo?.emergencyContactPhone.orEmpty()
                                append(if (phone.isNotBlank()) phone else "No phone set")
                                if (emPhone.isNotBlank()) {
                                    append(" • SOS: ${emName.ifBlank { "Contact" }} ($emPhone)")
                                }
                            }
                        )

                        ProfileOptionRowCard(
                            icon = Icons.Outlined.Language,
                            label = "Preferred Language & Gender",
                            value = "${inspectedProfile.preferredLanguage} • Gender: ${inspectedProfile.gender.replaceFirstChar { it.uppercase() }}"
                        )
                    }
                }
            }

            // Privacy & App Preferences Toggles
            item {
                AwaazStaggeredReveal(index = 4) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(1.dp, AwaazSubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Privacy & App Settings",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AwaazDeepChocolate
                            )

                            ProfileToggleRow(
                                icon = Icons.Outlined.Visibility,
                                title = "Show Online Status in Live Community",
                                checked = inspectedProfile.showOnline,
                                onCheckedChange = { checked ->
                                    onSaveFullProfile(
                                        inspectedProfile.copy(showOnline = checked, onlineStatus = checked),
                                        privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                                        null
                                    )
                                }
                            )

                            ProfileToggleRow(
                                icon = Icons.Outlined.School,
                                title = "Show Department on Posts & Profile",
                                checked = inspectedProfile.showDepartment,
                                onCheckedChange = { checked ->
                                    onSaveFullProfile(
                                        inspectedProfile.copy(showDepartment = checked),
                                        privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                                        null
                                    )
                                }
                            )

                            ProfileToggleRow(
                                icon = Icons.Outlined.Badge,
                                title = "Public Student Profile Details",
                                checked = inspectedProfile.showProfile,
                                onCheckedChange = { checked ->
                                    onSaveFullProfile(
                                        inspectedProfile.copy(showProfile = checked),
                                        privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                                        null
                                    )
                                }
                            )

                            ProfileToggleRow(
                                icon = Icons.Outlined.Mic,
                                title = "Enable Voice Dictation on Text Fields",
                                checked = inspectedProfile.voiceEnabled,
                                onCheckedChange = { checked ->
                                    onSaveFullProfile(
                                        inspectedProfile.copy(voiceEnabled = checked),
                                        privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                                        null
                                    )
                                }
                            )

                            ProfileToggleRow(
                                icon = Icons.Outlined.NotificationsActive,
                                title = "Campus Announcements & Reply Alerts",
                                checked = inspectedProfile.notifyAnnouncements,
                                onCheckedChange = { checked ->
                                    onSaveFullProfile(
                                        inspectedProfile.copy(
                                            notifyAnnouncements = checked,
                                            notifyReplies = checked
                                        ),
                                        privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
                                        null
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Admin Moderation Queue Card (shown for admin accounts)
            if (isAdmin) {
                item {
                    AwaazStaggeredReveal(index = 5) {
                        val pendingReports = moderationReports.count { it.status == "Pending" }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdminModerationSheet = true }
                                .testTag("admin_moderation_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = AwaazPeachSurface,
                            border = BorderStroke(1.2.dp, AwaazTerracotta)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = "Admin Moderation",
                                    tint = AwaazTerracotta,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Admin Moderation Queue",
                                        fontFamily = OutfitFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = AwaazDeepChocolate
                                    )
                                    Text(
                                        text = "$pendingReports pending report(s) • Review flagged posts, comments & stories",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AwaazMutedBrown
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Legal, About, Data Export, Sign Out & Delete Account
            item {
                AwaazStaggeredReveal(index = 6) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(1.dp, AwaazSubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Data, Legal & Support",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AwaazDeepChocolate
                            )

                            OutlinedButton(
                                onClick = {
                                    val json = onExportUserDataJson()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_SUBJECT, "AWAAZ Account Data Export")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, "Export My AWAAZ Data (JSON)")
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("export_data_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export My Data (JSON)")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LegalActionChip(
                                    icon = Icons.Outlined.Info,
                                    label = "About",
                                    onClick = { activeLegalDialog = "ABOUT" },
                                    modifier = Modifier.weight(1f)
                                )
                                LegalActionChip(
                                    icon = Icons.Outlined.HelpOutline,
                                    label = "Help & Feedback",
                                    onClick = { activeLegalDialog = "HELP" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LegalActionChip(
                                    icon = Icons.Outlined.Policy,
                                    label = "Privacy Policy",
                                    onClick = { activeLegalDialog = "PRIVACY" },
                                    modifier = Modifier.weight(1f)
                                )
                                LegalActionChip(
                                    icon = Icons.Outlined.Description,
                                    label = "Terms",
                                    onClick = { activeLegalDialog = "TERMS" },
                                    modifier = Modifier.weight(1f)
                                )
                                LegalActionChip(
                                    icon = Icons.Outlined.Gavel,
                                    label = "Guidelines",
                                    onClick = { activeLegalDialog = "GUIDELINES" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = AwaazSubtleBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onSignOut,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sign Out")
                                }

                                Button(
                                    onClick = { showDeleteAccountDialog = true },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AwaazDangerRed,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("delete_account_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteForever,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Delete Account")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && isCurrentUser) {
        EditUnifiedProfileDialog(
            profile = inspectedProfile,
            privateInfo = privateInfo ?: UserPrivateInfo(uid = inspectedProfile.uid, email = googleEmail),
            googleEmail = googleEmail,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProf, updatedPriv, rawAvatarUri ->
                onSaveFullProfile(updatedProf, updatedPriv, rawAvatarUri)
                showEditDialog = false
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Delete Your AWAAZ Account?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AwaazDangerRed
                )
            },
            text = {
                Text(
                    text = "This permanently deletes your student profile, private emergency contact info, and Firebase authentication record. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazDeepChocolate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed)
                ) {
                    Text("Permanently Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel", color = AwaazDeepChocolate)
                }
            }
        )
    }

    if (showAdminModerationSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAdminModerationSheet = false },
            containerColor = AwaazCreamBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Admin Moderation Queue",
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = AwaazDeepChocolate
                )
                if (moderationReports.isEmpty()) {
                    Text(
                        text = "No flagged content reports in the queue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazMutedBrown
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(moderationReports, key = { it.id }) { report ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = AwaazIvorySurface,
                                border = BorderStroke(1.dp, AwaazSubtleBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${report.targetType} • ${report.status} • Reason: ${report.reason}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AwaazTerracotta
                                    )
                                    Text(
                                        text = report.targetSnippet.ifBlank { "Target ID: ${report.targetId}" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AwaazDeepChocolate
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onAdminDeleteReportedItem(report) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Delete Target", color = Color.White, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { onAdminDismissReport(report.id) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Mark Reviewed", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    when (activeLegalDialog) {
        "GUIDELINES" -> CommunityGuidelinesDialog(onDismiss = { activeLegalDialog = null })
        "ABOUT", "HELP", "PRIVACY", "TERMS" -> {
            val (title, body) = when (activeLegalDialog) {
                "ABOUT" -> "About AWAAZ (v1.0.0)" to "AWAAZ is a university student support & peer community platform providing mood check-ins, guided breathing, emergency SOS contacts, study material exchange, lost & found, and mutual aid coordination."
                "HELP" -> "Help & Feedback" to "Need assistance with your AWAAZ account or want to report a campus issue? Reach out to your university coordinator at PLACEHOLDER_SUPPORT_EMAIL or use the SOS tab for immediate contacts."
                "PRIVACY" -> "Privacy Policy" to "AWAAZ stores your profile, mood check-ins, and campus posts securely in Google Cloud Firestore. Your private contact details (email, phone, emergency contact) are isolated in a private owner-only record (/users/{uid}/private/info). You can export your data as JSON or permanently delete your account at any time from Profile & Settings.\n\nHosted URL: https://PLACEHOLDER_PRIVACY_POLICY_URL"
                else -> "Terms of Service" to "By using AWAAZ, you agree to treat fellow students respectfully, share accurate campus information, and follow our Community Guidelines. AWAAZ is a peer-support platform and does not provide clinical medical treatment.\n\nHosted URL: https://PLACEHOLDER_TERMS_OF_SERVICE_URL"
            }
            AlertDialog(
                onDismissRequest = { activeLegalDialog = null },
                containerColor = AwaazCreamBg,
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
                },
                text = {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = AwaazDeepChocolate
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { activeLegalDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                    ) {
                        Text("Close", color = AwaazIvorySurface)
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileOptionRowCard(
    icon: ImageVector,
    label: String,
    value: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = AwaazPeachSurface,
                border = BorderStroke(0.8.dp, AwaazSoftPeach)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AwaazTerracotta,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = AwaazMutedBrown
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazDeepChocolate
                )
            }
        }
    }
}

@Composable
private fun ProfileToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AwaazTerracotta,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazDeepChocolate,
                fontWeight = FontWeight.Medium
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun LegalActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = AwaazWarmSand
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AwaazEspresso,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
        }
    }
}

@Composable
private fun ProfileStatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AwaazTerracotta
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AwaazMutedBrown
        )
    }
}

@Composable
private fun ProfileActivityRow(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = AwaazTerracotta,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazMutedBrown
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditUnifiedProfileDialog(
    profile: UserProfile,
    privateInfo: UserPrivateInfo,
    googleEmail: String,
    onDismiss: () -> Unit,
    onSave: (UserProfile, UserPrivateInfo, String?) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var username by rememberSaveable { mutableStateOf(profile.username) }
    var bio by rememberSaveable { mutableStateOf(profile.bio) }
    var gender by rememberSaveable { mutableStateOf(profile.gender.ifBlank { "unspecified" }) }
    var department by rememberSaveable { mutableStateOf(profile.department) }
    var semester by rememberSaveable { mutableStateOf(profile.semester) }
    var rollNumber by rememberSaveable { mutableStateOf(profile.rollNumber) }
    var preferredLanguage by rememberSaveable { mutableStateOf(profile.preferredLanguage.ifBlank { "English" }) }
    var avatarColorHex by rememberSaveable { mutableLongStateOf(profile.avatarColorHex) }
    var pickedAvatarUri by rememberSaveable { mutableStateOf<String?>(null) }

    var phone by rememberSaveable { mutableStateOf(privateInfo.phone) }
    var emergencyName by rememberSaveable { mutableStateOf(privateInfo.emergencyContactName) }
    var emergencyPhone by rememberSaveable { mutableStateOf(privateInfo.emergencyContactPhone) }

    val interests = remember { mutableStateListOf<String>().apply { addAll(profile.interests) } }
    var newInterestDraft by rememberSaveable { mutableStateOf("") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUri = uri.toString()
        }
    }

    val departments = listOf(
        "Computer Science",
        "Electrical Engineering",
        "Business Administration",
        "Architecture & Design",
        "Bio-Medical Sciences",
        "Social Sciences"
    )
    val semesters = (1..8).map { "Semester $it" }
    val genders = listOf("female" to "Female", "male" to "Male", "unspecified" to "Unspecified")
    val languages = listOf("English", "Urdu")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Customize Student Profile",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AwaazUserAvatar(
                            name = name.ifBlank { "Student" },
                            photoUrl = pickedAvatarUri ?: profile.photoUrl,
                            colorHex = avatarColorHex,
                            size = 56.dp
                        )
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Photo")
                        }
                    }
                }

                // Avatar fallback color picker
                item {
                    Text(
                        text = "Avatar Fallback Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AVATAR_COLOR_PALETTE.forEach { colorHex ->
                            Surface(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clickable { avatarColorHex = colorHex },
                                shape = CircleShape,
                                color = Color(colorHex),
                                border = BorderStroke(
                                    width = if (avatarColorHex == colorHex) 2.5.dp else 1.dp,
                                    color = if (avatarColorHex == colorHex) AwaazDeepChocolate else Color.White
                                )
                            ) {}
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorText = null },
                        label = { Text("Display Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text(
                        text = "Gender (for Home Hero Banner)",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(genders) { (key, label) ->
                            AwaazCategoryChip(
                                label = label,
                                selected = gender.equals(key, ignoreCase = true),
                                onClick = { gender = key }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Department",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(departments) { dept ->
                            AwaazCategoryChip(
                                label = dept,
                                selected = department == dept,
                                onClick = { department = dept }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Semester",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(semesters) { sem ->
                            AwaazCategoryChip(
                                label = sem,
                                selected = semester == sem,
                                onClick = { semester = sem }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("University Roll Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = privateInfo.email.ifBlank { googleEmail },
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Google Email (Read-only)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number (Private)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = emergencyName,
                        onValueChange = { emergencyName = it },
                        label = { Text("Private Emergency Contact Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = emergencyPhone,
                        onValueChange = { emergencyPhone = it },
                        label = { Text("Private Emergency Contact Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text(
                        text = "Preferred Language",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(languages) { lang ->
                            AwaazCategoryChip(
                                label = lang,
                                selected = preferredLanguage == lang,
                                onClick = { preferredLanguage = lang }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Interests & Skills",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        interests.forEach { chip ->
                            Surface(
                                modifier = Modifier.clickable { interests.remove(chip) },
                                shape = RoundedCornerShape(50),
                                color = AwaazPeachSurface,
                                border = BorderStroke(0.8.dp, AwaazSoftPeach)
                            ) {
                                Text(
                                    text = "$chip ✕",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AwaazEspresso,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newInterestDraft,
                            onValueChange = { newInterestDraft = it },
                            label = { Text("Add interest/skill") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val clean = newInterestDraft.trim()
                                if (clean.isNotBlank() && !interests.contains(clean)) {
                                    interests.add(clean)
                                    newInterestDraft = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                        ) {
                            Text("Add", color = Color.White)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Student Bio") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorText != null) {
                    item {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazDangerRed
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorText = "Please enter your student name."
                    } else {
                        val updatedProf = profile.copy(
                            name = name.trim(),
                            username = username.trim(),
                            bio = bio.trim(),
                            gender = gender,
                            department = department,
                            semester = semester,
                            rollNumber = rollNumber.trim(),
                            preferredLanguage = preferredLanguage,
                            avatarColorHex = avatarColorHex,
                            interests = interests.toList()
                        )
                        val updatedPriv = privateInfo.copy(
                            email = privateInfo.email.ifBlank { googleEmail },
                            phone = phone.trim(),
                            emergencyContactName = emergencyName.trim(),
                            emergencyContactPhone = emergencyPhone.trim()
                        )
                        onSave(updatedProf, updatedPriv, pickedAvatarUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save Profile", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
