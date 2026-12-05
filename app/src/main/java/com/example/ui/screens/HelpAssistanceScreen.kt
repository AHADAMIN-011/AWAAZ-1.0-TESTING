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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HelpOfferEntity
import com.example.data.HelpRequestEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazStatusBadge
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazSuccessGreen
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand

val HELP_CATEGORIES = listOf(
    "All",
    "Academic Assistance",
    "Financial Assistance",
    "General Support",
    "Accommodation Assistance",
    "Other"
)

val HELP_STATUSES = listOf(
    "Pending",
    "Under Review",
    "Approved",
    "Assistance Offered",
    "Resolved"
)

@Composable
fun HelpAssistanceScreen(
    currentUserId: String,
    voiceEnabled: Boolean,
    requests: List<HelpRequestEntity>,
    offersByRequest: Map<String, List<HelpOfferEntity>>,
    autoOpenCreateDialog: Boolean,
    onConsumeAutoOpenCreate: () -> Unit,
    onObserveOffers: (String) -> Unit,
    onSubmitRequest: (String, String, String, String) -> Unit,
    onOfferAssistance: (HelpRequestEntity, String, String) -> Unit,
    onUpdateStatus: (HelpRequestEntity, String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    onOpenStudentProfile: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showCreateRequestDialog by rememberSaveable { mutableStateOf(false) }
    var inspectedRequestId by rememberSaveable { mutableStateOf<String?>(null) }
    var offerTargetRequestId by rememberSaveable { mutableStateOf<String?>(null) }
    var requestToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(autoOpenCreateDialog) {
        if (autoOpenCreateDialog) {
            showCreateRequestDialog = true
            onConsumeAutoOpenCreate()
        }
    }

    LaunchedEffect(inspectedRequestId) {
        val reqId = inspectedRequestId
        if (!reqId.isNullOrBlank()) {
            onObserveOffers(reqId)
        }
    }

    val filteredRequests = requests.filter { req ->
        val matchesCategory = selectedCategory == "All" || req.category == selectedCategory
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            req.title.lowercase().contains(q) ||
            req.situation.lowercase().contains(q) ||
            req.requesterName.lowercase().contains(q)
        matchesCategory && matchesSearch
    }

    val inspectedRequest = requests.firstOrNull { it.id == inspectedRequestId }
    val offerTargetRequest = requests.firstOrNull { it.id == offerTargetRequestId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateRequestDialog = true },
                containerColor = AwaazTerracotta,
                contentColor = AwaazIvorySurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("submit_help_request_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Text(
                        text = "Request Help",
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
                .testTag("help_requests_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AwaazStaggeredReveal(index = 0) {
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
                                text = "Peer Help & Assistance",
                                style = MaterialTheme.typography.displayMedium,
                                color = AwaazDeepChocolate
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search peer help requests...",
                            testTag = "help_search_input"
                        )
                    }
                }
            }

            item {
                AwaazStaggeredReveal(index = 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HELP_CATEGORIES) { cat ->
                            AwaazCategoryChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            if (filteredRequests.isEmpty()) {
                item {
                    AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.VolunteerActivism,
                            title = "No requests yet",
                            subtitle = "Tap 'Request Help' below to submit a peer support request."
                        )
                    }
                }
            } else {
                items(filteredRequests, key = { it.id }) { req ->
                    AwaazStaggeredReveal(index = 2) {
                        HelpRequestCard(
                            currentUserId = currentUserId,
                            request = req,
                            onOpenDetails = { inspectedRequestId = req.id },
                            onOfferHelpClick = { offerTargetRequestId = req.id },
                            onMarkResolvedClick = { onUpdateStatus(req, "Resolved") },
                            onDeleteClick = { requestToDeleteId = req.id }
                        )
                    }
                }
            }
        }
    }

    if (showCreateRequestDialog) {
        SubmitHelpRequestDialog(
            voiceEnabled = voiceEnabled,
            onDismiss = { showCreateRequestDialog = false },
            onFeedback = onFeedback,
            onSubmit = { category, title, situation, urgency ->
                onSubmitRequest(category, title, situation, urgency)
                showCreateRequestDialog = false
            }
        )
    }

    if (inspectedRequest != null) {
        val reqOffers = offersByRequest[inspectedRequest.id].orEmpty()
        HelpRequestDetailDialog(
            currentUserId = currentUserId,
            request = inspectedRequest,
            offers = reqOffers,
            onDismiss = { inspectedRequestId = null },
            onOfferAssistance = {
                val targetId = inspectedRequest.id
                inspectedRequestId = null
                offerTargetRequestId = targetId
            },
            onChangeStatus = { newStatus ->
                onUpdateStatus(inspectedRequest, newStatus)
            },
            onOpenRequesterProfile = {
                val reqUserId = inspectedRequest.requesterId
                inspectedRequestId = null
                onOpenStudentProfile(reqUserId)
            }
        )
    }

    if (offerTargetRequest != null) {
        OfferAssistanceDialog(
            request = offerTargetRequest,
            onDismiss = { offerTargetRequestId = null },
            onSubmitOffer = { msg, contact ->
                onOfferAssistance(offerTargetRequest, msg, contact)
                offerTargetRequestId = null
            }
        )
    }

    if (requestToDeleteId != null) {
        val targetId = requestToDeleteId!!
        AlertDialog(
            onDismissRequest = { requestToDeleteId = null },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Delete Request?",
                    style = MaterialTheme.typography.titleLarge,
                    color = AwaazDeepChocolate
                )
            },
            text = {
                Text(
                    text = "Remove this help request?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazMutedBrown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRequest(targetId)
                        requestToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed)
                ) {
                    Text("Delete", color = AwaazIvorySurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { requestToDeleteId = null }) {
                    Text("Cancel", color = AwaazDeepChocolate)
                }
            }
        )
    }
}

@Composable
private fun HelpRequestCard(
    currentUserId: String,
    request: HelpRequestEntity,
    onOpenDetails: () -> Unit,
    onOfferHelpClick: () -> Unit,
    onMarkResolvedClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isMine = request.requesterId == currentUserId

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
            .testTag("help_request_card_${request.id}"),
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
                    text = request.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazTerracotta
                )
                AwaazStatusBadge(status = request.status)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = request.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = request.situation,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazMutedBrown,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AwaazSubtleBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.requesterName,
                    style = MaterialTheme.typography.labelMedium,
                    color = AwaazDeepChocolate,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isMine) {
                        if (request.status != "Resolved") {
                            OutlinedButton(
                                onClick = onMarkResolvedClick,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, AwaazSuccessGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("resolve_help_request_${request.id}")
                            ) {
                                Text(
                                    text = "Mark Resolved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AwaazSuccessGreen
                                )
                            }
                        }
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete",
                                tint = AwaazDangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else if (request.status != "Resolved") {
                        Button(
                            onClick = onOfferHelpClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("offer_help_button_${request.id}")
                        ) {
                            Text(
                                text = "Offer Help",
                                style = MaterialTheme.typography.labelMedium,
                                color = AwaazIvorySurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpRequestDetailDialog(
    currentUserId: String,
    request: HelpRequestEntity,
    offers: List<HelpOfferEntity>,
    onDismiss: () -> Unit,
    onOfferAssistance: () -> Unit,
    onChangeStatus: (String) -> Unit,
    onOpenRequesterProfile: () -> Unit
) {
    val isMine = request.requesterId == currentUserId

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = request.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazTerracotta
                    )
                    AwaazStatusBadge(status = request.status)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AwaazDeepChocolate
                )
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        text = "${request.requesterName} • ${request.requesterDepartment}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazTerracotta,
                        modifier = Modifier.clickable(onClick = onOpenRequesterProfile)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = request.situation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazDeepChocolate
                    )
                }

                if (isMine) {
                    item {
                        Text(
                            text = "Update Request Status",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazMutedBrown
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(HELP_STATUSES) { statusOption ->
                                AwaazCategoryChip(
                                    label = statusOption,
                                    selected = request.status == statusOption,
                                    onClick = { onChangeStatus(statusOption) }
                                )
                            }
                        }
                    }
                }

                if (offers.isNotEmpty()) {
                    item {
                        Text(
                            text = "Peer Offers (${offers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AwaazDeepChocolate
                        )
                    }
                    items(offers, key = { it.id }) { offer ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AwaazWarmSand
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = offer.helperName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AwaazTerracotta
                                )
                                Text(
                                    text = offer.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazDeepChocolate
                                )
                                Text(
                                    text = offer.contactInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AwaazMutedBrown
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isMine && request.status != "Resolved") {
                Button(
                    onClick = onOfferAssistance,
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                ) {
                    Text("Offer Help", color = AwaazIvorySurface)
                }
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
private fun SubmitHelpRequestDialog(
    voiceEnabled: Boolean,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    val categories = HELP_CATEGORIES.filter { it != "All" }
    var selectedCategory by rememberSaveable { mutableStateOf(categories.first()) }
    var title by rememberSaveable { mutableStateOf("") }
    var situation by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val launchVoice = rememberVoiceInputLauncher(
        promptTitle = "Describe the help you need",
        onTranscribed = { spoken ->
            situation = if (situation.isBlank()) spoken else "$situation $spoken"
        },
        onFeedback = onFeedback
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Request Peer Help",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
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
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_request_title_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = situation,
                        onValueChange = { situation = it; errorMsg = null },
                        label = { Text("Details") },
                        trailingIcon = if (voiceEnabled) {
                            {
                                IconButton(onClick = launchVoice) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = "Voice dictation",
                                        tint = AwaazTerracotta
                                    )
                                }
                            }
                        } else null,
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_request_situation_input")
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
                        title.trim().length < 3 -> errorMsg = "Enter a title."
                        situation.trim().length < 5 -> errorMsg = "Describe your request."
                        else -> onSubmit(selectedCategory, title, situation, "Standard")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_submit_help_button")
            ) {
                Text("Submit", color = AwaazIvorySurface)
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
private fun OfferAssistanceDialog(
    request: HelpRequestEntity,
    onDismiss: () -> Unit,
    onSubmitOffer: (String, String) -> Unit
) {
    var message by rememberSaveable { mutableStateOf("") }
    var contactInfo by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Offer Peer Help",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = AwaazTerracotta
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it; errorMsg = null },
                    label = { Text("How can you help?") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_help_message_input")
                )
                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it },
                    label = { Text("Your Contact Info (Email / Phone)") },
                    singleLine = true,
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
                    if (message.trim().length < 3) {
                        errorMsg = "Please enter a message."
                    } else {
                        onSubmitOffer(message, contactInfo)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_offer_help_button")
            ) {
                Text("Send", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
