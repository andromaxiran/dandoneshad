package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.SoundEffectType
import com.example.ui.game.GameStageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StageMapScreen
import com.example.ui.screens.StickerBookScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.theme.DandoonShadTheme
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.OnMintContainer
import com.example.ui.viewmodel.DentalGameViewModel

private object Routes {
    const val HOME = "home"
    const val MAP = "map"
    const val STICKERS = "stickers"
    const val TIPS = "tips"
    const val STAGE = "stage/{stageId}"
    const val DAILY = "daily/{mode}"

    fun stage(stageId: Int) = "stage/$stageId"
    fun daily(mode: String) = "daily/$mode"
}

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as DandoonApplication).container
        setContent {
            DandoonShadTheme {
                val viewModel: DentalGameViewModel = viewModel(
                    factory = DentalGameViewModel.factory(appContainer)
                )
                DandoonMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DandoonMainApp(viewModel: DentalGameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: Routes.HOME

    val destinations = listOf(
        TopDestination(Routes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        TopDestination(Routes.MAP, R.string.nav_map, Icons.Rounded.Map, Icons.Outlined.Map, "nav_map"),
        TopDestination(Routes.STICKERS, R.string.nav_stickers, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_stickers"),
        TopDestination(Routes.TIPS, R.string.nav_tips, Icons.Rounded.Lightbulb, Icons.Outlined.Lightbulb, "nav_tips")
    )

    val isGameRoute = currentRoute.startsWith("stage/") || currentRoute.startsWith("daily/")

    fun navigateTop(route: String) {
        viewModel.playEffect(SoundEffectType.TAP_POP)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (isGameRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            bottomBar = {
                if (!isGameRoute && !useRail) {
                    NavigationBar(containerColor = Color.White) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnMintContainer,
                                    selectedTextColor = MintPrimary,
                                    indicatorColor = MintContainer
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isGameRoute && useRail) {
                    NavigationRail(containerColor = Color.White) {
                        destinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnMintContainer,
                                    selectedTextColor = MintPrimary,
                                    indicatorColor = MintContainer
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onStartAdventure = { navigateTop(Routes.MAP) },
                                onStartDailyMorning = {
                                    viewModel.playEffect(SoundEffectType.TAP_POP)
                                    navController.navigate(Routes.daily("morning"))
                                },
                                onStartDailyNight = {
                                    viewModel.playEffect(SoundEffectType.TAP_POP)
                                    navController.navigate(Routes.daily("night"))
                                },
                                onToggleSound = viewModel::toggleSound,
                                onToggleVoice = viewModel::toggleVoiceGuide,
                                onSelectAgeTier = viewModel::setAgeTier
                            )
                        }

                        composable(Routes.MAP) {
                            StageMapScreen(
                                uiState = uiState,
                                onPlayStage = { stageId ->
                                    viewModel.playEffect(SoundEffectType.TAP_POP)
                                    navController.navigate(Routes.stage(stageId))
                                }
                            )
                        }

                        composable(Routes.STICKERS) {
                            StickerBookScreen(
                                uiState = uiState,
                                onStickerTap = { sticker ->
                                    viewModel.playEffect(SoundEffectType.STAR_CHIME)
                                    val speech = if (sticker.isUnlocked) {
                                        "${sticker.titleFa}! ${sticker.descriptionFa}"
                                    } else {
                                        "برای باز کردن ${sticker.titleFa}: ${sticker.descriptionFa}"
                                    }
                                    viewModel.speakPersian(speech)
                                }
                            )
                        }

                        composable(Routes.TIPS) {
                            TipsScreen(
                                onReadTipAloud = { text ->
                                    viewModel.playEffect(SoundEffectType.STAR_CHIME)
                                    viewModel.speakPersian(text)
                                }
                            )
                        }

                        composable(
                            route = Routes.STAGE,
                            arguments = listOf(navArgument("stageId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val stageId = backStackEntry.arguments?.getInt("stageId") ?: 1
                            GameStageScreen(
                                stageId = stageId,
                                dailyMode = null,
                                ageTier = uiState.preferences.ageTier,
                                isSoundEnabled = uiState.preferences.isSoundEnabled,
                                victorySummary = uiState.victorySummary,
                                onToggleSound = viewModel::toggleSound,
                                onSoundEffect = viewModel::playEffect,
                                onSpeakHint = viewModel::speakPersian,
                                onStopSpeech = viewModel::stopSpeech,
                                onStageComplete = viewModel::completeStage,
                                onDailyComplete = viewModel::completeDailyBrush,
                                onReplayReset = viewModel::clearVictory,
                                onNavigateNextStage = { nextId ->
                                    navController.navigate(Routes.stage(nextId)) {
                                        popUpTo(Routes.MAP)
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(
                            route = Routes.DAILY,
                            arguments = listOf(navArgument("mode") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val mode = backStackEntry.arguments?.getString("mode") ?: "morning"
                            GameStageScreen(
                                stageId = 2,
                                dailyMode = mode,
                                ageTier = uiState.preferences.ageTier,
                                isSoundEnabled = uiState.preferences.isSoundEnabled,
                                victorySummary = uiState.victorySummary,
                                onToggleSound = viewModel::toggleSound,
                                onSoundEffect = viewModel::playEffect,
                                onSpeakHint = viewModel::speakPersian,
                                onStopSpeech = viewModel::stopSpeech,
                                onStageComplete = viewModel::completeStage,
                                onDailyComplete = viewModel::completeDailyBrush,
                                onReplayReset = viewModel::clearVictory,
                                onNavigateNextStage = {},
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
