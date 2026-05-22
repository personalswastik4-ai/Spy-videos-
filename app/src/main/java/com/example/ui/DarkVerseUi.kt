package com.example.ui

import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DarkVerseApp(viewModel: DarkVerseViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var showAuthOverlay by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Main Screen Transition Handler
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                if (targetState is Screen.VideoViewer) {
                    slideInVertically(initialOffsetY = { it }) + fadeIn() with
                            slideOutVertically(targetOffsetY = { -it }) + fadeOut()
                } else {
                    fadeIn(animationSpec = tween(220)) with fadeOut(animationSpec = tween(220))
                }
            },
            label = "ScreenTransitions"
        ) { screen ->
            when (screen) {
                is Screen.Home -> HomeScreen(viewModel, onNavigateToAuth = { showAuthOverlay = true })
                is Screen.Explore -> ExploreScreen(viewModel)
                is Screen.Upload -> {
                    if (currentUser == null) {
                        LaunchedEffect(Unit) { showAuthOverlay = true }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Please login to proceed with uploading files.", color = MutedGrey)
                        }
                    } else {
                        UploadScreen(viewModel)
                    }
                }
                is Screen.Notifications -> NotificationsScreen(viewModel)
                is Screen.Profile -> {
                    if (currentUser == null) {
                        LaunchedEffect(Unit) { showAuthOverlay = true }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Please login to view your files and history.", color = MutedGrey)
                        }
                    } else {
                        ProfileScreen(viewModel)
                    }
                }
                is Screen.Admin -> AdminScreen(viewModel)
                is Screen.Premium -> PremiumScreen(viewModel)
                is Screen.CategoryDetail -> CategoryDetailScreen(viewModel, screen.categoryName)
                is Screen.VideoViewer -> VideoViewerScreen(viewModel, screen.videoId)
            }
        }

        // Animated Glassmorphic Bottom Navigation Bar (Hidden on full view VideoViewer)
        if (currentScreen !is Screen.VideoViewer) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                GlassBottomNavBar(
                    selectedTab = activeTab,
                    onTabSelected = { tab ->
                        viewModel.selectTab(tab)
                    }
                )
            }
        }

        // Authentication System Overlay Dialog
        if (showAuthOverlay) {
            AuthOverlayDialog(
                onDismiss = { showAuthOverlay = false },
                onLoginSuccess = { email, name ->
                    viewModel.simulateLogin(email, name)
                    showAuthOverlay = false
                }
            )
        }
    }
}

// ==========================================
// COMPONENT: GLASS BOTTOM NAVIGATION BAR
// ==========================================
@Composable
fun GlassBottomNavBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf("Home", "Explore", "Upload", "Notifications", "Profile")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xCC0A0A0A))
            .border(1.dp, Brush.horizontalGradient(listOf(BloodRed.copy(0.4f), Color.Transparent, NeonRed.copy(0.4f))), RoundedCornerShape(24.dp))
            .blur(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab
                val scale by animateFloatAsState(if (isSelected) 1.2f else 1.0f)
                val iconColor = if (isSelected) NeonRed else MutedGrey

                IconButton(
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier
                        .testTag("nav_tab_$tab")
                        .scale(scale)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = when (tab) {
                                "Home" -> Icons.Filled.Home
                                "Explore" -> Icons.Filled.Search
                                "Upload" -> Icons.Filled.AddCircle
                                "Notifications" -> Icons.Filled.Notifications
                                "Profile" -> Icons.Filled.Person
                                else -> Icons.Filled.Home
                            },
                            contentDescription = "$tab Tab",
                            tint = iconColor,
                            modifier = Modifier.size(26.dp)
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(if (isSelected) 4.dp else 0.dp)
                                .clip(CircleShape)
                                .background(NeonRed)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: HOME (Tiktok Multi-Video Swipe Feed)
// ==========================================
@Composable
fun HomeScreen(viewModel: DarkVerseViewModel, onNavigateToAuth: () -> Unit) {
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val activeIndex by viewModel.activeVideoIndex.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var showCommentsDrawer by remember { mutableStateOf(false) }
    var runningProgress by remember { mutableStateOf(0f) }

    if (videos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonRed)
        }
    } else {
        val safeIndex = activeIndex.coerceIn(0, videos.size - 1)
        val activeVideo = videos[safeIndex]

        // Handle Watch History Log automatically on focus
        LaunchedEffect(activeVideo.id) {
            viewModel.markVideoWatched(activeVideo.id, activeVideo.category)
            runningProgress = 0f
            // Progress Bar simulation
            while (runningProgress < 1.0f) {
                delay(120)
                runningProgress += 0.01f
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
        ) {
            // Screen Full-swipe gesture controller
            VerticalSwipeContainer(
                currentIndex = safeIndex,
                maxIndex = videos.size - 1,
                onSwipeUp = { viewModel.setActiveVideoIndex(safeIndex + 1) },
                onSwipeDown = { viewModel.setActiveVideoIndex(safeIndex - 1) }
            ) {
                FullscreenVideoPlayer(
                    video = activeVideo,
                    onDoubleTap = { viewModel.toggleLikeVideo(activeVideo) },
                    onSingleTap = { /* Play/Pause animation */ }
                )
            }

            // High-Contrast Accent Gradient Cover overlays
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x99000000),
                                Color.Transparent,
                                Color.Transparent,
                                Color(0xCC000000)
                            )
                        )
                    )
            )

            // Left Sidebar Bottom: Creators Name & Captions info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.75f)
                    .padding(start = 16.dp, bottom = 90.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(1.dp, NeonRed, CircleShape)
                    ) {
                        AsyncImage(
                            model = activeVideo.creatorAvatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "@${activeVideo.creatorName}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Verified Creator",
                        tint = NeonRed,
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Follow Button
                    val isFollowingState = remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isFollowingState.value) DarkCharcoal else BloodRed)
                            .clickable {
                                if (currentUser == null) {
                                    onNavigateToAuth()
                                } else {
                                    isFollowingState.value = !isFollowingState.value
                                    viewModel.toggleFollowCreator(activeVideo.creatorId, !isFollowingState.value)
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isFollowingState.value) "Following" else "+ Follow",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = activeVideo.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = activeVideo.caption,
                    color = SilverLight,
                    fontSize = 13.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                // Animated Neon Audio Ticker Scroll
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.alpha(0.8f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Music Playing",
                        tint = NeonRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeVideo.musicTitle,
                        color = SilverLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }
            }

            // Right Sidebar Column actions: likes commentary shares reporting
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 90.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Like Action
                InteractiveActionBadge(
                    icon = if (activeVideo.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    countLabel = formatSocialCount(activeVideo.likesCount),
                    iconColor = if (activeVideo.isLiked) NeonRed else Color.White,
                    onClick = { viewModel.toggleLikeVideo(activeVideo) }
                )

                // Commentary Drawer
                InteractiveActionBadge(
                    icon = Icons.Filled.List,
                    countLabel = formatSocialCount(activeVideo.commentsCount),
                    onClick = {
                        viewModel.setActiveVideoForComments(activeVideo.id)
                        showCommentsDrawer = true
                    }
                )

                // Saved Bookmark action
                InteractiveActionBadge(
                    icon = Icons.Filled.Star,
                    countLabel = if (activeVideo.isSaved) "Saved" else "Save",
                    iconColor = if (activeVideo.isSaved) NeonRed else Color.White,
                    onClick = { viewModel.toggleSaveVideo(activeVideo) }
                )

                // Share button
                var showShareSim by remember { mutableStateOf(false) }
                InteractiveActionBadge(
                    icon = Icons.Filled.Share,
                    countLabel = "Share",
                    onClick = { showShareSim = true }
                )

                // Safety Reports icon
                var showReportDialog by remember { mutableStateOf(false) }
                InteractiveActionBadge(
                    icon = Icons.Filled.Warning,
                    countLabel = "Report",
                    iconColor = MutedGrey,
                    onClick = { showReportDialog = true }
                )

                if (showShareSim) {
                    AlertDialog(
                        onDismissRequest = { showShareSim = false },
                        containerColor = CarbonGrey,
                        title = { Text("Share Investigation", color = Color.White) },
                        text = { Text("Links copied to forensic clipboard! Share this thriller case story file with your friends.", color = SilverLight) },
                        confirmButton = {
                            TextButton(onClick = { showShareSim = false }) {
                                Text("Acknowledge", color = NeonRed)
                            }
                        }
                    )
                }

                if (showReportDialog) {
                    var reportText by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showReportDialog = false },
                        containerColor = CarbonGrey,
                        title = { Text("Report Video content", color = Color.White) },
                        text = {
                            Column {
                                Text("Reason for reporting this mystery profile content (e.g. offensive, spam, instructions violation):", color = SilverLight, modifier = Modifier.padding(bottom = 12.dp))
                                OutlinedTextField(
                                    value = reportText,
                                    onValueChange = { reportText = it },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonRed,
                                        cursorColor = NeonRed
                                    )
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                                onClick = {
                                    viewModel.reportVideo(activeVideo.id, activeVideo.title, "Swastik Detective", reportText)
                                    showReportDialog = false
                                }
                            ) {
                                Text("Submit Forensic Incident")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showReportDialog = false }) {
                                Text("Cancel", color = Color.White)
                            }
                        }
                    )
                }
            }

            // Video linear Progress bar indicating scroll status
            LinearProgressIndicator(
                progress = { runningProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(2.dp),
                color = NeonRed,
                trackColor = Color.Transparent
            )

            // Neon DarkVerse Watermark Stamp Top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DarkVerse",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = NeonRed,
                    style = MaterialTheme.typography.displayMedium,
                    modifier = Modifier.basicMarquee()
                )

                // Open Admin or Premium trigger
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Premium) }) {
                        Icon(Icons.Filled.Star, "Premium Center", tint = Color.Yellow)
                    }
                    IconButton(onClick = { viewModel.navigateTo(Screen.Admin) }) {
                        Icon(Icons.Filled.Lock, "Admin Panel", tint = BloodRed)
                    }
                }
            }

            // Swipe Up instruction tip on first launched video
            if (safeIndex == 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 180.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Swipe Up",
                            tint = NeonRed,
                            modifier = Modifier
                                .size(36.dp)
                                .rotate(90f)
                                .bounceAnimationEffect()
                        )
                        Text("Swipe Up for Next Mystery", color = SilverLight, fontSize = 11.sp)
                    }
                }
            }

            // Comments Drawer Layer
            if (showCommentsDrawer) {
                CommentsDrawerSheet(
                    videoId = activeVideo.id,
                    viewModel = viewModel,
                    onDismiss = { showCommentsDrawer = false }
                )
            }
        }
    }
}

// Bouncing motion animation helper
@Composable
fun Modifier.bounceAnimationEffect(): Modifier {
    val infiniteTransition = rememberInfiniteTransition()
    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    return this.offset(y = yOffset.dp)
}

// ==========================================
// COMPONENT: ACTION BADGE VERTICAL REELS
// ==========================================
@Composable
fun InteractiveActionBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    countLabel: String,
    iconColor: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(45.dp)
                .clip(CircleShape)
                .background(Color(0x7F1A1A1A))
                .border(0.5.dp, Color(0x33FFFFFF), CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = countLabel,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = countLabel,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// ==========================================
// COMPONENT: EMBEDDED HIGH FIDELITY VIDEO PLAYBACK
// ==========================================
@Composable
fun FullscreenVideoPlayer(
    video: Video,
    onDoubleTap: () -> Unit,
    onSingleTap: () -> Unit
) {
    val context = LocalContext.current
    var isMuted by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }

    // Heart explosion animations representation
    val heartsList = remember { mutableStateListOf<Offset>() }
    var mediaPlayerRef by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    DisposableEffect(video.id) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            mediaPlayerRef = null
        }
    }

    LaunchedEffect(isMuted, mediaPlayerRef) {
        mediaPlayerRef?.let { mp ->
            try {
                val volume = if (isMuted) 0f else 0.8f
                mp.setVolume(volume, volume)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Gesture detection for double-tapping to spawn hearts
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(video.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        heartsList.add(offset)
                        onDoubleTap()
                    },
                    onTap = {
                        isMuted = !isMuted
                        onSingleTap()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Video renderer using built-in Android VideoView with automatic loop
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                VideoView(ctx).apply {
                    setOnErrorListener { _, _, _ -> true }
                    videoViewRef = this
                }
            },
            update = { videoView ->
                val loadedUrl = videoView.tag as? String
                if (loadedUrl != video.videoUrl) {
                    videoView.tag = video.videoUrl
                    isBuffering = true
                    try {
                        videoView.stopPlayback()
                        videoView.setVideoURI(Uri.parse(video.videoUrl))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                videoView.setOnPreparedListener { mp ->
                    mediaPlayerRef = mp
                    mp.isLooping = true
                    isBuffering = false
                    val vol = if (isMuted) 0f else 0.8f
                    mp.setVolume(vol, vol)
                    videoView.start()
                }
            }
        )

        // Backdrop blurred placeholder image while preparing/buffering
        if (isBuffering) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(16.dp),
                    contentScale = ContentScale.Crop
                )
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = NeonRed
                )
            }
        }

        // Mute/Unmute visual status transient indicator
        AnimatedVisibility(
            visible = isMuted,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Audio Muted",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Render Floating hearts generated via Double-Tap gesture using a list copy to prevent CME
        heartsList.toList().forEach { offset ->
            DoubleTapExplodingHeart(
                offset = offset,
                onAnimationComplete = { heartsList.remove(offset) }
            )
        }
    }
}

@Composable
fun DoubleTapExplodingHeart(
    offset: Offset,
    onAnimationComplete: () -> Unit
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val yTranslation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1.5f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        launch { yTranslation.animateTo(-150f, animationSpec = tween(500)) }
        launch { alpha.animateTo(0f, animationSpec = tween(500)) }
        onAnimationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = "Double Like",
            tint = NeonRed,
            modifier = Modifier
                .offset(x = offset.x.dp / 2, y = offset.y.dp / 2 + yTranslation.value.dp)
                .scale(scale.value)
                .alpha(alpha.value)
                .size(50.dp)
        )
    }
}

// Generic VerticalSwipe simulator Container
@Composable
fun VerticalSwipeContainer(
    currentIndex: Int,
    maxIndex: Int,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(currentIndex) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (dragAmount.y < -35f) {
                            if (currentIndex < maxIndex) onSwipeUp()
                        } else if (dragAmount.y > 35f) {
                            if (currentIndex > 0) onSwipeDown()
                        }
                    }
                )
            }
    ) {
        content()
    }
}

// ==========================================
// COMPONENT: COMMENTS INCIDENT DISCUSSION SHEET
// ==========================================
@Composable
fun CommentsDrawerSheet(
    videoId: String,
    viewModel: DarkVerseViewModel,
    onDismiss: () -> Unit
) {
    val comments by viewModel.activeVideoComments.collectAsStateWithLifecycle()
    var commentText by remember { mutableStateOf("") }
    var submitAsTheory by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable { onDismiss() }
    ) {
        // Main drawer container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f)
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {}, // Prevent overlay taps from bubbling
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonGrey),
            border = BorderStroke(1.dp, Brush.verticalGradient(listOf(BloodRed.copy(0.3f), Color.Transparent)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Drag Pill handle and Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Theories & Clues (${comments.size})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close Page", tint = Color.White)
                    }
                }

                // Divider line
                HorizontalDivider(color = Color(0x33FFFFFF), thickness = 0.5.dp)

                // List of existing comments
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                 Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = MutedGrey,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Be the first to suggest a crime mystery theory!", color = MutedGrey, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(comments) { comment ->
                            CommentRowItem(comment = comment)
                        }
                    }
                }

                // Add comment input section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Option to send as a "Mystery Theory" tagged badge
                    IconButton(
                        onClick = { submitAsTheory = !submitAsTheory },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (submitAsTheory) VelvetMaroon else DarkCharcoal)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Toggle Theory Tag",
                            tint = if (submitAsTheory) NeonRed else MutedGrey,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text(if (submitAsTheory) "Share your prime suspect theory..." else "Submit supportive clue comment...", color = MutedGrey, fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonRed,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedContainerColor = DarkCharcoal,
                            unfocusedContainerColor = DarkCharcoal,
                            cursorColor = NeonRed
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                viewModel.addComment(videoId, commentText, submitAsTheory)
                                commentText = ""
                                submitAsTheory = false
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BloodRed)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send Entry",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommentRowItem(comment: Comment) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.DarkGray)
        ) {
            AsyncImage(
                model = comment.userAvatarUrl,
                contentDescription = "Profile",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.userName,
                    color = SilverLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Custom Sleuth Theory label tags
                if (comment.theoryBadge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(VelvetMaroon)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = comment.theoryBadge.uppercase(),
                            color = NeonRed,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Text(
                text = comment.content,
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp),
                lineHeight = 17.sp
            )

            Text(
                text = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(comment.timestamp)),
                color = MutedGrey,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// ==========================================
// SCREEN: EXPLORE / DISCOVER
// ==========================================
@Composable
fun ExploreScreen(viewModel: DarkVerseViewModel) {
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val categories = listOf(
        "Serial Killers", "Indian Mafia", "Dark Web", "Horror Files",
        "Unsolved Mystery", "Spy Stories", "Scam Expose", "Psychological Cases",
        "Prison Stories", "Gangster History"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 76.dp) // Offset navigation navbar overlap
    ) {
        // Glowing Neon Header search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search case files, hashtag, serial...", color = MutedGrey) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Filled.Search, "Search", tint = NeonRed) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Filled.Clear, "Clear Search", tint = Color.White)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedContainerColor = CarbonGrey,
                        unfocusedContainerColor = CarbonGrey,
                        cursorColor = NeonRed
                    )
                )
            }
        }

        // Animated Search Results container
        if (searchQuery.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No match found in active criminal index database.", color = MutedGrey)
                        }
                    }
                } else {
                    items(searchResults) { video ->
                        SearchVideoResultRow(video = video, onClick = {
                            viewModel.navigateTo(Screen.VideoViewer(video.id))
                        })
                    }
                }
            }
        } else {
            // Standard Discover/Explore contents
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Interactive Hot Topics Category list grid (Horizontal)
                item {
                    Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                        Text(
                            text = "CRIMINAL CLASSIFICATION FILES",
                            color = NeonRed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(categories) { cat ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.radialGradient(
                                                listOf(VelvetMaroon, Color.Black)
                                            )
                                        )
                                        .border(1.dp, BloodRed.copy(0.6f), RoundedCornerShape(16.dp))
                                        .clickable {
                                            viewModel.loadCategory(cat)
                                            viewModel.navigateTo(Screen.CategoryDetail(cat))
                                        }
                                        .padding(horizontal = 14.dp, vertical = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Daily Top Suspense Stories (Spotlight Section)
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "TODAY'S CRIME SPOTLIGHT",
                            color = NeonRed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    viewModel.navigateTo(Screen.CategoryDetail("Serial Killers"))
                                }
                        ) {
                            AsyncImage(
                                model = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=600",
                                contentDescription = "Spotlight Banner",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x99000000), Color.Black)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(BloodRed)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("FEATURED FILE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    "Unresolved Forensic Mysteries on Ted Bundy",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    "Examining newly released photographic archives from investigators.",
                                    color = SilverLight,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // AI recommendation alert button
                item {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x22FF1A1A))
                            .border(1.dp, NeonRed.copy(0.4f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        val aiAlert by viewModel.aiRecommendationAlert.collectAsStateWithLifecycle()
                        val generating by viewModel.retrievingRecommendations.collectAsStateWithLifecycle()

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Search, "AI Advice", tint = NeonRed, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("DARKVERSE AI INVESTIGATION RECOMMENDATIONS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text(
                                text = aiAlert,
                                color = SilverLight,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                            Button(
                                onClick = { viewModel.fetchPersonalizedAIRecommendations() },
                                colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                                modifier = Modifier.align(Alignment.End),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                if (generating) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text("Analyze Crime Interest Profile", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // Quick Feed preview grid thumbnails
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "TRENDING MYSTERY ARCHIVES",
                            color = NeonRed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val itemsList = listOf(
                                "Criminal Case file #3903" to "https://images.unsplash.com/photo-1518005020951-eccb494ad742?w=300",
                                "The Codebreaker puzzle" to "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300",
                                "Delhi Heist reports" to "https://images.unsplash.com/photo-1453728013993-6d66e9c9123a?w=300"
                            )
                            items(itemsList) { (title, imgUrl) ->
                                Card(
                                    modifier = Modifier
                                        .size(140.dp, 200.dp)
                                        .clickable { viewModel.navigateTo(Screen.CategoryDetail("Dark Web")) },
                                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                                    border = BorderStroke(0.5.dp, Color(0x33FFFFFF))
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AsyncImage(
                                            model = imgUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                                        )
                                        Text(
                                            text = title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchVideoResultRow(video: Video, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCharcoal)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val context = LocalContext.current
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier
                .size(60.dp, 90.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(VelvetMaroon)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(video.category.uppercase(), color = NeonRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(video.caption, color = MutedGrey, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("by @${video.creatorName}", color = NeonRed, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ==========================================
// SCREEN: CATEGORY DETAIL PAGE
// ==========================================
@Composable
fun CategoryDetailScreen(viewModel: DarkVerseViewModel, categoryName: String) {
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val filtered = videos.filter { it.category == categoryName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 76.dp)
    ) {
        // Glowing Neon banner Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=600",
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.6f
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PitchBlack)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = categoryName.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        // List of videos under this category
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 100.dp), contentAlignment = Alignment.Center) {
                        Text("No criminal reports classified in this category yet.", color = MutedGrey)
                    }
                }
            } else {
                items(filtered) { video ->
                    SearchVideoResultRow(video = video, onClick = {
                        viewModel.navigateTo(Screen.VideoViewer(video.id))
                    })
                }
            }
        }
    }
}

// ==========================================
// SCREEN: SINGLE VIDEO VIEWER GRAPH
// ==========================================
@Composable
fun VideoViewerScreen(viewModel: DarkVerseViewModel, videoId: String) {
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val selectedVideo = videos.firstOrNull { it.id == videoId }

    if (selectedVideo == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonRed)
        }
    } else {
        var showCommentsDrawer by remember { mutableStateOf(false) }
        var progress by remember { mutableStateOf(0.4f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
        ) {
            FullscreenVideoPlayer(
                video = selectedVideo,
                onDoubleTap = { viewModel.toggleLikeVideo(selectedVideo) },
                onSingleTap = {}
            )

            // Overlap dark shade
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x66000000),
                                Color.Transparent,
                                Color(0xCC000000)
                            )
                        )
                    )
            )

            // Back button
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
                    .offset(y = 20.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000))
            ) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
            }

            // Left panel Creator & caption info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.75f)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape)) {
                        AsyncImage(model = selectedVideo.creatorAvatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("@${selectedVideo.creatorName}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(selectedVideo.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(selectedVideo.caption, color = SilverLight, fontSize = 12.sp, lineHeight = 16.sp)
            }

            // Right vertical actions badges
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InteractiveActionBadge(
                    icon = if (selectedVideo.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    countLabel = formatSocialCount(selectedVideo.likesCount),
                    iconColor = if (selectedVideo.isLiked) NeonRed else Color.White,
                    onClick = { viewModel.toggleLikeVideo(selectedVideo) }
                )

                InteractiveActionBadge(
                    icon = Icons.Filled.List,
                    countLabel = formatSocialCount(selectedVideo.commentsCount),
                    onClick = {
                        viewModel.setActiveVideoForComments(selectedVideo.id)
                        showCommentsDrawer = true
                    }
                )

                InteractiveActionBadge(
                    icon = Icons.Filled.Star,
                    countLabel = if (selectedVideo.isSaved) "Saved" else "Save",
                    iconColor = if (selectedVideo.isSaved) NeonRed else Color.White,
                    onClick = { viewModel.toggleSaveVideo(selectedVideo) }
                )
            }

            if (showCommentsDrawer) {
                CommentsDrawerSheet(
                    videoId = selectedVideo.id,
                    viewModel = viewModel,
                    onDismiss = { showCommentsDrawer = false }
                )
            }
        }
    }
}

// ==========================================
// SCREEN: UPLOAD PANEL
// ==========================================
@Composable
fun UploadScreen(viewModel: DarkVerseViewModel) {
    val title by viewModel.uploadTitle.collectAsStateWithLifecycle()
    val category by viewModel.uploadCategory.collectAsStateWithLifecycle()
    val hashtags by viewModel.uploadHashtags.collectAsStateWithLifecycle()
    val caption by viewModel.uploadCaption.collectAsStateWithLifecycle()
    val progress by viewModel.uploadProgress.collectAsStateWithLifecycle()
    val isGenCaption by viewModel.isGeneratingAICaption.collectAsStateWithLifecycle()

    val categories = listOf(
        "Serial Killers", "Indian Mafia", "Dark Web", "Horror Files",
        "Unsolved Mystery", "Spy Stories", "Scam Expose", "Psychological Cases",
        "Prison Stories", "Gangster History"
    )

    var showCategoryDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 76.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "SUBMIT NEW EVIDENCE FILE",
                color = NeonRed,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                "Formulate your research report, generate captions using AI, and upload the Vertical thrill video to the DarkVerse public network.",
                color = MutedGrey,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Mock Video File Selector frame
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x33FFFFFF))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.PlayArrow, "Selected File", tint = NeonRed, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("forensic_case_record_930.mp4", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Auto-compressed to 1080p vertical stream", color = MutedGrey, fontSize = 11.sp)
                }
            }
        }

        // Category dropdown trigger
        item {
            Box {
                Button(
                    onClick = { showCategoryDropdown = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonGrey),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Category: $category", color = Color.White, fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.ArrowDropDown, "Select", tint = Color.White)
                    }
                }

                DropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .background(CarbonGrey)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, color = Color.White) },
                            onClick = {
                                viewModel.updateUploadFields(title, cat, hashtags, caption)
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }
        }

        // Form inputs
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { viewModel.updateUploadFields(it, category, hashtags, caption) },
                label = { Text("Evidence Title", color = MutedGrey) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonRed,
                    cursorColor = NeonRed,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }

        item {
            OutlinedTextField(
                value = hashtags,
                onValueChange = { viewModel.updateUploadFields(title, category, it, caption) },
                label = { Text("Hashtags (comma separated)", color = MutedGrey) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonRed,
                    cursorColor = NeonRed,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }

        // Caption Input with Gemini generator helper
        item {
            Column {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { viewModel.updateUploadFields(title, category, hashtags, it) },
                    label = { Text("Forensic Caption & Hypothesis", color = MutedGrey) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        cursorColor = NeonRed,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Gemini button
                Button(
                    onClick = { viewModel.triggerAICaptionGeneration() },
                    colors = ButtonDefaults.buttonColors(containerColor = VelvetMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, "AI", tint = NeonRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        if (isGenCaption) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text("Generate Spooky Caption with Gemini", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Progress loader if uploading
        if (progress != null) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Uploading evidence file with hash encryption: %${(progress!! * 100).toInt()}", color = NeonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(progress = { progress!! }, modifier = Modifier.fillMaxWidth(), color = NeonRed)
                }
            }
        }

        // Submit Button
        item {
            Button(
                onClick = { viewModel.uploadVideoNow() },
                enabled = title.isNotBlank() && caption.isNotBlank() && progress == null,
                colors = ButtonDefaults.buttonColors(containerColor = BloodRed, disabledContainerColor = Color.DarkGray),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_upload_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("RELEASE CASE STREAM TO UNDERWORLD FEED", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// SCREEN: NOTIFICATIONS HUB
// ==========================================
@Composable
fun NotificationsScreen(viewModel: DarkVerseViewModel) {
    val list by viewModel.notifications.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "FORENSIC NOTIFICATION LOG",
                color = NeonRed,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )

            TextButton(onClick = { coroutineScope.launch { viewModel.repository.markAllNotificationsRead() } }) {
                Text("Mark All Read", color = Color.White)
            }
        }

        HorizontalDivider(color = Color(0x33FFFFFF), thickness = 0.5.dp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (list.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 120.dp), contentAlignment = Alignment.Center) {
                        Text("No notifications recorded. Database pristine.", color = MutedGrey)
                    }
                }
            } else {
                items(list) { alert ->
                    NotificationRowItem(alert = alert, onClickDetail = {
                        if (alert.relativeId != null) {
                            viewModel.navigateTo(Screen.VideoViewer(alert.relativeId))
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun NotificationRowItem(alert: Notification, onClickDetail: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (alert.isRead) CarbonGrey else Color(0x33FF1A1A))
            .border(0.5.dp, if (alert.isRead) Color.Transparent else NeonRed.copy(0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClickDetail)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val alertIcon = when (alert.type) {
            "LIKED" -> Icons.Filled.Favorite
            "COMMENTED" -> Icons.Filled.List
            "FOLLOWED" -> Icons.Filled.Person
            "MYSTERY_ALERT" -> Icons.Filled.Warning
            else -> Icons.Filled.Info
        }

        val iconTintColor = when (alert.type) {
            "LIKED" -> NeonRed
            "MYSTERY_ALERT" -> Color.Yellow
            else -> Color.White
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x33000000)),
            contentAlignment = Alignment.Center
        ) {
            Icon(alertIcon, contentDescription = alert.type, tint = iconTintColor)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(alert.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(alert.message, color = SilverLight, fontSize = 12.sp, lineHeight = 16.sp)
            Text(
                text = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(alert.timestamp)),
                color = MutedGrey,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (alert.relativeId != null) {
            Icon(Icons.Filled.PlayArrow, "Navigate", tint = MutedGrey)
        }
    }
}

// ==========================================
// SCREEN: PROFILE / CREATOR PROFILE
// ==========================================
@Composable
fun ProfileScreen(viewModel: DarkVerseViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val savedVideos by viewModel.savedVideos.collectAsStateWithLifecycle()

    if (currentUser == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please login to proceed", color = Color.White)
        }
    } else {
        val user = currentUser!!
        val uploadedVideos = videos.filter { it.creatorId == user.id }

        var profileTabState by remember { mutableStateOf("Uploads") }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 76.dp)
        ) {
            // Header Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(VelvetMaroon, Color.Black)
                            )
                        )
                ) {
                    // Sign out
                    IconButton(
                        onClick = { viewModel.simulateLogout() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Filled.ArrowBack, "Logout", tint = Color.White)
                    }
                }
            }

            // Avatar & metadata info
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-40).dp)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .border(2.dp, NeonRed, CircleShape)
                    ) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 10.dp)
                    ) {
                        Text(
                            text = user.displayName,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        if (user.isCreatorVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.CheckCircle, "Verified Badge", tint = NeonRed, modifier = Modifier.size(16.dp))
                        }
                    }

                    Text("@${user.username}", color = NeonRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    Text(
                        text = user.bio,
                        color = SilverLight,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                    )

                    // Stats block info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileStatItem(label = "Followers", value = formatSocialCount(user.followersCount))
                        ProfileStatItem(label = "Following", value = formatSocialCount(user.followingCount))
                        ProfileStatItem(label = "Coins", value = "${user.coins} 🪙")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Verified button Simulator
                    if (!user.isCreatorVerified) {
                        Button(
                            onClick = { viewModel.verifyCreatorByAdmin(user.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = VelvetMaroon),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Simulate Free Creator Verification", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }

            // Grid choice tabs uploads vs bookmarks and histories
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(CarbonGrey, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("Uploads", "Bookmarks").forEach { tab ->
                        val isSelected = profileTabState == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BloodRed else Color.Transparent)
                                .clickable { profileTabState = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tab, color = if (isSelected) Color.White else MutedGrey, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Elements rendering based on choice
            val currentList = if (profileTabState == "Uploads") uploadedVideos else savedVideos

            if (currentList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No crime reports classified in this collection.", color = MutedGrey, fontSize = 13.sp)
                    }
                }
            } else {
                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(currentList) { video ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkCharcoal)
                                    .clickable { viewModel.navigateTo(Screen.VideoViewer(video.id)) }
                            ) {
                                Box(modifier = Modifier.aspectRatio(0.7f)) {
                                    AsyncImage(
                                        model = video.thumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))))
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Favorite, "Likes", tint = NeonRed, modifier = Modifier.size(10.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(formatSocialCount(video.likesCount), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
        Text(label, color = MutedGrey, fontSize = 11.sp)
    }
}

// ==========================================
// SCREEN: ADMIN STEWARD DASHBOARD
// ==========================================
@Composable
fun AdminScreen(viewModel: DarkVerseViewModel) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val videos by viewModel.allVideos.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "SYSTEM SENTRY MODERATION",
                color = NeonRed,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Safety Stats summaries
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                    border = BorderStroke(1.dp, BloodRed.copy(0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("DARKVERSE DEFENDER ANALYTICS", color = NeonRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${videos.size}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                Text("Online Streams", color = MutedGrey, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${reports.size}", color = Color.Yellow, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                Text("Pending Incidents", color = MutedGrey, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text("INCIDENT DISPATCH REPORTS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            if (reports.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                        Text("All file audits complete. Clean record.", color = MutedGrey)
                    }
                }
            } else {
                items(reports) { report ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                        border = BorderStroke(0.5.dp, Color(0x33FFFFFF))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Report ID: ${report.id.take(8)}", color = MutedGrey, fontSize = 11.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(VelvetMaroon)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(report.status, color = NeonRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Text(
                                text = "Incident Video: ${report.videoTitle}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text("Reporter: ${report.reportedName}", color = SilverLight, fontSize = 12.sp)
                            Text("Reason details: ${report.reason}", color = SilverLight, fontSize = 12.sp, modifier = Modifier.padding(vertical = 4.dp))

                            // Moderator Actions trigger
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { viewModel.deleteVideoByAdmin(report.videoId) }) {
                                    Text("Banish Stream Content", color = NeonRed, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                                    onClick = {
                                        coroutineScope.launch {
                                            viewModel.repository.updateReport(report.copy(status = "RESOLVED"))
                                        }
                                    }
                                ) {
                                    Text("Dismiss Case", fontSize = 10.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN: PREMIUM MEMBERSHIP PANEL
// ==========================================
@Composable
fun PremiumScreen(viewModel: DarkVerseViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 76.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "DARKVERSE PREMIUM ELITE",
                color = NeonRed,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant Luxury Certificate presentation
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E0808), Color(0xFF420D0D), Color(0xFF0F0000))
                            )
                        )
                        .border(1.dp, Color(0xFFFFD700), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Star, "Premium badge", tint = Color(0xFFFFD700), modifier = Modifier.size(50.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("DARKVERSE ELITE MEMBERSHIP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "Scroll through forensic archives and crime documentaries with supreme ad-free safety.",
                            color = SilverLight,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val isPremium = currentUser?.isPremiumSubscriber == true
                        Button(
                            onClick = { if (!isPremium) viewModel.activatePremiumMembership() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isPremium) DarkCharcoal else Color(0xFFFFD700)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (isPremium) "ACTIVE ELITE DETECTIVE" else "UNLOCK CERTIFICATE (+$500 DarkCoins)",
                                color = if (isPremium) Color.White else Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Earn Coins center / advertising monetization
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CarbonGrey),
                    border = BorderStroke(0.5.dp, Color(0x33FFFFFF))
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MONETIZATION & FREE REWARDS", color = NeonRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Earn forensic DarkCoins by conducting quick investigative ad audits.", color = SilverLight, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 4.dp))

                        Button(
                            onClick = { viewModel.earnCoinsByAd() },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, "Gold", tint = Color.Yellow)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Audit Video Ad (+50 Coins)", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Benefits listing Table
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCharcoal),
                    border = BorderStroke(0.5.dp, Color(0x33FFFFFF))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("ELITE MEMBER BENEFITS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                        BenefitItem(label = "Completely Ad-Free cinematic scrolling feed")
                        BenefitItem(label = "Special high-definition forensic documentaries")
                        BenefitItem(label = "Expose criminal conspiracies before official launch")
                        BenefitItem(label = "Verify badge beside your sleek profile avatar")
                    }
                }
            }
        }
    }
}

@Composable
fun BenefitItem(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, "Checked", tint = NeonRed, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = SilverLight, fontSize = 12.sp)
    }
}

// ==========================================
// AUTHENTICATION OVERLAY LOGIN DIALOG
// ==========================================
@Composable
fun AuthOverlayDialog(
    onDismiss: () -> Unit,
    onLoginSuccess: (email: String, name: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isNewAccount by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clickable(enabled = false) {},
            colors = CardDefaults.cardColors(containerColor = CarbonGrey),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Brush.radialGradient(listOf(NeonRed, Color.Transparent)))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isNewAccount) "CREATE DETECTIVE CREDENTIALS" else "LOGON SYSTEM SECURITIES",
                    color = NeonRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    "DarkVerse required authentication system access logging",
                    color = MutedGrey,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Forensic Email address", color = MutedGrey) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        cursorColor = NeonRed,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Agent Display Profile Name", color = MutedGrey) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        cursorColor = NeonRed,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (email.isNotBlank() && name.isNotBlank()) {
                            onLoginSuccess(email, name)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isNewAccount) "ENLIST PROFILE" else "DECRYPT AND LOGON", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = { isNewAccount = !isNewAccount }) {
                    Text(
                        if (isNewAccount) "Switched back to Agent Logon" else "Request clean new Agent account",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// UTILS: CONVERT COUNT TEXT
// ==========================================
fun formatSocialCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fm", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.getDefault(), "%.1fk", count / 1_000.0)
        else -> count.toString()
    }
}
