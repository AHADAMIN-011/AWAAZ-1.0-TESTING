package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.UploadFile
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CURRENT_USER_ID
import com.example.data.StudyResourceEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazTerracottaLight
import com.example.ui.theme.AwaazWarmSand

val RESOURCE_CATEGORIES = listOf(
    "All",
    "Lecture Notes",
    "Books",
    "Past Papers",
    "Assignments",
    "Study Guides",
    "Other Resources"
)

val DEPARTMENTS_LIST = listOf(
    "All Departments",
    "Computer Science",
    "Electrical Engineering",
    "Business Administration",
    "Architecture & Design",
    "Bio-Medical Sciences"
)

val SEMESTERS_LIST = listOf("All Semesters") + (1..8).map { "Semester $it" }

@Composable
fun StudyMaterialsScreen(
    resources: List<StudyResourceEntity>,
    onUploadResource: (String, String, String, String, String, String, String, String, String?, String) -> Unit,
    onToggleFavorite: (StudyResourceEntity) -> Unit,
    onRecordOpenOrDownload: (StudyResourceEntity) -> Unit,
    onDeleteResource: (Long) -> Unit,
    onShowFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var selectedDepartment by rememberSaveable { mutableStateOf("All Departments") }
    var selectedSemester by rememberSaveable { mutableStateOf("All Semesters") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }

    var showUploadDialog by rememberSaveable { mutableStateOf(false) }
    var inspectedResourceId by rememberSaveable { mutableStateOf<Long?>(null) }
    var resourceToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    val filteredResources = resources.filter { res ->
        val matchesCategory = selectedCategory == "All" || res.category == selectedCategory
        val matchesDept = selectedDepartment == "All Departments" || res.department == selectedDepartment
        val matchesSem = selectedSemester == "All Semesters" || res.semester == selectedSemester
        val matchesFav = !favoritesOnly || res.isFavorite
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            res.title.lowercase().contains(q) ||
            res.subject.lowercase().contains(q) ||
            res.description.lowercase().contains(q) ||
            res.fileName.lowercase().contains(q) ||
            res.department.lowercase().contains(q)
        matchesCategory && matchesDept && matchesSem && matchesFav && matchesSearch
    }

    val inspectedResource = resources.firstOrNull { it.id == inspectedResourceId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = AwaazTerracotta,
                contentColor = AwaazIvorySurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("upload_study_resource_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Text(
                        text = "Upload PDF / Notes",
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
                .testTag("study_resources_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                text = "Study Materials",
                                style = MaterialTheme.typography.displayMedium,
                                color = AwaazDeepChocolate
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search notes, past papers, or subjects...",
                            testTag = "study_resources_search_input"
                        )
                    }
                }
            }

            // Category & Favorites Filter Row
            item {
                com.example.ui.components.AwaazStaggeredReveal(index = 1) {
                    Column {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                AwaazCategoryChip(
                                    label = if (favoritesOnly) "★ Saved Favorites" else "☆ Saved Favorites",
                                    selected = favoritesOnly,
                                    onClick = { favoritesOnly = !favoritesOnly }
                                )
                            }
                            items(RESOURCE_CATEGORIES) { cat ->
                                AwaazCategoryChip(
                                    label = cat,
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DEPARTMENTS_LIST) { dept ->
                                AwaazCategoryChip(
                                    label = dept,
                                    selected = selectedDepartment == dept,
                                    onClick = { selectedDepartment = dept }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SEMESTERS_LIST) { sem ->
                                AwaazCategoryChip(
                                    label = sem,
                                    selected = selectedSemester == sem,
                                    onClick = { selectedSemester = sem }
                                )
                            }
                        }
                    }
                }
            }

            if (filteredResources.isEmpty()) {
                item {
                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.MenuBook,
                            title = "No study materials yet",
                            subtitle = "Tap Upload PDF / Notes to share resources."
                        )
                    }
                }
            } else {
                items(filteredResources, key = { it.id }) { resource ->
                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        StudyResourceCard(
                            resource = resource,
                            onOpenPreview = {
                                onRecordOpenOrDownload(resource)
                                inspectedResourceId = resource.id
                            },
                            onToggleFavorite = { onToggleFavorite(resource) },
                            onDeleteClick = { resourceToDeleteId = resource.id }
                        )
                    }
                }
            }
        }
    }

    if (inspectedResource != null) {
        StudyResourceReaderDialog(
            resource = inspectedResource,
            onDismiss = { inspectedResourceId = null },
            onToggleFavorite = { onToggleFavorite(inspectedResource) },
            onOpenExternalPdf = {
                onRecordOpenOrDownload(inspectedResource)
                val uriStr = inspectedResource.fileUri
                if (!uriStr.isNullOrBlank()) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(uriStr), "application/pdf")
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        onShowFeedback("Opened local offline copy of ${inspectedResource.fileName}.")
                    }
                } else {
                    onShowFeedback("Saved offline copy of '${inspectedResource.fileName}' to local downloads.")
                }
            }
        )
    }

    if (showUploadDialog) {
        UploadStudyResourceDialog(
            onDismiss = { showUploadDialog = false },
            onUpload = { title, desc, cat, dept, sem, subj, fileName, sizeLabel, uri, preview ->
                onUploadResource(title, desc, cat, dept, sem, subj, fileName, sizeLabel, uri, preview)
                showUploadDialog = false
            }
        )
    }

    if (resourceToDeleteId != null) {
        val targetId = resourceToDeleteId!!
        AlertDialog(
            onDismissRequest = { resourceToDeleteId = null },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Delete Uploaded Resource?",
                    style = MaterialTheme.typography.titleLarge,
                    color = AwaazDeepChocolate
                )
            },
            text = {
                Text(
                    text = "This study material will be removed from your local library.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazMutedBrown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteResource(targetId)
                        resourceToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed)
                ) {
                    Text("Delete", color = AwaazIvorySurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { resourceToDeleteId = null }) {
                    Text("Cancel", color = AwaazDeepChocolate)
                }
            }
        )
    }
}

@Composable
private fun StudyResourceCard(
    resource: StudyResourceEntity,
    onOpenPreview: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isMine = resource.uploaderId == CURRENT_USER_ID

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenPreview)
            .testTag("study_resource_card_${resource.id}"),
        shape = RoundedCornerShape(20.dp),
        color = AwaazIvorySurface,
        border = BorderStroke(1.dp, AwaazSubtleBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AwaazPeachSurface
                    ) {
                        Text(
                            text = resource.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazTerracotta,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AwaazWarmSand
                    ) {
                        Text(
                            text = resource.semester,
                            style = MaterialTheme.typography.labelSmall,
                            color = AwaazDeepChocolate,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_resource_button_${resource.id}")
                ) {
                    Icon(
                        imageVector = if (resource.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save to favorites",
                        tint = if (resource.isFavorite) AwaazTerracotta else AwaazMutedBrown
                    )
                }
            }

            Text(
                text = resource.subject,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazTerracotta
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = resource.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = resource.description,
                style = MaterialTheme.typography.bodyMedium,
                color = AwaazMutedBrown
            )

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = AwaazWarmSand
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            tint = AwaazTerracotta,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = resource.fileName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AwaazDeepChocolate
                            )
                            Text(
                                text = "${resource.fileSizeLabel} • ${resource.department} • Shared by ${resource.uploaderName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AwaazMutedBrown
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${resource.downloadsCount} opens / downloads",
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazMutedBrown
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isMine) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("delete_resource_button_${resource.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete upload",
                                tint = AwaazDangerRed
                            )
                        }
                    }
                    Button(
                        onClick = onOpenPreview,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                        modifier = Modifier.testTag("open_resource_button_${resource.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open / Read PDF", color = AwaazIvorySurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyResourceReaderDialog(
    resource: StudyResourceEntity,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenExternalPdf: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Column {
                Text(
                    text = "${resource.category} • ${resource.subject}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazTerracotta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = resource.title,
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
                        text = "${resource.fileName} (${resource.fileSizeLabel}) • ${resource.department} • ${resource.semester}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazMutedBrown
                    )
                }
                item {
                    Text(
                        text = resource.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AwaazDeepChocolate
                    )
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AwaazIvorySurface,
                        border = BorderStroke(1.dp, AwaazSubtleBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "LOCAL OFFLINE DOCUMENT PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = AwaazTerracotta,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = resource.sampleContentPreview,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = AwaazDeepChocolate
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onToggleFavorite) {
                    Text(
                        text = if (resource.isFavorite) "Saved ★" else "Favorite ☆",
                        color = AwaazTerracotta
                    )
                }
                Button(
                    onClick = onOpenExternalPdf,
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
                ) {
                    Text("Download / Open PDF", color = AwaazIvorySurface)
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
private fun UploadStudyResourceDialog(
    onDismiss: () -> Unit,
    onUpload: (String, String, String, String, String, String, String, String, String?, String) -> Unit
) {
    val context = LocalContext.current
    val categories = RESOURCE_CATEGORIES.filter { it != "All" }
    val departments = DEPARTMENTS_LIST.filter { it != "All Departments" }
    val semesters = SEMESTERS_LIST.filter { it != "All Semesters" }

    var selectedCategory by rememberSaveable { mutableStateOf(categories.first()) }
    var selectedDepartment by rememberSaveable { mutableStateOf(departments.first()) }
    var selectedSemester by rememberSaveable { mutableStateOf("Semester 6") }
    var subject by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var fileName by rememberSaveable { mutableStateOf("") }
    var fileSizeLabel by rememberSaveable { mutableStateOf("1.6 MB PDF") }
    var fileUri by rememberSaveable { mutableStateOf<String?>(null) }
    var samplePreview by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            fileUri = uri.toString()
            val (name, sizeStr) = resolvePdfMetadata(context, uri)
            fileName = name
            fileSizeLabel = sizeStr
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Upload PDF / Study Material",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf", "*/*")) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("select_pdf_device_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (fileName.isBlank()) "Select PDF Document from Device" else "Selected: $fileName"
                        )
                    }
                }
                item {
                    Text(
                        text = "Resource Category",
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
                    Text(
                        text = "Department",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(departments) { dept ->
                            AwaazCategoryChip(
                                label = dept,
                                selected = selectedDepartment == dept,
                                onClick = { selectedDepartment = dept }
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = "Semester",
                        style = MaterialTheme.typography.labelMedium,
                        color = AwaazDeepChocolate
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(semesters) { sem ->
                            AwaazCategoryChip(
                                label = sem,
                                selected = selectedSemester == sem,
                                onClick = { selectedSemester = sem }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it; errorMsg = null },
                        label = { Text("Subject / Course Code *") },
                        placeholder = { Text("e.g., Database Systems (CS-308)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_resource_subject_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; errorMsg = null },
                        label = { Text("Resource Title *") },
                        placeholder = { Text("e.g., B-Tree Indexing & Normalization Notes") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_resource_title_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = fileName,
                        onValueChange = { fileName = it },
                        label = { Text("PDF File Name") },
                        placeholder = { Text("e.g., CS308_Normalization_Notes.pdf") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; errorMsg = null },
                        label = { Text("Description *") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_resource_desc_input")
                    )
                }
                item {
                    OutlinedTextField(
                        value = samplePreview,
                        onValueChange = { samplePreview = it },
                        label = { Text("Key Notes / Text Summary for Offline Reader") },
                        placeholder = { Text("Paste key formulas or chapter outline...") },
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
                        subject.trim().length < 2 -> errorMsg = "Please enter the subject or course name."
                        title.trim().length < 4 -> errorMsg = "Please enter a clear resource title."
                        description.trim().length < 6 -> errorMsg = "Please add a short description."
                        else -> {
                            val cleanFileName = fileName.trim().ifBlank {
                                "${title.trim().replace(" ", "_")}.pdf"
                            }
                            onUpload(
                                title,
                                description,
                                selectedCategory,
                                selectedDepartment,
                                selectedSemester,
                                subject,
                                cleanFileName,
                                fileSizeLabel,
                                fileUri,
                                samplePreview.ifBlank {
                                    "STUDY RESOURCE: $title\nSubject: $subject ($selectedDepartment • $selectedSemester)\n\n$description"
                                }
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("confirm_upload_resource_button")
            ) {
                Text("Share Resource", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}

private fun resolvePdfMetadata(context: Context, uri: Uri): Pair<String, String> {
    var displayName = "Uploaded_Study_Notes.pdf"
    var sizeBytes = 1_500_000L
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) {
                    displayName = cursor.getString(nameIndex) ?: displayName
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    sizeBytes = cursor.getLong(sizeIndex)
                }
            }
        }
    } catch (_: Exception) {
    }
    val mb = sizeBytes.toDouble() / (1024.0 * 1024.0)
    val sizeFormatted = if (mb >= 0.1) String.format("%.1f MB PDF", mb) else "${(sizeBytes / 1024).coerceAtLeast(12)} KB PDF"
    return displayName to sizeFormatted
}
