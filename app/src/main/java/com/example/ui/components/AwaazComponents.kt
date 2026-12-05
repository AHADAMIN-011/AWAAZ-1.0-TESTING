package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AwaazBorderBrown
import com.example.ui.theme.AwaazBrandBrown
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazEspressoMid
import com.example.ui.theme.AwaazInputFill
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMahoganyBadge
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazSuccessBg
import com.example.ui.theme.AwaazSuccessGreen
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazTerracottaDark
import com.example.ui.theme.AwaazTerracottaLight
import com.example.ui.theme.AwaazVerifiedBlue
import com.example.ui.theme.AwaazWarmSand
import com.example.ui.theme.AwaazWarningAmber
import com.example.ui.theme.AwaazWarningBg
import com.example.ui.theme.OutfitFamily
import com.example.viewmodel.AwaazDestination
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

val AwaazLeafCardShape = RoundedCornerShape(22.dp)

/**
 * Tactile spring press-scale bounce modifier for cards, pills, and buttons.
 */
fun Modifier.awaazBounceClick(
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bounce_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Staggered entrance animation wrapper that smoothly slides up, scales, and fades in items
 * whenever a screen enters composition.
 */
@Composable
fun AwaazStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 45L))
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val translationY by animateFloatAsState(
        targetValue = if (visible) 0f else 36f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_y"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.965f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_scale"
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = translationY
            this.scaleX = scale
            this.scaleY = scale
        }
    ) {
        content()
    }
}

/**
 * Top Brand Bar matching the new AWAAZ reference design:
 * - Left: Deep crimson-mahogany speaker badge + AWAAZ bold wordmark + blue verified badge
 * - Right: "Hello, <Name>" + dynamic time-of-day greeting ("Good morning" / "Good afternoon" / "Good evening") + circular avatar
 */
@Composable
fun AwaazTopBrandBar(
    unreadCount: Int,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    userInitials: String,
    userName: String = "Student",
    avatarUri: String? = null,
    modifier: Modifier = Modifier
) {
    val firstName = remember(userName) {
        userName.trim().split(" ").firstOrNull()?.ifBlank { "Student" } ?: "Student"
    }
    val timeGreeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Crimson-Mahogany Speaker Emblem + AWAAZ + Blue Verified Seal
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(13.dp),
                color = AwaazMahoganyBadge,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "AWAAZ Voice Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "AWAAZ",
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = 1.2.sp,
                    color = AwaazDeepChocolate,
                    modifier = Modifier.testTag("awaaz_brand_title")
                )
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified Campus Platform",
                    tint = AwaazVerifiedBlue,
                    modifier = Modifier
                        .padding(start = 2.dp, top = 1.dp)
                        .size(16.dp)
                )
            }
        }

        // Right: Greeting ("Hello, <Name>" + "Good morning") + Circular Profile Avatar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .awaazBounceClick(onClick = onProfileClick)
                .testTag("top_profile_avatar")
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Hello, $firstName",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    color = AwaazDeepChocolate
                )
                Text(
                    text = timeGreeting,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp
                    ),
                    color = AwaazMutedBrown
                )
            }

            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = AwaazWarmSand,
                border = BorderStroke(1.8.dp, AwaazIvorySurface),
                shadowElevation = 2.dp
            ) {
                if (!avatarUri.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Student Profile Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.awaaz_avatar_default),
                        contentDescription = "Student Profile Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Deep Mahogany Hero Banner ("You are not alone" / "You're safe here. Talk to someone now." / "Talk Now")
 * matching the uploaded AWAAZ reference design.
 */
@Composable
fun AwaazSupportHeroBanner(
    onTalkNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(178.dp)
            .awaazBounceClick(onClick = onTalkNowClick)
            .testTag("hero_get_help_card"),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF462217),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF3E1C13),
                            Color(0xFF4A2318),
                            Color(0xFF462217)
                        )
                    )
                )
        ) {
            // Right-side smiling student portrait seamlessly blended into the mahogany card
            Image(
                painter = painterResource(id = R.drawable.awaaz_hero_student),
                contentDescription = "Student support portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(152.dp)
                    .fillMaxHeight()
            )

            // Soft left-to-right gradient blend so the portrait edge merges smoothly
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(164.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF452116),
                                Color(0x55452116),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = 140f
                        )
                    )
            )

            // Left Content: "You are not alone", subtitle, and "Talk Now" cream pill button
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.68f)
                    .padding(start = 20.dp, top = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "You are not alone",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        lineHeight = 27.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "You're safe here.\nTalk to someone now.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        ),
                        color = Color(0xFFF3E7DD)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .awaazBounceClick(onClick = onTalkNowClick)
                        .testTag("get_help_now_button"),
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF7F2EC),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HeadsetMic,
                            contentDescription = null,
                            tint = AwaazDeepChocolate,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Talk Now",
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = AwaazDeepChocolate
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bottom Navigation Bar matching the new AWAAZ reference image:
 * - Warm cream rounded top surface
 * - 4 standard tab icons (Home, Lost & Found, Community, Profile)
 * - Prominent elevated circular center SOS / Help button with shield-plus icon
 */
@Composable
fun AwaazBottomNavigationBar(
    currentDestination: AwaazDestination,
    onNavigate: (AwaazDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTab = when (currentDestination) {
        AwaazDestination.FUNDRAISING,
        AwaazDestination.STUDY_MATERIALS,
        AwaazDestination.PROFILE -> AwaazDestination.MORE
        else -> currentDestination
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        // Rounded top navigation surface
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = AwaazIvorySurface,
            shadowElevation = 12.dp,
            border = BorderStroke(0.8.dp, AwaazSubtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Home
                BottomNavTabItem(
                    label = "Home",
                    selected = activeTab == AwaazDestination.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_tab_home",
                    onClick = { onNavigate(AwaazDestination.HOME) },
                    modifier = Modifier.weight(1f)
                )

                // 2. Lost & Found
                BottomNavTabItem(
                    label = "Lost & Found",
                    selected = activeTab == AwaazDestination.LOST_FOUND,
                    selectedIcon = Icons.Filled.Inventory2,
                    unselectedIcon = Icons.Outlined.Inventory2,
                    testTag = "nav_tab_lost_found",
                    onClick = { onNavigate(AwaazDestination.LOST_FOUND) },
                    modifier = Modifier.weight(1f)
                )

                // Center Spacer for Elevated SOS / Help Button
                Spacer(modifier = Modifier.width(72.dp))

                // 4. Community
                BottomNavTabItem(
                    label = "Community",
                    selected = activeTab == AwaazDestination.COMMUNITY,
                    selectedIcon = Icons.Filled.Groups,
                    unselectedIcon = Icons.Outlined.Groups,
                    testTag = "nav_tab_community",
                    onClick = { onNavigate(AwaazDestination.COMMUNITY) },
                    modifier = Modifier.weight(1f)
                )

                // 5. Profile
                BottomNavTabItem(
                    label = "Profile",
                    selected = activeTab == AwaazDestination.MORE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.PersonOutline,
                    testTag = "nav_tab_more",
                    onClick = { onNavigate(AwaazDestination.MORE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Center Elevated Circular SOS / Help Action Button
        val isHelpSelected = activeTab == AwaazDestination.HELP
        val sosScale by animateFloatAsState(
            targetValue = if (isHelpSelected) 1.07f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "sos_scale"
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(68.dp)
                .graphicsLayer {
                    scaleX = sosScale
                    scaleY = sosScale
                }
                .shadow(elevation = 10.dp, shape = CircleShape)
                .awaazBounceClick { onNavigate(AwaazDestination.HELP) }
                .testTag("nav_tab_help"),
            shape = CircleShape,
            color = if (isHelpSelected) AwaazMahoganyBadge else AwaazEspresso,
            border = BorderStroke(3.5.dp, AwaazCreamBg)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HealthAndSafety,
                    contentDescription = "SOS Help & Assistance",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
                Text(
                    text = "SOS",
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.6.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun BottomNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedTint by animateColorAsState(
        targetValue = if (selected) AwaazEspresso else AwaazBrandBrown,
        animationSpec = tween(220),
        label = "nav_tint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_scale"
    )

    Column(
        modifier = modifier
            .awaazBounceClick(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = animatedTint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp
            ),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = animatedTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AwaazPillSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_bar_input"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = AwaazIvorySurface,
        border = BorderStroke(1.1.dp, AwaazBorderBrown)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = AwaazBrandBrown,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazMutedBrown
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = AwaazDeepChocolate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = AwaazMutedBrown,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AwaazCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) AwaazEspresso else AwaazCreamBg,
        animationSpec = tween(220),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else AwaazDeepChocolate,
        animationSpec = tween(220),
        label = "chip_text"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .awaazBounceClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(
            width = 1.1.dp,
            color = if (selected) AwaazEspresso else AwaazBorderBrown
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.5.sp
                ),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Composable
fun AwaazStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        "Approved", "Resolved", "FOUND" -> AwaazSuccessBg to AwaazSuccessGreen
        "Assistance Offered" -> AwaazTerracottaLight to AwaazEspresso
        "Under Review", "Pending", "LOST" -> AwaazWarningBg to AwaazWarningAmber
        else -> AwaazPeachSurface to AwaazDeepChocolate
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AwaazSimulatedDemoNotice(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = AwaazPeachSurface,
        border = BorderStroke(1.dp, AwaazSoftPeach)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Explore,
                contentDescription = null,
                tint = AwaazEspresso,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazDeepChocolate
            )
        }
    }
}

@Composable
fun AwaazEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = AwaazPeachSurface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AwaazEspresso,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazMutedBrown
            )
        }
    }
}

@Composable
fun StudentAvatarBadge(
    name: String,
    colorHex: Long = 0xFF472016,
    size: Dp = 40.dp,
    onClick: (() -> Unit)? = null
) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "ST" }

    Surface(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = CircleShape,
        color = AwaazPeachSurface,
        border = BorderStroke(1.2.dp, AwaazEspresso)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge,
                color = AwaazEspresso,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
