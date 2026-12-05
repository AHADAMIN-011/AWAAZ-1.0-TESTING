package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AnnouncementEntity
import com.example.data.CommunityPostEntity
import com.example.data.FundraisingCampaignEntity
import com.example.data.HelpRequestEntity
import com.example.data.LostFoundItemEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudyResourceEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazSupportHeroBanner
import com.example.ui.components.AwaazTopBrandBar
import com.example.ui.components.awaazBounceClick
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazLiveRed
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.OutfitFamily
import com.example.viewmodel.AwaazDestination
import kotlinx.coroutines.delay

private data class SupportTopicPill(
    val label: String,
    val icon: ImageVector,
    val subtitle: String
)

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
    var showNotificationsSheet by rememberSaveable { mutableStateOf(false) }
    var selectedTopic by rememberSaveable { mutableStateOf("Anxiety") }

    // Interactive 1-minute (60s) Guided Breathing state
    var isBreathingActive by rememberSaveable { mutableStateOf(false) }
    var breathingSecondsElapsed by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(isBreathingActive) {
        while (isBreathingActive) {
            delay(1000L)
            if (breathingSecondsElapsed < 60) {
                breathingSecondsElapsed += 1
            } else {
                isBreathingActive = false
                breathingSecondsElapsed = 0
            }
        }
    }

    val motivationalQuote = rememberSaveable {
        AWAAZ_MOTIVATIONAL_QUOTES.random()
    }

    val unreadAnnouncements = announcements.count { !it.isRead }
    val userInitials = (currentUser?.name ?: "Student")
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "ST" }

    val topics = listOf(
        SupportTopicPill("Anxiety", Icons.Outlined.Eco, "Now: Peer Support • Anxiety Care"),
        SupportTopicPill("Stress", Icons.Outlined.Cloud, "Now: Peer Support • Exam Stress"),
        SupportTopicPill("Studies", Icons.Outlined.MenuBook, "Now: Academic & Study Help"),
        SupportTopicPill("Family", Icons.Outlined.Home, "Now: Life & Accommodation")
    )
    val activeTopicObj = topics.firstOrNull { it.label == selectedTopic } ?: topics.first()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top AWAAZ Brand Bar with Speaker Emblem, Verified Seal, Greeting & Avatar
        item {
            AwaazStaggeredReveal(index = 0) {
                AwaazTopBrandBar(
                    unreadCount = unreadAnnouncements,
                    onNotificationClick = { showNotificationsSheet = true },
                    onProfileClick = onOpenOwnProfile,
                    userInitials = userInitials,
                    userName = currentUser?.name ?: "Student",
                    avatarUri = currentUser?.avatarUri
                )
            }
        }

        // 2. Deep Mahogany Hero Support Banner ("You are not alone" / "Talk Now")
        item {
            AwaazStaggeredReveal(index = 1) {
                AwaazSupportHeroBanner(
                    onTalkNowClick = onGetHelpNowClick
                )
            }
        }

        // 3. Topic Filter Pills Row (Anxiety, Stress, Studies, Family) matching Reference Image
        item {
            AwaazStaggeredReveal(index = 2) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(topics, key = { it.label }) { topic ->
                        AwaazCategoryChip(
                            label = topic.label,
                            selected = selectedTopic == topic.label,
                            leadingIcon = topic.icon,
                            onClick = { selectedTopic = topic.label }
                        )
                    }
                }
            }
        }

        // 4. Two Side-by-Side Interactive Cards: Support Room & 1-min Guided Breathing
        item {
            AwaazStaggeredReveal(index = 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left Card: Peer Support / Voice Room Card
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(186.dp)
                            .awaazBounceClick { onNavigate(AwaazDestination.HELP) }
                            .testTag("hero_help_someone_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(AwaazLiveRed)
                                    )
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 11.sp
                                        ),
                                        color = AwaazLiveRed
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Support Hub",
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = AwaazDeepChocolate
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                AnimatedContent(
                                    targetState = activeTopicObj.subtitle,
                                    transitionSpec = {
                                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                                    },
                                    label = "topic_subtitle"
                                ) { subtitleText ->
                                    Text(
                                        text = subtitleText,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp
                                        ),
                                        color = AwaazMutedBrown,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Deep Espresso "Join Now >" Pill Button
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .awaazBounceClick { onNavigate(AwaazDestination.HELP) },
                                shape = RoundedCornerShape(50),
                                color = AwaazEspresso
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Join Now",
                                        fontFamily = OutfitFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Right Card: Working Interactive 1-min Breathing Guided Exercise
                    val breathingProgress = if (isBreathingActive) {
                        (breathingSecondsElapsed / 60f).coerceIn(0.05f, 1f)
                    } else {
                        0.60f
                    }
                    val animatedProgress by animateFloatAsState(
                        targetValue = breathingProgress,
                        animationSpec = tween(450, easing = FastOutSlowInEasing),
                        label = "breathing_arc_progress"
                    )
                    val breathingPhaseCue = when {
                        !isBreathingActive -> "Guided exercise • Calm down"
                        (breathingSecondsElapsed % 12) < 4 -> "Inhale gently through nose..."
                        (breathingSecondsElapsed % 12) < 8 -> "Hold your breath softly..."
                        else -> "Exhale slowly & release..."
                    }
                    val displayPercent = if (isBreathingActive) {
                        "${((breathingSecondsElapsed / 60f) * 100).toInt()}%"
                    } else {
                        "60%"
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(186.dp)
                            .awaazBounceClick {
                                if (isBreathingActive) {
                                    isBreathingActive = false
                                } else {
                                    breathingSecondsElapsed = 0
                                    isBreathingActive = true
                                }
                            }
                            .testTag("breathing_exercise_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Icon(
                                    imageVector = Icons.Outlined.Air,
                                    contentDescription = "Breathing Exercise",
                                    tint = AwaazDeepChocolate,
                                    modifier = Modifier.size(22.dp)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "1-min Breathing",
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = AwaazDeepChocolate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = breathingPhaseCue,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = if (isBreathingActive) AwaazOnlineGreen else AwaazMutedBrown,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Interactive Circular Arc Gauge ("60% / Start") matching Reference Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(68.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(64.dp)) {
                                    val stroke = 5.5.dp.toPx()
                                    val arcSize = Size(size.width - stroke, size.height - stroke)
                                    val topLeft = Offset(stroke / 2f, stroke / 2f)

                                    // Warm tan track arc
                                    drawArc(
                                        color = Color(0xFFE3D3C3),
                                        startAngle = 140f,
                                        sweepAngle = 260f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )

                                    // Deep espresso progress arc
                                    drawArc(
                                        color = AwaazEspresso,
                                        startAngle = 140f,
                                        sweepAngle = 260f * animatedProgress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    Text(
                                        text = displayPercent,
                                        fontFamily = OutfitFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = AwaazDeepChocolate
                                    )
                                    Text(
                                        text = if (isBreathingActive) "Stop" else "Start",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = AwaazMutedBrown
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Campus Features Quick Access Row (Lost & Found, Study Notes, Fundraising)
        item {
            AwaazStaggeredReveal(index = 4) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Campus Hub",
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = AwaazDeepChocolate
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AwaazOnlineGreen)
                            )
                            Text(
                                text = "Offline local storage active",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = AwaazOnlineGreen
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.Inventory2,
                            title = "Lost & Found",
                            subtitle = "Report items",
                            onClick = onReportProblemClick,
                            testTag = "hero_report_problem_card",
                            modifier = Modifier.weight(1f)
                        )
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.MenuBook,
                            title = "Study Notes",
                            subtitle = "Share materials",
                            onClick = { onNavigate(AwaazDestination.STUDY_MATERIALS) },
                            testTag = "home_study_notes_card",
                            modifier = Modifier.weight(1f)
                        )
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = "Fundraising",
                            subtitle = "Support peers",
                            onClick = { onNavigate(AwaazDestination.FUNDRAISING) },
                            testTag = "home_fundraising_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 6. "Stories" & Quote of the Day Section matching the bottom card in the Reference Image
        item {
            AwaazStaggeredReveal(index = 5) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Stories",
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = AwaazDeepChocolate
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .awaazBounceClick { onNavigate(AwaazDestination.COMMUNITY) }
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = AwaazDeepChocolate
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "See all stories",
                                tint = AwaazDeepChocolate,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Horizontal Story / Quote of the Day Card matching the exact bottom card in Reference Image
                    val latestUserPost = posts.firstOrNull()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .awaazBounceClick {
                                if (latestUserPost != null) {
                                    onOpenPostFromHome(latestUserPost.id)
                                } else {
                                    onNavigate(AwaazDestination.COMMUNITY)
                                }
                            }
                            .testTag("featured_community_story_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.awaaz_story_thumb),
                                contentDescription = "Story thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(102.dp)
                                    .height(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = latestUserPost?.category ?: "Quote of the Day",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = AwaazMutedBrown
                                )
                                Text(
                                    text = latestUserPost?.title ?: "“$motivationalQuote”",
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 20.sp,
                                    color = AwaazDeepChocolate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (latestUserPost != null) {
                                        "By ${latestUserPost.authorName} • Tap to read"
                                    } else {
                                        "Daily reflection • Tap to share in Community"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp
                                    ),
                                    color = AwaazMutedBrown,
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
private fun CampusFeatureMiniCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .awaazBounceClick(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(10.dp),
                color = AwaazPeachSurface,
                border = BorderStroke(0.8.dp, AwaazSoftPeach)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = AwaazEspresso,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = AwaazDeepChocolate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp
                ),
                color = AwaazMutedBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
