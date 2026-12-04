package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CURRENT_USER_ID
import com.example.data.StudentProfileEntity
import com.example.ui.components.AwaazBottomNavigationBar
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.FundraisingScreen
import com.example.ui.screens.HelpAssistanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LostFoundScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.StudyMaterialsScreen
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazTheme
import com.example.viewmodel.AwaazDestination
import com.example.viewmodel.AwaazViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AwaazTheme {
                AwaazApp()
            }
        }
    }
}

@Composable
fun AwaazApp(
    viewModel: AwaazViewModel = viewModel()
) {
    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val comments by viewModel.comments.collectAsStateWithLifecycle()
    val lostFoundItems by viewModel.lostFoundItems.collectAsStateWithLifecycle()
    val helpRequests by viewModel.helpRequests.collectAsStateWithLifecycle()
    val helpOffers by viewModel.helpOffers.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val contributions by viewModel.contributions.collectAsStateWithLifecycle()
    val studyResources by viewModel.studyResources.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()

    val inspectedProfileId by viewModel.inspectedProfileId.collectAsStateWithLifecycle()
    val autoOpenHelpDialog by viewModel.openCreateHelpDialogOnArrival.collectAsStateWithLifecycle()
    val autoOpenLostFoundDialog by viewModel.openCreateLostFoundDialogOnArrival.collectAsStateWithLifecycle()
    val selectedPostIdFromHome by viewModel.selectedPostIdFromHome.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AwaazCreamBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = AwaazDeepChocolate,
                    contentColor = AwaazIvorySurface
                )
            }
        },
        bottomBar = {
            AwaazBottomNavigationBar(
                currentDestination = currentDestination,
                onNavigate = { destination -> viewModel.navigateTo(destination) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val slideOffset: (Int) -> Int = { fullWidth ->
                        if (forward) fullWidth / 7 else -fullWidth / 7
                    }
                    val exitOffset: (Int) -> Int = { fullWidth ->
                        if (forward) -fullWidth / 9 else fullWidth / 9
                    }
                    (slideInHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        initialOffsetX = slideOffset
                    ) + fadeIn(
                        animationSpec = tween(240, easing = FastOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.985f,
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    )).togetherWith(
                        slideOutHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            targetOffsetX = exitOffset
                        ) + fadeOut(
                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                        )
                    )
                },
                label = "awaaz_destination_animated_content"
            ) { destination ->
                when (destination) {
                    AwaazDestination.HOME -> {
                        HomeScreen(
                            currentUser = currentUser,
                            posts = posts,
                            helpRequests = helpRequests,
                            campaigns = campaigns,
                            studyResources = studyResources,
                            lostFoundItems = lostFoundItems,
                            announcements = announcements,
                            onNavigate = { viewModel.navigateTo(it) },
                            onGetHelpNowClick = { viewModel.triggerGetHelpNow() },
                            onReportProblemClick = { viewModel.triggerReportLostOrProblem() },
                            onOpenPostFromHome = { postId -> viewModel.openCommunityPostDetail(postId) },
                            onOpenOwnProfile = { viewModel.openStudentProfile(CURRENT_USER_ID) },
                            onMarkAnnouncementRead = { viewModel.markAnnouncementRead(it) }
                        )
                    }

                    AwaazDestination.COMMUNITY -> {
                        CommunityScreen(
                            posts = posts,
                            comments = comments,
                            highlightedPostId = selectedPostIdFromHome,
                            onConsumeHighlightedPost = { viewModel.consumeSelectedPostFromHome() },
                            onCreatePost = { category, title, content, imageUri ->
                                viewModel.createCommunityPost(category, title, content, imageUri)
                            },
                            onToggleLike = { viewModel.toggleLikePost(it) },
                            onAddComment = { postId, content ->
                                viewModel.addCommentToPost(postId, content)
                            },
                            onDeletePost = { viewModel.deletePost(it) },
                            onReportPost = { post, reason -> viewModel.reportPost(post, reason) },
                            onOpenStudentProfile = { studentId ->
                                viewModel.openStudentProfile(studentId)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.LOST_FOUND -> {
                        LostFoundScreen(
                            items = lostFoundItems,
                            autoOpenCreateDialog = autoOpenLostFoundDialog,
                            onConsumeAutoOpenCreate = { viewModel.consumeCreateLostFoundTrigger() },
                            onCreateItem = { type, title, desc, cat, date, loc, uri, contact ->
                                viewModel.createLostFoundListing(
                                    type, title, desc, cat, date, loc, uri, contact
                                )
                            },
                            onToggleResolved = { viewModel.toggleLostFoundResolved(it) },
                            onDeleteItem = { viewModel.deleteLostFoundListing(it) },
                            onOpenStudentProfile = { studentId ->
                                viewModel.openStudentProfile(studentId)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.HELP -> {
                        HelpAssistanceScreen(
                            requests = helpRequests,
                            offers = helpOffers,
                            autoOpenCreateDialog = autoOpenHelpDialog,
                            onConsumeAutoOpenCreate = { viewModel.consumeCreateHelpTrigger() },
                            onSubmitRequest = { category, title, situation, urgency ->
                                viewModel.submitHelpRequest(category, title, situation, urgency)
                            },
                            onOfferAssistance = { req, msg, contact ->
                                viewModel.offerHelpToRequest(req, msg, contact)
                            },
                            onUpdateStatus = { req, newStatus ->
                                viewModel.changeHelpRequestStatus(req, newStatus)
                            },
                            onDeleteRequest = { viewModel.deleteHelpRequest(it) },
                            onOpenStudentProfile = { studentId ->
                                viewModel.openStudentProfile(studentId)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.MORE -> {
                        MoreHubScreen(
                            currentUser = currentUser,
                            userPosts = posts.filter { it.authorId == CURRENT_USER_ID },
                            userLostFound = lostFoundItems.filter { it.reporterId == CURRENT_USER_ID },
                            userHelpRequests = helpRequests.filter { it.requesterId == CURRENT_USER_ID },
                            userResources = studyResources.filter { it.uploaderId == CURRENT_USER_ID },
                            onUpdateProfile = { name, dept, sem, bio, email, roll, avatarUri ->
                                viewModel.updateCurrentUserProfile(
                                    name, dept, sem, bio, email, roll, avatarUri
                                )
                            },
                            onNavigate = { viewModel.navigateTo(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.FUNDRAISING -> {
                        FundraisingScreen(
                            campaigns = campaigns,
                            contributions = contributions,
                            onCreateCampaign = { cat, title, desc, story, goal, deadline ->
                                viewModel.createFundraisingCampaign(
                                    cat, title, desc, story, goal, deadline
                                )
                            },
                            onSimulateContribution = { campaign, amount, note ->
                                viewModel.simulateCampaignContribution(campaign, amount, note)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.STUDY_MATERIALS -> {
                        StudyMaterialsScreen(
                            resources = studyResources,
                            onUploadResource = { title, desc, cat, dept, sem, subj, fileName, sizeLabel, uri, preview ->
                                viewModel.uploadStudyResource(
                                    title, desc, cat, dept, sem, subj, fileName, sizeLabel, uri, preview
                                )
                            },
                            onToggleFavorite = { viewModel.toggleFavoriteResource(it) },
                            onRecordOpenOrDownload = { viewModel.recordResourceOpenOrDownload(it) },
                            onDeleteResource = { viewModel.deleteStudyResource(it) },
                            onShowFeedback = { viewModel.showFeedback(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.PROFILE -> {
                        val targetProfile = profiles.firstOrNull { it.id == inspectedProfileId }
                            ?: currentUser
                            ?: StudentProfileEntity(
                                id = CURRENT_USER_ID,
                                name = "Zainab Tariq",
                                department = "Computer Science",
                                semester = "Semester 6",
                                bio = "Peer mentor, open-source study note curator, and organizer at the Campus Mutual Aid Collective.",
                                avatarColorHex = 0xFFAC4B28,
                                email = "zainab.tariq@university.edu",
                                rollNumber = "CS-2023-084"
                            )

                        StudentProfileScreen(
                            inspectedProfile = targetProfile,
                            isCurrentUser = targetProfile.id == CURRENT_USER_ID,
                            userPosts = posts.filter { it.authorId == targetProfile.id },
                            userLostFound = lostFoundItems.filter { it.reporterId == targetProfile.id },
                            userHelpRequests = helpRequests.filter { it.requesterId == targetProfile.id },
                            userResources = studyResources.filter { it.uploaderId == targetProfile.id },
                            onUpdateProfile = { name, dept, sem, bio, email, roll, avatarUri ->
                                viewModel.updateCurrentUserProfile(
                                    name, dept, sem, bio, email, roll, avatarUri
                                )
                            },
                            onNavigateToSection = { viewModel.navigateTo(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                }
            }
        }
    }
}
