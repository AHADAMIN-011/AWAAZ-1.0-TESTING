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
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.PeopleOutline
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
        // Brand emblem + AWAAZ wordmark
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
                        painter = painterResource(id = R.drawable.ic_awaaz_hands),
                        contentDescription = null,
                        tint = AwaazIvorySurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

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
 * Editorial Hero Slogan Section with high-contrast two-tone headline,
 * terracotta underline accent, and balanced spacing.
 */
@Composable
fun AwaazHeroSloganSection(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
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
        Spacer(modifier = Modifier.height(6.dp))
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
fun GetHelpCardBackgroundArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm ivory to soft peach-sand gradient background
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFBF7),
                    Color(0xFFFDF2E8),
                    Color(0xFFF7E2D0)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Warm peach radial glow behind center illustration
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55F3C6AA), Color.Transparent),
                center = Offset(w * 0.52f, h * 0.42f),
                radius = w * 0.62f
            ),
            center = Offset(w * 0.52f, h * 0.42f),
            radius = w * 0.62f
        )

        // Top-right decorative concentric arc rings
        drawCircle(
            color = Color(0x22E8B08E),
            radius = w * 0.36f,
            center = Offset(w * 0.92f, h * 0.12f)
        )
        drawCircle(
            color = Color(0x38E8B08E),
            radius = w * 0.24f,
            center = Offset(w * 0.92f, h * 0.12f),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Flowing organic ribbon wave across bottom half
        val bottomWave = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(
                w * 0.30f, h * 0.56f,
                w * 0.68f, h * 0.84f,
                w, h * 0.64f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = bottomWave,
            color = Color(0x28E8B08E)
        )

        // Delicate terracotta contour curve
        val accentStroke = Path().apply {
            moveTo(0f, h * 0.56f)
            cubicTo(
                w * 0.28f, h * 0.42f,
                w * 0.72f, h * 0.72f,
                w, h * 0.52f
            )
        }
        drawPath(
            path = accentStroke,
            color = Color(0x2CAC4B28),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle botanical leaf accents in top-left and bottom-right corners
        val leafBottom = Path().apply {
            moveTo(w * 0.74f, h * 0.98f)
            quadraticTo(w * 0.82f, h * 0.82f, w * 0.98f, h * 0.86f)
            quadraticTo(w * 0.90f, h * 0.99f, w * 0.74f, h * 0.98f)
            close()
        }
        drawPath(path = leafBottom, color = Color(0x24AC4B28))
    }
}

@Composable
fun GetHelpHeroIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Organic warm peach backdrop blob
        val wavePath = Path().apply {
            moveTo(w * 0.08f, h * 0.62f)
            cubicTo(
                w * 0.10f, h * 0.14f,
                w * 0.56f, h * 0.04f,
                w * 0.90f, h * 0.30f
            )
            cubicTo(
                w * 0.98f, h * 0.66f,
                w * 0.68f, h * 0.96f,
                w * 0.22f, h * 0.88f
            )
            close()
        }
        drawPath(path = wavePath, color = Color(0xFFF4DEC9))

        // Inner soft halo ring
        drawCircle(
            color = Color(0x44AC4B28),
            radius = h * 0.36f,
            center = Offset(w * 0.50f, h * 0.48f),
            style = Stroke(width = 1.3.dp.toPx())
        )

        // Sweeping warm apricot ribbon wrapping around the figures
        val ribbonPath = Path().apply {
            moveTo(w * 0.10f, h * 0.54f)
            cubicTo(
                w * 0.24f, h * 0.16f,
                w * 0.48f, h * 0.42f,
                w * 0.74f, h * 0.14f
            )
            cubicTo(
                w * 0.66f, h * 0.48f,
                w * 0.40f, h * 0.46f,
                w * 0.16f, h * 0.72f
            )
            close()
        }
        drawPath(path = ribbonPath, color = Color(0xFFE4A37D))

        // Right-side student figure hair (flowing dark chocolate waves)
        val hairPath = Path().apply {
            moveTo(w * 0.65f, h * 0.22f)
            cubicTo(w * 0.74f, h * 0.10f, w * 0.90f, h * 0.14f, w * 0.92f, h * 0.26f)
            cubicTo(w * 0.88f, h * 0.36f, w * 0.73f, h * 0.33f, w * 0.65f, h * 0.27f)
            close()
        }
        drawPath(path = hairPath, color = Color(0xFF3E261B))

        // Right-side student figure head
        drawCircle(
            color = Color(0xFFD68D6A),
            radius = w * 0.062f,
            center = Offset(w * 0.66f, h * 0.28f)
        )

        // Right-side student torso & outstretched arm reaching down-left
        val torsoPath = Path().apply {
            moveTo(w * 0.42f, h * 0.54f)
            cubicTo(w * 0.52f, h * 0.36f, w * 0.72f, h * 0.33f, w * 0.84f, h * 0.44f)
            lineTo(w * 0.77f, h * 0.64f)
            cubicTo(w * 0.66f, h * 0.54f, w * 0.56f, h * 0.55f, w * 0.44f, h * 0.58f)
            close()
        }
        drawPath(path = torsoPath, color = Color(0xFFAC4B28))

        // Right student's extended hand reaching toward center
        val rightReachingHand = Path().apply {
            moveTo(w * 0.45f, h * 0.52f)
            lineTo(w * 0.36f, h * 0.56f)
            lineTo(w * 0.38f, h * 0.61f)
            lineTo(w * 0.46f, h * 0.57f)
            close()
        }
        drawPath(path = rightReachingHand, color = Color(0xFFD68D6A))

        // Bottom-left helping forearm & open hand reaching up-right
        val leftHandPath = Path().apply {
            moveTo(w * 0.10f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.70f, w * 0.26f, h * 0.62f, w * 0.38f, h * 0.58f)
            lineTo(w * 0.43f, h * 0.63f)
            cubicTo(w * 0.34f, h * 0.70f, w * 0.26f, h * 0.80f, w * 0.18f, h * 0.92f)
            close()
        }
        drawPath(path = leftHandPath, color = Color(0xFFC57B57))

        // Deep cocoa cradling leaf ribbon along bottom-right
        val bottomLeafPath = Path().apply {
            moveTo(w * 0.42f, h * 0.88f)
            cubicTo(w * 0.60f, h * 0.70f, w * 0.78f, h * 0.66f, w * 0.94f, h * 0.48f)
            cubicTo(w * 0.88f, h * 0.78f, w * 0.68f, h * 0.90f, w * 0.42f, h * 0.88f)
            close()
        }
        drawPath(path = bottomLeafPath, color = Color(0xFF6E4E3E))

        // Left decorative terracotta leaf frond
        val leftFrond = Path().apply {
            moveTo(w * 0.12f, h * 0.62f)
            quadraticTo(w * 0.06f, h * 0.42f, w * 0.20f, h * 0.28f)
            quadraticTo(w * 0.22f, h * 0.46f, w * 0.12f, h * 0.62f)
            close()
        }
        drawPath(path = leftFrond, color = Color(0xFFAC4B28))

        // Floating warm pebbles / accents
        drawOval(
            color = Color(0xFFEAB393),
            topLeft = Offset(w * 0.24f, h * 0.14f),
            size = Size(w * 0.14f, h * 0.09f)
        )
        drawCircle(
            color = Color(0xFFAC4B28),
            radius = w * 0.028f,
            center = Offset(w * 0.48f, h * 0.22f)
        )
    }
}

@Composable
fun CommunityStoryBannerArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm dusk-to-sunrise gradient sky
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF43271B),
                    Color(0xFF7D3F25),
                    Color(0xFFB55A32),
                    Color(0xFFD98A5C)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Glowing golden-peach sunrise aura on the upper right
        val sunCenter = Offset(w * 0.76f, h * 0.34f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x88FFE3C2),
                    Color(0x38F3C6AA),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.48f
            ),
            center = sunCenter,
            radius = w * 0.48f
        )

        // Concentric sunrise halo rings
        drawCircle(
            color = Color(0x28FFF6EB),
            radius = w * 0.24f,
            center = sunCenter,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = Color(0x38FFF6EB),
            radius = w * 0.15f,
            center = sunCenter
        )
        drawCircle(
            color = Color(0xCCFFF6EB),
            radius = w * 0.085f,
            center = sunCenter
        )

        // Subtle ascending light arc lines
        val rayArc = Path().apply {
            moveTo(w * 0.06f, h * 0.42f)
            cubicTo(
                w * 0.32f, h * 0.14f,
                w * 0.62f, h * 0.12f,
                w * 0.94f, h * 0.32f
            )
        }
        drawPath(
            path = rayArc,
            color = Color(0x30FFF6EB),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Distant soft terracotta mountain wave
        val backHill = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(
                w * 0.26f, h * 0.42f,
                w * 0.56f, h * 0.68f,
                w, h * 0.46f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = backHill,
            color = Color(0x664A2A1B)
        )

        // Midground rolling warm cocoa ridge
        val midHill = Path().apply {
            moveTo(0f, h * 0.70f)
            cubicTo(
                w * 0.34f, h * 0.84f,
                w * 0.66f, h * 0.50f,
                w, h * 0.64f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = midHill,
            color = Color(0x99351E13)
        )

        // Subtle decorative quotation mark circles in top-left
        drawCircle(
            color = Color(0x26F3C6AA),
            radius = 7.dp.toPx(),
            center = Offset(w * 0.08f, h * 0.20f)
        )
        drawCircle(
            color = Color(0x26F3C6AA),
            radius = 7.dp.toPx(),
            center = Offset(w * 0.135f, h * 0.20f)
        )

        // Warm starlight sparks
        drawCircle(
            color = Color(0x88FFF6EB),
            radius = 2.4.dp.toPx(),
            center = Offset(w * 0.38f, h * 0.24f)
        )
        drawCircle(
            color = Color(0x66F3C6AA),
            radius = 3.2.dp.toPx(),
            center = Offset(w * 0.52f, h * 0.18f)
        )

        // Smooth bottom vignette for crisp white quote readability
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x8824130B),
                    Color(0xDD1A0E08)
                ),
                startY = h * 0.22f,
                endY = h
            )
        )
    }
}

@Composable
fun ReportProblemCardBackgroundArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Base warm peach gradient depth
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFF3C6AA),
                    Color(0xFFE8B08E),
                    Color(0xFFDF9E78)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Soft ivory radial glow in top-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FFF8F2), Color.Transparent),
                center = Offset(w * 0.18f, h * 0.22f),
                radius = w * 0.55f
            ),
            center = Offset(w * 0.18f, h * 0.22f),
            radius = w * 0.55f
        )

        // Concentric warm terracotta pulse rings behind the top-right icon
        drawCircle(
            color = Color(0x24AC4B28),
            radius = w * 0.34f,
            center = Offset(w * 0.82f, h * 0.28f)
        )
        drawCircle(
            color = Color(0x33FBF8F3),
            radius = w * 0.23f,
            center = Offset(w * 0.82f, h * 0.28f),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Flowing organic ribbon wave across the middle-right to bottom
        val ribbonPath = Path().apply {
            moveTo(0f, h * 0.36f)
            cubicTo(
                w * 0.32f, h * 0.18f,
                w * 0.58f, h * 0.72f,
                w, h * 0.48f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = ribbonPath,
            color = Color(0x22AC4B28)
        )

        // Secondary delicate cream wave stroke
        val accentCurve = Path().apply {
            moveTo(w * 0.05f, h * 0.24f)
            cubicTo(
                w * 0.36f, h * 0.06f,
                w * 0.62f, h * 0.54f,
                w * 0.96f, h * 0.66f
            )
        }
        drawPath(
            path = accentCurve,
            color = Color(0x55FBF8F3),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle decorative botanical leaf shapes in bottom-right
        val leafPath = Path().apply {
            moveTo(w * 0.66f, h * 0.94f)
            quadraticTo(w * 0.74f, h * 0.68f, w * 0.94f, h * 0.74f)
            quadraticTo(w * 0.84f, h * 0.96f, w * 0.66f, h * 0.94f)
            close()
        }
        drawPath(
            path = leafPath,
            color = Color(0x2EAC4B28)
        )

        // Accent dots
        drawCircle(
            color = Color(0x44AC4B28),
            radius = 3.5.dp.toPx(),
            center = Offset(w * 0.52f, h * 0.24f)
        )
        drawCircle(
            color = Color(0x66FBF8F3),
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.62f, h * 0.42f)
        )
    }
}

@Composable
fun HelpSomeoneCardBackgroundArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Rich warm cocoa gradient base
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF7B503D),
                    Color(0xFF664030),
                    Color(0xFF523224)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Warm golden-peach ambient glow behind top-right heart/hand icon
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x48F3C6AA), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.28f),
                radius = w * 0.48f
            ),
            center = Offset(w * 0.82f, h * 0.28f),
            radius = w * 0.48f
        )

        // Halo rings around top-right icon area
        drawCircle(
            color = Color(0x22F3C6AA),
            radius = w * 0.33f,
            center = Offset(w * 0.82f, h * 0.28f)
        )
        drawCircle(
            color = Color(0x30FBF8F3),
            radius = w * 0.22f,
            center = Offset(w * 0.82f, h * 0.28f),
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Organic sweeping terracotta-gold wave across lower half
        val wavePath = Path().apply {
            moveTo(0f, h * 0.52f)
            cubicTo(
                w * 0.28f, h * 0.26f,
                w * 0.64f, h * 0.82f,
                w, h * 0.54f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = wavePath,
            color = Color(0x26E8B08E)
        )

        // Delicate peach contour line
        val contourPath = Path().apply {
            moveTo(w * 0.04f, h * 0.34f)
            cubicTo(
                w * 0.34f, h * 0.14f,
                w * 0.58f, h * 0.62f,
                w * 0.95f, h * 0.72f
            )
        }
        drawPath(
            path = contourPath,
            color = Color(0x40F3C6AA),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Abstract leaf petal in bottom-right corner
        val petalPath = Path().apply {
            moveTo(w * 0.64f, h * 0.95f)
            quadraticTo(w * 0.75f, h * 0.66f, w * 0.95f, h * 0.76f)
            quadraticTo(w * 0.83f, h * 0.97f, w * 0.64f, h * 0.95f)
            close()
        }
        drawPath(
            path = petalPath,
            color = Color(0x28F3C6AA)
        )

        // Warm starlight dots
        drawCircle(
            color = Color(0x55F3C6AA),
            radius = 3.dp.toPx(),
            center = Offset(w * 0.46f, h * 0.26f)
        )
        drawCircle(
            color = Color(0x44FBF8F3),
            radius = 2.2.dp.toPx(),
            center = Offset(w * 0.58f, h * 0.46f)
        )
    }
}

@Composable
fun ReportProblemBubbleIcon(
    tint: Color = AwaazDeepChocolate,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(34.dp)) {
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
