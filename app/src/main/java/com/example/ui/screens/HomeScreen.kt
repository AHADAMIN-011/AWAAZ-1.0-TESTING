package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnouncementEntity
import com.example.data.CommunityPostEntity
import com.example.data.FundraisingCampaignEntity
import com.example.data.HelpRequestEntity
import com.example.data.LostFoundItemEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudyResourceEntity
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazHeroSloganSection
import com.example.ui.components.AwaazLeafCardShape
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazStatusBadge
import com.example.ui.components.AwaazTopBrandBar
import com.example.ui.components.CommunityStoryBannerArtwork
import com.example.ui.components.GetHelpCardBackgroundArtwork
import com.example.ui.components.GetHelpHeroIllustration
import com.example.ui.components.HelpSomeoneCardBackgroundArtwork
import com.example.ui.components.ReportProblemBubbleIcon
import com.example.ui.components.ReportProblemCardBackgroundArtwork
import com.example.ui.components.awaazBounceClick
import com.example.ui.theme.AwaazBorderBrown
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmCocoa
import com.example.ui.theme.AwaazWarmSand
import com.example.ui.theme.OutfitFamily
import com.example.viewmodel.AwaazDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    currentUser: StudentProfileEntity?,
    posts: List<CommunityPostEntity>,
    helpRequests: List<HelpRequestEntity>,
    campaigns: List<FundraisingCampaignEntity>,
    studyResources: List<StudyResourceEntity>,
    lostFoundItems: List<LostFoundItemEntity>,
    announcements: List<AnnouncementEntity>,
    onNavigate: (AwaazDestination) -> Unit,
    onGetHelpNowClick: () -> Unit,
    onReportProblemClick: () -> Unit,
    onOpenPostFromHome: (Long) -> Unit,
    onOpenOwnProfile: () -> Unit,
    onMarkAnnouncementRead: (AnnouncementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var homeSearchQuery by rememberSaveable { mutableStateOf("") }
    var showNotificationsSheet by rememberSaveable { mutableStateOf(false) }

    val unreadAnnouncements = announcements.count { !it.isRead }
    val userInitials = (currentUser?.name ?: "Student")
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "ST" }

    val featuredCampaign = campaigns.firstOrNull()
    val motivationalQuote = rememberSaveable {
        AWAAZ_MOTIVATIONAL_QUOTES.random()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Top AWAAZ Brand Bar
        item {
            AwaazStaggeredReveal(index = 0) {
                AwaazTopBrandBar(
                    unreadCount = unreadAnnouncements,
                    onNotificationClick = { showNotificationsSheet = true },
                    onProfileClick = onOpenOwnProfile,
                    userInitials = userInitials
                )
            }
        }

        // 2. Expressive Two-Tone Hero Slogan & Search Bar
        item {
            AwaazStaggeredReveal(index = 1) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AwaazHeroSloganSection()
                    Spacer(modifier = Modifier.height(14.dp))
                    AwaazPillSearchBar(
                        query = homeSearchQuery,
                        onQueryChange = { homeSearchQuery = it },
                        placeholder = "Search for resources, events...",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        testTag = "home_search_input"
                    )
                }
            }
        }

        // 3. Live Search Results OR Signature Reference Image Layout
        if (homeSearchQuery.isNotBlank()) {
            val q = homeSearchQuery.trim().lowercase()
            val matchedPosts = posts.filter {
                it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
            }
            val matchedResources = studyResources.filter {
                it.title.lowercase().contains(q) || it.subject.lowercase().contains(q)
            }
            val matchedHelp = helpRequests.filter {
                it.title.lowercase().contains(q) || it.situation.lowercase().contains(q)
            }
            val matchedLostFound = lostFoundItems.filter {
                it.title.lowercase().contains(q) || it.location.lowercase().contains(q)
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchedPosts.isEmpty() && matchedResources.isEmpty() && matchedHelp.isEmpty() && matchedLostFound.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = AwaazWarmSand
                        ) {
                            Text(
                                text = "No matching items found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AwaazMutedBrown,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    matchedPosts.take(3).forEach { post ->
                        CompactSearchResultRow(
                            badge = "Community",
                            title = post.title,
                            subtitle = post.category,
                            onClick = { onOpenPostFromHome(post.id) }
                        )
                    }
                    matchedResources.take(3).forEach { res ->
                        CompactSearchResultRow(
                            badge = "Study Note",
                            title = res.title,
                            subtitle = res.subject,
                            onClick = { onNavigate(AwaazDestination.STUDY_MATERIALS) }
                        )
                    }
                    matchedHelp.take(3).forEach { req ->
                        CompactSearchResultRow(
                            badge = "Help",
                            title = req.title,
                            subtitle = req.status,
                            onClick = { onNavigate(AwaazDestination.HELP) }
                        )
                    }
                    matchedLostFound.take(3).forEach { item ->
                        CompactSearchResultRow(
                            badge = item.type,
                            title = item.title,
                            subtitle = item.location,
                            onClick = { onNavigate(AwaazDestination.LOST_FOUND) }
                        )
                    }
                }
            }
        } else {
            // Signature Asymmetric Hero Grid from Reference Image with Spring Bounce & Staggered Reveal
            item {
                AwaazStaggeredReveal(index = 2) {
                    Column {
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Tall Card: "Get Help" with Layered Background Artwork
                            Surface(
                                modifier = Modifier
                                    .weight(1.12f)
                                    .awaazBounceClick(onClick = onGetHelpNowClick)
                                    .testTag("hero_get_help_card"),
                                shape = RoundedCornerShape(22.dp),
                                color = AwaazIvorySurface,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.9.dp, AwaazSubtleBorder)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    GetHelpCardBackgroundArtwork(
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Get Help",
                                            fontFamily = OutfitFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = AwaazDeepChocolate,
                                            modifier = Modifier.align(Alignment.Start)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        GetHelpHeroIllustration(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(112.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = onGetHelpNowClick,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AwaazTerracotta,
                                                contentColor = AwaazIvorySurface
                                            ),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("get_help_now_button")
                                        ) {
                                            Text(
                                                text = "Get Help Now",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AwaazIvorySurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Confidential support for well-being, academics, and life.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AwaazDeepChocolate,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }

                            // Right Stacked Asymmetric Leaf Cards: "Report a Problem" & "Help Someone"
                            Column(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp)
                                        .clip(AwaazLeafCardShape)
                                        .awaazBounceClick(onClick = onReportProblemClick)
                                        .testTag("hero_report_problem_card"),
                                    shape = AwaazLeafCardShape,
                                    color = AwaazSoftPeach,
                                    shadowElevation = 2.dp
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        ReportProblemCardBackgroundArtwork(
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp)
                                        ) {
                                            ReportProblemBubbleIcon(
                                                tint = AwaazDeepChocolate,
                                                modifier = Modifier.align(Alignment.TopEnd)
                                            )
                                            Text(
                                                text = "Report a\nProblem",
                                                fontFamily = OutfitFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                lineHeight = 21.sp,
                                                color = AwaazDeepChocolate,
                                                modifier = Modifier.align(Alignment.BottomStart)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(112.dp)
                                        .clip(AwaazLeafCardShape)
                                        .awaazBounceClick { onNavigate(AwaazDestination.HELP) }
                                        .testTag("hero_help_someone_card"),
                                    shape = AwaazLeafCardShape,
                                    color = AwaazWarmCocoa,
                                    shadowElevation = 2.dp
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        HelpSomeoneCardBackgroundArtwork(
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.VolunteerActivism,
                                                contentDescription = "Help Someone",
                                                tint = AwaazIvorySurface,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .align(Alignment.TopEnd)
                                            )
                                            Text(
                                                text = "Help\nSomeone",
                                                fontFamily = OutfitFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                lineHeight = 21.sp,
                                                color = AwaazIvorySurface,
                                                modifier = Modifier.align(Alignment.BottomStart)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Double-Framed Motivational Banner with Random Quote on App Open & View Request
            item {
                AwaazStaggeredReveal(index = 3) {
                    Column {
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .awaazBounceClick {
                                    onNavigate(AwaazDestination.HELP)
                                }
                                .testTag("featured_community_story_card"),
                            shape = RoundedCornerShape(22.dp),
                            color = AwaazIvorySurface,
                            border = BorderStroke(1.3.dp, AwaazBorderBrown),
                            shadowElevation = 2.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(7.dp)
                                    .height(182.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                CommunityStoryBannerArtwork(modifier = Modifier.fillMaxSize())

                                // Top-left Quote of the Day tag
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp),
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x38FFF6EB),
                                    border = BorderStroke(0.8.dp, Color(0x55FFF6EB))
                                ) {
                                    Text(
                                        text = "QUOTE OF THE DAY",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.9.sp
                                        ),
                                        color = Color(0xFFFFF6EB),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                // Centered Motivational Quote
                                Text(
                                    text = "“$motivationalQuote”",
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    lineHeight = 23.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp)
                                )

                                // Bottom-left View request button
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp),
                                    shape = RoundedCornerShape(50),
                                    color = AwaazTerracotta
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "View request",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (featuredCampaign != null) {
                item {
                    AwaazStaggeredReveal(index = 4) {
                        Column {
                            Spacer(modifier = Modifier.height(18.dp))
                            SectionHeaderRow(
                                title = "Active Campaign",
                                actionLabel = "See all",
                                onActionClick = { onNavigate(AwaazDestination.FUNDRAISING) }
                            )
                            val progress = (featuredCampaign.raisedAmount / featuredCampaign.goalAmount)
                                .toFloat()
                                .coerceIn(0f, 1f)

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .clickable { onNavigate(AwaazDestination.FUNDRAISING) },
                                shape = RoundedCornerShape(16.dp),
                                color = AwaazIvorySurface,
                                border = BorderStroke(1.dp, AwaazSubtleBorder)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = featuredCampaign.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AwaazDeepChocolate
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = AwaazTerracotta,
                                        trackColor = AwaazWarmSand,
                                        strokeCap = StrokeCap.Round
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "PKR ${featuredCampaign.raisedAmount.toInt()} / ${featuredCampaign.goalAmount.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AwaazDeepChocolate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (helpRequests.isNotEmpty()) {
                item {
                    AwaazStaggeredReveal(index = 5) {
                        Column {
                            Spacer(modifier = Modifier.height(18.dp))
                            SectionHeaderRow(
                                title = "Recent Help Requests",
                                actionLabel = "See all",
                                onActionClick = { onNavigate(AwaazDestination.HELP) }
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                helpRequests.take(2).forEach { req ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onNavigate(AwaazDestination.HELP) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = AwaazIvorySurface,
                                        border = BorderStroke(1.dp, AwaazSubtleBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = req.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AwaazDeepChocolate,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            AwaazStatusBadge(status = req.status)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (studyResources.isNotEmpty()) {
                item {
                    AwaazStaggeredReveal(index = 6) {
                        Column {
                            Spacer(modifier = Modifier.height(18.dp))
                            SectionHeaderRow(
                                title = "Shared Study Notes",
                                actionLabel = "Open",
                                onActionClick = { onNavigate(AwaazDestination.STUDY_MATERIALS) }
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                studyResources.take(2).forEach { resource ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onNavigate(AwaazDestination.STUDY_MATERIALS) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = AwaazIvorySurface,
                                        border = BorderStroke(1.dp, AwaazSubtleBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = AwaazTerracotta,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = resource.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AwaazDeepChocolate,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = AwaazCreamBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AwaazDeepChocolate
                )
                if (announcements.isEmpty()) {
                    AwaazEmptyState(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "No notifications right now",
                        subtitle = "Campus alerts and updates will appear here."
                    )
                } else {
                    announcements.forEach { announcement ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMarkAnnouncementRead(announcement) },
                            shape = RoundedCornerShape(14.dp),
                            color = AwaazIvorySurface,
                            border = BorderStroke(1.dp, AwaazSubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = announcement.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AwaazDeepChocolate
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = announcement.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazMutedBrown
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AwaazDeepChocolate
        )
        TextButton(onClick = onActionClick) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = AwaazTerracotta
            )
        }
    }
}

@Composable
private fun CompactSearchResultRow(
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badge.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazTerracotta,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazDeepChocolate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazMutedBrown
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open",
                tint = AwaazTerracotta,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private val AWAAZ_MOTIVATIONAL_QUOTES = listOf(
    "No one has ever become poor by giving a helping hand to another.",
    "Small acts of kindness on campus can change someone's entire semester.",
    "Alone we can do so little; together our community can achieve so much.",
    "Your voice matters—every shared note and kind gesture lifts us all.",
    "Rise by lifting others: strength grows when a community stands together.",
    "Even the smallest step forward today builds tomorrow's breakthrough.",
    "In a world where you can be anything, be the reason a fellow student keeps going.",
    "Success shines brighter when shared with the community that helped you grow.",
    "Courage doesn't always roar—sometimes it is asking for help when you need it.",
    "Every challenge you overcome becomes a light for someone walking behind you.",
    "Empathy is the strongest bridge between two minds on campus.",
    "We rise highest when we reach back to help someone else climb."
)

