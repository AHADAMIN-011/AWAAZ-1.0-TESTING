package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AwaazSuccessStory
import com.example.data.CampusFoodShop
import com.example.data.OnlineCommunityUser
import com.example.ui.components.AwaazUserAvatar
import com.example.ui.components.awaazBounceClick
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazBrandBrown
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazOnlineGreen
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazSuccessBg
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.OutfitFamily

// ============================================================================
// 5. LIVE COMMUNITY BAR (Directly under Hero Banner)
// ============================================================================

@Composable
fun AwaazLiveCommunityBar(
    onlineUsers: List<OnlineCommunityUser>,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("live_community_bar"),
        shape = RoundedCornerShape(22.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AwaazOnlineGreen)
                    )
                    Text(
                        text = "Live Community",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = AwaazDeepChocolate
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = AwaazSuccessBg
                ) {
                    Text(
                        text = "${onlineUsers.size} online now",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = AwaazOnlineGreen,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("live_community_count")
                    )
                }
            }

            if (onlineUsers.isEmpty()) {
                Text(
                    text = "You are connected to AWAAZ Live Campus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazMutedBrown,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.testTag("live_community_avatar_row")
                ) {
                    items(onlineUsers, key = { it.id }) { member ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(54.dp)
                                .awaazBounceClick { onUserClick(member.id) }
                        ) {
                            Box(modifier = Modifier.size(44.dp)) {
                                AwaazUserAvatar(
                                    name = member.name,
                                    photoUrl = member.photoUrl,
                                    colorHex = member.avatarColorHex,
                                    size = 44.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(AwaazIvorySurface)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(AwaazOnlineGreen)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = member.name.split(" ").firstOrNull() ?: member.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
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

// ============================================================================
// 6. MOOD CHECK-IN CARD ("How is your mood today?", Option 1 under Live Community Bar)
// ============================================================================

private data class MoodOptionItem(
    val key: String,
    val emoji: String,
    val label: String
)

private val MOOD_OPTIONS = listOf(
    MoodOptionItem("Calm", "😌", "Calm"),
    MoodOptionItem("Good", "🙂", "Good"),
    MoodOptionItem("Okay", "😐", "Okay"),
    MoodOptionItem("Anxious", "😟", "Anxious"),
    MoodOptionItem("Low", "😔", "Low")
)

@Composable
fun AwaazMoodCheckInCard(
    selectedMood: String?,
    onSelectMood: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(186.dp)
            .testTag("mood_check_in_card"),
        shape = RoundedCornerShape(22.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(0.9.dp, AwaazSubtleBorder),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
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
                            .background(if (selectedMood != null) AwaazOnlineGreen else AwaazTerracotta)
                    )
                    Text(
                        text = if (selectedMood != null) "CHECKED IN TODAY" else "DAILY CHECK-IN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                            fontSize = 10.sp
                        ),
                        color = if (selectedMood != null) AwaazOnlineGreen else AwaazTerracotta
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "How is your mood today?",
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp,
                    lineHeight = 20.sp,
                    color = AwaazDeepChocolate
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = if (selectedMood != null) {
                        "Feeling $selectedMood today"
                    } else {
                        "Tap a mood to check in"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp
                    ),
                    color = AwaazMutedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MOOD_OPTIONS.forEach { mood ->
                    val isSelected = selectedMood.equals(mood.key, ignoreCase = true)
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) AwaazEspresso else AwaazPeachSurface,
                        animationSpec = tween(200),
                        label = "mood_bg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (isSelected) Color.White else AwaazDeepChocolate,
                        animationSpec = tween(200),
                        label = "mood_text"
                    )

                    Surface(
                        modifier = Modifier
                            .awaazBounceClick { onSelectMood(mood.key) }
                            .testTag("mood_option_${mood.key.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = chipBg,
                        border = BorderStroke(
                            0.8.dp,
                            if (isSelected) AwaazEspresso else AwaazSoftPeach
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = mood.emoji,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = mood.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = chipText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 7. FOOD HUB SECTION (Campus Food Shops + Menu Order Request + Open in Google Maps)
// ============================================================================

@Composable
fun AwaazFoodHubSection(
    shops: List<CampusFoodShop>,
    recentOrdersCount: Int,
    onPlaceOrderRequest: (shop: CampusFoodShop, items: List<String>, notes: String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var orderingShop by remember { mutableStateOf<CampusFoodShop?>(null) }

    fun openShopInGoogleMaps(shop: CampusFoodShop) {
        val query = shop.mapQuery.ifBlank { "${shop.name} ${shop.locationLabel}" }
        val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        try {
            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
            context.startActivity(mapIntent)
        } catch (_: Exception) {
            try {
                val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
                onFeedback("Could not open Maps application.")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("home_food_hub_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Food Hub",
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = AwaazDeepChocolate
            )
            Text(
                text = if (recentOrdersCount > 0) {
                    "${shops.size} campus shops • $recentOrdersCount order(s)"
                } else {
                    "${shops.size} campus shops"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                color = AwaazMutedBrown
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("food_hub_card"),
            shape = RoundedCornerShape(22.dp),
            color = AwaazIvorySurface,
            border = BorderStroke(0.9.dp, AwaazSubtleBorder),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                shops.forEachIndexed { index, shop ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("food_shop_item_${shop.id}"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = AwaazPeachSurface,
                                    border = BorderStroke(0.8.dp, AwaazSoftPeach)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Restaurant,
                                            contentDescription = null,
                                            tint = AwaazEspresso,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(
                                        text = shop.name,
                                        fontFamily = OutfitFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = AwaazDeepChocolate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${shop.locationLabel} • ${shop.phoneNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AwaazMutedBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Menu & Order Request button
                            Surface(
                                modifier = Modifier
                                    .awaazBounceClick { orderingShop = shop }
                                    .testTag("food_shop_order_${shop.id}"),
                                shape = RoundedCornerShape(50),
                                color = AwaazEspresso
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShoppingBag,
                                        contentDescription = "Order from ${shop.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Menu & Order",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }

                            // Open in Google Maps Intent button
                            Surface(
                                modifier = Modifier
                                    .awaazBounceClick { openShopInGoogleMaps(shop) }
                                    .testTag("food_shop_maps_${shop.id}"),
                                shape = RoundedCornerShape(50),
                                color = AwaazPeachSurface,
                                border = BorderStroke(0.8.dp, AwaazSoftPeach)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Map,
                                        contentDescription = "Open ${shop.name} in Google Maps",
                                        tint = AwaazEspresso,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Open in Maps",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AwaazEspresso
                                    )
                                }
                            }

                            // Call button
                            Surface(
                                modifier = Modifier.awaazBounceClick {
                                    try {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${shop.phoneNumber}"))
                                        )
                                    } catch (_: Exception) {
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = AwaazPeachSurface,
                                border = BorderStroke(0.8.dp, AwaazSoftPeach)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = "Call ${shop.name}",
                                        tint = AwaazEspresso,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Call",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AwaazEspresso
                                    )
                                }
                            }
                        }
                    }

                    if (index < shops.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.7.dp,
                            color = AwaazSubtleBorder
                        )
                    }
                }
            }
        }
    }

    val targetShop = orderingShop
    if (targetShop != null) {
        val selectedItems = remember(targetShop.id) { mutableStateListOf<String>() }
        var notes by rememberSaveable(targetShop.id) { mutableStateOf("") }
        val menuList = targetShop.menuItems.ifEmpty {
            listOf(
                "Student Special Meal Box (PKR 320)",
                "Fresh Chai / Cold Drink (PKR 100)",
                "Grilled Chicken Wrap (PKR 260)"
            )
        }

        AlertDialog(
            onDismissRequest = { orderingShop = null },
            containerColor = AwaazCreamBg,
            title = {
                Column {
                    Text(
                        text = targetShop.name,
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = "${targetShop.locationLabel} • ${targetShop.phoneNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AwaazMutedBrown
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select menu items to place a campus order request:",
                        style = MaterialTheme.typography.bodySmall,
                        color = AwaazDeepChocolate,
                        fontWeight = FontWeight.SemiBold
                    )
                    menuList.forEach { menuItem ->
                        val isChecked = selectedItems.contains(menuItem)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (isChecked) selectedItems.remove(menuItem)
                                    else selectedItems.add(menuItem)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) selectedItems.add(menuItem)
                                    else selectedItems.remove(menuItem)
                                }
                            )
                            Text(
                                text = menuItem,
                                style = MaterialTheme.typography.bodySmall,
                                color = AwaazDeepChocolate
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Pickup / Department Note (Optional)") },
                        placeholder = { Text("e.g., Pickup in 15 mins near CS block") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { openShopInGoogleMaps(targetShop) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open ${targetShop.name} in Google Maps")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPlaceOrderRequest(targetShop, selectedItems.toList(), notes)
                        orderingShop = null
                    },
                    enabled = selectedItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AwaazEspresso,
                        contentColor = Color.White
                    )
                ) {
                    Text("Place Order Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { orderingShop = null }) {
                    Text("Cancel", color = AwaazMutedBrown)
                }
            }
        )
    }
}

// ============================================================================
// 9. STORIES SECTION (At the very end of the Home page)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AwaazStoriesSection(
    stories: List<AwaazSuccessStory>,
    currentUserDepartmentRole: String,
    voiceEnabled: Boolean,
    onShareStory: (title: String, storyText: String, role: String) -> Unit,
    onReportStory: (story: AwaazSuccessStory, reason: String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showShareStoryDialog by rememberSaveable { mutableStateOf(false) }
    var showAllStoriesSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedStory by remember { mutableStateOf<AwaazSuccessStory?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("home_stories_section"),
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .awaazBounceClick { showShareStoryDialog = true }
                        .testTag("share_story_button"),
                    shape = RoundedCornerShape(50),
                    color = AwaazPeachSurface,
                    border = BorderStroke(0.9.dp, AwaazSoftPeach)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = "Post story",
                            tint = AwaazEspresso,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Post story",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = AwaazEspresso
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .awaazBounceClick { showAllStoriesSheet = true }
                        .padding(vertical = 4.dp)
                        .testTag("stories_see_all_button")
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
        }

        if (stories.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .awaazBounceClick { showShareStoryDialog = true },
                shape = RoundedCornerShape(22.dp),
                color = AwaazIvorySurface,
                border = BorderStroke(0.9.dp, AwaazSubtleBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Share how AWAAZ helped you",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = AwaazDeepChocolate
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Be the first to post a student support story for your campus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AwaazMutedBrown
                    )
                }
            }
        } else {
            stories.take(2).forEachIndexed { index, story ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .awaazBounceClick { inspectedStory = story }
                        .testTag(if (index == 0) "featured_community_story_card" else "story_card_${story.id}"),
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
                                text = story.tag,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = AwaazMutedBrown
                            )
                            Text(
                                text = story.title,
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                color = AwaazDeepChocolate,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "By ${story.authorName} • ${formatRelativeTime(story.timestamp)}",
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

    if (showShareStoryDialog) {
        var titleInput by rememberSaveable { mutableStateOf("") }
        var storyInput by rememberSaveable { mutableStateOf("") }
        var roleInput by rememberSaveable { mutableStateOf(currentUserDepartmentRole) }

        val launchStoryVoice = rememberVoiceInputLauncher(
            promptTitle = "Speak your AWAAZ story",
            onTranscribed = { spoken ->
                storyInput = if (storyInput.isBlank()) spoken else "$storyInput $spoken"
            },
            onFeedback = onFeedback
        )

        AlertDialog(
            onDismissRequest = { showShareStoryDialog = false },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Share Your AWAAZ Story",
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = AwaazDeepChocolate
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Inspire fellow students by sharing how AWAAZ or a peer helped you on campus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AwaazMutedBrown
                    )
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Story Headline") },
                        placeholder = { Text("e.g., Found a study group before finals") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_title_input")
                    )
                    OutlinedTextField(
                        value = roleInput,
                        onValueChange = { roleInput = it },
                        label = { Text("Department / Semester") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storyInput,
                        onValueChange = { storyInput = it },
                        label = { Text("How AWAAZ helped you") },
                        trailingIcon = if (voiceEnabled) {
                            {
                                IconButton(onClick = launchStoryVoice) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = "Voice Dictation",
                                        tint = AwaazTerracotta
                                    )
                                }
                            }
                        } else null,
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_body_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleInput.isNotBlank() && storyInput.isNotBlank()) {
                            onShareStory(titleInput, storyInput, roleInput)
                            showShareStoryDialog = false
                        }
                    },
                    enabled = titleInput.isNotBlank() && storyInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AwaazEspresso,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("submit_story_button")
                ) {
                    Text("Post Story")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareStoryDialog = false }) {
                    Text("Cancel", color = AwaazMutedBrown)
                }
            }
        )
    }

    val readingStory = inspectedStory
    if (readingStory != null) {
        AlertDialog(
            onDismissRequest = { inspectedStory = null },
            containerColor = AwaazCreamBg,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = readingStory.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = AwaazTerracotta,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = readingStory.title,
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = AwaazDeepChocolate
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = readingStory.storyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = "Shared by ${readingStory.authorName} (${readingStory.authorRole}) • ${formatRelativeTime(readingStory.timestamp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AwaazMutedBrown
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectedStory = null }) {
                    Text("Close", color = AwaazEspresso, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onReportStory(readingStory, "Inappropriate or misleading story")
                        inspectedStory = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flag,
                        contentDescription = null,
                        tint = AwaazMutedBrown,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", color = AwaazMutedBrown)
                }
            }
        )
    }

    if (showAllStoriesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllStoriesSheet = false },
            containerColor = AwaazCreamBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "All Student Success Stories",
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            color = AwaazDeepChocolate
                        )
                        Text(
                            text = "${stories.size} stories shared by the AWAAZ community",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazMutedBrown
                        )
                    }

                    Surface(
                        modifier = Modifier.awaazBounceClick {
                            showAllStoriesSheet = false
                            showShareStoryDialog = true
                        },
                        shape = RoundedCornerShape(50),
                        color = AwaazEspresso
                    ) {
                        Text(
                            text = "Post story",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(stories, key = { it.id }) { story ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = AwaazIvorySurface,
                            border = BorderStroke(0.9.dp, AwaazSubtleBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = story.tag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AwaazTerracotta
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = formatRelativeTime(story.timestamp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AwaazMutedBrown
                                        )
                                        IconButton(
                                            onClick = {
                                                onReportStory(story, "Flagged from stories list")
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Flag,
                                                contentDescription = "Report story",
                                                tint = AwaazMutedBrown,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = story.title,
                                    fontFamily = OutfitFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = AwaazDeepChocolate
                                )
                                Text(
                                    text = story.storyText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        lineHeight = 18.sp
                                    ),
                                    color = AwaazDeepChocolate
                                )
                                Text(
                                    text = "— ${story.authorName} • ${story.authorRole}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = AwaazBrandBrown
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
