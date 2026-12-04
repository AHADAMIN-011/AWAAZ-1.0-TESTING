package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AwaazBorderBrown
import com.example.ui.theme.AwaazBrandBrown
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazInputFill
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazSuccessBg
import com.example.ui.theme.AwaazSuccessGreen
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazTerracottaDark
import com.example.ui.theme.AwaazTerracottaLight
import com.example.ui.theme.AwaazWarmCocoa
import com.example.ui.theme.AwaazWarmSand
import com.example.ui.theme.AwaazWarningAmber
import com.example.ui.theme.AwaazWarningBg
import com.example.viewmodel.AwaazDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

// Signature Asymmetric Leaf Shape from Reference Image
val AwaazLeafCardShape = RoundedCornerShape(
    topStart = 28.dp,
    topEnd = 6.dp,
    bottomEnd = 28.dp,
    bottomStart = 6.dp
)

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
 * Redesigned, expressive AWAAZ Top Brand Bar + Hero Slogan Header with warm editorial styling,
 * subtle animated pulse pill, two-tone bold headline, and terracotta brush underline.
 */
@Composable
fun AwaazTopBrandBar(
    unreadCount: Int,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    userInitials: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand emblem + AWAAZ wordmark + Campus pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(12.dp),
                color = AwaazTerracotta,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.RecordVoiceOver,
                        contentDescription = null,
                        tint = AwaazIvorySurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "AWAAZ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            letterSpacing = 1.6.sp
                        ),
                        color = AwaazDeepChocolate,
                        modifier = Modifier.testTag("awaaz_brand_title")
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AwaazPeachSurface,
                        border = BorderStroke(0.8.dp, AwaazSoftPeach)
                    ) {
                        Text(
                            text = "CAMPUS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = AwaazTerracotta,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Student Community Hub",
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazMutedBrown
                )
            }
        }

        // Right Action Buttons: Elevated Notification Bell & Avatar Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .awaazBounceClick(onClick = onNotificationClick)
                    .testTag("notifications_button"),
                shape = CircleShape,
                color = AwaazIvorySurface,
                border = BorderStroke(1.dp, AwaazSubtleBorder),
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications and Announcements",
                        tint = AwaazDeepChocolate,
                        modifier = Modifier.size(20.dp)
                    )
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 9.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AwaazTerracotta)
                                .border(1.2.dp, AwaazIvorySurface, CircleShape)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .awaazBounceClick(onClick = onProfileClick)
                    .testTag("top_profile_avatar"),
                shape = CircleShape,
                color = AwaazTerracottaLight,
                border = BorderStroke(1.4.dp, AwaazTerracotta),
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = userInitials,
                        style = MaterialTheme.typography.labelLarge,
                        color = AwaazTerracottaDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Editorial Hero Slogan Section with warm ambient glow, animated live community tag,
 * high-contrast two-tone headline, terracotta underline accent, and balanced spacing.
 */
@Composable
fun AwaazHeroSloganSection(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "slogan_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_dot_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        // Warm Editorial Eyebrow Badge
        Surface(
            shape = RoundedCornerShape(50),
            color = AwaazPeachSurface,
            border = BorderStroke(1.dp, AwaazSoftPeach.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AwaazTerracotta.copy(alpha = pulseAlpha))
                )
                Text(
                    text = "UNIVERSITY MUTUAL SUPPORT NETWORK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    ),
                    color = AwaazTerracottaDark
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Two-Tone High-Contrast Slogan Headline
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = AwaazDeepChocolate,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Your voice. ")
                }
                withStyle(
                    SpanStyle(
                        color = AwaazTerracotta,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Your community.")
                }
            },
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 27.sp,
                lineHeight = 33.sp,
                letterSpacing = (-0.5).sp
            )
        )

        // Subtle warm terracotta organic brush accent line
        Spacer(modifier = Modifier.height(5.dp))
        Canvas(
            modifier = Modifier
                .width(96.dp)
                .height(5.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.7f)
                quadraticTo(
                    size.width * 0.5f,
                    0f,
                    size.width,
                    size.height * 0.6f
                )
            }
            drawPath(
                path = path,
                color = AwaazSoftPeach,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Clean Editorial Sub-slogan with left vertical accent bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AwaazTerracotta)
            )
            Text(
                text = "Support starts with one small step.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = AwaazMutedBrown
            )
        }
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
        color = AwaazInputFill,
        border = BorderStroke(1.2.dp, AwaazBorderBrown),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = AwaazTerracotta,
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
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = AwaazDeepChocolate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(24.dp)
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
fun GetHelpHeroIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val wavePath = Path().apply {
            moveTo(w * 0.10f, h * 0.65f)
            cubicTo(
                w * 0.15f, h * 0.20f,
                w * 0.55f, h * 0.10f,
                w * 0.88f, h * 0.35f
            )
            cubicTo(
                w * 0.95f, h * 0.65f,
                w * 0.65f, h * 0.92f,
                w * 0.25f, h * 0.85f
            )
            close()
        }
        drawPath(path = wavePath, color = Color(0xFFF6E3D6))

        val ribbonPath = Path().apply {
            moveTo(w * 0.14f, h * 0.55f)
            cubicTo(
                w * 0.28f, h * 0.22f,
                w * 0.52f, h * 0.45f,
                w * 0.78f, h * 0.18f
            )
            cubicTo(
                w * 0.68f, h * 0.52f,
                w * 0.42f, h * 0.48f,
                w * 0.18f, h * 0.72f
            )
            close()
        }
        drawPath(path = ribbonPath, color = Color(0xFFE5A985))

        val hairPath = Path().apply {
            moveTo(w * 0.68f, h * 0.22f)
            cubicTo(w * 0.76f, h * 0.14f, w * 0.88f, h * 0.18f, w * 0.90f, h * 0.26f)
            cubicTo(w * 0.86f, h * 0.34f, w * 0.74f, h * 0.32f, w * 0.68f, h * 0.26f)
            close()
        }
        drawPath(path = hairPath, color = Color(0xFF3E261B))

        drawCircle(
            color = Color(0xFFD68D6A),
            radius = w * 0.055f,
            center = Offset(w * 0.68f, h * 0.27f)
        )

        val torsoPath = Path().apply {
            moveTo(w * 0.48f, h * 0.52f)
            cubicTo(w * 0.55f, h * 0.36f, w * 0.72f, h * 0.34f, w * 0.82f, h * 0.44f)
            lineTo(w * 0.76f, h * 0.62f)
            cubicTo(w * 0.66f, h * 0.54f, w * 0.58f, h * 0.54f, w * 0.48f, h * 0.55f)
            close()
        }
        drawPath(path = torsoPath, color = Color(0xFFAC4B28))

        val leftHandPath = Path().apply {
            moveTo(w * 0.12f, h * 0.82f)
            lineTo(w * 0.28f, h * 0.64f)
            lineTo(w * 0.44f, h * 0.60f)
            lineTo(w * 0.46f, h * 0.67f)
            lineTo(w * 0.34f, h * 0.78f)
            lineTo(w * 0.20f, h * 0.90f)
            close()
        }
        drawPath(path = leftHandPath, color = Color(0xFFC57B57))

        val bottomLeafPath = Path().apply {
            moveTo(w * 0.45f, h * 0.86f)
            cubicTo(w * 0.62f, h * 0.68f, w * 0.78f, h * 0.65f, w * 0.92f, h * 0.52f)
            cubicTo(w * 0.86f, h * 0.76f, w * 0.68f, h * 0.88f, w * 0.45f, h * 0.86f)
            close()
        }
        drawPath(path = bottomLeafPath, color = Color(0xFF745646))

        drawOval(
            color = Color(0xFFEAB393),
            topLeft = Offset(w * 0.24f, h * 0.18f),
            size = Size(w * 0.13f, h * 0.09f)
        )
        drawCircle(
            color = Color(0xFFAC4B28),
            radius = w * 0.025f,
            center = Offset(w * 0.48f, h * 0.26f)
        )
    }
}

@Composable
fun CommunityStoryBannerArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF5A3B28),
                    Color(0xFF8C583A),
                    Color(0xFF3D2518)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        drawRoundRect(
            color = Color(0x33F9E5DC),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.22f, h * 0.45f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0x28FBE9DF),
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.22f, h * 0.45f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFD2A6), Color.Transparent),
                center = Offset(w * 0.65f, h * 0.22f),
                radius = w * 0.35f
            ),
            center = Offset(w * 0.65f, h * 0.22f),
            radius = w * 0.35f
        )

        val studentPositions = listOf(
            Triple(w * 0.18f, h * 0.44f, Color(0xFFAC4B28)),
            Triple(w * 0.38f, h * 0.40f, Color(0xFFD99B52)),
            Triple(w * 0.64f, h * 0.41f, Color(0xFFEED9C4)),
            Triple(w * 0.83f, h * 0.43f, Color(0xFF2B3A42))
        )
        studentPositions.forEach { (cx, cy, shirtColor) ->
            drawRoundRect(
                color = shirtColor,
                topLeft = Offset(cx - w * 0.09f, cy + h * 0.07f),
                size = Size(w * 0.18f, h * 0.34f),
                cornerRadius = CornerRadius(28f, 28f)
            )
            drawCircle(
                color = Color(0xFF8D5B3E),
                radius = w * 0.048f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFF25160F),
                radius = w * 0.052f,
                center = Offset(cx, cy - h * 0.02f)
            )
            drawCircle(
                color = Color(0xFF9E684A),
                radius = w * 0.043f,
                center = Offset(cx, cy + h * 0.008f)
            )
        }

        drawRoundRect(
            color = Color(0xFF6B442A),
            topLeft = Offset(w * 0.12f, h * 0.68f),
            size = Size(w * 0.76f, h * 0.08f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x991E110A),
                    Color(0xE61A0E08)
                ),
                startY = h * 0.25f,
                endY = h
            )
        )
    }
}

@Composable
fun ReportProblemBubbleIcon(
    tint: Color = AwaazDeepChocolate,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(36.dp)) {
        val strokeWidth = 2.2.dp.toPx()
        val w = size.width
        val h = size.height

        drawCircle(
            color = tint,
            radius = w * 0.42f,
            center = Offset(w * 0.52f, h * 0.48f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.52f, h * 0.30f),
            end = Offset(w * 0.52f, h * 0.54f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = tint,
            radius = strokeWidth * 0.65f,
            center = Offset(w * 0.52f, h * 0.65f)
        )
    }
}

@Composable
fun AwaazBottomNavigationBar(
    currentDestination: AwaazDestination,
    onNavigate: (AwaazDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        Triple(AwaazDestination.HOME, "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
        Triple(AwaazDestination.COMMUNITY, "Community", Pair(Icons.Filled.People, Icons.Outlined.PeopleOutline)),
        Triple(AwaazDestination.LOST_FOUND, "Lost & Found", Pair(Icons.Outlined.Inventory2, Icons.Outlined.Inventory2)),
        Triple(AwaazDestination.HELP, "Help", Pair(Icons.Outlined.VolunteerActivism, Icons.AutoMirrored.Outlined.HelpOutline)),
        Triple(AwaazDestination.MORE, "More", Pair(Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz))
    )

    val activeTab = when (currentDestination) {
        AwaazDestination.FUNDRAISING,
        AwaazDestination.STUDY_MATERIALS,
        AwaazDestination.PROFILE -> AwaazDestination.MORE
        else -> currentDestination
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AwaazCreamBg,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(color = AwaazSubtleBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { (destination, label, icons) ->
                    val isSelected = activeTab == destination
                    val animatedTint by animateColorAsState(
                        targetValue = if (isSelected) AwaazTerracotta else AwaazBrandBrown,
                        animationSpec = tween(240),
                        label = "nav_tint"
                    )
                    val pillBgColor by animateColorAsState(
                        targetValue = if (isSelected) AwaazPeachSurface else Color.Transparent,
                        animationSpec = tween(240),
                        label = "nav_pill_bg"
                    )
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 38.dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_indicator_width"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_icon_scale"
                    )
                    val iconOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-1).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_icon_offset"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .awaazBounceClick { onNavigate(destination) }
                            .padding(bottom = 8.dp)
                            .testTag("nav_tab_${destination.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(AwaazTerracotta)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .offset(y = iconOffsetY)
                                .clip(RoundedCornerShape(50))
                                .background(pillBgColor)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) icons.first else icons.second,
                                contentDescription = label,
                                tint = animatedTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = animatedTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) AwaazTerracotta else AwaazWarmSand,
        animationSpec = tween(220),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) AwaazIvorySurface else AwaazDeepChocolate,
        animationSpec = tween(220),
        label = "chip_text"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .awaazBounceClick(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AwaazTerracotta else AwaazSubtleBorder
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun AwaazStatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        "Approved", "Resolved", "FOUND" -> AwaazSuccessBg to AwaazSuccessGreen
        "Assistance Offered" -> AwaazTerracottaLight to AwaazTerracottaDark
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
                tint = AwaazTerracotta,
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
        shape = RoundedCornerShape(18.dp),
        color = AwaazWarmSand,
        border = BorderStroke(1.dp, AwaazSubtleBorder)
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
                        tint = AwaazTerracotta,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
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
    colorHex: Long = 0xFFAC4B28,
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
        color = Color(colorHex).copy(alpha = 0.16f),
        border = BorderStroke(1.2.dp, Color(colorHex))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge,
                color = Color(colorHex),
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
