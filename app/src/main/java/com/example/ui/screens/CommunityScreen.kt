package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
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
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CURRENT_USER_ID
import com.example.data.CommunityPostEntity
import com.example.data.PostCommentEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.StudentAvatarBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazSubtleBorder
import com.example.ui.theme.AwaazTerracotta
import com.example.ui.theme.AwaazWarmSand

val COMMUNITY_CATEGORIES = listOf(
    "All",
    "General Discussion",
    "Academics",
    "University Life",
    "Technology",
    "Events",
    "Questions"
)

@Composable
fun CommunityScreen(
    posts: List<CommunityPostEntity>,
    comments: List<PostCommentEntity>,
    highlightedPostId: Long?,
    onConsumeHighlightedPost: () -> Unit,
    onCreatePost: (String, String, String, String?) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddComment: (Long, String) -> Unit,
    onDeletePost: (Long) -> Unit,
    onReportPost: (CommunityPostEntity, String) -> Unit,
    onOpenStudentProfile: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var expandedCommentsPostId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showCreatePostDialog by rememberSaveable { mutableStateOf(false) }
    var postToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    var postToReportId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(highlightedPostId) {
        if (highlightedPostId != null) {
            expandedCommentsPostId = highlightedPostId
            onConsumeHighlightedPost()
        }
    }

    val filteredPosts = posts.filter { post ->
        val matchesCategory = selectedCategory == "All" || post.category == selectedCategory
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            post.title.lowercase().contains(q) ||
            post.content.lowercase().contains(q) ||
            post.authorName.lowercase().contains(q)
        matchesCategory && matchesSearch
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePostDialog = true },
                containerColor = AwaazTerracotta,
                contentColor = AwaazIvorySurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("create_post_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "New Post")
                    Text(
                        text = "New Post",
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
                .testTag("community_posts_list"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                com.example.ui.components.AwaazStaggeredReveal(index = 0) {
                    Column {
                        Text(
                            text = "Community",
                            style = MaterialTheme.typography.displayMedium,
                            color = AwaazDeepChocolate
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search posts...",
                            testTag = "community_search_input"
                        )
                    }
                }
            }

            item {
                com.example.ui.components.AwaazStaggeredReveal(index = 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(COMMUNITY_CATEGORIES) { category ->
                            AwaazCategoryChip(
                                label = category,
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            if (filteredPosts.isEmpty()) {
                item {
                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.Forum,
                            title = "No posts yet",
                            subtitle = "Tap 'New Post' below to start the first discussion."
                        )
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    val postComments = comments.filter { it.postId == post.id }
                    val isCommentsOpen = expandedCommentsPostId == post.id

                    com.example.ui.components.AwaazStaggeredReveal(index = 2) {
                        CommunityPostCard(
                            post = post,
                            comments = postComments,
                            isCommentsExpanded = isCommentsOpen,
                            onToggleComments = {
                                expandedCommentsPostId = if (isCommentsOpen) null else post.id
                            },
                            onToggleLike = { onToggleLike(post) },
                            onAddComment = { commentText -> onAddComment(post.id, commentText) },
                            onDeleteClick = { postToDelete = post.id },
                            onReportClick = { postToReportId = post.id },
                            onAuthorClick = { onOpenStudentProfile(post.authorId) },
                            onCommentAuthorClick = { authorId -> onOpenStudentProfile(authorId) }
                        )
                    }
                }
            }
        }
    }

    if (showCreatePostDialog) {
        CreateCommunityPostDialog(
            onDismiss = { showCreatePostDialog = false },
            onPublish = { category, title, content, imageUri ->
                onCreatePost(category, title, content, imageUri)
                showCreatePostDialog = false
            }
        )
    }

    if (postToDelete != null) {
        val targetId = postToDelete!!
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            containerColor = AwaazCreamBg,
            title = {
                Text(
                    text = "Delete Post?",
                    style = MaterialTheme.typography.titleLarge,
                    color = AwaazDeepChocolate
                )
            },
            text = {
                Text(
                    text = "This post will be removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AwaazMutedBrown
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePost(targetId)
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AwaazDangerRed)
                ) {
                    Text("Delete", color = AwaazIvorySurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) {
                    Text("Cancel", color = AwaazDeepChocolate)
                }
            }
        )
    }

    if (postToReportId != null) {
        val targetPost = posts.firstOrNull { it.id == postToReportId }
        if (targetPost != null) {
            ReportPostDialog(
                onDismiss = { postToReportId = null },
                onConfirmReport = { reason ->
                    onReportPost(targetPost, reason)
                    postToReportId = null
                }
            )
        }
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPostEntity,
    comments: List<PostCommentEntity>,
    isCommentsExpanded: Boolean,
    onToggleComments: () -> Unit,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onCommentAuthorClick: (String) -> Unit
) {
    var commentDraft by rememberSaveable(post.id) { mutableStateOf("") }
    val isMyPost = post.authorId == CURRENT_USER_ID

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("community_post_card_${post.id}"),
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
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onAuthorClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudentAvatarBadge(
                        name = post.authorName,
                        colorHex = if (isMyPost) 0xFFAC4B28 else 0xFF745646,
                        size = 36.dp
                    )
                    Column {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazDeepChocolate
                        )
                        Text(
                            text = "${post.authorDepartment} • ${formatRelativeTime(post.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AwaazMutedBrown
                        )
                    }
                }

                Text(
                    text = post.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AwaazTerracotta
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = AwaazDeepChocolate
            )

            if (!post.imageUri.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = post.imageUri,
                    contentDescription = "Post image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            if (post.isReported) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Reported (${post.reportReason ?: "Moderation"})",
                    style = MaterialTheme.typography.labelSmall,
                    color = AwaazMutedBrown
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = AwaazSubtleBorder)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLike)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("like_post_button_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (post.isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLikedByMe) AwaazTerracotta else AwaazMutedBrown,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${post.likesCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (post.isLikedByMe) AwaazTerracotta else AwaazMutedBrown
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleComments)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("comment_toggle_button_${post.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = AwaazMutedBrown,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${comments.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AwaazMutedBrown
                        )
                    }
                }

                if (isMyPost) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete",
                            tint = AwaazDangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onReportClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("report_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = "Report",
                            tint = if (post.isReported) AwaazTerracotta else AwaazMutedBrown,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isCommentsExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    comments.forEach { comment ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AwaazWarmSand
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AwaazTerracotta,
                                    modifier = Modifier.clickable {
                                        onCommentAuthorClick(comment.authorId)
                                    }
                                )
                                Text(
                                    text = comment.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AwaazDeepChocolate
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Add a comment...") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comment_input_${post.id}")
                        )
                        IconButton(
                            onClick = {
                                if (commentDraft.isNotBlank()) {
                                    onAddComment(commentDraft)
                                    commentDraft = ""
                                }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(AwaazTerracotta)
                                .testTag("send_comment_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCommunityPostDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String?) -> Unit
) {
    val postCategories = COMMUNITY_CATEGORIES.filter { it != "All" }
    var selectedCategory by rememberSaveable { mutableStateOf(postCategories.first()) }
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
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
                text = "New Post",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(postCategories) { cat ->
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
                            .testTag("new_post_title_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it; errorMsg = null },
                        label = { Text("Write your post") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_post_content_input")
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
                    if (!imageUri.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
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
                        title.trim().length < 3 -> errorMsg = "Please enter a title."
                        content.trim().length < 5 -> errorMsg = "Please write a message."
                        else -> onPublish(selectedCategory, title, content, imageUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta),
                modifier = Modifier.testTag("publish_post_confirm_button")
            ) {
                Text("Post", color = AwaazIvorySurface)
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
private fun ReportPostDialog(
    onDismiss: () -> Unit,
    onConfirmReport: (String) -> Unit
) {
    val reasons = listOf(
        "Spam",
        "Inappropriate language",
        "Misleading information",
        "Other"
    )
    var selectedReason by rememberSaveable { mutableStateOf(reasons.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Report Post",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            Column {
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AwaazDeepChocolate
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReport(selectedReason) },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
            ) {
                Text("Report", color = AwaazIvorySurface)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AwaazDeepChocolate)
            }
        }
    )
}
