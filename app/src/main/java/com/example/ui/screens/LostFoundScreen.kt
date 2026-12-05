package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.LostFoundItemEntity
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
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand

val LOST_FOUND_CATEGORIES = listOf(
    "All",
    "University ID Cards",
    "Books",
    "Electronics",
    "Bags",
    "Keys",
    "Other Items"
)

@Composable
fun LostFoundScreen(
    currentUserId: String,
    items: List<LostFoundItemEntity>,
    autoOpenCreateDialog: Boolean,
    onConsumeAutoOpenCreate: () -> Unit,
    onCreateItem: (String, String, String, String, String, String, String?, String) -> Unit,
    onToggleResolved: (LostFoundItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
    onOpenStudentProfile: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var activeTabType by rememberSaveable { mutableStateOf("LOST") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var inspectedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var itemToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(autoOpenCreateDialog) {
        if (autoOpenCreateDialog) {
            showCreateDialog = true
            onConsumeAutoOpenCreate()
        }
    }

    val filteredItems = items.filter { item ->
        val matchesTab = item.type == activeTabType
        val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            item.title.lowercase().contains(q) ||
            item.location.lowercase().contains(q) ||
            item.category.lowercase().contains(q)
        matchesTab && matchesCategory && matchesSearch
    }

    val inspectedItem = items.firstOrNull { it.id == inspectedItemId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = AwaazTerracotta,
                contentColor = AwaazIvorySurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("report_lost_found_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Text(
                        text = if (activeTabType == "LOST") "Report Lost" else "Report Found",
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
                .testTag("lost_found_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AwaazStaggeredReveal(index = 0) {
                    Column {
                        Text(
                            text = "Lost & Found",
                            style = MaterialTheme.typography.displayMedium,
                            color = AwaazDeepChocolate
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(AwaazWarmSand)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LostFoundTabPill(
                                label = "Lost Items",
                                selected = activeTabType == "LOST",
                                onClick = { activeTabType = "LOST" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_lost_items")
                            )
                            LostFoundTabPill(
                                label = "Found Items",
                                selected = activeTabType == "FOUND",
                                onClick = { activeTabType = "FOUND" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_found_items")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search items or locations...",
                            testTag = "lost_found_search_input"
                        )
                    }
                }
            }

            item {
                AwaazStaggeredReveal(index = 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LOST_FOUND_CATEGORIES) { category ->
                            AwaazCategoryChip(
                                label = category,
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.Inventory2,
                            title = "No items listed",
                            subtitle = "Tap below to report a ${if (activeTabType == "LOST") "lost" else "found"} item."
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    AwaazStaggeredReveal(index = 2) {
                        LostFoundItemCard(
                            item = item,
                            onClick = { inspectedItemId = item.id }
                        )
                    }
                }
            }
        }
    }

    if (inspectedItem != null) {
        LostFoundDetailDialog(
            currentUserId = currentUserId,
            item = inspectedItem,
            onDismiss = { inspectedItemId = null },
            onToggleResolved = { onToggleResolved(inspectedItem) },
            onDelete = {
                val targetId = inspectedItem.id
                inspectedItemId = null
                itemToDeleteId = targetId
            },
            onOpenReporterProfile = {
                val rId = inspectedItem.reporterId
                inspectedItemId = null
                onOpenStudentProfile(rId)
            }
        )
    }

    if (showCreateDialog) {
        CreateLostFoundDialog(
            initialType = activeTabType,
            onDismiss = { showCreateDialog = false },
            onCreate = { type, title, desc, cat, date, loc, uri, contact ->
                activeTabType = type
                onCreateItem(type, title, desc, cat, date, loc, uri, contact)
                showCreateDialog = false
            }
        )
    }

    if (itemToDeleteId != null) {
        val targetId = itemToDeleteId!!
        AlertDialog(
            onDismissRequest = { itemToDeleteId = null },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Delete Listing?",
                    style = MaterialTheme.typography.titleLarge,
                    color = AwaazDeepChocolate
                )
            },
            text = {
                Text(
                    text = "Remove this item from Lost & Found?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazMutedBrown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(targetId)
                        itemToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed)
                ) {
                    Text("Delete", color = AwaazIvorySurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteId = null }) {
                    Text("Cancel", color = AwaazDeepChocolate)
                }
            }
        )
    }
}

@Composable
private fun LostFoundTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) AwaazTerracotta else AwaazWarmSand,
        animationSpec = androidx.compose.animation.core.tween(220),
        label = "lf_tab_bg"
    )
    val textColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) AwaazIvorySurface else AwaazDeepChocolate,
        animationSpec = androidx.compose.animation.core.tween(220),
        label = "lf_tab_text"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

@Composable
private fun LostFoundItemCard(
    item: LostFoundItemEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lost_found_card_${item.id}"),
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
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazTerracotta,
                    fontWeight = FontWeight.SemiBold
                )
                if (item.resolved) {
                    AwaazStatusBadge(status = "Resolved")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = AwaazMutedBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = AwaazTerracotta,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${item.location} • ${item.dateString}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazDeepChocolate
                )
            }
        }
    }
}

@Composable
private fun LostFoundDetailDialog(
    currentUserId: String,
    item: LostFoundItemEntity,
    onDismiss: () -> Unit,
    onToggleResolved: () -> Unit,
    onDelete: () -> Unit,
    onOpenReporterProfile: () -> Unit
) {
    val isMine = item.reporterId == currentUserId

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = AwaazTerracotta
                )
                AwaazStatusBadge(status = if (item.resolved) "Resolved" else item.type)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AwaazDeepChocolate
                )
                if (!item.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUri,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazDeepChocolate
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AwaazWarmSand
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Location: ${item.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazDeepChocolate,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Date: ${item.dateString}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazDeepChocolate
                        )
                        Text(
                            text = "Reported by: ${item.reporterName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazTerracotta,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable(onClick = onOpenReporterProfile)
                        )
                        Text(
                            text = "Contact: ${item.reporterContact}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazMutedBrown
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isMine) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDelete,
                        border = BorderStroke(1.dp, AwaazDangerRed)
                    ) {
                        Text("Delete", color = AwaazDangerRed)
                    }
                    Button(
                        onClick = onToggleResolved,
                        colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                    ) {
                        Text(
                            text = if (item.resolved) "Reopen" else "Mark Resolved",
                            color = AwaazIvorySurface
                        )
                    }
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                ) {
                    Text("Close", color = AwaazIvorySurface)
                }
            }
        },
        dismissButton = {
            if (isMine) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = AwaazDeepChocolate)
                }
            }
        }
    )
}

@Composable
private fun CreateLostFoundDialog(
    initialType: String,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, String?, String) -> Unit
) {
    val itemCategories = LOST_FOUND_CATEGORIES.filter { it != "All" }
    var type by rememberSaveable { mutableStateOf(initialType) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(itemCategories.first()) }
    var dateString by rememberSaveable { mutableStateOf("Today") }
    var location by rememberSaveable { mutableStateOf("") }
    var contact by rememberSaveable { mutableStateOf("") }
    var imageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = if (type == "LOST") "Report Lost Item" else "Report Found Item",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AwaazCategoryChip(
                            label = "Lost",
                            selected = type == "LOST",
                            onClick = { type = "LOST" }
                        )
                        AwaazCategoryChip(
                            label = "Found",
                            selected = type == "FOUND",
                            onClick = { type = "FOUND" }
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(itemCategories) { cat ->
                            AwaazCategoryChip(
                                label = cat,
                                selected = category == cat,
                                onClick = { category = cat }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("Item Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lost_found_title_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it; errorMsg = null },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lost_found_location_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = dateString,
                        onValueChange = { dateString = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; errorMsg = null },
                        label = { Text("Description") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lost_found_desc_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact Info") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (imageUri == null) "Add Photo" else "Change Photo")
                    }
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
                        title.trim().length < 2 -> errorMsg = "Enter an item title."
                        location.trim().isEmpty() -> errorMsg = "Enter a location."
                        else -> onCreate(
                            type,
                            title,
                            description.ifBlank { title },
                            category,
                            dateString.ifBlank { "Today" },
                            location,
                            imageUri,
                            contact
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("submit_lost_found_button")
            ) {
                Text("Save", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
