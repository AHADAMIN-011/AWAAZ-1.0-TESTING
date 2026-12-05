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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.UserProfile
import com.example.ui.components.AwaazBottomNavigationBar
import com.example.ui.screens.AwaazAuthScreen
import com.example.ui.screens.AwaazOnboardingScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.FundraisingScreen
import com.example.ui.screens.HelpAssistanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LostFoundScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SosEmergencyScreen
import com.example.ui.screens.StudyMaterialsScreen
import com.example.ui.screens.performAwaazSignOut
import com.example.ui.theme.AwaazCreamBg
import com.example.ui.theme.AwaazDeepChocolate
import com.example.ui.theme.AwaazIvorySurface
import com.example.ui.theme.AwaazTheme
import com.example.viewmodel.AwaazDestination
import com.example.viewmodel.AwaazViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseApp.initializeApp(this)
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } catch (_: Exception) {
        }
        enableEdgeToEdge()
        setContent {
            AwaazTheme {
                AwaazRootGate()
            }
        }
    }
}

@Composable
fun AwaazRootGate() {
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val activeUser = firebaseUser
    if (activeUser == null) {
        AwaazAuthScreen()
    } else {
        val uid = activeUser.uid
        val context = LocalContext.current
        val databaseId = remember { context.getString(R.string.firestore_database_id) }

        // Gate the entire app behind key(uid) + viewModel(key = uid) so user switches get fresh listeners
        key(uid) {
            val viewModel: AwaazViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        AwaazViewModel(
                            appContext = context.applicationContext,
                            currentUserId = uid,
                            databaseId = databaseId,
                            initialDisplayName = activeUser.displayName.orEmpty(),
                            initialEmail = activeUser.email.orEmpty(),
                            initialPhotoUrl = activeUser.photoUrl?.toString().orEmpty()
                        )
                    }
                }
            )
            AwaazAuthenticatedApp(
                viewModel = viewModel,
                googleEmail = activeUser.email.orEmpty(),
                googleDisplayName = activeUser.displayName.orEmpty()
            )
        }
    }
}

@Composable
fun AwaazAuthenticatedApp(
    viewModel: AwaazViewModel,
    googleEmail: String,
    googleDisplayName: String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Presence lifecycle observer: marks user online on ON_RESUME and offline on ON_STOP
    DisposableEffect(lifecycleOwner, viewModel.currentUserId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.updateOnlinePresence(true)
                Lifecycle.Event.ON_STOP -> viewModel.updateOnlinePresence(false)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val privateInfo by viewModel.privateInfo.collectAsStateWithLifecycle()
    val isInitialProfileLoaded by viewModel.isInitialProfileLoaded.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val onlineUsers by viewModel.onlineUsers.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val commentsByPost by viewModel.commentsByPost.collectAsStateWithLifecycle()
    val lostFoundItems by viewModel.lostFoundItems.collectAsStateWithLifecycle()
    val helpRequests by viewModel.helpRequests.collectAsStateWithLifecycle()
    val offersByRequest by viewModel.offersByRequest.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val studyResources by viewModel.studyResources.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val foodShops by viewModel.foodShops.collectAsStateWithLifecycle()
    val userOrders by viewModel.userOrders.collectAsStateWithLifecycle()
    val emergencyContacts by viewModel.emergencyContacts.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val hiddenTargetIds by viewModel.hiddenTargetIds.collectAsStateWithLifecycle()
    val inspectedProfile by viewModel.inspectedProfile.collectAsStateWithLifecycle()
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

    val profile = currentUser
    if (isInitialProfileLoaded && profile != null && !profile.onboardingDone) {
        AwaazOnboardingScreen(
            initialName = profile.name.ifBlank { googleDisplayName },
            initialGender = profile.gender,
            initialDepartment = profile.department,
            initialSemester = profile.semester,
            onCompleteOnboarding = { name, gender, dept, sem ->
                viewModel.completeOnboarding(name, gender, dept, sem)
            }
        )
        return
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
                        val blocked = currentUser?.blockedUids.orEmpty()
                        HomeScreen(
                            currentUser = currentUser,
                            onlineUsers = onlineUsers.filter { !blocked.contains(it.id) },
                            foodShops = foodShops,
                            userOrders = userOrders,
                            stories = stories.filter {
                                !blocked.contains(it.authorId) && !hiddenTargetIds.contains(it.id)
                            },
                            hasPlayedWelcomeSound = { viewModel.hasPlayedWelcomeSound() },
                            markWelcomeSoundPlayed = { viewModel.markWelcomeSoundPlayed() },
                            onSelectMood = { mood -> viewModel.recordMoodCheckIn(mood) },
                            onPlaceFoodOrder = { shop, items, notes ->
                                viewModel.placeFoodOrderRequest(shop, items, notes)
                            },
                            onShareStory = { title, storyText, role ->
                                viewModel.shareSuccessStory(title, storyText, role)
                            },
                            onReportStory = { story, reason ->
                                viewModel.reportContent(
                                    targetType = "STORY",
                                    targetId = story.id,
                                    targetAuthorId = story.authorId,
                                    targetSnippet = "${story.title}: ${story.storyText}",
                                    reason = reason
                                )
                            },
                            onNavigate = { viewModel.navigateTo(it) },
                            onTalkNowSosClick = { viewModel.navigateTo(AwaazDestination.SOS) },
                            onOpenOwnProfile = { viewModel.openStudentProfile(viewModel.currentUserId) },
                            onOpenStudentProfile = { uid -> viewModel.openStudentProfile(uid) },
                            onFeedback = { viewModel.showFeedback(it) }
                        )
                    }

                    AwaazDestination.SOS -> {
                        SosEmergencyScreen(
                            config = emergencyContacts,
                            privateInfo = privateInfo,
                            onOpenPeerHelpRequests = { viewModel.navigateTo(AwaazDestination.HELP) },
                            onFeedback = { viewModel.showFeedback(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.COMMUNITY -> {
                        CommunityScreen(
                            currentUserId = viewModel.currentUserId,
                            blockedUids = currentUser?.blockedUids.orEmpty(),
                            hiddenTargetIds = hiddenTargetIds,
                            voiceEnabled = currentUser?.voiceEnabled ?: true,
                            posts = posts,
                            commentsByPost = commentsByPost,
                            highlightedPostId = selectedPostIdFromHome,
                            onConsumeHighlightedPost = { viewModel.consumeSelectedPostFromHome() },
                            onObserveComments = { postId -> viewModel.observeCommentsForPost(postId) },
                            onCreatePost = { category, title, content, imageUri ->
                                viewModel.createCommunityPost(category, title, content, imageUri)
                            },
                            onToggleLike = { viewModel.toggleLikePost(it) },
                            onAddComment = { postId, content ->
                                viewModel.addCommentToPost(postId, content)
                            },
                            onDeletePost = { viewModel.deletePost(it) },
                            onDeleteComment = { postId, commentId ->
                                viewModel.deleteComment(postId, commentId)
                            },
                            onReportContent = { type, id, parentPostId, authorId, snippet, reason ->
                                viewModel.reportContent(type, id, parentPostId, authorId, snippet, reason)
                            },
                            onToggleBlockUser = { targetUid, targetName ->
                                viewModel.toggleBlockUser(targetUid, targetName)
                            },
                            onOpenStudentProfile = { studentId ->
                                viewModel.openStudentProfile(studentId)
                            },
                            onFeedback = { viewModel.showFeedback(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.LOST_FOUND -> {
                        LostFoundScreen(
                            currentUserId = viewModel.currentUserId,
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
                            currentUserId = viewModel.currentUserId,
                            voiceEnabled = currentUser?.voiceEnabled ?: true,
                            requests = helpRequests,
                            offersByRequest = offersByRequest,
                            autoOpenCreateDialog = autoOpenHelpDialog,
                            onConsumeAutoOpenCreate = { viewModel.consumeCreateHelpTrigger() },
                            onObserveOffers = { reqId -> viewModel.observeOffersForHelpRequest(reqId) },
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
                            onFeedback = { viewModel.showFeedback(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.FUNDRAISING -> {
                        FundraisingScreen(
                            currentUserId = viewModel.currentUserId,
                            campaigns = campaigns,
                            onCreateCampaign = { cat, title, desc, story, contact, deadline ->
                                viewModel.createMutualAidCampaign(
                                    cat, title, desc, story, contact, deadline
                                )
                            },
                            onDeleteCampaign = { viewModel.deleteCampaign(it) },
                            onFeedback = { viewModel.showFeedback(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    AwaazDestination.STUDY_MATERIALS -> {
                        StudyMaterialsScreen(
                            currentUserId = viewModel.currentUserId,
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
                        val isViewingSelf = inspectedProfileId == viewModel.currentUserId
                        val activeProfile = if (isViewingSelf) {
                            currentUser ?: UserProfile(
                                uid = viewModel.currentUserId,
                                name = googleDisplayName.ifBlank { "Student" }
                            )
                        } else {
                            inspectedProfile ?: UserProfile(
                                uid = inspectedProfileId,
                                name = "Student"
                            )
                        }
                        val blockedUids = currentUser?.blockedUids.orEmpty()

                        ProfileScreen(
                            inspectedProfile = activeProfile,
                            privateInfo = if (isViewingSelf) privateInfo else null,
                            googleEmail = googleEmail,
                            isCurrentUser = isViewingSelf,
                            isBlockedByMe = blockedUids.contains(activeProfile.uid),
                            isAdmin = isAdmin,
                            moderationReports = reports,
                            userPosts = posts.filter { it.authorId == activeProfile.uid },
                            userLostFound = lostFoundItems.filter { it.reporterId == activeProfile.uid },
                            userHelpRequests = helpRequests.filter { it.requesterId == activeProfile.uid },
                            userResources = studyResources.filter { it.uploaderId == activeProfile.uid },
                            onSaveFullProfile = { updatedProf, updatedPriv, rawAvatarUri ->
                                viewModel.saveFullUserProfile(updatedProf, updatedPriv, rawAvatarUri)
                            },
                            onToggleBlockUser = { targetUid, targetName ->
                                viewModel.toggleBlockUser(targetUid, targetName)
                            },
                            onAdminDeleteReportedItem = { report ->
                                viewModel.adminDeleteReportedContent(report)
                            },
                            onAdminDismissReport = { reportId ->
                                viewModel.adminDismissReport(reportId)
                            },
                            onExportUserDataJson = { viewModel.buildUserDataExportJson() },
                            onSignOut = {
                                viewModel.updateOnlinePresence(false)
                                coroutineScope.launch {
                                    performAwaazSignOut(context)
                                }
                            },
                            onDeleteAccount = {
                                viewModel.deleteMyAccount {
                                    coroutineScope.launch {
                                        performAwaazSignOut(context)
                                    }
                                }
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
