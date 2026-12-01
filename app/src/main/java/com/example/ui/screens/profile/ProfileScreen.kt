package com.example.ui.screens.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.StudyVerseScreenshotEventBus
import com.example.core.media.ChatMediaKind
import com.example.core.media.CloudinaryMediaUploader
import com.example.core.media.MediaUploadResult
import com.example.core.media.MediaValidationHelper
import com.example.core.media.MediaValidationResult
import com.example.core.model.AuthSessionState
import com.example.core.model.BlockedUserDoc
import com.example.core.model.PrivateUserProfile
import com.example.core.model.PublicUserDirectory
import com.example.core.model.StatusPrivacyMode
import com.example.core.model.ThemePreference
import com.example.core.security.ChatLockManager
import com.example.data.repository.ADMIN_SUPPORT_EMAIL
import com.example.data.repository.SafetyReportDoc
import com.example.data.repository.observeAdminSafetyReports
import com.example.data.repository.updateSafetyReportStatus
import com.example.notifications.StudyVerseNotificationContract
import com.example.ui.StudyVerseAppLockStore
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudyVerseCard
import com.example.ui.theme.StudyVerseTheme
import com.example.ui.viewmodel.HomeUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ProfileSnapYellow = Color(0xFFFFFC00)
private val ProfileSnapCharcoal = Color(0xFF16181C)
private val ProfileSnapMuted = Color(0xFF6B7280)
private val ProfileSnapLightGray = Color(0xFFF2F3F5)
private val ProfileSnapRed = Color(0xFFF23C57)
private val ProfileSnapBlue = Color(0xFF0FADFF)
private val ProfileSnapHairline = Color(0xFFE5E7EB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: HomeUiState,
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenFriendsInbox: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onUpdateProfileAndPrivacy: (
        displayName: String,
        username: String,
        showOnlineStatus: Boolean,
        showLastSeen: Boolean,
        allowFriendRequests: Boolean,
        bio: String?,
        photoUrl: String?,
        coverPhotoUrl: String?
    ) -> Unit,
    onClearProfileMessage: () -> Unit,
    onSignOut: (Context) -> Unit,
    blockedUsers: List<BlockedUserDoc> = emptyList(),
    peerProfiles: Map<String, PublicUserDirectory> = emptyMap(),
    friendsCount: Int = 0,
    onUnblockUser: (String) -> Unit = {},
    onToggleNotifyWithChatPreview: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAchievementsSheet by remember { mutableStateOf(false) }
    val badges = remember(uiState) { computeStudyVerseBadges(uiState) }
    var notificationsGranted by remember {
        mutableStateOf(StudyVerseNotificationContract.isPostNotificationsGranted(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
    }

    LaunchedEffect(uiState.profileActionMessage, uiState.isSavingProfile) {
        val msg = uiState.profileActionMessage
        if (msg != null && !uiState.isSavingProfile && msg.contains("updated", ignoreCase = true)) {
            showEditProfileSheet = false
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .testTag("profile_screen_list"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Profile",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Identity, friends & account settings",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showSettingsSheet = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_settings_button")
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                AccountCard(
                    sessionState = uiState.sessionState,
                    publicProfile = uiState.publicProfile,
                    privateProfile = uiState.privateProfile,
                    friendsCount = friendsCount,
                    actionMessage = uiState.profileActionMessage,
                    onOpenAuth = onOpenAuth,
                    onEditProfileClick = {
                        onClearProfileMessage()
                        showEditProfileSheet = true
                    },
                    onOpenSettings = { showSettingsSheet = true }
                )
            }

            item {
                StudyVerseCard(
                    onClick = onOpenFriendsInbox,
                    modifier = Modifier.testTag("profile_friends_card"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (friendsCount > 0) "My Friends ($friendsCount)" else "My Friends",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "View friends, requests & chat inbox",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Friends & Inbox",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                StudyVerseCard(
                    onClick = {
                        if (!notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            showSettingsSheet = true
                        }
                    },
                    modifier = Modifier.testTag("profile_notifications_card"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Notifications & Live Alerts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Manage chat, call & study notifications",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                StatusPill(
                                    text = "Enable",
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Manage notifications",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                StudyVerseCard(
                    onClick = onOpenAiTutor,
                    modifier = Modifier.testTag("profile_ai_tutor_card"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "AI Tutor Studio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Instant study help via text, photo, PDF & voice",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open AI Tutor",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val unlockedCount = badges.count { it.unlocked }
                    StudyVerseCard(
                        onClick = { showAchievementsSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_achievements_card"),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View StudyVerse achievements",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Achievements",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$unlockedCount / ${badges.size} Unlocked",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap to view XP, streaks & upcoming badges.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    StudyVerseCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrackChanges,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Study Preferences",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${uiState.studyGoalConfig.targetMinutesPerDay} min/day",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = uiState.activeFocusCategory?.let { "Focus: ${it.title}" }
                                ?: "No pinned track yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showEditProfileSheet && uiState.sessionState is AuthSessionState.Authenticated) {
        EditProfileAndPrivacySheet(
            initialDisplayName = uiState.publicProfile?.displayName ?: uiState.sessionState.displayName,
            initialUsername = uiState.publicProfile?.username ?: "",
            initialBio = uiState.publicProfile?.bio ?: "",
            initialPhotoUrl = uiState.publicProfile?.photoUrl ?: uiState.sessionState.photoUrl,
            initialCoverPhotoUrl = uiState.publicProfile?.coverPhotoUrl,
            initialShowOnline = uiState.privateProfile?.showOnlineStatus
                ?: uiState.publicProfile?.showOnlineStatus ?: true,
            initialShowLastSeen = uiState.privateProfile?.showLastSeen
                ?: uiState.publicProfile?.showLastSeen ?: true,
            initialAllowFriendRequests = uiState.privateProfile?.allowFriendRequests ?: true,
            isSaving = uiState.isSavingProfile,
            errorMessage = uiState.profileActionMessage,
            onDismiss = { showEditProfileSheet = false },
            onSave = onUpdateProfileAndPrivacy
        )
    }

    if (showSettingsSheet) {
        SnapchatSettingsSheet(
            sessionState = uiState.sessionState,
            publicProfile = uiState.publicProfile,
            privateProfile = uiState.privateProfile,
            blockedUsers = blockedUsers,
            peerProfiles = peerProfiles,
            notifyWithChatPreview = uiState.notifyWithChatPreview,
            themePreference = themePreference,
            onThemePreferenceChange = onThemePreferenceChange,
            onToggleNotifyWithChatPreview = onToggleNotifyWithChatPreview,
            onUnblockUser = onUnblockUser,
            onUpdatePrivacy = { showOnline, showLastSeen, allowRequests ->
                val session = uiState.sessionState as? AuthSessionState.Authenticated ?: return@SnapchatSettingsSheet
                val fallbackHandle = uiState.publicProfile?.username?.takeIf { it.length >= 3 }
                    ?: "learner_${session.uid.take(6)}"
                onUpdateProfileAndPrivacy(
                    uiState.publicProfile?.displayName?.takeIf { it.isNotBlank() } ?: session.displayName,
                    fallbackHandle,
                    showOnline,
                    showLastSeen,
                    allowRequests,
                    uiState.publicProfile?.bio,
                    uiState.publicProfile?.photoUrl,
                    uiState.publicProfile?.coverPhotoUrl
                )
            },
            onSignOut = {
                showSettingsSheet = false
                onSignOut(context)
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showAchievementsSheet) {
        AchievementsModalSheet(
            badges = badges,
            completedMinutesToday = uiState.studyGoalConfig.completedMinutesToday,
            targetMinutesPerDay = uiState.studyGoalConfig.targetMinutesPerDay,
            onDismiss = { showAchievementsSheet = false }
        )
    }
}

@Composable
private fun AccountCard(
    sessionState: AuthSessionState,
    publicProfile: PublicUserDirectory?,
    privateProfile: PrivateUserProfile?,
    friendsCount: Int = 0,
    actionMessage: String?,
    onOpenAuth: () -> Unit,
    onEditProfileClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val coverUrl = publicProfile?.coverPhotoUrl
    val photoUrl = publicProfile?.photoUrl
        ?: (sessionState as? AuthSessionState.Authenticated)?.photoUrl
    val displayName = when (sessionState) {
        is AuthSessionState.Authenticated ->
            publicProfile?.displayName?.takeIf { it.isNotBlank() } ?: sessionState.displayName
        AuthSessionState.Unauthenticated -> "Guest Learner"
    }

    StudyVerseCard(contentPadding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cover Banner with soft bottom gradient scrim + Avatar with gradient ring + Share Profile pill
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                ) {
                    if (!coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = "Profile cover banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(StudyVerseTheme.extended.brandGradient)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.14f),
                                        Color.Black.copy(alpha = 0.44f)
                                    )
                                )
                            )
                    )
                }

                // Overlapping Profile Avatar (with gradient border ring) & compact Share Profile pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 90.dp, start = 18.dp, end = 18.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(StudyVerseTheme.extended.brandGradient)
                            .padding(2.5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(3.dp)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "User avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(StudyVerseTheme.extended.brandGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonOutline,
                                    contentDescription = "User avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    if (sessionState is AuthSessionState.Authenticated) {
                        FilledTonalButton(
                            onClick = {
                                val handleText = publicProfile?.username
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { "@$it" }
                                    .orEmpty()
                                val shareBody = buildString {
                                    append("Connect with $displayName")
                                    if (handleText.isNotEmpty()) append(" ($handleText)")
                                    append(" on StudyVerse!")
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "StudyVerse Profile")
                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Profile"))
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Share Profile",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (sessionState) {
                        is AuthSessionState.Authenticated -> {
                            val handle = publicProfile?.username?.takeIf { it.isNotBlank() }?.let { "@$it • " }.orEmpty()
                            "$handle${sessionState.email}"
                        }
                        AuthSessionState.Unauthenticated -> "Sign in with Google to customize profile & cloud sync"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (sessionState is AuthSessionState.Authenticated) {
                    val bioText = publicProfile?.bio?.trim().orEmpty()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bioText.ifBlank { "Add a study bio, target exam & avatar in Edit Profile." },
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = if (bioText.isBlank()) FontStyle.Italic else FontStyle.Normal,
                        color = if (bioText.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    val isOnlineVisible = privateProfile?.showOnlineStatus
                        ?: publicProfile?.showOnlineStatus
                        ?: true
                    val onlineColor = if (isOnlineVisible) {
                        StudyVerseTheme.extended.success
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val verifiedColor = if (sessionState.isEmailVerified) {
                        StudyVerseTheme.extended.success
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileSummaryPill(
                            label = if (friendsCount == 1) "1 Friend" else "$friendsCount Friends",
                            tint = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.Group,
                            modifier = Modifier.testTag("profile_summary_friends_pill")
                        )
                        ProfileSummaryPill(
                            label = if (sessionState.isEmailVerified) "Verified" else "Unverified",
                            tint = verifiedColor,
                            icon = Icons.Rounded.VerifiedUser,
                            modifier = Modifier.testTag("profile_summary_verified_pill")
                        )
                        ProfileSummaryPill(
                            label = if (isOnlineVisible) "Online" else "Hidden",
                            tint = onlineColor,
                            showStatusDot = true,
                            modifier = Modifier.testTag("profile_summary_online_pill")
                        )
                    }
                }

                if (!actionMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StudyVerseTheme.extended.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = actionMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                when (sessionState) {
                    AuthSessionState.Unauthenticated -> {
                        GradientPrimaryButton(
                            text = "Sign In with Google",
                            onClick = onOpenAuth,
                            icon = Icons.Rounded.LockOpen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_open_auth_button")
                        )
                    }

                    is AuthSessionState.Authenticated -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onEditProfileClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("profile_edit_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Profile")
                            }
                            FilledTonalButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("profile_open_settings_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Settings")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSummaryPill(
    label: String,
    tint: Color,
    icon: ImageVector? = null,
    showStatusDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showStatusDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(tint)
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileAndPrivacySheet(
    initialDisplayName: String,
    initialUsername: String,
    initialBio: String,
    initialPhotoUrl: String?,
    initialCoverPhotoUrl: String?,
    initialShowOnline: Boolean,
    initialShowLastSeen: Boolean,
    initialAllowFriendRequests: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean, Boolean, Boolean, String?, String?, String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember(initialDisplayName) { mutableStateOf(initialDisplayName) }
    var username by remember(initialUsername) { mutableStateOf(initialUsername) }
    var bio by remember(initialBio) { mutableStateOf(initialBio) }
    var photoUrl by remember(initialPhotoUrl) { mutableStateOf(initialPhotoUrl) }
    var coverPhotoUrl by remember(initialCoverPhotoUrl) { mutableStateOf(initialCoverPhotoUrl) }
    var showOnline by remember(initialShowOnline) { mutableStateOf(initialShowOnline) }
    var showLastSeen by remember(initialShowLastSeen) { mutableStateOf(initialShowLastSeen) }
    var allowRequests by remember(initialAllowFriendRequests) { mutableStateOf(initialAllowFriendRequests) }

    val overLimitRed = Color(0xFFE53935)
    val isDisplayNameOverLimit = displayName.length > 60
    val isUsernameOverLimit = username.length > 30
    val isBioOverLimit = bio.length > 150
    val hasCharacterLimitError = isDisplayNameOverLimit || isUsernameOverLimit || isBioOverLimit

    var isUploadingAvatar by remember { mutableStateOf(false) }
    var isUploadingCover by remember { mutableStateOf(false) }
    var mediaUploadError by remember { mutableStateOf<String?>(null) }

    fun handlePickedImage(uri: Uri, isCover: Boolean) {
        when (val validation = MediaValidationHelper.validateUri(context, uri, ChatMediaKind.IMAGE)) {
            is MediaValidationResult.Invalid -> {
                mediaUploadError = validation.reason
            }
            is MediaValidationResult.Valid -> {
                mediaUploadError = null
                scope.launch {
                    if (isCover) isUploadingCover = true else isUploadingAvatar = true
                    when (
                        val upload = CloudinaryMediaUploader.uploadAttachment(
                            context = context,
                            attachment = validation.attachment,
                            folder = "studyverse_profiles"
                        )
                    ) {
                        is MediaUploadResult.Success -> {
                            if (isCover) {
                                coverPhotoUrl = upload.secureUrl
                            } else {
                                photoUrl = upload.secureUrl
                            }
                        }
                        is MediaUploadResult.NotConfigured -> {
                            mediaUploadError = upload.message
                        }
                        is MediaUploadResult.Failure -> {
                            mediaUploadError = upload.message
                        }
                    }
                    if (isCover) isUploadingCover = false else isUploadingAvatar = false
                }
            }
        }
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) handlePickedImage(uri, isCover = false)
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) handlePickedImage(uri, isCover = true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit Profile & Privacy",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Cover & Profile Photo Picker Preview
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    if (!coverPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = coverPhotoUrl,
                            contentDescription = "Selected cover picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(StudyVerseTheme.extended.brandGradient)
                        )
                    }

                    Surface(
                        onClick = { if (!isUploadingCover) coverPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xAA070B1E),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("edit_cover_photo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isUploadingCover) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Uploading...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Change cover picture",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Change Cover",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 78.dp, start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Selected profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(StudyVerseTheme.extended.brandGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonOutline,
                                    contentDescription = "Profile photo placeholder",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { if (!isUploadingAvatar) avatarPickerLauncher.launch("image/*") },
                        enabled = !isUploadingAvatar,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_profile_photo_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isUploadingAvatar) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Uploading...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Change Photo")
                        }
                    }
                }
            }

            if (!mediaUploadError.isNullOrBlank()) {
                Text(
                    text = mediaUploadError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            val fieldErrorColors = OutlinedTextFieldDefaults.colors(
                errorBorderColor = overLimitRed,
                errorLabelColor = overLimitRed,
                errorSupportingTextColor = overLimitRed,
                errorCursorColor = overLimitRed
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                isError = isDisplayNameOverLimit,
                colors = fieldErrorColors,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isDisplayNameOverLimit) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.End
                        }
                    ) {
                        if (isDisplayNameOverLimit) {
                            Text(
                                text = "Exceeds 60 characters",
                                color = overLimitRed
                            )
                        }
                        Text(
                            text = "${displayName.length}/60",
                            color = if (isDisplayNameOverLimit) {
                                overLimitRed
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (isDisplayNameOverLimit) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_name_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username (letters, numbers, _)") },
                prefix = { Text("@") },
                singleLine = true,
                isError = isUsernameOverLimit,
                colors = fieldErrorColors,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUsernameOverLimit) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.End
                        }
                    ) {
                        if (isUsernameOverLimit) {
                            Text(
                                text = "Exceeds 30 characters",
                                color = overLimitRed
                            )
                        }
                        Text(
                            text = "${username.length}/30",
                            color = if (isUsernameOverLimit) {
                                overLimitRed
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (isUsernameOverLimit) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_username_input"),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                placeholder = { Text("Share your target exam, subjects & study goals...") },
                minLines = 3,
                maxLines = 4,
                isError = isBioOverLimit,
                colors = fieldErrorColors,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isBioOverLimit) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.End
                        }
                    ) {
                        if (isBioOverLimit) {
                            Text(
                                text = "Exceeds 150 characters",
                                color = overLimitRed
                            )
                        }
                        Text(
                            text = "${bio.length}/150",
                            color = if (isBioOverLimit) {
                                overLimitRed
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (isBioOverLimit) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_bio_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show Online Status", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Let friends see when you are actively studying",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = showOnline, onCheckedChange = { showOnline = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show Last Seen Timestamp", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Display last active time in Friends & Chats",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = showLastSeen, onCheckedChange = { showLastSeen = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Allow Friend Requests", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Allow peers from search to send friend requests",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = allowRequests, onCheckedChange = { allowRequests = it })
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            GradientPrimaryButton(
                text = if (isUploadingAvatar || isUploadingCover) "Uploading Media..." else "Save Profile & Privacy",
                onClick = {
                    if (!hasCharacterLimitError) {
                        onSave(
                            displayName,
                            username,
                            showOnline,
                            showLastSeen,
                            allowRequests,
                            bio,
                            photoUrl,
                            coverPhotoUrl
                        )
                    }
                },
                enabled = !isSaving && !isUploadingAvatar && !isUploadingCover && !hasCharacterLimitError,
                isLoading = isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (hasCharacterLimitError) 0.35f else 1f)
                    .testTag("save_profile_privacy_button")
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private data class StudyVerseBadge(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val unlockHint: String,
    val unlocked: Boolean,
    val icon: ImageVector
)

private fun computeStudyVerseBadges(uiState: HomeUiState): List<StudyVerseBadge> {
    val isSignedIn = uiState.sessionState is AuthSessionState.Authenticated
    val hasTrack = uiState.activeFocusCategory != null
    val hasDailyGoal = uiState.studyGoalConfig.targetMinutesPerDay >= 30
    val hasCompletedMinutes = uiState.studyGoalConfig.completedMinutesToday > 0
    val hasCustomHandle = !uiState.publicProfile?.username.isNullOrBlank()

    return listOf(
        StudyVerseBadge(
            id = "badge_first_steps",
            title = "Verified Learner",
            description = "Activated Cloud Firestore profile and cross-device study sync.",
            xpReward = 50,
            unlockHint = "Sign in with Google to verify your learner profile.",
            unlocked = isSignedIn,
            icon = Icons.Rounded.VerifiedUser
        ),
        StudyVerseBadge(
            id = "badge_track_explorer",
            title = "Track Explorer",
            description = "Pinned a primary exam or board syllabus track for daily focus.",
            xpReward = 75,
            unlockHint = "Pin an exam or board focus track from the Study tab.",
            unlocked = hasTrack,
            icon = Icons.Rounded.MenuBook
        ),
        StudyVerseBadge(
            id = "badge_goal_setter",
            title = "Goal Setter",
            description = "Configured a daily study commitment of at least 30 minutes.",
            xpReward = 50,
            unlockHint = "Set your Daily Study Goal to 30 minutes or higher.",
            unlocked = hasDailyGoal,
            icon = Icons.Rounded.TrackChanges
        ),
        StudyVerseBadge(
            id = "badge_handle_ready",
            title = "Peer Connector",
            description = "Established your public @username handle for study groups & calls.",
            xpReward = 100,
            unlockHint = "Set a @username handle under Edit Profile & Privacy.",
            unlocked = hasCustomHandle,
            icon = Icons.Rounded.AlternateEmail
        ),
        StudyVerseBadge(
            id = "badge_daily_streak",
            title = "Streak Igniter",
            description = "Logged active study minutes toward today's focus target.",
            xpReward = 100,
            unlockHint = "Complete daily study minutes to ignite your active streak.",
            unlocked = hasCompletedMinutes,
            icon = Icons.Rounded.LocalFireDepartment
        ),
        StudyVerseBadge(
            id = "badge_mock_master",
            title = "Mock Test Master",
            description = "Achieved top accuracy across timed AI Tutor practice drills.",
            xpReward = 150,
            unlockHint = "Complete 5 timed mock quizzes with 80%+ accuracy.",
            unlocked = false,
            icon = Icons.Rounded.Quiz
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AchievementsModalSheet(
    badges: List<StudyVerseBadge>,
    completedMinutesToday: Int,
    targetMinutesPerDay: Int,
    onDismiss: () -> Unit
) {
    val unlockedCount = badges.count { it.unlocked }
    val earnedXp = badges.filter { it.unlocked }.sumOf { it.xpReward }
    val currentLevel = (earnedXp / 100) + 1
    val xpIntoLevel = earnedXp % 100
    val levelProgress = (xpIntoLevel / 100f).coerceIn(0f, 1f)
    val streakText = if (completedMinutesToday > 0) "1 Day Streak" else "0 Day Streak"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "StudyVerse Achievements",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$unlockedCount of ${badges.size} badges unlocked • $streakText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "Level $currentLevel",
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            StudyVerseCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$earnedXp XP Earned",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$xpIntoLevel / 100 XP to Level ${currentLevel + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { levelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Today's focus: $completedMinutesToday / $targetMinutesPerDay min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            badges.forEach { badge ->
                StudyVerseCard(
                    modifier = Modifier.testTag("achievement_badge_${badge.id}"),
                    containerColor = if (badge.unlocked) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (badge.unlocked) {
                                        StudyVerseTheme.extended.success.copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                                contentDescription = if (badge.unlocked) "${badge.title} unlocked" else "${badge.title} locked",
                                tint = if (badge.unlocked) {
                                    StudyVerseTheme.extended.success
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                StatusPill(
                                    text = if (badge.unlocked) "+${badge.xpReward} XP" else "Locked • +${badge.xpReward} XP",
                                    color = if (badge.unlocked) {
                                        StudyVerseTheme.extended.success
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (badge.unlocked) badge.description else "Unlock: ${badge.unlockHint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("achievements_sheet_close_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Close")
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SnapchatMyProfileSheet(
    homeUiState: HomeUiState,
    currentUserProfile: PublicUserDirectory?,
    friendsCount: Int,
    blockedUsers: List<BlockedUserDoc>,
    peerProfiles: Map<String, PublicUserDirectory>,
    themePreference: ThemePreference?,
    onThemePreferenceChange: ((ThemePreference) -> Unit)?,
    onToggleNotifyWithChatPreview: () -> Unit,
    onUpdateProfileAndPrivacy: (
        displayName: String,
        username: String,
        showOnlineStatus: Boolean,
        showLastSeen: Boolean,
        allowFriendRequests: Boolean,
        bio: String?,
        photoUrl: String?,
        coverPhotoUrl: String?
    ) -> Unit,
    onClearProfileMessage: () -> Unit,
    onUnblockUser: (String) -> Unit,
    onSignOut: (Context) -> Unit,
    onOpenFriendsList: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val session = homeUiState.sessionState as? AuthSessionState.Authenticated
    val effectiveProfile = currentUserProfile ?: homeUiState.publicProfile
    val displayName = effectiveProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: session?.displayName
        ?: "StudyVerse Learner"
    val username = effectiveProfile?.username?.trim().orEmpty()
    val bio = effectiveProfile?.bio?.trim().orEmpty()
    val photoUrl = effectiveProfile?.photoUrl ?: session?.photoUrl
    val coverUrl = effectiveProfile?.coverPhotoUrl
    val streakDays = effectiveProfile?.streakDays ?: 0L
    val xpPoints = effectiveProfile?.xpPoints ?: 0L
    val level = (xpPoints / 100L) + 1L

    LaunchedEffect(homeUiState.profileActionMessage, homeUiState.isSavingProfile) {
        val msg = homeUiState.profileActionMessage
        if (msg != null && !homeUiState.isSavingProfile && msg.contains("updated", ignoreCase = true)) {
            showEditProfileSheet = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Snapchat-style Cover Banner + Close & Settings Gear on top
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                ) {
                    if (!coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = "Profile cover banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x55000000), Color(0x11000000), Color(0x55000000))
                                    )
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(StudyVerseTheme.extended.brandGradient)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.42f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("snap_profile_close_button")
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close My Profile",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { showSettingsSheet = true },
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.42f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("snap_profile_settings_button")
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Overlapping Circular Avatar + Edit Profile button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 104.dp, start = 20.dp, end = 20.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(4.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "$displayName avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(StudyVerseTheme.extended.brandGradient),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayName.take(1).uppercase(Locale.getDefault()),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onClearProfileMessage()
                            showEditProfileSheet = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileSnapLightGray,
                            contentColor = ProfileSnapCharcoal
                        ),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("snap_profile_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = displayName,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileSnapCharcoal
                    )
                    if (username.isNotBlank()) {
                        Text(
                            text = "@$username",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProfileSnapMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, ProfileSnapHairline)
                ) {
                    Text(
                        text = bio.ifBlank { "Add a bio in Edit Profile to let friends know what you're studying." },
                        fontSize = 14.sp,
                        fontStyle = if (bio.isBlank()) FontStyle.Italic else FontStyle.Normal,
                        color = if (bio.isBlank()) ProfileSnapMuted else ProfileSnapCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }

                // Streak & XP pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, ProfileSnapHairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B)
                            )
                            Column {
                                Text(
                                    text = "$streakDays Days",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProfileSnapCharcoal
                                )
                                Text("Study Streak", fontSize = 11.5.sp, color = ProfileSnapMuted)
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, ProfileSnapHairline)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = ProfileSnapBlue
                            )
                            Column {
                                Text(
                                    text = "$xpPoints XP",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProfileSnapCharcoal
                                )
                                Text("Level $level", fontSize = 11.5.sp, color = ProfileSnapMuted)
                            }
                        }
                    }
                }

                // Snapchat-style Friends Quick Card
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenFriendsList()
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, ProfileSnapHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snap_profile_friends_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ProfileSnapYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = null,
                                    tint = ProfileSnapCharcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (friendsCount == 1) "My Friends (1)" else "My Friends ($friendsCount)",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProfileSnapCharcoal
                                )
                                Text(
                                    text = "View active chats & study buddies",
                                    fontSize = 12.5.sp,
                                    color = ProfileSnapMuted
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open Friends",
                            tint = ProfileSnapMuted
                        )
                    }
                }

                if (!homeUiState.profileActionMessage.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = homeUiState.profileActionMessage,
                            fontSize = 13.sp,
                            color = ProfileSnapCharcoal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showEditProfileSheet && session != null) {
        EditProfileAndPrivacySheet(
            initialDisplayName = displayName,
            initialUsername = username,
            initialBio = bio,
            initialPhotoUrl = photoUrl,
            initialCoverPhotoUrl = coverUrl,
            initialShowOnline = homeUiState.privateProfile?.showOnlineStatus
                ?: effectiveProfile?.showOnlineStatus ?: true,
            initialShowLastSeen = homeUiState.privateProfile?.showLastSeen
                ?: effectiveProfile?.showLastSeen ?: true,
            initialAllowFriendRequests = homeUiState.privateProfile?.allowFriendRequests ?: true,
            isSaving = homeUiState.isSavingProfile,
            errorMessage = homeUiState.profileActionMessage,
            onDismiss = { showEditProfileSheet = false },
            onSave = onUpdateProfileAndPrivacy
        )
    }

    if (showSettingsSheet) {
        SnapchatSettingsSheet(
            sessionState = homeUiState.sessionState,
            publicProfile = effectiveProfile,
            privateProfile = homeUiState.privateProfile,
            blockedUsers = blockedUsers,
            peerProfiles = peerProfiles,
            notifyWithChatPreview = homeUiState.notifyWithChatPreview,
            themePreference = themePreference,
            onThemePreferenceChange = onThemePreferenceChange,
            onToggleNotifyWithChatPreview = onToggleNotifyWithChatPreview,
            onUnblockUser = onUnblockUser,
            onUpdatePrivacy = { showOnline, showLastSeen, allowRequests ->
                val activeSession = session ?: return@SnapchatSettingsSheet
                val fallbackHandle = username.takeIf { it.length >= 3 }
                    ?: "learner_${activeSession.uid.take(6)}"
                onUpdateProfileAndPrivacy(
                    displayName,
                    fallbackHandle,
                    showOnline,
                    showLastSeen,
                    allowRequests,
                    bio,
                    photoUrl,
                    coverUrl
                )
            },
            onSignOut = {
                showSettingsSheet = false
                onDismiss()
                onSignOut(context)
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}

private object StudyVerseAppSettingsStore {
    private const val PREFS_NAME = "studyverse_app_settings"
    private const val STATUS_PRIVACY_PREFS = "studyverse_status_privacy"

    private const val KEY_READ_RECEIPTS = "read_receipts_enabled"
    private const val KEY_AUTO_DOWNLOAD_MEDIA = "auto_download_media"
    private const val KEY_SAVE_RECEIVED_GALLERY = "save_received_media_gallery"
    private const val KEY_IN_APP_SOUNDS = "in_app_message_sounds"
    private const val KEY_CALL_VIBRATION_RINGTONE = "call_vibration_ringtone"
    private const val KEY_STORY_NOTE_NOTIFICATIONS = "story_note_notifications_enabled"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isReadReceiptsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_READ_RECEIPTS, true)
    fun setReadReceiptsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_READ_RECEIPTS, value).apply()
    }

    fun isAutoDownloadMedia(context: Context): Boolean = prefs(context).getBoolean(KEY_AUTO_DOWNLOAD_MEDIA, true)
    fun setAutoDownloadMedia(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_DOWNLOAD_MEDIA, value).apply()
    }

    fun isSaveMediaToGallery(context: Context): Boolean = prefs(context).getBoolean(KEY_SAVE_RECEIVED_GALLERY, false)
    fun setSaveMediaToGallery(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_SAVE_RECEIVED_GALLERY, value).apply()
    }

    fun isInAppSoundsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_IN_APP_SOUNDS, true)
    fun setInAppSoundsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_IN_APP_SOUNDS, value).apply()
    }

    fun isCallVibrationRingtoneEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_CALL_VIBRATION_RINGTONE, true)
    fun setCallVibrationRingtoneEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_CALL_VIBRATION_RINGTONE, value).apply()
    }

    fun isStoryNoteNotificationsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_STORY_NOTE_NOTIFICATIONS, true)

    fun setStoryNoteNotificationsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_STORY_NOTE_NOTIFICATIONS, value).apply()
    }

    fun loadStatusPrivacySummary(context: Context, uid: String?): Triple<StatusPrivacyMode, Set<String>, Set<String>> {
        if (uid.isNullOrBlank()) return Triple(StatusPrivacyMode.ALL_FRIENDS, emptySet(), emptySet())
        val sp = context.applicationContext.getSharedPreferences(STATUS_PRIVACY_PREFS, Context.MODE_PRIVATE)
        val mode = StatusPrivacyMode.fromWire(sp.getString("mode_$uid", StatusPrivacyMode.ALL_FRIENDS.wireValue))
        val allowed = sp.getStringSet("allowed_$uid", emptySet())?.toSet().orEmpty()
        val excluded = sp.getStringSet("excluded_$uid", emptySet())?.toSet().orEmpty()
        return Triple(mode, allowed, excluded)
    }

    fun saveStatusPrivacy(
        context: Context,
        uid: String?,
        mode: StatusPrivacyMode,
        allowed: Set<String>,
        excluded: Set<String>
    ) {
        if (uid.isNullOrBlank()) return
        val sp = context.applicationContext.getSharedPreferences(STATUS_PRIVACY_PREFS, Context.MODE_PRIVATE)
        sp.edit()
            .putString("mode_$uid", mode.wireValue)
            .putStringSet("allowed_$uid", allowed)
            .putStringSet("excluded_$uid", excluded)
            .apply()
    }
}

private fun calculateDirectorySizeBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    var total = 0L
    dir.listFiles()?.forEach { child ->
        total += calculateDirectorySizeBytes(child)
    }
    return total
}

private fun deleteDirectoryContents(dir: File?) {
    if (dir == null || !dir.exists()) return
    dir.listFiles()?.forEach { child ->
        runCatching { child.deleteRecursively() }
    }
}

private fun formatCacheSizeLabel(bytes: Long): String {
    if (bytes <= 1024L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.getDefault(), "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.getDefault(), "%.1f MB", mb)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SnapchatSettingsSheet(
    sessionState: AuthSessionState,
    publicProfile: PublicUserDirectory?,
    privateProfile: PrivateUserProfile?,
    blockedUsers: List<BlockedUserDoc>,
    peerProfiles: Map<String, PublicUserDirectory>,
    notifyWithChatPreview: Boolean,
    themePreference: ThemePreference?,
    onThemePreferenceChange: ((ThemePreference) -> Unit)?,
    onToggleNotifyWithChatPreview: () -> Unit,
    onUnblockUser: (String) -> Unit,
    onUpdatePrivacy: (showOnline: Boolean, showLastSeen: Boolean, allowFriendRequests: Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentUid = (sessionState as? AuthSessionState.Authenticated)?.uid ?: publicProfile?.uid
    val signedInEmail = (sessionState as? AuthSessionState.Authenticated)?.email
        ?.takeIf { it.isNotBlank() }
        ?: privateProfile?.email.orEmpty()
    val isAdminUser = signedInEmail.equals(ADMIN_SUPPORT_EMAIL, ignoreCase = true)

    // Privacy & Safety persisted states
    var screenshotAlertsEnabled by remember(context) {
        mutableStateOf(StudyVerseScreenshotEventBus.isScreenshotAlertsEnabled(context))
    }
    var readReceiptsEnabled by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isReadReceiptsEnabled(context))
    }
    var showOnline by remember(privateProfile?.showOnlineStatus, publicProfile?.showOnlineStatus) {
        mutableStateOf(privateProfile?.showOnlineStatus ?: publicProfile?.showOnlineStatus ?: true)
    }
    var showLastSeen by remember(privateProfile?.showLastSeen, publicProfile?.showLastSeen) {
        mutableStateOf(privateProfile?.showLastSeen ?: publicProfile?.showLastSeen ?: true)
    }
    var allowRequests by remember(privateProfile?.allowFriendRequests) {
        mutableStateOf(privateProfile?.allowFriendRequests ?: true)
    }
    var statusPrivacyState by remember(context, currentUid) {
        mutableStateOf(StudyVerseAppSettingsStore.loadStatusPrivacySummary(context, currentUid))
    }
    var hasPinConfigured by remember {
        mutableStateOf(ChatLockManager.hasPinConfigured(context))
    }

    // Media & Storage persisted states
    var autoDownloadMedia by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isAutoDownloadMedia(context))
    }
    var saveReceivedMediaToGallery by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isSaveMediaToGallery(context))
    }
    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    var isClearingCache by remember { mutableStateOf(false) }

    // Notifications & Sounds persisted states
    var storyNoteNotificationsEnabled by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isStoryNoteNotificationsEnabled(context))
    }
    var inAppMessageSounds by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isInAppSoundsEnabled(context))
    }
    var callVibrationRingtone by remember(context) {
        mutableStateOf(StudyVerseAppSettingsStore.isCallVibrationRingtoneEnabled(context))
    }

    // Sub-sheets & Dialogs
    var showPinDialog by remember { mutableStateOf(false) }
    var showBlockedUsersSheet by remember { mutableStateOf(false) }
    var showStatusPrivacySheet by remember { mutableStateOf(false) }
    var showAdminReportsSheet by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cacheSizeBytes = withContext(Dispatchers.IO) {
            calculateDirectorySizeBytes(context.cacheDir) +
                calculateDirectorySizeBytes(context.externalCacheDir)
        }
    }

    val statusPrivacySummary = remember(statusPrivacyState) {
        val (mode, allowed, excluded) = statusPrivacyState
        when (mode) {
            StatusPrivacyMode.ALL_FRIENDS -> "My Friends (All)"
            StatusPrivacyMode.EXCEPT -> if (excluded.isEmpty()) "My Friends Except..." else "Friends except ${excluded.size}"
            StatusPrivacyMode.ONLY_WITH -> if (allowed.isEmpty()) "Only Share With..." else "Only ${allowed.size} friend${if (allowed.size == 1) "" else "s"}"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = ProfileSnapCharcoal
                        )
                        Text(
                            text = "Settings",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfileSnapCharcoal
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Settings",
                            tint = ProfileSnapCharcoal
                        )
                    }
                }

                // 1. Privacy & Safety Card
                SettingsSectionCard(
                    title = "Privacy & Safety",
                    icon = Icons.Rounded.Security,
                    iconTint = ProfileSnapBlue,
                    testTag = "settings_privacy_chat_lock_section"
                ) {
                    SettingsToggleRow(
                        title = "Screenshot & Save Alerts",
                        subtitle = "Alert in chat when screenshots are taken or media is saved",
                        checked = screenshotAlertsEnabled,
                        testTag = "settings_screenshot_alerts_switch",
                        onCheckedChange = { checked ->
                            screenshotAlertsEnabled = checked
                            StudyVerseScreenshotEventBus.setScreenshotAlertsEnabled(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Read Receipts (✓✓ Opened)",
                        subtitle = "Let friends know when you open their messages",
                        checked = readReceiptsEnabled,
                        testTag = "settings_read_receipts_switch",
                        onCheckedChange = { checked ->
                            readReceiptsEnabled = checked
                            StudyVerseAppSettingsStore.setReadReceiptsEnabled(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Show Online Status",
                        subtitle = "Let friends see when you are active now",
                        checked = showOnline,
                        testTag = "settings_show_online_switch",
                        onCheckedChange = { checked ->
                            showOnline = checked
                            onUpdatePrivacy(checked, showLastSeen, allowRequests)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Show Last Seen",
                        subtitle = "Show last active timestamp in Inbox & Chat",
                        checked = showLastSeen,
                        testTag = "settings_show_last_seen_switch",
                        onCheckedChange = { checked ->
                            showLastSeen = checked
                            onUpdatePrivacy(showOnline, checked, allowRequests)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Allow Friend Requests",
                        subtitle = "Allow learners to add you from search",
                        checked = allowRequests,
                        testTag = "settings_allow_friend_requests_switch",
                        onCheckedChange = { checked ->
                            allowRequests = checked
                            onUpdatePrivacy(showOnline, showLastSeen, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsNavigationRow(
                        title = "Status Privacy",
                        subtitle = statusPrivacySummary,
                        testTag = "settings_status_privacy_row",
                        onClick = { showStatusPrivacySheet = true }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsNavigationRow(
                        title = "Blocked Users",
                        subtitle = if (blockedUsers.isEmpty()) {
                            "No blocked accounts"
                        } else {
                            "${blockedUsers.size} blocked account${if (blockedUsers.size == 1) "" else "s"}"
                        },
                        badgeText = if (blockedUsers.isNotEmpty()) "${blockedUsers.size}" else null,
                        badgeTint = ProfileSnapRed,
                        testTag = "settings_blocked_users_section",
                        onClick = { showBlockedUsersSheet = true }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chat Lock 4-Digit PIN",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfileSnapCharcoal
                            )
                            Text(
                                text = if (hasPinConfigured) {
                                    "4-digit PIN active for Locked Chats vault"
                                } else {
                                    "Protect locked conversations with a 4-digit PIN"
                                },
                                fontSize = 12.sp,
                                color = ProfileSnapMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (hasPinConfigured) {
                                TextButton(
                                    onClick = {
                                        ChatLockManager.clearPin(context)
                                        hasPinConfigured = false
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Clear", color = ProfileSnapRed, fontSize = 12.5.sp)
                                }
                            }
                            FilledTonalButton(
                                onClick = { showPinDialog = true },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ProfileSnapLightGray,
                                    contentColor = ProfileSnapCharcoal
                                ),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_chat_lock_pin_button")
                            ) {
                                Text(
                                    text = if (hasPinConfigured) "Change PIN" else "Set PIN",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    val appLockActive = remember {
                        StudyVerseAppLockStore.isEnabled(context) && StudyVerseAppLockStore.hasPin(context)
                    }
                    val appLockBio = remember { StudyVerseAppLockStore.isBiometricEnabled(context) }
                    val appLockTimeoutLabel = remember {
                        StudyVerseAppLockStore.timeoutLabel(StudyVerseAppLockStore.getTimeoutMs(context))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_studyverse_app_lock_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "StudyVerse App Lock",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfileSnapCharcoal
                            )
                            Text(
                                text = if (appLockActive) {
                                    val bioPart = if (appLockBio) " + Fingerprint" else ""
                                    "Active • 4-Digit PIN$bioPart • $appLockTimeoutLabel"
                                } else {
                                    "Off • Protect entire app with PIN, Fingerprint & timeout"
                                },
                                fontSize = 12.sp,
                                color = ProfileSnapMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                onDismiss()
                                StudyVerseAppLockStore.requestOpenSettings()
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (appLockActive) {
                                    ProfileSnapBlue.copy(alpha = 0.14f)
                                } else {
                                    ProfileSnapLightGray
                                },
                                contentColor = if (appLockActive) ProfileSnapBlue else ProfileSnapCharcoal
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_studyverse_app_lock_button")
                        ) {
                            Text(
                                text = if (appLockActive) "Manage" else "Set Up",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 2. Media & Storage Card
                SettingsSectionCard(
                    title = "Media & Storage",
                    icon = Icons.Rounded.PhotoLibrary,
                    iconTint = Color(0xFF0F766E),
                    testTag = "settings_media_storage_section"
                ) {
                    SettingsToggleRow(
                        title = "Auto-Download Media",
                        subtitle = "Automatically load photos and voice notes in chats",
                        checked = autoDownloadMedia,
                        testTag = "settings_auto_download_media_switch",
                        onCheckedChange = { checked ->
                            autoDownloadMedia = checked
                            StudyVerseAppSettingsStore.setAutoDownloadMedia(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Save Received Media to Gallery",
                        subtitle = "Automatically save downloaded photos & videos to gallery",
                        checked = saveReceivedMediaToGallery,
                        testTag = "settings_save_media_gallery_switch",
                        onCheckedChange = { checked ->
                            saveReceivedMediaToGallery = checked
                            StudyVerseAppSettingsStore.setSaveMediaToGallery(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_cache_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Clear Image & App Cache",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfileSnapCharcoal
                            )
                            Text(
                                text = "Currently using ${formatCacheSizeLabel(cacheSizeBytes)}",
                                fontSize = 12.sp,
                                color = ProfileSnapMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            enabled = !isClearingCache,
                            onClick = {
                                isClearingCache = true
                                scope.launch {
                                    val clearedLabel = formatCacheSizeLabel(cacheSizeBytes)
                                    val remaining = withContext(Dispatchers.IO) {
                                        runCatching {
                                            Coil.imageLoader(context.applicationContext).memoryCache?.clear()
                                            Coil.imageLoader(context.applicationContext).diskCache?.clear()
                                        }
                                        deleteDirectoryContents(context.cacheDir)
                                        deleteDirectoryContents(context.externalCacheDir)
                                        calculateDirectorySizeBytes(context.cacheDir) +
                                            calculateDirectorySizeBytes(context.externalCacheDir)
                                    }
                                    cacheSizeBytes = remaining
                                    isClearingCache = false
                                    snackbarHostState.showSnackbar("Cleared $clearedLabel of cached images & files.")
                                }
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ProfileSnapLightGray,
                                contentColor = ProfileSnapCharcoal
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_clear_cache_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isClearingCache) "Clearing..." else "Clear",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 3. Notifications & Sounds Card
                SettingsSectionCard(
                    title = "Notifications & Sounds",
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = Color(0xFFD97706),
                    testTag = "settings_notifications_sounds_section"
                ) {
                    SettingsToggleRow(
                        title = "Story & Note Notifications",
                        subtitle = "Notify when friends post a new Story or share a Note",
                        checked = storyNoteNotificationsEnabled,
                        testTag = "settings_story_note_notifications_switch",
                        onCheckedChange = { checked ->
                            storyNoteNotificationsEnabled = checked
                            StudyVerseAppSettingsStore.setStoryNoteNotificationsEnabled(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Notify with Chat Preview",
                        subtitle = "Include message text in push & alert banners",
                        checked = notifyWithChatPreview,
                        testTag = "settings_notify_preview_switch",
                        onCheckedChange = { onToggleNotifyWithChatPreview() }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "In-App Message Sounds",
                        subtitle = "Play subtle tones when sending or receiving messages",
                        checked = inAppMessageSounds,
                        testTag = "settings_in_app_sounds_switch",
                        onCheckedChange = { checked ->
                            inAppMessageSounds = checked
                            StudyVerseAppSettingsStore.setInAppSoundsEnabled(context, checked)
                        }
                    )

                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)

                    SettingsToggleRow(
                        title = "Call Vibration & Ringtone",
                        subtitle = "Vibrate and ring for incoming voice & video calls",
                        checked = callVibrationRingtone,
                        testTag = "settings_call_vibration_switch",
                        onCheckedChange = { checked ->
                            callVibrationRingtone = checked
                            StudyVerseAppSettingsStore.setCallVibrationRingtoneEnabled(context, checked)
                        }
                    )
                }

                // 4. App Appearance (when callback provided)
                if (themePreference != null && onThemePreferenceChange != null) {
                    SettingsSectionCard(
                        title = "App Appearance",
                        icon = Icons.Rounded.Palette,
                        iconTint = ProfileSnapCharcoal,
                        testTag = "settings_appearance_section"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemePreference.entries.forEach { option ->
                                FilterChip(
                                    selected = themePreference == option,
                                    onClick = { onThemePreferenceChange(option) },
                                    label = { Text(option.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("profile_theme_${option.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // 5. Admin & Support Card
                SettingsSectionCard(
                    title = if (isAdminUser) "Admin & Support" else "Support & Info",
                    icon = if (isAdminUser) Icons.Rounded.AdminPanelSettings else Icons.Rounded.SupportAgent,
                    iconTint = if (isAdminUser) Color(0xFF6D28D9) else ProfileSnapBlue,
                    testTag = "settings_admin_support_section"
                ) {
                    if (isAdminUser) {
                        SettingsNavigationRow(
                            title = "🛡️ Admin Reports Inbox",
                            subtitle = "Review & resolve user safety reports in real time",
                            badgeText = "Admin",
                            badgeTint = Color(0xFF6D28D9),
                            testTag = "settings_admin_reports_inbox_row",
                            onClick = { showAdminReportsSheet = true }
                        )
                        HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)
                    }

                    SettingsNavigationRow(
                        title = "Help & App Info",
                        subtitle = "StudyVerse v${BuildConfig.VERSION_NAME} • Safety & support contact",
                        testTag = "settings_help_app_info_row",
                        onClick = { showHelpDialog = true }
                    )
                }

                // 6. Log Out
                if (sessionState is AuthSessionState.Authenticated) {
                    Surface(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = ProfileSnapRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, ProfileSnapRed.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_logout_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = ProfileSnapRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Log Out",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProfileSnapRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }

    if (showBlockedUsersSheet) {
        SettingsBlockedUsersSheet(
            blockedUsers = blockedUsers,
            peerProfiles = peerProfiles,
            onUnblockUser = { uid ->
                onUnblockUser(uid)
                scope.launch { snackbarHostState.showSnackbar("Account unblocked.") }
            },
            onDismiss = { showBlockedUsersSheet = false }
        )
    }

    if (showStatusPrivacySheet) {
        val (mode, allowed, excluded) = statusPrivacyState
        val availableFriends = remember(peerProfiles, currentUid) {
            peerProfiles.values
                .filter { it.uid.isNotBlank() && it.uid != currentUid }
                .sortedBy { it.displayName.lowercase(Locale.ROOT) }
        }
        SettingsStatusPrivacySheet(
            initialMode = mode,
            initialAllowedUids = allowed,
            initialExcludedUids = excluded,
            friends = availableFriends,
            onDismiss = { showStatusPrivacySheet = false },
            onSave = { newMode, newAllowed, newExcluded ->
                StudyVerseAppSettingsStore.saveStatusPrivacy(
                    context = context,
                    uid = currentUid,
                    mode = newMode,
                    allowed = newAllowed,
                    excluded = newExcluded
                )
                statusPrivacyState = Triple(newMode, newAllowed, newExcluded)
                showStatusPrivacySheet = false
                scope.launch { snackbarHostState.showSnackbar("Status privacy updated.") }
            }
        )
    }

    if (showAdminReportsSheet && isAdminUser) {
        AdminReportsInboxSheet(
            onDismiss = { showAdminReportsSheet = false }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = null,
                    tint = ProfileSnapBlue
                )
            },
            title = {
                Text(
                    text = "Help & App Info",
                    color = ProfileSnapCharcoal,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "StudyVerse v${BuildConfig.VERSION_NAME}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProfileSnapCharcoal
                    )
                    Text(
                        text = "Your all-in-one study companion with AI Tutor, live exam tracks, 24h Status updates, and private 1-on-1 chats & calls.",
                        fontSize = 13.sp,
                        color = ProfileSnapMuted
                    )
                    HorizontalDivider(color = ProfileSnapHairline, thickness = 0.6.dp)
                    Text(
                        text = "Safety & Support: $ADMIN_SUPPORT_EMAIL",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ProfileSnapBlue
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$ADMIN_SUPPORT_EMAIL")
                                putExtra(Intent.EXTRA_SUBJECT, "StudyVerse Support Request")
                            }
                            context.startActivity(mailIntent)
                        }
                        showHelpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileSnapBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Contact Support", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Close", color = ProfileSnapCharcoal)
                }
            }
        )
    }

    if (showPinDialog) {
        SettingsChatLockPinDialog(
            hasExistingPin = hasPinConfigured,
            onSavePin = { pin ->
                val ok = ChatLockManager.savePin(context, pin)
                if (ok) {
                    hasPinConfigured = true
                    showPinDialog = false
                }
                ok
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = ProfileSnapRed
                )
            },
            title = {
                Text(
                    text = "Log Out of StudyVerse?",
                    color = ProfileSnapCharcoal,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your cloud chats, study streaks, and profile remain safely synced. You can sign back in anytime.",
                    color = ProfileSnapMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileSnapRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("settings_logout_confirm_button")
                ) {
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = ProfileSnapCharcoal)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF9FAFB),
        border = BorderStroke(1.dp, ProfileSnapHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileSnapCharcoal
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ProfileSnapCharcoal
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ProfileSnapMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeTint: Color = ProfileSnapBlue,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ProfileSnapCharcoal
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = ProfileSnapMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeTint.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = ProfileSnapMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBlockedUsersSheet(
    blockedUsers: List<BlockedUserDoc>,
    peerProfiles: Map<String, PublicUserDirectory>,
    onUnblockUser: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = ProfileSnapRed
                    )
                    Text(
                        text = "Blocked Users (${blockedUsers.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileSnapCharcoal
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close blocked users",
                        tint = ProfileSnapCharcoal
                    )
                }
            }

            HorizontalDivider(color = ProfileSnapHairline, thickness = 0.7.dp)

            if (blockedUsers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ProfileSnapMuted.copy(alpha = 0.6f),
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "No blocked accounts",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProfileSnapCharcoal
                    )
                    Text(
                        text = "People you block in chats will appear here.",
                        fontSize = 12.5.sp,
                        color = ProfileSnapMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((blockedUsers.size * 68).coerceIn(80, 360).dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(blockedUsers, key = { it.blockedUid }) { block ->
                        val peer = peerProfiles[block.blockedUid]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = peer?.displayName?.takeIf { it.isNotBlank() } ?: block.blockedUid,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ProfileSnapCharcoal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = peer?.username?.takeIf { it.isNotBlank() }?.let { "@$it" }
                                    ?: block.reason?.takeIf { it.isNotBlank() }
                                    ?: "Blocked account"
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    color = ProfileSnapMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FilledTonalButton(
                                onClick = { onUnblockUser(block.blockedUid) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ProfileSnapLightGray,
                                    contentColor = ProfileSnapCharcoal
                                ),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_unblock_${block.blockedUid}")
                            ) {
                                Text("Unblock", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsStatusPrivacySheet(
    initialMode: StatusPrivacyMode,
    initialAllowedUids: Set<String>,
    initialExcludedUids: Set<String>,
    friends: List<PublicUserDirectory>,
    onDismiss: () -> Unit,
    onSave: (StatusPrivacyMode, Set<String>, Set<String>) -> Unit
) {
    var selectedMode by remember { mutableStateOf(initialMode) }
    var allowedUids by remember { mutableStateOf(initialAllowedUids) }
    var excludedUids by remember { mutableStateOf(initialExcludedUids) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = ProfileSnapBlue
                    )
                    Text(
                        text = "Status Privacy",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileSnapCharcoal
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close status privacy",
                        tint = ProfileSnapCharcoal
                    )
                }
            }

            Text(
                text = "Choose who can see your 24-hour status updates.",
                fontSize = 13.sp,
                color = ProfileSnapMuted
            )

            val options = listOf(
                Triple(StatusPrivacyMode.ALL_FRIENDS, "My Friends", "Share with all your StudyVerse friends"),
                Triple(StatusPrivacyMode.EXCEPT, "My Friends Except...", "Hide your status from selected friends"),
                Triple(StatusPrivacyMode.ONLY_WITH, "Only Share With...", "Only selected friends can view your status")
            )

            options.forEach { (mode, title, subtitle) ->
                Surface(
                    onClick = { selectedMode = mode },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedMode == mode) ProfileSnapBlue.copy(alpha = 0.08f) else Color(0xFFF9FAFB),
                    border = BorderStroke(
                        1.dp,
                        if (selectedMode == mode) ProfileSnapBlue.copy(alpha = 0.45f) else ProfileSnapHairline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfileSnapCharcoal
                            )
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                color = ProfileSnapMuted
                            )
                        }
                    }
                }
            }

            if (selectedMode != StatusPrivacyMode.ALL_FRIENDS) {
                HorizontalDivider(color = ProfileSnapHairline, thickness = 0.7.dp)
                Text(
                    text = if (selectedMode == StatusPrivacyMode.EXCEPT) {
                        "Select friends to exclude (${excludedUids.size})"
                    } else {
                        "Select friends to share with (${allowedUids.size})"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileSnapCharcoal
                )

                if (friends.isEmpty()) {
                    Text(
                        text = "No friends synced yet. Add friends in Chats to customize individual status visibility.",
                        fontSize = 12.5.sp,
                        color = ProfileSnapMuted
                    )
                } else {
                    friends.forEach { friend ->
                        val isChecked = if (selectedMode == StatusPrivacyMode.EXCEPT) {
                            friend.uid in excludedUids
                        } else {
                            friend.uid in allowedUids
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (selectedMode == StatusPrivacyMode.EXCEPT) {
                                        excludedUids = if (isChecked) excludedUids - friend.uid else excludedUids + friend.uid
                                    } else {
                                        allowedUids = if (isChecked) allowedUids - friend.uid else allowedUids + friend.uid
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (selectedMode == StatusPrivacyMode.EXCEPT) {
                                        excludedUids = if (checked) excludedUids + friend.uid else excludedUids - friend.uid
                                    } else {
                                        allowedUids = if (checked) allowedUids + friend.uid else allowedUids - friend.uid
                                    }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = friend.displayName.ifBlank { friend.username },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ProfileSnapCharcoal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (friend.username.isNotBlank()) {
                                    Text(
                                        text = "@${friend.username}",
                                        fontSize = 12.sp,
                                        color = ProfileSnapMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(selectedMode, allowedUids, excludedUids) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfileSnapBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_status_privacy_save_button")
            ) {
                Text("Save Status Privacy", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminReportsInboxSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reportsFlow = remember(context) { observeAdminSafetyReports(context.applicationContext) }
    val reports by reportsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedFilter by remember { mutableStateOf("pending") }
    var updatingReportId by remember { mutableStateOf<String?>(null) }

    val pendingCount = remember(reports) { reports.count { it.status == "pending" } }
    val resolvedCount = remember(reports) { reports.count { it.status == "resolved" } }
    val filteredReports = remember(reports, selectedFilter) {
        when (selectedFilter) {
            "pending" -> reports.filter { it.status == "pending" }
            "resolved" -> reports.filter { it.status == "resolved" }
            else -> reports
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = Color(0xFF6D28D9)
                    )
                    Column {
                        Text(
                            text = "Admin Reports Inbox",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfileSnapCharcoal
                        )
                        Text(
                            text = "${reports.size} total • $pendingCount pending",
                            fontSize = 12.sp,
                            color = ProfileSnapMuted
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Admin Reports Inbox",
                        tint = ProfileSnapCharcoal
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("pending", "Pending ($pendingCount)", "admin_reports_filter_pending"),
                    Triple("resolved", "Resolved ($resolvedCount)", "admin_reports_filter_resolved"),
                    Triple("all", "All (${reports.size})", "admin_reports_filter_all")
                ).forEach { (key, label, tag) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(tag)
                    )
                }
            }

            HorizontalDivider(color = ProfileSnapHairline, thickness = 0.7.dp)

            if (filteredReports.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = if (selectedFilter == "pending") "All clear — no pending reports" else "No reports in this filter",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProfileSnapCharcoal
                    )
                    Text(
                        text = "New safety reports submitted by users appear here live.",
                        fontSize = 12.5.sp,
                        color = ProfileSnapMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .testTag("admin_reports_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredReports, key = { it.id }) { report ->
                        AdminReportItemCard(
                            report = report,
                            isUpdating = updatingReportId == report.id,
                            onToggleResolve = {
                                val nextStatus = if (report.status == "resolved") "pending" else "resolved"
                                updatingReportId = report.id
                                scope.launch {
                                    updateSafetyReportStatus(
                                        context = context.applicationContext,
                                        reportId = report.id,
                                        newStatus = nextStatus
                                    )
                                    updatingReportId = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportItemCard(
    report: SafetyReportDoc,
    isUpdating: Boolean,
    onToggleResolve: () -> Unit
) {
    val isResolved = report.status == "resolved"
    val timeText = remember(report.timestamp) {
        val ms = report.timestamp?.toDate()?.time
        if (ms == null) "Just now"
        else SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(ms))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF9FAFB),
        border = BorderStroke(
            1.dp,
            if (isResolved) ProfileSnapHairline else ProfileSnapRed.copy(alpha = 0.28f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_report_card_${report.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isResolved) Color(0xFF10B981).copy(alpha = 0.14f) else ProfileSnapRed.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = if (isResolved) Color(0xFF059669) else ProfileSnapRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = report.reason,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isResolved) Color(0xFF059669) else ProfileSnapRed
                        )
                    }
                }
                Text(
                    text = timeText,
                    fontSize = 11.sp,
                    color = ProfileSnapMuted
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Reported: ${report.reportedName}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileSnapCharcoal
                )
                Text(
                    text = "By: ${report.reporterName}",
                    fontSize = 12.5.sp,
                    color = ProfileSnapMuted
                )
            }

            if (report.details.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, ProfileSnapHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = report.details,
                        fontSize = 13.sp,
                        color = ProfileSnapCharcoal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    enabled = !isUpdating,
                    onClick = onToggleResolve,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isResolved) ProfileSnapLightGray else Color(0xFF10B981).copy(alpha = 0.16f),
                        contentColor = if (isResolved) ProfileSnapCharcoal else Color(0xFF047857)
                    ),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_report_resolve_${report.id}")
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = if (isResolved) "Reopen" else "Mark Resolved",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsChatLockPinDialog(
    hasExistingPin: Boolean,
    onSavePin: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Fingerprint,
                contentDescription = null,
                tint = ProfileSnapBlue
            )
        },
        title = {
            Text(
                text = if (hasExistingPin) "Update 4-Digit Chat PIN" else "Set 4-Digit Chat PIN",
                color = ProfileSnapCharcoal,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Choose a 4-digit PIN to protect locked conversations.",
                    fontSize = 13.5.sp,
                    color = ProfileSnapMuted
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw ->
                        pinInput = raw.filter { it.isDigit() }.take(4)
                        errorText = null
                    },
                    label = { Text("4-Digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorText != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(text = errorText.orEmpty(), color = ProfileSnapRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput.length != 4) {
                        errorText = "Please enter 4 digits."
                    } else if (!onSavePin(pinInput)) {
                        errorText = "Invalid 4-digit PIN."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfileSnapBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ProfileSnapCharcoal)
            }
        }
    )
}
