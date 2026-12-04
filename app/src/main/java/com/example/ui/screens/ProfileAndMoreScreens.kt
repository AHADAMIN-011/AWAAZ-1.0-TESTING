package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CURRENT_USER_ID
import com.example.data.CommunityPostEntity
import com.example.data.HelpRequestEntity
import com.example.data.LostFoundItemEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudyResourceEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.StudentAvatarBadge
import com.example.ui.components.awaazBounceClick
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.viewmodel.AwaazDestination

@Composable
fun MoreHubScreen(
    currentUser: StudentProfileEntity?,
    userPosts: List<CommunityPostEntity>,
    userLostFound: List<LostFoundItemEntity>,
    userHelpRequests: List<HelpRequestEntity>,
    userResources: List<StudyResourceEntity>,
    onUpdateProfile: (String, String, String, String, String, String, String?) -> Unit,
    onNavigate: (AwaazDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val profile = currentUser ?: StudentProfileEntity(
        id = CURRENT_USER_ID,
        name = "Student",
        department = "Computer Science",
        semester = "Semester 6",
        bio = "University student member on AWAAZ.",
        avatarColorHex = 0xFFAC4B28,
        email = "student@university.edu",
        rollNumber = "CS-2023-084"
    )

    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProfile(
                profile.name,
                profile.department,
                profile.semester,
                profile.bio,
                profile.email,
                profile.rollNumber,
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
            .testTag("more_hub_screen"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header with Edit Profile Button
        item {
            AwaazStaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Profile",
                        style = MaterialTheme.typography.displayMedium,
                        color = AwaazDeepChocolate
                    )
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
                }
            }
        }

        // Main Student Profile Hero Card
        item {
            AwaazStaggeredReveal(index = 1) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("more_open_profile_card"),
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
                                if (!profile.avatarUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profile.avatarUri,
                                        contentDescription = "Profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    StudentAvatarBadge(
                                        name = profile.name,
                                        colorHex = profile.avatarColorHex,
                                        size = 72.dp
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clickable {
                                            photoPickerLauncher.launch(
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

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AwaazDeepChocolate
                                )
                                Text(
                                    text = "${profile.department} • ${profile.semester}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AwaazTerracotta,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Roll No: ${profile.rollNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazMutedBrown
                                )
                            }
                        }

                        if (profile.bio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AwaazDeepChocolate
                            )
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
                            ProfileStatColumn("Shared Notes", userResources.size.toString())
                        }
                    }
                }
            }
        }

        // Student Profile Options Section (Replacing the old 3 buttons)
        item {
            AwaazStaggeredReveal(index = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Profile Details & Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )

                    ProfileOptionRowCard(
                        icon = Icons.Outlined.Person,
                        label = "Full Name & Bio",
                        value = profile.name,
                        onClick = { showEditDialog = true }
                    )

                    ProfileOptionRowCard(
                        icon = Icons.Outlined.School,
                        label = "Department & Semester",
                        value = "${profile.department} • ${profile.semester}",
                        onClick = { showEditDialog = true }
                    )

                    ProfileOptionRowCard(
                        icon = Icons.Outlined.Badge,
                        label = "University Roll Number",
                        value = profile.rollNumber,
                        onClick = { showEditDialog = true }
                    )

                    ProfileOptionRowCard(
                        icon = Icons.Outlined.Email,
                        label = "University Email",
                        value = profile.email,
                        onClick = { showEditDialog = true }
                    )

                    ProfileOptionRowCard(
                        icon = Icons.Outlined.PhotoCamera,
                        label = "Profile Photo",
                        value = if (profile.avatarUri.isNullOrBlank()) "Tap to upload a custom photo" else "Tap to change profile photo",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        // Student Activity Tabs
        item {
            AwaazStaggeredReveal(index = 3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "My Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
        }

        // Activity Tab Content
        when (selectedTab) {
            0 -> {
                if (userPosts.isEmpty()) {
                    item {
                        Text(
                            text = "No community posts published yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userPosts, key = { it.id }) { post ->
                        ProfileActivityRow(
                            badge = post.category,
                            title = post.title,
                            subtitle = "${post.likesCount} likes • ${formatRelativeTime(post.createdAt)}",
                            onClick = { onNavigate(AwaazDestination.COMMUNITY) }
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
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userLostFound, key = { it.id }) { item ->
                        ProfileActivityRow(
                            badge = "${item.type} • ${if (item.isResolved) "Resolved" else "Active"}",
                            title = item.title,
                            subtitle = "${item.location} • ${item.dateString}",
                            onClick = { onNavigate(AwaazDestination.LOST_FOUND) }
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
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userHelpRequests, key = { it.id }) { req ->
                        ProfileActivityRow(
                            badge = "${req.category} • ${req.status}",
                            title = req.title,
                            subtitle = "${req.offersCount} peer assistance offers",
                            onClick = { onNavigate(AwaazDestination.HELP) }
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
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userResources, key = { it.id }) { res ->
                        ProfileActivityRow(
                            badge = "${res.category} • ${res.semester}",
                            title = res.title,
                            subtitle = "${res.subject} • ${res.fileName}",
                            onClick = { onNavigate(AwaazDestination.STUDY_MATERIALS) }
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditStudentProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, dept, sem, bio, email, roll, avatarUri ->
                onUpdateProfile(name, dept, sem, bio, email, roll, avatarUri)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileOptionRowCard(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .awaazBounceClick(onClick = onClick),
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
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit $label",
                tint = AwaazTerracotta,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun StudentProfileScreen(
    inspectedProfile: StudentProfileEntity,
    isCurrentUser: Boolean,
    userPosts: List<CommunityPostEntity>,
    userLostFound: List<LostFoundItemEntity>,
    userHelpRequests: List<HelpRequestEntity>,
    userResources: List<StudyResourceEntity>,
    onUpdateProfile: (String, String, String, String, String, String, String?) -> Unit,
    onNavigateToSection: (AwaazDestination) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }

    val tabs = listOf(
        "Posts (${userPosts.size})",
        "Lost & Found (${userLostFound.size})",
        "Help (${userHelpRequests.size})",
        "Resources (${userResources.size})"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("student_profile_screen"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AwaazDeepChocolate
                        )
                    }
                    Text(
                        text = if (isCurrentUser) "My Student Profile" else "Student Profile",
                        style = MaterialTheme.typography.headlineMedium,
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
                }
            }
        }

        // Student Profile Header Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                        if (!inspectedProfile.avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = inspectedProfile.avatarUri,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            StudentAvatarBadge(
                                name = inspectedProfile.name,
                                colorHex = inspectedProfile.avatarColorHex,
                                size = 72.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = inspectedProfile.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = AwaazDeepChocolate
                            )
                            Text(
                                text = "${inspectedProfile.department} • ${inspectedProfile.semester}",
                                style = MaterialTheme.typography.titleSmall,
                                color = AwaazTerracotta,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Roll No: ${inspectedProfile.rollNumber} • ${inspectedProfile.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AwaazMutedBrown
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = inspectedProfile.bio,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AwaazDeepChocolate
                    )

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
                        ProfileStatColumn("Shared Notes", userResources.size.toString())
                    }
                }
            }
        }

        // Activity Tabs
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.indices.toList()) { idx ->
                    AwaazCategoryChip(
                        label = tabs[idx],
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx }
                    )
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                if (userPosts.isEmpty()) {
                    item {
                        Text(
                            text = "No community posts published yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazMutedBrown,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userPosts, key = { it.id }) { post ->
                        ProfileActivityRow(
                            badge = post.category,
                            title = post.title,
                            subtitle = "${post.likesCount} likes • ${formatRelativeTime(post.createdAt)}",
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
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    items(userLostFound, key = { it.id }) { item ->
                        ProfileActivityRow(
                            badge = "${item.type} • ${if (item.isResolved) "Resolved" else "Active"}",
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
                            modifier = Modifier.padding(12.dp)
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
                            modifier = Modifier.padding(12.dp)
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
    }

    if (showEditDialog) {
        EditStudentProfileDialog(
            profile = inspectedProfile,
            onDismiss = { showEditDialog = false },
            onSave = { name, dept, sem, bio, email, roll, avatarUri ->
                onUpdateProfile(name, dept, sem, bio, email, roll, avatarUri)
                showEditDialog = false
            }
        )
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

@Composable
private fun EditStudentProfileDialog(
    profile: StudentProfileEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String?) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var department by rememberSaveable { mutableStateOf(profile.department) }
    var semester by rememberSaveable { mutableStateOf(profile.semester) }
    var bio by rememberSaveable { mutableStateOf(profile.bio) }
    var email by rememberSaveable { mutableStateOf(profile.email) }
    var rollNumber by rememberSaveable { mutableStateOf(profile.rollNumber) }
    var avatarUri by rememberSaveable { mutableStateOf(profile.avatarUri) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            avatarUri = uri.toString()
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Edit Student Profile",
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
                        if (!avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = avatarUri,
                                contentDescription = "Selected photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            StudentAvatarBadge(
                                name = name.ifBlank { "Student" },
                                colorHex = profile.avatarColorHex,
                                size = 54.dp
                            )
                        }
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

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorText = null },
                        label = { Text("Student Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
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
                        label = { Text("Roll Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("University Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                        onSave(name, department, semester, bio, email, rollNumber, avatarUri)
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
