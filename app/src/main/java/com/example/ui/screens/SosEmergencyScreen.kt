package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.PersonPin
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmergencyContactsConfig
import com.example.data.UserPrivateInfo
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMahoganyBadge
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.OutfitFamily

@Composable
fun SosEmergencyScreen(
    config: EmergencyContactsConfig,
    privateInfo: UserPrivateInfo?,
    onOpenPeerHelpRequests: () -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current

    fun dialPhoneNumber(phone: String) {
        val clean = phone.trim()
        if (clean.isBlank() || clean.startsWith("PLACEHOLDER_")) {
            onFeedback("Replace $clean with a real phone number in strings.xml or Firestore appConfig/emergencyContacts.")
            return
        }
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            context.startActivity(dialIntent)
        } catch (_: Exception) {
            onFeedback("Phone dialer is unavailable on this device.")
        }
    }

    fun copyPhoneNumber(label: String, phone: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(label, phone))
            onFeedback("Copied $label number ($phone)")
        } catch (_: Exception) {
            onFeedback("Could not copy number.")
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AwaazCreamBg)
            .testTag("sos_emergency_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Calm Header
        item {
            AwaazStaggeredReveal(index = 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = AwaazMahoganyBadge,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = Color(0x33FFFFFF)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.HealthAndSafety,
                                    contentDescription = "SOS Support",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SOS & Immediate Support",
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Take a slow breath. You are not alone — reach out to campus counselors, platform coordinators, or emergency responders below.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    lineHeight = 18.sp
                                ),
                                color = Color(0xFFF5E9DF)
                            )
                        }
                    }
                }
            }
        }

        // Peer-Support Medical / Emergency Disclaimer
        item {
            AwaazStaggeredReveal(index = 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AwaazPeachSurface,
                    border = BorderStroke(1.dp, AwaazSoftPeach)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = AwaazEspresso,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Disclaimer: AWAAZ is a student peer-support & campus directory platform, not a clinical medical service. In a life-threatening emergency, call national emergency services immediately.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = 17.sp
                            ),
                            color = AwaazDeepChocolate
                        )
                    }
                }
            }
        }

        // 1. University Faculty / Student Counseling Desk
        item {
            AwaazStaggeredReveal(index = 2) {
                SosEmergencyContactCard(
                    categoryBadge = "1. UNIVERSITY FACULTY & COUNSELING",
                    title = config.facultyTitle,
                    subtitle = config.facultySubtitle,
                    phoneNumber = config.facultyPhone,
                    icon = Icons.Outlined.School,
                    onCallClick = { dialPhoneNumber(config.facultyPhone) },
                    onCopyClick = { copyPhoneNumber(config.facultyTitle, config.facultyPhone) },
                    testTagPrefix = "sos_faculty"
                )
            }
        }

        // 2. App Owner / Platform Administrator
        item {
            AwaazStaggeredReveal(index = 3) {
                SosEmergencyContactCard(
                    categoryBadge = "2. AWAAZ PLATFORM COORDINATOR",
                    title = config.ownerTitle,
                    subtitle = config.ownerSubtitle,
                    phoneNumber = config.ownerPhone,
                    icon = Icons.Outlined.SupportAgent,
                    onCallClick = { dialPhoneNumber(config.ownerPhone) },
                    onCopyClick = { copyPhoneNumber(config.ownerTitle, config.ownerPhone) },
                    testTagPrefix = "sos_owner"
                )
            }
        }

        // 3. National Emergency Services (Rescue 1122 & Police 15)
        item {
            AwaazStaggeredReveal(index = 4) {
                SosEmergencyContactCard(
                    categoryBadge = "3. NATIONAL EMERGENCY — MEDICAL & RESCUE",
                    title = config.nationalRescueTitle,
                    subtitle = config.nationalRescueSubtitle,
                    phoneNumber = config.nationalRescuePhone,
                    icon = Icons.Outlined.LocalHospital,
                    isHighPriority = true,
                    onCallClick = { dialPhoneNumber(config.nationalRescuePhone) },
                    onCopyClick = { copyPhoneNumber(config.nationalRescueTitle, config.nationalRescuePhone) },
                    testTagPrefix = "sos_rescue_1122"
                )
            }
        }

        item {
            AwaazStaggeredReveal(index = 5) {
                SosEmergencyContactCard(
                    categoryBadge = "3. NATIONAL EMERGENCY — POLICE HELPLINE",
                    title = config.nationalPoliceTitle,
                    subtitle = config.nationalPoliceSubtitle,
                    phoneNumber = config.nationalPolicePhone,
                    icon = Icons.Outlined.Security,
                    isHighPriority = true,
                    onCallClick = { dialPhoneNumber(config.nationalPolicePhone) },
                    onCopyClick = { copyPhoneNumber(config.nationalPoliceTitle, config.nationalPolicePhone) },
                    testTagPrefix = "sos_police_15"
                )
            }
        }

        // Optional: User's Personal Emergency Contact (from Profile private info)
        if (!privateInfo?.emergencyContactPhone.isNullOrBlank()) {
            item {
                AwaazStaggeredReveal(index = 6) {
                    val contactName = privateInfo?.emergencyContactName?.ifBlank { "My Trusted Emergency Contact" }
                        ?: "My Trusted Emergency Contact"
                    val contactPhone = privateInfo?.emergencyContactPhone.orEmpty()
                    SosEmergencyContactCard(
                        categoryBadge = "PERSONAL EMERGENCY CONTACT (PRIVATE)",
                        title = contactName,
                        subtitle = "Saved in your private profile settings",
                        phoneNumber = contactPhone,
                        icon = Icons.Outlined.PersonPin,
                        onCallClick = { dialPhoneNumber(contactPhone) },
                        onCopyClick = { copyPhoneNumber(contactName, contactPhone) },
                        testTagPrefix = "sos_personal_contact"
                    )
                }
            }
        }

        // Peer Help Requests Bridge Card
        item {
            AwaazStaggeredReveal(index = 7) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AwaazIvorySurface,
                    border = BorderStroke(1.dp, AwaazSubtleBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Handshake,
                                contentDescription = null,
                                tint = AwaazTerracotta,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Looking for Peer Academic or Campus Support?",
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = AwaazDeepChocolate
                            )
                        }
                        Text(
                            text = "For non-emergency campus needs — study mentoring, accommodation guidance, or peer assistance — open the Peer Help board.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazMutedBrown
                        )
                        Button(
                            onClick = onOpenPeerHelpRequests,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AwaazEspresso,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sos_open_peer_help_button")
                        ) {
                            Text("Open Peer Help & Assistance Board")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SosEmergencyContactCard(
    categoryBadge: String,
    title: String,
    subtitle: String,
    phoneNumber: String,
    icon: ImageVector,
    isHighPriority: Boolean = false,
    onCallClick: () -> Unit,
    onCopyClick: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        shape = RoundedCornerShape(20.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(
            width = if (isHighPriority) 1.3.dp else 1.dp,
            color = if (isHighPriority) AwaazDangerRed else AwaazSubtleBorder
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isHighPriority) AwaazDangerBg else AwaazPeachSurface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isHighPriority) AwaazDangerRed else AwaazEspresso,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = categoryBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = if (isHighPriority) AwaazDangerRed else AwaazTerracotta
                    )
                    Text(
                        text = title,
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = AwaazMutedBrown
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = phoneNumber,
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = AwaazDeepChocolate
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCopyClick,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("${testTagPrefix}_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy $title number",
                            modifier = Modifier.size(15.dp),
                            tint = AwaazDeepChocolate
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Copy", color = AwaazDeepChocolate)
                    }

                    Button(
                        onClick = onCallClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHighPriority) AwaazDangerRed else AwaazEspresso,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("${testTagPrefix}_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Call,
                            contentDescription = "Call $title",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call")
                    }
                }
            }
        }
    }
}
