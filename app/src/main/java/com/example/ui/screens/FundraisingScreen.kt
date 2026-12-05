package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CampaignContributionEntity
import com.example.data.FundraisingCampaignEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.AwaazSimulatedDemoNotice
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazSuccessBg
import com.example.ui.theme.AwaazSuccessGreen
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand

val FUNDRAISING_CATEGORIES = listOf(
    "All",
    "Student semester fee assistance",
    "Medical assistance",
    "Emergency student support",
    "Community initiatives"
)

@Composable
fun FundraisingScreen(
    campaigns: List<FundraisingCampaignEntity>,
    contributions: List<CampaignContributionEntity>,
    onCreateCampaign: (String, String, String, String, Double, String) -> Unit,
    onSimulateContribution: (FundraisingCampaignEntity, Double, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var inspectedCampaignId by rememberSaveable { mutableStateOf<Long?>(null) }
    var contributeTargetCampaignId by rememberSaveable { mutableStateOf<Long?>(null) }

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
    val contributeTargetCampaign = campaigns.firstOrNull { it.id == contributeTargetCampaignId }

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
                        text = "Start Campaign",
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                com.example.ui.components.AwaazStaggeredReveal(index = 0) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = AwaazDeepChocolate
                                )
                            }
                            Text(
                                text = "Fundraising",
                                style = MaterialTheme.typography.displayMedium,
                                color = AwaazDeepChocolate
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search campaigns...",
                            testTag = "fundraising_search_input"
                        )
                    }
                }
            }

            item {
                com.example.ui.components.AwaazStaggeredReveal(index = 1) {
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
                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = "No campaigns yet",
                            subtitle = "Tap Start Campaign to create a fundraising campaign."
                        )
                    }
                }
            } else {
                items(filteredCampaigns, key = { it.id }) { campaign ->
                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        FundraisingCampaignCard(
                            campaign = campaign,
                            onOpenDetails = { inspectedCampaignId = campaign.id },
                            onSimulateContributionClick = { contributeTargetCampaignId = campaign.id }
                        )
                    }
                }
            }
        }
    }

    if (inspectedCampaign != null) {
        val campaignContributions = contributions.filter { it.campaignId == inspectedCampaign.id }
        CampaignDetailDialog(
            campaign = inspectedCampaign,
            contributions = campaignContributions,
            onDismiss = { inspectedCampaignId = null },
            onContributeClick = {
                val id = inspectedCampaign.id
                inspectedCampaignId = null
                contributeTargetCampaignId = id
            }
        )
    }

    if (contributeTargetCampaign != null) {
        SimulateContributionDialog(
            campaign = contributeTargetCampaign,
            onDismiss = { contributeTargetCampaignId = null },
            onConfirmDemoContribution = { amount, note ->
                onSimulateContribution(contributeTargetCampaign, amount, note)
                contributeTargetCampaignId = null
            }
        )
    }

    if (showCreateDialog) {
        CreateCampaignDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { cat, title, desc, story, goal, deadline ->
                onCreateCampaign(cat, title, desc, story, goal, deadline)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun FundraisingCampaignCard(
    campaign: FundraisingCampaignEntity,
    onOpenDetails: () -> Unit,
    onSimulateContributionClick: () -> Unit
) {
    val progress = (campaign.raisedAmount / campaign.goalAmount).toFloat().coerceIn(0f, 1f)
    val percent = ((campaign.raisedAmount / campaign.goalAmount) * 100).toInt()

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

            Spacer(modifier = Modifier.height(12.dp))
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PKR ${campaign.raisedAmount.toInt()} / ${campaign.goalAmount.toInt()} ($percent%)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazDeepChocolate
                )
                Button(
                    onClick = onSimulateContributionClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("simulate_contribute_button_${campaign.id}")
                ) {
                    Text(
                        text = "Contribute",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazIvorySurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CampaignDetailDialog(
    campaign: FundraisingCampaignEntity,
    contributions: List<CampaignContributionEntity>,
    onDismiss: () -> Unit,
    onContributeClick: () -> Unit
) {
    val progress = (campaign.raisedAmount / campaign.goalAmount).toFloat().coerceIn(0f, 1f)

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
                    AwaazSimulatedDemoNotice(
                        text = "Simulated Campaign Verification: Organized by ${campaign.creatorName} (${campaign.creatorDepartment})."
                    )
                }
                item {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = AwaazTerracotta,
                        trackColor = AwaazWarmSand,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "PKR ${campaign.raisedAmount.toInt()} raised of PKR ${campaign.goalAmount.toInt()} • ${campaign.supportersCount} supporters",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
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
                        text = "Beneficiary & Impact Story",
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
                item {
                    Text(
                        text = "Recent Simulated Demo Contributions (${contributions.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AwaazDeepChocolate
                    )
                }
                if (contributions.isEmpty()) {
                    item {
                        Text(
                            text = "No simulated contributions logged in this session yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazMutedBrown
                        )
                    }
                } else {
                    items(contributions, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AwaazWarmSand
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.contributorName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AwaazDeepChocolate
                                    )
                                    Text(
                                        text = "PKR ${item.amount.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AwaazTerracotta
                                    )
                                }
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazMutedBrown
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onContributeClick,
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
            ) {
                Text("Simulate Contribution", color = AwaazIvorySurface)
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
private fun SimulateContributionDialog(
    campaign: FundraisingCampaignEntity,
    onDismiss: () -> Unit,
    onConfirmDemoContribution: (Double, String) -> Unit
) {
    val presetAmounts = listOf(500, 1000, 2500, 5000)
    var amountInput by rememberSaveable { mutableStateOf("1000") }
    var noteInput by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Simulate Demo Contribution",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AwaazSimulatedDemoNotice(
                    text = "DEMO TRANSACTION ONLY: No real money or payment details are processed. This updates the campaign progress bar locally."
                )
                Text(
                    text = campaign.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazDeepChocolate
                )
                Text(
                    text = "Quick Select Demo Amount (PKR):",
                    style = MaterialTheme.typography.labelMedium,
                    color = AwaazMutedBrown
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presetAmounts) { amt ->
                        AwaazCategoryChip(
                            label = "PKR $amt",
                            selected = amountInput == amt.toString(),
                            onClick = {
                                amountInput = amt.toString()
                                errorMsg = null
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                    label = { Text("Simulated Amount (PKR) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("demo_contribution_amount_input")
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Message of Encouragement (Optional)") },
                    placeholder = { Text("e.g., Wishing you all the best this semester!") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = AwaazDangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = amountInput.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        errorMsg = "Please enter a valid positive demo amount."
                    } else {
                        onConfirmDemoContribution(parsed, noteInput)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_demo_contribution_button")
            ) {
                Text("Confirm Demo Pledge", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}

@Composable
private fun CreateCampaignDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Double, String) -> Unit
) {
    val categories = FUNDRAISING_CATEGORIES.filter { it != "All" }
    var selectedCategory by rememberSaveable { mutableStateOf(categories.first()) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var story by rememberSaveable { mutableStateOf("") }
    var goalInput by rememberSaveable { mutableStateOf("50000") }
    var deadlineInput by rememberSaveable { mutableStateOf("21 Days Left") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Create Demo Fundraising Campaign",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    AwaazSimulatedDemoNotice(
                        text = "Campaign verification is simulated locally for this offline prototype."
                    )
                }
                item {
                    Text(
                        text = "Campaign Cause",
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
                        value = goalInput,
                        onValueChange = { goalInput = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                        label = { Text("Fundraising Goal (PKR) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campaign_goal_input")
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
                        label = { Text("Detailed Beneficiary / Community Story") },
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
                    val goal = goalInput.toDoubleOrNull()
                    when {
                        title.trim().length < 4 -> errorMsg = "Please enter a campaign title."
                        goal == null || goal < 1000 -> errorMsg = "Please enter a goal amount of at least PKR 1,000."
                        description.trim().length < 8 -> errorMsg = "Please provide a campaign summary."
                        else -> onCreate(
                            selectedCategory,
                            title,
                            description,
                            story.ifBlank { description },
                            goal,
                            deadlineInput
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_create_campaign_button")
            ) {
                Text("Launch Campaign", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
