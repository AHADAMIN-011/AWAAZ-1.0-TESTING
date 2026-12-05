package com.example.ui.screens

import android.media.MediaPlayer
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AwaazAssetConstants
import com.example.data.AwaazSuccessStory
import com.example.data.CampusFoodShop
import com.example.data.LocalFoodOrder
import com.example.data.OnlineCommunityUser
import com.example.data.UserProfile
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazSupportHeroBanner
import com.example.ui.components.AwaazTopBrandBar
import com.example.ui.components.awaazBounceClick
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.OutfitFamily
import com.example.viewmodel.AwaazDestination
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    currentUser: UserProfile?,
    onlineUsers: List<OnlineCommunityUser>,
    foodShops: List<CampusFoodShop>,
    userOrders: List<LocalFoodOrder>,
    stories: List<AwaazSuccessStory>,
    hasPlayedWelcomeSound: () -> Boolean,
    markWelcomeSoundPlayed: () -> Unit,
    onSelectMood: (String) -> Unit,
    onPlaceFoodOrder: (shop: CampusFoodShop, items: List<String>, notes: String) -> Unit,
    onShareStory: (title: String, storyText: String, role: String) -> Unit,
    onReportStory: (story: AwaazSuccessStory, reason: String) -> Unit,
    onNavigate: (AwaazDestination) -> Unit,
    onTalkNowSosClick: () -> Unit,
    onOpenOwnProfile: () -> Unit,
    onOpenStudentProfile: (String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 8. WELCOME SOUND: Play once on first-ever launch using SharedPreferences flag, gentle volume, silent error handling
    DisposableEffect(Unit) {
        var player: MediaPlayer? = null
        try {
            if (!hasPlayedWelcomeSound()) {
                markWelcomeSoundPlayed()
                player = MediaPlayer.create(context, AwaazAssetConstants.WELCOME_CALM_SOUND_RES)
                player?.apply {
                    setVolume(0.25f, 0.25f)
                    setOnCompletionListener { mp ->
                        try {
                            mp.release()
                        } catch (_: Exception) {
                        }
                    }
                    start()
                }
            }
        } catch (_: Exception) {
            // Silently ignore any audio initialization/playback error
        }
        onDispose {
            try {
                player?.release()
            } catch (_: Exception) {
            }
        }
    }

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
                onFeedback("1-minute calm breathing completed.")
            }
        }
    }

    val displayUserName = currentUser?.name.orEmpty()
    val voiceEnabled = currentUser?.voiceEnabled ?: true

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1 & 2. Top AWAAZ Brand Bar with Hand Support Logo, Verified Badge, First-Name Greeting, Local Time Greeting & Unified Avatar
        item {
            AwaazStaggeredReveal(index = 0) {
                AwaazTopBrandBar(
                    onProfileClick = onOpenOwnProfile,
                    userName = displayUserName,
                    avatarUri = currentUser?.photoUrl,
                    avatarColorHex = currentUser?.avatarColorHex ?: 0xFFAC4B28
                )
            }
        }

        // 3. Main Hero Banner ("You are not alone" / "Talk Now" -> SOS screen, gender-based portrait)
        item {
            AwaazStaggeredReveal(index = 1) {
                AwaazSupportHeroBanner(
                    userGender = currentUser?.gender,
                    onTalkNowClick = onTalkNowSosClick
                )
            }
        }

        // 4 & 5. Live Community Bar directly under the hero banner (Category chips removed)
        item {
            AwaazStaggeredReveal(index = 2) {
                AwaazLiveCommunityBar(
                    onlineUsers = onlineUsers,
                    onUserClick = { uid ->
                        if (uid.isNotBlank()) {
                            onOpenStudentProfile(uid)
                        } else {
                            onNavigate(AwaazDestination.COMMUNITY)
                        }
                    }
                )
            }
        }

        // 6. Two Cards Side by Side:
        //    (a) "How is your mood today?" mood check-in saved to Firestore
        //    (b) "1-min Calm Breathing" guided exercise with timer & animation
        item {
            AwaazStaggeredReveal(index = 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AwaazMoodCheckInCard(
                        selectedMood = currentUser?.lastMood?.ifBlank { null },
                        onSelectMood = onSelectMood,
                        modifier = Modifier.weight(1f)
                    )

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
                        !isBreathingActive -> "Guided exercise • Calm..."
                        (breathingSecondsElapsed % 12) < 4 -> "Inhale gently (${60 - breathingSecondsElapsed}s)"
                        (breathingSecondsElapsed % 12) < 8 -> "Hold softly (${60 - breathingSecondsElapsed}s)"
                        else -> "Exhale slowly (${60 - breathingSecondsElapsed}s)"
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
                                    text = "1-min Calm Breathing",
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.5.sp,
                                    lineHeight = 20.sp,
                                    color = AwaazDeepChocolate,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = breathingPhaseCue,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp
                                    ),
                                    color = if (isBreathingActive) AwaazOnlineGreen else AwaazMutedBrown,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(62.dp)) {
                                    val stroke = 5.5.dp.toPx()
                                    val arcSize = Size(size.width - stroke, size.height - stroke)
                                    val topLeft = Offset(stroke / 2f, stroke / 2f)

                                    drawArc(
                                        color = Color(0xFFE3D3C3),
                                        startAngle = 140f,
                                        sweepAngle = 260f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )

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
                                        fontSize = 13.5.sp,
                                        color = AwaazDeepChocolate
                                    )
                                    Text(
                                        text = if (isBreathingActive) "Stop" else "Start",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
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

        // 7. Food Hub Section (Campus food shops with menus, order requests, Call & "Open in Google Maps")
        item {
            AwaazStaggeredReveal(index = 4) {
                AwaazFoodHubSection(
                    shops = foodShops,
                    recentOrdersCount = userOrders.size,
                    onPlaceOrderRequest = onPlaceFoodOrder,
                    onFeedback = onFeedback
                )
            }
        }

        // 8. Campus Hub Section (4 cards: Study Notes, Lost & Found, Fundraising, Help)
        item {
            AwaazStaggeredReveal(index = 5) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Campus Hub",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = AwaazDeepChocolate
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.MenuBook,
                            title = "Study Notes",
                            subtitle = "Share materials",
                            onClick = { onNavigate(AwaazDestination.STUDY_MATERIALS) },
                            testTag = "home_study_notes_card",
                            modifier = Modifier.weight(1f)
                        )
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.Inventory2,
                            title = "Lost & Found",
                            subtitle = "Report items",
                            onClick = { onNavigate(AwaazDestination.LOST_FOUND) },
                            testTag = "hero_report_problem_card",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = "Fundraising",
                            subtitle = "Mutual aid board",
                            onClick = { onNavigate(AwaazDestination.FUNDRAISING) },
                            testTag = "home_fundraising_card",
                            modifier = Modifier.weight(1f)
                        )
                        CampusFeatureMiniCard(
                            icon = Icons.Outlined.Handshake,
                            title = "Peer Help",
                            subtitle = "Request or offer",
                            onClick = { onNavigate(AwaazDestination.HELP) },
                            testTag = "home_peer_help_card",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 9. Stories Section (at the very end of the Home page)
        item {
            AwaazStaggeredReveal(index = 6) {
                AwaazStoriesSection(
                    stories = stories,
                    currentUserDepartmentRole = "${currentUser?.department ?: "University"} • ${currentUser?.semester ?: "Student"}",
                    voiceEnabled = voiceEnabled,
                    onShareStory = onShareStory,
                    onReportStory = onReportStory,
                    onFeedback = onFeedback
                )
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AwaazDeepChocolate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp
                    ),
                    color = AwaazMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
