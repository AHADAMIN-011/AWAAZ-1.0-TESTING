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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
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
import androidx.compose.runtime.remember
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
import com.example.data.CommunityPostEntity
import com.example.data.PostCommentEntity
import com.example.ui.components.AwaazCategoryChip
import com.example.ui.components.AwaazEmptyState
import com.example.ui.components.AwaazPillSearchBar
import com.example.ui.components.AwaazStaggeredReveal
import com.example.ui.components.AwaazUserAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDangerRed
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazMutedBrown
import com.example.ui.theme.AwaazPeachSurface
import com.example.ui.theme.AwaazSoftPeach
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

private data class ReportTargetInfo(
    val targetType: String, // "POST" or "COMMENT"
    val targetId: String,
    val parentPostId: String = "",
    val targetAuthorId: String,
    val targetAuthorName: String,
    val snippet: String
)

@Composable
fun CommunityScreen(
    currentUserId: String,
    blockedUids: List<String>,
    hiddenTargetIds: Set<String>,
    voiceEnabled: Boolean,
    posts: List<CommunityPostEntity>,
    commentsByPost: Map<String, List<PostCommentEntity>>,
    highlightedPostId: String?,
    onConsumeHighlightedPost: () -> Unit,
    onObserveComments: (String) -> Unit,
    onCreatePost: (String, String, String, String?) -> Unit,
    onToggleLike: (CommunityPostEntity) -> Unit,
    onAddComment: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    onDeleteComment: (String, String) -> Unit,
    onReportContent: (targetType: String, targetId: String, parentPostId: String, targetAuthorId: String, snippet: String, reason: String) -> Unit,
    onToggleBlockUser: (targetUid: String, targetName: String) -> Unit,
    onOpenStudentProfile: (String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var expandedCommentsPostId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreatePostDialog by rememberSaveable { mutableStateOf(false) }
    var showGuidelinesDialog by rememberSaveable { mutableStateOf(false) }
    var postToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var reportTarget by remember { mutableStateOf<ReportTargetInfo?>(null) }

    LaunchedEffect(highlightedPostId) {
        if (!highlightedPostId.isNullOrBlank()) {
            expandedCommentsPostId = highlightedPostId
            onObserveComments(highlightedPostId)
            onConsumeHighlightedPost()
        }
    }

    val filteredPosts = posts.filter { post ->
        val notBlocked = !blockedUids.contains(post.authorId)
        val notHidden = !hiddenTargetIds.contains(post.id)
        val matchesCategory = selectedCategory == "All" || post.category == selectedCategory
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            post.title.lowercase().contains(q) ||
            post.content.lowercase().contains(q) ||
            post.authorName.lowercase().contains(q)
        notBlocked && notHidden && matchesCategory && matchesSearch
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AwaazStaggeredReveal(index = 0) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Community",
                                style = MaterialTheme.typography.displayMedium,
                                color = AwaazDeepChocolate
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showGuidelinesDialog = true }
                                    .testTag("community_guidelines_button"),
                                shape = RoundedCornerShape(50),
                                color = AwaazPeachSurface,
                                border = BorderStroke(0.9.dp, AwaazSoftPeach)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Gavel,
                                        contentDescription = "Community Guidelines",
                                        tint = AwaazTerracotta,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Guidelines",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AwaazTerracotta
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AwaazPillSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search campus discussions...",
                            testTag = "community_search_input"
                        )
                    }
                }
            }

            item {
                AwaazStaggeredReveal(index = 1) {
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
                    AwaazStaggeredReveal(index = 2) {
                        AwaazEmptyState(
                            icon = Icons.Outlined.Forum,
                            title = "No posts yet",
                            subtitle = "Tap 'New Post' below to start the first discussion."
                        )
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    val rawComments = commentsByPost[post.id].orEmpty()
                    val visibleComments = rawComments.filter { c ->
                        !blockedUids.contains(c.authorId) && !hiddenTargetIds.contains(c.id)
                    }
                    val isCommentsOpen = expandedCommentsPostId == post.id

                    LaunchedEffect(isCommentsOpen, post.id) {
                        if (isCommentsOpen) {
                            onObserveComments(post.id)
                        }
                    }

                    AwaazStaggeredReveal(index = 2) {
                        CommunityPostCard(
                            currentUserId = currentUserId,
                            post = post,
                            comments = visibleComments,
                            isCommentsExpanded = isCommentsOpen,
                            onToggleComments = {
                                val nextOpen = !isCommentsOpen
                                expandedCommentsPostId = if (nextOpen) post.id else null
                                if (nextOpen) onObserveComments(post.id)
                            },
                            onToggleLike = { onToggleLike(post) },
                            onAddComment = { commentText -> onAddComment(post.id, commentText) },
                            onDeletePostClick = { postToDelete = post.id },
                            onDeleteCommentClick = { commentId -> onDeleteComment(post.id, commentId) },
                            onReportPostClick = {
                                reportTarget = ReportTargetInfo(
                                    targetType = "POST",
                                    targetId = post.id,
                                    targetAuthorId = post.authorId,
                                    targetAuthorName = post.authorName,
                                    snippet = "${post.title}: ${post.content}"
                                )
                            },
                            onReportCommentClick = { comment ->
                                reportTarget = ReportTargetInfo(
                                    targetType = "COMMENT",
                                    targetId = comment.id,
                                    parentPostId = post.id,
                                    targetAuthorId = comment.authorId,
                                    targetAuthorName = comment.authorName,
                                    snippet = comment.content
                                )
                            },
                            onBlockAuthorClick = {
                                onToggleBlockUser(post.authorId, post.authorName)
                            },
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
            voiceEnabled = voiceEnabled,
            onDismiss = { showCreatePostDialog = false },
            onFeedback = onFeedback,
            onPublish = { category, title, content, imageUri ->
                onCreatePost(category, title, content, imageUri)
                showCreatePostDialog = false
            }
        )
    }

    if (showGuidelinesDialog) {
        CommunityGuidelinesDialog(onDismiss = { showGuidelinesDialog = false })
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
                    text = "This post will be permanently removed from the campus community.",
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

    val activeReportTarget = reportTarget
    if (activeReportTarget != null) {
        ReportContentDialog(
            targetAuthorName = activeReportTarget.targetAuthorName,
            onDismiss = { reportTarget = null },
            onConfirmReport = { reason, blockAuthor ->
                onReportContent(
                    activeReportTarget.targetType,
                    activeReportTarget.targetId,
                    activeReportTarget.parentPostId,
                    activeReportTarget.targetAuthorId,
                    activeReportTarget.snippet,
                    reason
                )
                if (blockAuthor && activeReportTarget.targetAuthorId != currentUserId) {
                    onToggleBlockUser(
                        activeReportTarget.targetAuthorId,
                        activeReportTarget.targetAuthorName
                    )
                }
                reportTarget = null
            }
        )
    }
}

@Composable
private fun CommunityPostCard(
    currentUserId: String,
    post: CommunityPostEntity,
    comments: List<PostCommentEntity>,
    isCommentsExpanded: Boolean,
    onToggleComments: () -> Unit,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeletePostClick: () -> Unit,
    onDeleteCommentClick: (String) -> Unit,
    onReportPostClick: () -> Unit,
    onReportCommentClick: (PostCommentEntity) -> Unit,
    onBlockAuthorClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onCommentAuthorClick: (String) -> Unit
) {
    var commentDraft by rememberSaveable(post.id) { mutableStateOf("") }
    val isMyPost = post.authorId == currentUserId
    val isLikedByMe = post.likedByUids.contains(currentUserId)
    val displayCommentsCount = maxOf(post.commentsCount, comments.size)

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
                    AwaazUserAvatar(
                        name = post.authorName,
                        photoUrl = post.authorAvatarUrl,
                        colorHex = post.authorAvatarColorHex,
                        size = 38.dp
                    )
                    Column {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AwaazDeepChocolate
                        )
                        Text(
                            text = "${post.authorDepartment} • ${formatRelativeTime(post.createdAtMillis)}",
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
                            imageVector = if (isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLikedByMe) AwaazTerracotta else AwaazMutedBrown,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${post.likesCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLikedByMe) AwaazTerracotta else AwaazMutedBrown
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
                            text = "$displayCommentsCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = AwaazMutedBrown
                        )
                    }
                }

                if (isMyPost) {
                    IconButton(
                        onClick = onDeletePostClick,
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onReportPostClick,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("report_post_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Flag,
                                contentDescription = "Report post",
                                tint = AwaazMutedBrown,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onBlockAuthorClick,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("block_author_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Block,
                                contentDescription = "Block user",
                                tint = AwaazMutedBrown,
                                modifier = Modifier.size(17.dp)
                            )
                        }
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
                        val isMyComment = comment.authorId == currentUserId
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AwaazWarmSand
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AwaazUserAvatar(
                                    name = comment.authorName,
                                    photoUrl = comment.authorAvatarUrl,
                                    colorHex = comment.authorAvatarColorHex,
                                    size = 28.dp,
                                    onClick = { onCommentAuthorClick(comment.authorId) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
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
                                if (isMyComment) {
                                    IconButton(
                                        onClick = { onDeleteCommentClick(comment.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete comment",
                                            tint = AwaazDangerRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onReportCommentClick(comment) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Flag,
                                            contentDescription = "Report comment",
                                            tint = AwaazMutedBrown,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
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
    voiceEnabled: Boolean,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit,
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

    val launchPostVoice = rememberVoiceInputLauncher(
        promptTitle = "Dictate your community post",
        onTranscribed = { spoken ->
            content = if (content.isBlank()) spoken else "$content $spoken"
        },
        onFeedback = onFeedback
    )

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
                        trailingIcon = if (voiceEnabled) {
                            {
                                IconButton(onClick = launchPostVoice) {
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
private fun ReportContentDialog(
    targetAuthorName: String,
    onDismiss: () -> Unit,
    onConfirmReport: (reason: String, blockAuthor: Boolean) -> Unit
) {
    val reasons = listOf(
        "Spam or promotional content",
        "Harassment or offensive language",
        "Misleading campus information",
        "Self-harm or safety concern",
        "Other"
    )
    var selectedReason by rememberSaveable { mutableStateOf(reasons.first()) }
    var alsoBlockAuthor by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "Report Content",
                style = MaterialTheme.typography.titleLarge,
                color = AwaazDeepChocolate
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Reported items are hidden from your feed immediately and sent to AWAAZ moderators.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazMutedBrown
                )
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason }
                            .padding(vertical = 3.dp),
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
                HorizontalDivider(color = AwaazSubtleBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { alsoBlockAuthor = !alsoBlockAuthor }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = alsoBlockAuthor,
                        onCheckedChange = { alsoBlockAuthor = it }
                    )
                    Text(
                        text = "Also block $targetAuthorName",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AwaazDeepChocolate
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReport(selectedReason, alsoBlockAuthor) },
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
            ) {
                Text("Submit Report", color = AwaazIvorySurface)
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
fun CommunityGuidelinesDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AwaazCreamBg,
        title = {
            Text(
                text = "AWAAZ Community Guidelines",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = AwaazDeepChocolate
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. Respect & Empathy: Treat every student with dignity. Harassment, bullying, hate speech, or personal attacks are strictly prohibited.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazDeepChocolate
                )
                Text(
                    text = "2. Academic Integrity: Share legitimate study notes, past papers, and guides. Do not post active exam leaks or plagiarized material.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazDeepChocolate
                )
                Text(
                    text = "3. Privacy Protection: Never post another student's private phone number, address, or ID card details without their consent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazDeepChocolate
                )
                Text(
                    text = "4. Reporting & Blocking: Use the Flag icon on any post, comment, or story to report violations or block abusive accounts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AwaazDeepChocolate
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AwaazTerracotta)
            ) {
                Text("I Understand", color = AwaazIvorySurface)
            }
        }
    )
}
