package com.deskpulse.wellness

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.deskpulse.wellness.notification.NotificationHelper
import com.deskpulse.wellness.ui.screens.DashboardScreen
import com.deskpulse.wellness.ui.screens.GuidedBreakOverlay
import com.deskpulse.wellness.ui.screens.ProgressScreen
import com.deskpulse.wellness.ui.screens.QuickExerciseDialog
import com.deskpulse.wellness.ui.screens.ReliefLibraryScreen
import com.deskpulse.wellness.ui.screens.SettingsScreen
import com.deskpulse.wellness.ui.theme.AppThemeStyle
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.ui.theme.DeskPulseTheme
import com.deskpulse.wellness.viewmodel.DeskPulseViewModel

enum class DeskTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Rounded.Home),
    RELIEF("Relief", Icons.Rounded.Favorite),
    STATS("Stats", Icons.Rounded.BarChart),
    RULES("Rules", Icons.Rounded.Tune)
}

class MainActivity : ComponentActivity() {

    private val viewModel: DeskPulseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleBreakIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsState()
            val themeStyle = runCatching {
                AppThemeStyle.valueOf(state.settings.themeStyleName)
            }.getOrDefault(AppThemeStyle.BOTANICAL_DAYLIGHT)

            LaunchedEffect(themeStyle) {
                val isDarkTheme = themeStyle == AppThemeStyle.ESPRESSO_COPPER
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            DeskPulseTheme(themeStyle = themeStyle) {
                DeskPulseApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleBreakIntent(intent)
    }

    private fun handleBreakIntent(intent: Intent?) {
        if (intent?.action == NotificationHelper.ACTION_START_BREAK_NOW) {
            viewModel.startGuidedBreak(forcePower = false)
        }
    }
}

@Composable
private fun DeskPulseApp(viewModel: DeskPulseViewModel) {
    val state by viewModel.uiState.collectAsState()
    var currentTab by rememberSaveable { mutableStateOf(DeskTab.TODAY) }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val requestNotificationsIfNeeded = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (state.settings.notificationsEnabled) {
            requestNotificationsIfNeeded()
        }
    }

    Scaffold(
        containerColor = DeskColors.BgDeep,
        bottomBar = {
            if (state.activeBreak == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = DeskColors.BgElevated,
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, DeskColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DeskTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable { currentTab = tab },
                                    shape = RoundedCornerShape(22.dp),
                                    color = if (selected) DeskColors.MintSoft else Color.Transparent
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) DeskColors.Mint else DeskColors.TextMuted,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = tab.label,
                                            color = if (selected) DeskColors.Mint else DeskColors.TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val activeBreak = state.activeBreak
            if (activeBreak != null) {
                GuidedBreakOverlay(
                    session = activeBreak,
                    recommendedSipMl = state.summary.recommendedSipMl,
                    onTogglePhaseTimer = { viewModel.toggleBreakPhaseTimer() },
                    onSwapStretch = { viewModel.swapBreakStretch() },
                    onAdvancePhase = { viewModel.advanceBreakPhase(autoTriggered = false) },
                    onLogWaterAndAdvance = { viewModel.logWaterInBreak() },
                    onFinishAndStartNext = { startNext -> viewModel.finishBreakAndStartNextSprint(startNext) },
                    onCancel = { viewModel.cancelActiveBreak() }
                )
            } else {
                AnimatedContent(targetState = currentTab, label = "tabSwitch") { tab ->
                    when (tab) {
                        DeskTab.TODAY -> DashboardScreen(
                            state = state,
                            onStartOrToggleSprint = { viewModel.pauseOrResumeSprint() },
                            onSnoozeMeeting = { viewModel.snoozeForMeeting(15) },
                            onTakeBreakNow = { viewModel.startGuidedBreak() },
                            onDismissEyePing = { viewModel.dismissEyePing() },
                            onAddWater = { viewModel.logWater(it) },
                            onStartQuickExercise = { viewModel.startQuickExercise(it) }
                        )
                        DeskTab.RELIEF -> ReliefLibraryScreen(
                            state = state,
                            onSelectCategory = { viewModel.setCategoryFilter(it) },
                            onToggleErgoCheck = { viewModel.toggleErgonomicItem(it) },
                            onStartExercise = { viewModel.startQuickExercise(it) }
                        )
                        DeskTab.STATS -> ProgressScreen(
                            state = state,
                            onRateComfort = { cat, rating -> viewModel.rateComfort(cat, rating) }
                        )
                        DeskTab.RULES -> SettingsScreen(
                            state = state,
                            onUpdateSettings = { viewModel.updateSettings(it) },
                            onToggleFocusArea = { viewModel.toggleFocusArea(it) },
                            onSelectAndPreviewTone = { viewModel.selectAndPreviewTone(it) },
                            onRequestNotificationPermission = requestNotificationsIfNeeded
                        )
                    }
                }
            }

            val quickEx = state.quickExercise
            if (quickEx != null) {
                QuickExerciseDialog(
                    exercise = quickEx,
                    remainingSeconds = state.quickExerciseRemainingSeconds,
                    isRunning = state.quickExerciseRunning,
                    isDone = state.quickExerciseDone,
                    onToggleTimer = { viewModel.toggleQuickExerciseTimer() },
                    onCompleteNow = { viewModel.completeQuickExercise() },
                    onDismiss = { viewModel.dismissQuickExercise() }
                )
            }
        }
    }
}
