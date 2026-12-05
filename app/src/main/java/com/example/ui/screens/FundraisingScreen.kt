package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FundraisingCampaignEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazEspresso
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand

val FUNDRAISING_CATEGORIES = listOf(
    "All",
    "Student semester fee assistance",
    "Medical assistance",
    "Emergency student support",
    "Community initiatives"
)

/**
 * Play-Store-Compliant Campus Mutual Aid & Fundraising Coordination Board.
 * No in-app financial payments or simulated transactions are processed; students publish
 * peer-support coordination notices with direct organizer contact info.
 */
@Composable
fun FundraisingScreen(
    currentUserId: String,
    campaigns: List<FundraisingCampaignEntity>,
    onCreateCampaign: (category: String, title: String, description: String, story: String, organizerContact: String, deadline: String) -> Unit,
    onDeleteCampaign: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var inspectedCampaignId by rememberSaveable { mutableStateOf<String?>(null) }

    fun copyContact(contact: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Organizer Contact", contact))
            onFeedback("Copied organizer contact: $contact")
        } catch (_: Exception) {
            onFeedback("Organizer contact: $contact")
        }
    }

    val filteredCampaigns = campaigns.filter { camp ->
        val matchesCategory = selectedCategory == "All" || camp.category.equals(selectedCategory, ignoreCase = true)
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            camp.title.lowercase().contains(q) ||
            camp.description.lowercase().contains(q) ||
            camp.category.lowercase().contains(q)
        matchesCategory && matchesSearch
    }

    val inspectedCampaign = campaigns.firstOrNull { it.id == inspectedCampaignId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = AwaazTerracotta,
                contentColor = AwaazIvorySurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("create_campaign_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Text(
                        text = "Post Mutual Aid",
                        style = MaterialTheme.typography.labelLarge,
                        color = AwaazIvorySurface
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("fundraising_campaigns_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AwaazStaggeredReveal(index = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = AwaazDeepChocolate
                                )
                            }
                            Text(
                                text = "Mutual Aid & Causes",
                                style = MaterialTheme.typography.displayMedium,
                                color = AwaazDeepChocolate
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = AwaazPeachSurface,
                            border = BorderStroke(1.dp, AwaazSoftPeach)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = AwaazEspresso,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Peer Coordination Board: Connect directly with verified student organizers and university welfare representatives. AWAAZ does not process in-app payments.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazDeepChocolate
                                )
                            }
                        }

                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search mutual aid campaigns...",
                            testTag = "fundraising_search_input"
                        )
                    }
                }
            }

            item {
                AwaazStaggeredReveal(index = 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FUNDRAISING_CATEGORIES) { cat ->
                            AwaazCategoryChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            if (filteredCampaigns.isEmpty()) {
                item {
                    AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = "No mutual aid campaigns yet",
                            subtitle = "Tap 'Post Mutual Aid' to coordinate support for a campus cause."
                        )
                    }
                }
            } else {
                items(filteredCampaigns, key = { it.id }) { campaign ->
                    AwaazStaggeredReveal(index = 2) {
                        MutualAidCampaignCard(
                            currentUserId = currentUserId,
                            campaign = campaign,
                            onOpenDetails = { inspectedCampaignId = campaign.id },
                            onContactOrganizer = { copyContact(campaign.organizerContact) },
                            onDeleteClick = { onDeleteCampaign(campaign.id) }
                        )
                    }
                }
            }
        }
    }

    if (inspectedCampaign != null) {
        CampaignDetailDialog(
            campaign = inspectedCampaign,
            onDismiss = { inspectedCampaignId = null },
            onCopyContact = { copyContact(inspectedCampaign.organizerContact) }
        )
    }

    if (showCreateDialog) {
        CreateCampaignDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { cat, title, desc, story, contact, deadline ->
                onCreateCampaign(cat, title, desc, story, contact, deadline)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun MutualAidCampaignCard(
    currentUserId: String,
    campaign: FundraisingCampaignEntity,
    onOpenDetails: () -> Unit,
    onContactOrganizer: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isMine = campaign.creatorId == currentUserId

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
            .testTag("campaign_card_${campaign.id}"),
        shape = RoundedCornerShape(16.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = campaign.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazTerracotta
                )
                Text(
                    text = campaign.deadlineDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazMutedBrown
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = campaign.description,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazMutedBrown
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AwaazSubtleBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Organizer: ${campaign.creatorName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AwaazDeepChocolate
                    )
                    if (campaign.organizerContact.isNotBlank()) {
                        Text(
                            text = campaign.organizerContact,
                            style = MaterialTheme.typography.labelSmall,
                            color = AwaazMutedBrown
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isMine) {
                        IconButton(onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete campaign",
                                tint = AwaazDangerRed
                            )
                        }
                    }
                    Button(
                        onClick = onContactOrganizer,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Contact Organizer",
                            style = MaterialTheme.typography.labelMedium,
                            color = AwaazIvorySurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampaignDetailDialog(
    campaign: FundraisingCampaignEntity,
    onDismiss: () -> Unit,
    onCopyContact: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Column {
                Text(
                    text = campaign.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazTerracotta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = campaign.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AwaazDeepChocolate
                )
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = AwaazWarmSand
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Organized by ${campaign.creatorName} (${campaign.creatorDepartment})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AwaazDeepChocolate
                            )
                            Text(
                                text = "Contact: ${campaign.organizerContact.ifBlank { "Via campus representative" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AwaazTerracotta
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = "Overview",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = campaign.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazDeepChocolate
                    )
                }
                item {
                    Text(
                        text = "Beneficiary & Coordination Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
                    Text(
                        text = campaign.beneficiaryStory,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazMutedBrown
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCopyContact,
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
            ) {
                Text("Copy Organizer Contact", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AwaazDeepChocolate)
            }
        }
    )
}

@Composable
private fun CreateCampaignDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String) -> Unit
) {
    val categories = FUNDRAISING_CATEGORIES.filter { it != "All" }
    var selectedCategory by rememberSaveable { mutableStateOf(categories.first()) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var story by rememberSaveable { mutableStateOf("") }
    var organizerContact by rememberSaveable { mutableStateOf("") }
    var deadlineInput by rememberSaveable { mutableStateOf("Ongoing") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Post Mutual Aid Cause",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        text = "Cause Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            AwaazCategoryChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("Campaign Title *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campaign_title_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = organizerContact,
                        onValueChange = { organizerContact = it; errorMsg = null },
                        label = { Text("Organizer Contact (Email / Phone / Office) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = deadlineInput,
                        onValueChange = { deadlineInput = it },
                        label = { Text("Timeline / Deadline Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; errorMsg = null },
                        label = { Text("Short Summary *") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campaign_desc_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = story,
                        onValueChange = { story = it },
                        label = { Text("Detailed Story & How Peers Can Help") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (errorMsg != null) {
                    item {
                        Text(
                            text = errorMsg!!,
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
                    when {
                        title.trim().length < 4 -> errorMsg = "Please enter a campaign title."
                        description.trim().length < 8 -> errorMsg = "Please provide a campaign summary."
                        else -> onCreate(
                            selectedCategory,
                            title,
                            description,
                            story.ifBlank { description },
                            organizerContact,
                            deadlineInput
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_create_campaign_button")
            ) {
                Text("Publish Cause", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
