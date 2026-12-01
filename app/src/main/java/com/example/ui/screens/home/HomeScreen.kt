package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.AuthSessionState
import com.example.core.model.StudyCategory
import com.example.core.model.ThemePreference
import com.example.ui.components.EmptyModuleStateCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudyVerseCard
import com.example.ui.components.StudyVerseWordmark
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.StudyVerseTheme
import com.example.ui.viewmodel.HomeUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    isDarkTheme: Boolean,
    onToggleTheme: (ThemePreference) -> Unit,
    onOpenAiTutor: (String?) -> Unit,
    onOpenStudyTab: () -> Unit,
    onOpenStudyCategory: (StudyCategory) -> Unit,
    onOpenFriendsInbox: () -> Unit,
    onOpenAuth: () -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showGoalSheet by remember { mutableStateOf(false) }
    var showProgressSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                HomeTopBar(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenFriendsInbox = onOpenFriendsInbox
                )
            }

            item {
                WelcomeSection(
                    sessionState = uiState.sessionState,
                    onOpenAuth = onOpenAuth
                )
            }

            item {
                AiTutorHeroShortcutCard(
                    onOpenAiTutor = { onOpenAiTutor(null) }
                )
            }

            item {
                DailyGoalAndProgressRow(
                    targetMinutes = uiState.studyGoalConfig.targetMinutesPerDay,
                    completedMinutes = uiState.studyGoalConfig.completedMinutesToday,
                    activeTrackTitle = uiState.activeFocusCategory?.title,
                    onAdjustGoalClick = { showGoalSheet = true },
                    onStudyProgressClick = { showProgressSheet = true }
                )
            }

            item {
                SectionHeader(
                    title = "Study Shortcuts",
                    subtitle = "Jump directly into core boards and skills",
                    actionLabel = "All 13",
                    onActionClick = onOpenStudyTab
                )
            }

            item {
                StudyShortcutsGrid(
                    categories = uiState.quickStudyCategories,
                    onCategoryClick = onOpenStudyCategory
                )
            }

            item {
                ContinueLearningSection(
                    activeFocusCategory = uiState.activeFocusCategory,
                    onOpenStudyTab = onOpenStudyTab,
                    onAskAiForFocus = { category -> onOpenAiTutor(category.title) }
                )
            }

            item {
                SectionHeader(
                    title = "Competitive Exam Shortcuts",
                    subtitle = "Structured tracks across national & state exams",
                    actionLabel = "Explore",
                    onActionClick = onOpenStudyTab
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(uiState.competitiveShortcuts, key = { it.id }) { category ->
                        CompetitiveShortcutChipCard(
                            category = category,
                            onClick = { onOpenStudyCategory(category) }
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Recent Activity",
                    subtitle = "Study sessions and AI Tutor history"
                )
            }

            item {
                EmptyModuleStateCard(
                    icon = Icons.Rounded.History,
                    title = "No synced study activity yet",
                    message = "Your completed lessons, quiz attempts, and AI Tutor threads will appear here once cloud sync and AI backend services are connected.",
                    actionLabel = "Open AI Tutor",
                    onActionClick = { onOpenAiTutor(null) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showGoalSheet) {
        var sliderMinutes by remember(uiState.studyGoalConfig.targetMinutesPerDay) {
            mutableFloatStateOf(uiState.studyGoalConfig.targetMinutesPerDay.toFloat())
        }
        ModalBottomSheet(
            onDismissRequest = { showGoalSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Daily Study Goal",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Saved locally on your device. Cloud cross-device sync activates once backend storage is connected.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "${sliderMinutes.roundToInt()} minutes / day",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = sliderMinutes,
                    onValueChange = { sliderMinutes = it },
                    valueRange = 15f..180f,
                    steps = 10,
                    modifier = Modifier.testTag("daily_goal_slider")
                )
                Spacer(modifier = Modifier.height(16.dp))
                GradientPrimaryButton(
                    text = "Save Daily Goal",
                    onClick = {
                        onUpdateDailyGoal(sliderMinutes.roundToInt())
                        showGoalSheet = false
                    },
                    icon = Icons.Rounded.CheckCircleOutline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_daily_goal_button")
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showProgressSheet) {
        StudyProgressBreakdownSheet(
            uiState = uiState,
            onDismiss = { showProgressSheet = false },
            onOpenStudyTab = {
                showProgressSheet = false
                onOpenStudyTab()
            },
            onOpenAiTutor = {
                showProgressSheet = false
                onOpenAiTutor(uiState.activeFocusCategory?.title)
            }
        )
    }
}

@Composable
private fun HomeTopBar(
    isDarkTheme: Boolean,
    onToggleTheme: (ThemePreference) -> Unit,
    onOpenFriendsInbox: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StudyVerseWordmark(showTagline = true)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, StudyVerseTheme.extended.cardBorder)
            ) {
                IconButton(
                    onClick = onOpenFriendsInbox,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("friends_inbox_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = "Friends and Inbox",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, StudyVerseTheme.extended.cardBorder)
            ) {
                ThemeToggleIconButton(
                    isDarkActive = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )
            }
        }
    }
}

@Composable
private fun WelcomeSection(
    sessionState: AuthSessionState,
    onOpenAuth: () -> Unit
) {
    StudyVerseCard(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val greeting = when (sessionState) {
                    is AuthSessionState.Authenticated -> "Welcome back, ${sessionState.displayName}"
                    AuthSessionState.Unauthenticated -> "Welcome to StudyVerse"
                }
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (sessionState is AuthSessionState.Authenticated) {
                        "Your study space and Cloud Firestore sync are active."
                    } else {
                        "Guest mode active. Sign in with Google to unlock Friends & cloud sync."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (sessionState is AuthSessionState.Unauthenticated) {
                Spacer(modifier = Modifier.width(10.dp))
                FilledTonalButton(
                    onClick = onOpenAuth,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_sign_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign In")
                }
            }
        }
    }
}

@Composable
private fun AiTutorHeroShortcutCard(
    onOpenAiTutor: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onOpenAiTutor)
            .testTag("home_ai_tutor_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_study_hero),
            contentDescription = "StudyVerse AI Tutor background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xD90A112D),
                            Color(0xB31E296B),
                            Color(0xA64C1D95)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = "AI Integration Pending",
                    color = Color(0xFF93C5FD)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "StudyVerse AI Tutor",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Text, camera scan, gallery, PDF & voice-ready study companion.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0)
                )
                Spacer(modifier = Modifier.height(14.dp))
                GradientPrimaryButton(
                    text = "Open AI Tutor",
                    onClick = onOpenAiTutor,
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.testTag("home_open_ai_tutor_button")
                )
            }
            Image(
                painter = painterResource(id = R.drawable.img_ai_tutor_orb),
                contentDescription = "AI Tutor Orb",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun DailyGoalAndProgressRow(
    targetMinutes: Int,
    completedMinutes: Int,
    activeTrackTitle: String?,
    onAdjustGoalClick: () -> Unit,
    onStudyProgressClick: () -> Unit
) {
    val progress = if (targetMinutes > 0) {
        (completedMinutes.toFloat() / targetMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percentComplete = (progress * 100).roundToInt()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StudyVerseCard(
            modifier = Modifier.weight(1f),
            onClick = onAdjustGoalClick,
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Adjust daily goal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Daily Study Goal",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$completedMinutes / $targetMinutes min",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap to configure",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        StudyVerseCard(
            modifier = Modifier
                .weight(1f)
                .testTag("home_study_progress_card"),
            onClick = onStudyProgressClick,
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Study Progress breakdown",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Study Progress",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activeTrackTitle ?: "$percentComplete% Daily Goal",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap for streak, lessons & mock test breakdown.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyProgressBreakdownSheet(
    uiState: HomeUiState,
    onDismiss: () -> Unit,
    onOpenStudyTab: () -> Unit,
    onOpenAiTutor: () -> Unit
) {
    val completed = uiState.studyGoalConfig.completedMinutesToday
    val target = uiState.studyGoalConfig.targetMinutesPerDay.coerceAtLeast(1)
    val goalRatio = (completed.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val streakLabel = if (completed > 0) "1 Day Active" else "Start Today"
    val trackName = uiState.activeFocusCategory?.title ?: "No Track Pinned"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Study Progress Breakdown",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (uiState.sessionState is AuthSessionState.Authenticated) {
                            "Synced with your Cloud Firestore learner profile"
                        } else {
                            "Sign in with Google to sync streaks across devices"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "${(goalRatio * 100).roundToInt()}% Today",
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            StudyVerseCard(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Focus Goal",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$completed / $target min",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { goalRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudyVerseCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Daily Streak",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = streakLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                StudyVerseCard(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Completed Lessons",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (uiState.activeFocusCategory != null) "1 Active Track" else "0 Completed",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            StudyVerseCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mock Test Accuracy & Active Track",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Current track: $trackName • Practice a quick timed quiz with AI Tutor to log accuracy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenAiTutor,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("progress_sheet_ai_quiz_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Practice Quiz", maxLines = 1)
                }
                GradientPrimaryButton(
                    text = "Explore Study",
                    onClick = onOpenStudyTab,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("progress_sheet_open_study_button")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StudyShortcutsGrid(
    categories: List<StudyCategory>,
    onCategoryClick: (StudyCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { category ->
                    StudyVerseCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_${category.id}"),
                        onClick = { onCategoryClick(category) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = category.group.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ContinueLearningSection(
    activeFocusCategory: StudyCategory?,
    onOpenStudyTab: () -> Unit,
    onAskAiForFocus: (StudyCategory) -> Unit
) {
    SectionHeader(
        title = "Continue Learning",
        subtitle = "Pick up your selected study track"
    )
    Spacer(modifier = Modifier.height(10.dp))
    if (activeFocusCategory != null) {
        StudyVerseCard(
            contentPadding = PaddingValues(18.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudyVerseTheme.extended.brandGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = activeFocusCategory.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeFocusCategory.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = activeFocusCategory.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenStudyTab,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Text("Change Track")
                }
                GradientPrimaryButton(
                    text = "Ask AI Tutor",
                    onClick = { onAskAiForFocus(activeFocusCategory) },
                    icon = Icons.Rounded.AutoAwesome,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        EmptyModuleStateCard(
            icon = Icons.Rounded.MenuBook,
            title = "Select your active study track",
            message = "Choose a board, subject, or competitive exam from the Study tab to pin it here.",
            actionLabel = "Browse Study Categories",
            onActionClick = onOpenStudyTab
        )
    }
}

@Composable
private fun CompetitiveShortcutChipCard(
    category: StudyCategory,
    onClick: () -> Unit
) {
    StudyVerseCard(
        modifier = Modifier
            .width(164.dp)
            .testTag("competitive_shortcut_${category.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.title,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = category.syllabusTopics.firstOrNull().orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
