package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.speech.RecognizerIntent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.awaazBounceClick
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazTerracottaLight
import com.example.ui.theme.AwaazTheme
import com.example.ui.theme.AwaazVerifiedBlue
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlusJakartaFamily
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

// ============================================================================
// Google Sign-In via Jetpack Credential Manager
// ============================================================================

@Composable
fun AwaazAuthScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val serverClientId = remember { context.getString(R.string.default_web_client_id) }
    val friendlyErrorText = stringResource(id = R.string.auth_error_generic)

    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    suspend fun handleSignInResult(credential: Credential) {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential =
                    GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                Firebase.auth.signInWithCredential(firebaseCredential).await()
            } catch (e: GoogleIdTokenParsingException) {
                Log.e("AwaazAuth", "Invalid Google ID token response", e)
                errorMessage = friendlyErrorText
            } catch (e: Exception) {
                Log.e("AwaazAuth", "Firebase signInWithCredential failed", e)
                errorMessage = friendlyErrorText
            }
        } else {
            Log.w("AwaazAuth", "Unexpected credential type: ${credential.type}")
            errorMessage = friendlyErrorText
        }
    }

    suspend fun attemptAutoSignIn() {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            handleSignInResult(result.credential)
        } catch (_: NoCredentialException) {
            // Silent fallback: user has not authorized an account yet; wait for button tap
        } catch (_: GetCredentialCancellationException) {
            // User dismissed bottom sheet
        } catch (e: GetCredentialException) {
            Log.d("AwaazAuth", "Auto sign-in skipped: ${e.message}")
        }
    }

    fun onGoogleSignInClick() {
        if (isLoading) return
        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            try {
                val result = credentialManager.getCredential(
                    request = request,
                    context = context
                )
                handleSignInResult(result.credential)
            } catch (_: GetCredentialCancellationException) {
                // User cancelled sign-in sheet; no error message needed
            } catch (e: GetCredentialException) {
                Log.e("AwaazAuth", "Google Sign-In failed", e)
                errorMessage = friendlyErrorText
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn()
    }

    AwaazAuthScreenContent(
        isLoading = isLoading,
        errorMessage = errorMessage,
        onGoogleSignInClick = ::onGoogleSignInClick,
        modifier = modifier
    )
}

@Composable
fun AwaazAuthScreenContent(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    // Check system "Remove animations" accessibility setting
    val animationsEnabled = remember(context, isPreview) {
        if (isPreview) {
            false
        } else {
            try {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                ) > 0f
            } catch (_: Exception) {
                true
            }
        }
    }

    // Subtle entrance animation (< 500ms total for logo & bottom block; < 600ms total with pills):
    var logoVisible by remember { mutableStateOf(!animationsEnabled) }
    var bottomVisible by remember { mutableStateOf(!animationsEnabled) }

    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            logoVisible = true
            delay(140)
            bottomVisible = true
        } else {
            logoVisible = true
            bottomVisible = true
        }
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "logo_alpha"
    )
    val logoOffsetY by animateDpAsState(
        targetValue = if (logoVisible) 0.dp else 14.dp,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "logo_offset_y"
    )
    val bottomAlpha by animateFloatAsState(
        targetValue = if (bottomVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "bottom_alpha"
    )

    // Track exact center coordinates of the 84dp AWAAZ logo emblem relative to the root Box
    var boxOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var logoCenterInBox by remember { mutableStateOf(Offset.Unspecified) }

    val termsUrl = stringResource(id = R.string.placeholder_terms_url)
    val privacyUrl = stringResource(id = R.string.placeholder_privacy_policy_url)

    fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w("AwaazAuth", "Could not open URL: $url", e)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .onGloballyPositioned { coords ->
                boxOriginInRoot = coords.positionInRoot()
            }
    ) {
        // Decorative background layer (warm color glows, cached dot-grid texture,
        // soft logo shadow glow, and slow pulsing concentric sound-wave rings)
        SignInDecorationLayer(
            logoCenter = logoCenterInBox,
            animationsEnabled = animationsEnabled
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Upper-middle brand, message & feature pills block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = logoOffsetY)
                    .graphicsLayer { alpha = logoAlpha },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 84dp rounded square (24dp corner radius) filled with AwaazTerracotta and subtle shadow
                Surface(
                    modifier = Modifier
                        .size(84.dp)
                        .onGloballyPositioned { coords ->
                            val posInBox = coords.positionInRoot() - boxOriginInRoot
                            logoCenterInBox = posInBox + Offset(
                                x = coords.size.width / 2f,
                                y = coords.size.height / 2f
                            )
                        },
                    shape = RoundedCornerShape(24.dp),
                    color = AwaazTerracotta,
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_awaaz_hands),
                            contentDescription = stringResource(id = R.string.auth_logo_cd),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // "AWAAZ" wordmark, ExtraBold, wide letter-spacing, AwaazDeepChocolate + verified badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.brand_title),
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        letterSpacing = 2.4.sp,
                        color = AwaazDeepChocolate
                    )
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = stringResource(id = R.string.auth_verified_cd),
                        tint = AwaazVerifiedBlue,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Headline: "You are not alone."
                Text(
                    text = stringResource(id = R.string.auth_headline),
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    color = AwaazDeepChocolate,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // One supporting line in AwaazMutedBrown, centered, max 2 lines
                Text(
                    text = stringResource(id = R.string.auth_subheadline),
                    fontFamily = PlusJakartaFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = AwaazMutedBrown,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Feature pills row (4 non-clickable chips with staggered fade-in)
                SignInFeaturePillsRow(animationsEnabled = animationsEnabled)
            }

            Spacer(modifier = Modifier.weight(1.15f))

            // Bottom action block pinned to bottom with 24dp horizontal padding & bottom inset padding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .graphicsLayer { alpha = bottomAlpha },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val buttonContentDesc = if (isLoading) {
                    stringResource(id = R.string.auth_signing_in_cd)
                } else {
                    stringResource(id = R.string.auth_continue_google_cd)
                }

                // Primary Button: AwaazIvorySurface (#FDF9F4) background, 1dp AwaazSubtleBorder,
                // AwaazDeepChocolate (#24110B) SemiBold text (16.96:1 contrast ratio >= 4.5:1).
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AwaazIvorySurface,
                    border = BorderStroke(1.dp, AwaazSubtleBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button")
                        .semantics {
                            role = Role.Button
                            contentDescription = buttonContentDesc
                            if (isLoading) {
                                disabled()
                            }
                        }
                        .then(
                            if (!isLoading) {
                                Modifier.awaazBounceClick(onClick = onGoogleSignInClick)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = AwaazDeepChocolate,
                                strokeWidth = 2.2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_google_g),
                                    contentDescription = null,
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(id = R.string.auth_continue_google),
                                    fontFamily = PlusJakartaFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = AwaazDeepChocolate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Friendly error state under the button
                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage,
                        fontFamily = PlusJakartaFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = AwaazDangerRed,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_error_text")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Footer text with tappable underlined Terms and Privacy Policy links
                val prefixText = stringResource(id = R.string.auth_footer_prefix)
                val termsText = stringResource(id = R.string.auth_footer_terms)
                val andText = stringResource(id = R.string.auth_footer_and)
                val privacyText = stringResource(id = R.string.auth_footer_privacy)
                val suffixText = stringResource(id = R.string.auth_footer_suffix)

                val linkStyles = TextLinkStyles(
                    style = SpanStyle(
                        color = AwaazDeepChocolate,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline
                    )
                )

                val footerAnnotatedString = remember(
                    prefixText,
                    termsText,
                    andText,
                    privacyText,
                    suffixText,
                    termsUrl,
                    privacyUrl
                ) {
                    buildAnnotatedString {
                        append(prefixText)
                        withLink(
                            LinkAnnotation.Url(
                                url = termsUrl,
                                styles = linkStyles,
                                linkInteractionListener = { openExternalUrl(termsUrl) }
                            )
                        ) {
                            append(termsText)
                        }
                        append(andText)
                        withLink(
                            LinkAnnotation.Url(
                                url = privacyUrl,
                                styles = linkStyles,
                                linkInteractionListener = { openExternalUrl(privacyUrl) }
                            )
                        ) {
                            append(privacyText)
                        }
                        append(suffixText)
                    }
                }

                Text(
                    text = footerAnnotatedString,
                    fontFamily = PlusJakartaFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = AwaazMutedBrown,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private data class CachedDot(
    val center: Offset,
    val alpha: Float
)

private val SoundWaveRingBaseRadiiDp = floatArrayOf(70f, 110f, 150f, 190f, 230f)
private val SoundWaveRingBaseAlphas = floatArrayOf(0.18f, 0.145f, 0.11f, 0.075f, 0.04f)

@Composable
private fun SignInDecorationLayer(
    logoCenter: Offset,
    animationsEnabled: Boolean
) {
    // Only animate the ring cycle when system animations are enabled
    val cycleProgress: Float = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "sound_wave_rings")
        val progress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_cycle_phase"
        )
        progress
    } else {
        0f
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .testTag("signin_decoration")
            .clearAndSetSemantics {}
            .drawWithCache {
                // 1. Warm color glows (cached once per size)
                val topLeftGlowRadius = 260.dp.toPx()
                val topLeftGlowCenter = Offset(
                    x = -(size.width * 0.05f),
                    y = size.height * 0.06f
                )
                val topLeftGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        AwaazPeachSurface.copy(alpha = 0.9f),
                        Color.Transparent
                    ),
                    center = topLeftGlowCenter,
                    radius = topLeftGlowRadius
                )

                val bottomRightGlowRadius = 210.dp.toPx()
                val bottomRightGlowCenter = Offset(
                    x = size.width * 1.05f,
                    y = size.height * 0.76f
                )
                val bottomRightGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        AwaazTerracottaLight.copy(alpha = 0.7f),
                        Color.Transparent
                    ),
                    center = bottomRightGlowCenter,
                    radius = bottomRightGlowRadius
                )

                val canvasWidth = size.width
                val canvasHeight = size.height
                // 2. Dot-grid texture (1.5dp dots, 22dp spacing, AwaazSubtleBorder at up to 0.5 opacity,
                // fading out vertically so it disappears above the bottom button and footer)
                val dotRadiusPx = 0.75.dp.toPx()
                val spacingPx = 22.dp.toPx()
                val fadeEndY = canvasHeight * 0.62f
                val cachedDots = buildList {
                    var y = spacingPx * 0.75f
                    while (y < fadeEndY) {
                        val verticalMask = (1f - (y / fadeEndY)).coerceIn(0f, 1f)
                        val dotAlpha = 0.5f * verticalMask * verticalMask
                        if (dotAlpha > 0.01f) {
                            var x = spacingPx * 0.75f
                            while (x < canvasWidth) {
                                add(CachedDot(center = Offset(x, y), alpha = dotAlpha))
                                x += spacingPx
                            }
                        }
                        y += spacingPx
                    }
                }

                onDrawBehind {
                    // Draw top-left & bottom-right warm glows
                    drawCircle(
                        brush = topLeftGlowBrush,
                        radius = topLeftGlowRadius,
                        center = topLeftGlowCenter
                    )
                    drawCircle(
                        brush = bottomRightGlowBrush,
                        radius = bottomRightGlowRadius,
                        center = bottomRightGlowCenter
                    )

                    // Draw cached dot-grid texture
                    for (i in cachedDots.indices) {
                        val dot = cachedDots[i]
                        drawCircle(
                            color = AwaazSubtleBorder.copy(alpha = dot.alpha),
                            radius = dotRadiusPx,
                            center = dot.center
                        )
                    }
                }
            }
    ) {
        val effectiveCenter = if (logoCenter != Offset.Unspecified) {
            logoCenter
        } else {
            Offset(x = size.width * 0.5f, y = size.height * 0.24f)
        }

        // 5. Soft shadow glow under the logo emblem (AwaazTerracotta at 0.18 opacity, ~32dp blur feather)
        val emblemHalfPx = 42.dp.toPx()
        val glowRadiusPx = emblemHalfPx + 32.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    AwaazTerracotta.copy(alpha = 0.18f),
                    AwaazTerracotta.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = effectiveCenter,
                radius = glowRadiusPx
            ),
            radius = glowRadiusPx,
            center = effectiveCenter
        )

        // 1. Sound-wave rings (5 concentric circles behind the AWAAZ logo emblem)
        val innerStrokePx = 1.4.dp.toPx()
        val outerStrokePx = 1.dp.toPx()

        for (i in SoundWaveRingBaseRadiiDp.indices) {
            val baseRadiusPx = SoundWaveRingBaseRadiiDp[i].dp.toPx()
            val baseAlpha = SoundWaveRingBaseAlphas[i]

            // Staggered smooth wave (0f..1f..0f) per ring
            val staggeredPhase = (cycleProgress - i * 0.16f + 1f) % 1f
            val pulseWave = if (animationsEnabled) {
                ((1.0 - cos(2.0 * PI * staggeredPhase)) * 0.5).toFloat()
            } else {
                0f
            }

            // Scale between 1.0 and 1.05, fade slightly during expansion
            val scale = 1.0f + (0.05f * pulseWave)
            val animatedAlpha = baseAlpha * (1.0f - 0.18f * pulseWave)

            drawCircle(
                color = AwaazTerracotta.copy(alpha = animatedAlpha),
                radius = baseRadiusPx * scale,
                center = effectiveCenter,
                style = Stroke(width = if (i == 0) innerStrokePx else outerStrokePx)
            )
        }
    }
}

private data class FeaturePillSpec(
    val icon: ImageVector,
    val labelResId: Int
)

private val SignInFeaturePillSpecs = listOf(
    FeaturePillSpec(Icons.Outlined.Favorite, R.string.auth_pill_peer_support),
    FeaturePillSpec(Icons.Outlined.MenuBook, R.string.auth_pill_study_notes),
    FeaturePillSpec(Icons.Outlined.Inventory2, R.string.auth_pill_lost_found),
    FeaturePillSpec(Icons.Outlined.Shield, R.string.auth_pill_emergency_sos)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignInFeaturePillsRow(
    animationsEnabled: Boolean
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SignInFeaturePillSpecs.forEachIndexed { index, spec ->
            var pillVisible by remember { mutableStateOf(!animationsEnabled) }
            LaunchedEffect(animationsEnabled) {
                if (animationsEnabled) {
                    // Staggered after logo block, 60ms apart, finishing under 600ms total
                    delay(160L + index * 60L)
                    pillVisible = true
                } else {
                    pillVisible = true
                }
            }
            val pillAlpha by animateFloatAsState(
                targetValue = if (pillVisible) 1f else 0f,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                label = "pill_alpha_$index"
            )

            Row(
                modifier = Modifier
                    .graphicsLayer { alpha = pillAlpha }
                    .clip(RoundedCornerShape(50))
                    .background(AwaazIvorySurface.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        color = AwaazSubtleBorder,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = AwaazTerracotta,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = spec.labelResId),
                    fontFamily = PlusJakartaFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = AwaazDeepChocolate,
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================================
// Previews (Light Mode: Small Phone 360x640dp & Tall Phone 412x915dp,
// Default, Loading, and Error States)
// ============================================================================

@Preview(
    name = "Small Phone (360x640) - Default",
    widthDp = 360,
    heightDp = 640,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenSmallDefaultPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = false,
            errorMessage = null,
            onGoogleSignInClick = {}
        )
    }
}

@Preview(
    name = "Small Phone (360x640) - Loading",
    widthDp = 360,
    heightDp = 640,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenSmallLoadingPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = true,
            errorMessage = null,
            onGoogleSignInClick = {}
        )
    }
}

@Preview(
    name = "Small Phone (360x640) - Error",
    widthDp = 360,
    heightDp = 640,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenSmallErrorPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = false,
            errorMessage = stringResource(id = R.string.auth_error_generic),
            onGoogleSignInClick = {}
        )
    }
}

@Preview(
    name = "Tall Phone (412x915) - Default",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenTallDefaultPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = false,
            errorMessage = null,
            onGoogleSignInClick = {}
        )
    }
}

@Preview(
    name = "Tall Phone (412x915) - Loading",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenTallLoadingPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = true,
            errorMessage = null,
            onGoogleSignInClick = {}
        )
    }
}

@Preview(
    name = "Tall Phone (412x915) - Error",
    widthDp = 412,
    heightDp = 915,
    showBackground = true
)
@Composable
private fun AwaazAuthScreenTallErrorPreview() {
    AwaazTheme {
        AwaazAuthScreenContent(
            isLoading = false,
            errorMessage = stringResource(id = R.string.auth_error_generic),
            onGoogleSignInClick = {}
        )
    }
}

suspend fun performAwaazSignOut(context: Context) {
    withContext(NonCancellable) {
        val credentialManager = CredentialManager.create(context)
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            Log.e("AwaazAuth", "Failed to clear CredentialManager state", e)
        } finally {
            Firebase.auth.signOut()
        }
    }
}

// ============================================================================
// First-Sign-In Student Onboarding Step (Name, Gender, Department, Semester)
// ============================================================================

@Composable
fun AwaazOnboardingScreen(
    initialName: String,
    initialGender: String,
    initialDepartment: String,
    initialSemester: String,
    onCompleteOnboarding: (name: String, gender: String, department: String, semester: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var gender by rememberSaveable(initialGender) {
        mutableStateOf(initialGender.ifBlank { "female" })
    }
    var department by rememberSaveable(initialDepartment) {
        mutableStateOf(initialDepartment.ifBlank { "Computer Science" })
    }
    var semester by rememberSaveable(initialSemester) {
        mutableStateOf(initialSemester.ifBlank { "Semester 1" })
    }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val genderOptions = listOf(
        "female" to "Female",
        "male" to "Male",
        "unspecified" to "Prefer not to say"
    )
    val departmentOptions = listOf(
        "Computer Science",
        "Electrical Engineering",
        "Business Administration",
        "Architecture & Design",
        "Bio-Medical Sciences",
        "Social Sciences"
    )
    val semesterOptions = (1..8).map { "Semester $it" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_card"),
                shape = RoundedCornerShape(24.dp),
                color = AwaazIvorySurface,
                border = BorderStroke(1.dp, AwaazSubtleBorder),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Welcome to AWAAZ",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = "Confirm your student details to personalize your campus support home screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazMutedBrown
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = null },
                        label = { Text("Your Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Profile Gender (customizes your Home support banner)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazDeepChocolate
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genderOptions) { (key, label) ->
                                AwaazCategoryChip(
                                    label = label,
                                    selected = gender.equals(key, ignoreCase = true),
                                    onClick = { gender = key }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "University Department",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazDeepChocolate
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(departmentOptions) { dept ->
                                AwaazCategoryChip(
                                    label = dept,
                                    selected = department == dept,
                                    onClick = { department = dept }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Current Semester",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazDeepChocolate
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(semesterOptions) { sem ->
                                AwaazCategoryChip(
                                    label = sem,
                                    selected = semester == sem,
                                    onClick = { semester = sem }
                                )
                            }
                        }
                    }

                    if (!errorMsg.isNullOrBlank()) {
                        Text(
                            text = errorMsg!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazDangerRed
                        )
                    }

                    Button(
                        onClick = {
                            if (name.trim().length < 2) {
                                errorMsg = "Please enter your name."
                            } else {
                                onCompleteOnboarding(name.trim(), gender, department, semester)
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AwaazTerracotta,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_continue_button")
                    ) {
                        Text(
                            text = "Enter AWAAZ Campus",
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// Reusable Speech-to-Text Voice Input Launcher (with Runtime RECORD_AUDIO flow)
// ============================================================================

@Composable
fun rememberVoiceInputLauncher(
    promptTitle: String = "Speak clearly to dictate into AWAAZ",
    onTranscribed: (String) -> Unit,
    onFeedback: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val speechIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val bestText = matches?.firstOrNull()?.trim()
            if (!bestText.isNullOrBlank()) {
                onTranscribed(bestText)
            }
        }
    }

    fun startSpeechRecognizer() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, promptTitle)
            }
            speechIntentLauncher.launch(intent)
        } catch (_: Exception) {
            onFeedback("Voice dictation is not supported on this device.")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechRecognizer()
        } else {
            onFeedback("Microphone permission is required for voice dictation.")
        }
    }

    return remember(context, promptTitle) {
        {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startSpeechRecognizer()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
}
