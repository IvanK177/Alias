package com.aliasparty.game.ui.navigation

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aliasparty.game.data.model.GameMode
import com.aliasparty.game.ui.screens.GameScreen
import com.aliasparty.game.ui.screens.GoldenMomentsScreen
import com.aliasparty.game.ui.screens.HomeScreen
import com.aliasparty.game.ui.screens.HotPotatoGameScreen
import com.aliasparty.game.ui.screens.HotPotatoSetupScreen
import com.aliasparty.game.ui.screens.MatchHistoryScreen
import com.aliasparty.game.ui.screens.MatchSetupScreen
import com.aliasparty.game.ui.screens.RoundPrepScreen
import com.aliasparty.game.ui.screens.RoundReviewScreen
import com.aliasparty.game.ui.screens.VictoryScreen
import com.aliasparty.game.ui.viewmodel.GameViewModel
import com.aliasparty.game.ui.viewmodel.GameViewModelFactory

object AliasRoutes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val ROUND_PREP = "round_prep"
    const val GAME = "game"
    const val ROUND_REVIEW = "round_review"
    const val HOT_POTATO_SETUP = "hot_potato_setup"
    const val HOT_POTATO_GAME = "hot_potato_game"
    const val GOLDEN_MOMENTS_ROUND = "golden_moments_round"
    const val GOLDEN_MOMENTS_MATCH = "golden_moments_match"
    const val VICTORY = "victory"
    const val HISTORY = "history"
}

@Composable
fun AliasNavGraph() {
    val context = LocalContext.current
    val viewModel: GameViewModel = viewModel(factory = GameViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AliasRoutes.HOME,
        enterTransition = {
            fadeIn(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)) +
                slideInHorizontally(
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                    initialOffsetX = { it / 16 }
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 120, easing = FastOutLinearInEasing))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)) +
                slideInHorizontally(
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                    initialOffsetX = { -it / 16 }
                )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 120, easing = FastOutLinearInEasing))
        }
    ) {
        composable(AliasRoutes.HOME) {
            HomeScreen(
                uiState = uiState,
                onClassicSelected = {
                    navController.navigate(AliasRoutes.SETUP)
                },
                onHotPotatoSelected = {
                    navController.navigate(AliasRoutes.HOT_POTATO_SETUP)
                },
                onOpenHistory = {
                    navController.navigate(AliasRoutes.HISTORY)
                },
                onSelectSoundPack = viewModel::setSoundPack
            )
        }

        composable(AliasRoutes.HISTORY) {
            MatchHistoryScreen(
                entries = uiState.matchHistory,
                onDeleteEntry = viewModel::deleteMatchHistoryEntry,
                onClearAll = viewModel::clearMatchHistory,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AliasRoutes.SETUP) {
            MatchSetupScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAddTeam = viewModel::addTeam,
                onUpdateTeamName = viewModel::updateTeamName,
                onRemoveTeam = viewModel::removeTeam,
                onToggleCategory = viewModel::toggleCategory,
                onSelectAllCategories = viewModel::selectAllCategories,
                onClearCategories = viewModel::clearSelectedCategories,
                onSelectDuration = viewModel::setRoundDuration,
                onSelectTargetScore = viewModel::setTargetScore,
                onSelectSkipPenalty = viewModel::setSkipPenalty,
                onToggleModifiers = viewModel::setModifiersEnabled,
                onToggleTaboo = viewModel::setTabooEnabled,
                onToggleVariablePoints = viewModel::setVariablePointsEnabled,
                onSelectSoundPack = viewModel::setSoundPack,
                onToggleGoldenMoments = viewModel::setGoldenMomentsEnabled,
                onStartMatch = {
                    viewModel.startNewMatch()
                    navController.navigate(AliasRoutes.ROUND_PREP) {
                        popUpTo(AliasRoutes.HOME)
                    }
                }
            )
        }

        composable(AliasRoutes.ROUND_PREP) {
            RoundPrepScreen(
                uiState = uiState,
                onStartRound = {
                    viewModel.startRound()
                    navController.navigate(AliasRoutes.GAME)
                },
                onExitMatch = {
                    viewModel.stopTimerAndReset()
                    navController.navigate(AliasRoutes.HOME) {
                        popUpTo(AliasRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(AliasRoutes.GAME) {
            GameScreen(
                uiState = uiState,
                onWordOutcome = viewModel::markCurrentWord,
                onFinishRoundEarly = viewModel::finishRoundEarly,
                onRoundFinished = {
                    navController.navigate(AliasRoutes.ROUND_REVIEW) {
                        popUpTo(AliasRoutes.ROUND_PREP)
                    }
                }
            )
        }

        composable(AliasRoutes.ROUND_REVIEW) {
            RoundReviewScreen(
                uiState = uiState,
                onToggleWord = viewModel::togglePlayedWord,
                onOpenGoldenMoments = {
                    navController.navigate(AliasRoutes.GOLDEN_MOMENTS_ROUND)
                },
                onConfirmResults = {
                    val willWin = uiState.wouldCurrentTeamWin
                    viewModel.confirmRoundResults()
                    if (willWin) {
                        navController.navigate(AliasRoutes.VICTORY) {
                            popUpTo(AliasRoutes.HOME)
                        }
                    } else {
                        navController.navigate(AliasRoutes.ROUND_PREP) {
                            popUpTo(AliasRoutes.HOME)
                        }
                    }
                }
            )
        }

        composable(AliasRoutes.HOT_POTATO_SETUP) {
            HotPotatoSetupScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAddTeam = viewModel::addTeam,
                onUpdateTeamName = viewModel::updateTeamName,
                onRemoveTeam = viewModel::removeTeam,
                onToggleCategory = viewModel::toggleCategory,
                onSelectAllCategories = viewModel::selectAllCategories,
                onClearCategories = viewModel::clearSelectedCategories,
                onSelectRounds = viewModel::setHotPotatoRounds,
                onSelectPenalty = viewModel::setHotPotatoPenalty,
                onToggleTaboo = viewModel::setHotPotatoTabooEnabled,
                onSelectSoundPack = viewModel::setSoundPack,
                onToggleGoldenMoments = viewModel::setGoldenMomentsEnabled,
                onStartMatch = {
                    viewModel.startHotPotatoMatch()
                    navController.navigate(AliasRoutes.HOT_POTATO_GAME) {
                        popUpTo(AliasRoutes.HOME)
                    }
                }
            )
        }

        composable(AliasRoutes.HOT_POTATO_GAME) {
            HotPotatoGameScreen(
                uiState = uiState,
                onStartRound = viewModel::startHotPotatoRound,
                onWordOutcome = viewModel::markHotPotatoWord,
                onToggleWord = viewModel::togglePlayedWord,
                onAdvanceAfterExplosion = viewModel::advanceAfterHotPotatoExplosion,
                onOpenGoldenMoments = {
                    navController.navigate(AliasRoutes.GOLDEN_MOMENTS_ROUND)
                },
                onMatchComplete = {
                    navController.navigate(AliasRoutes.VICTORY) {
                        popUpTo(AliasRoutes.HOME)
                        launchSingleTop = true
                    }
                },
                onExitMatch = {
                    viewModel.stopTimerAndReset()
                    navController.navigate(AliasRoutes.HOME) {
                        popUpTo(AliasRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(AliasRoutes.GOLDEN_MOMENTS_ROUND) {
            GoldenMomentsScreen(
                title = "Золотые моменты раунда",
                moments = uiState.lastRoundMoments,
                onUpdateTrimRange = viewModel::updateMomentTrimRange,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AliasRoutes.GOLDEN_MOMENTS_MATCH) {
            GoldenMomentsScreen(
                title = "Золотые моменты матча",
                moments = uiState.allMatchMoments,
                onUpdateTrimRange = viewModel::updateMomentTrimRange,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AliasRoutes.VICTORY) {
            VictoryScreen(
                uiState = uiState,
                onOpenGoldenMoments = {
                    navController.navigate(AliasRoutes.GOLDEN_MOMENTS_MATCH)
                },
                onPlayAgain = {
                    if (uiState.gameMode == GameMode.HOT_POTATO) {
                        viewModel.startHotPotatoMatch()
                        navController.navigate(AliasRoutes.HOT_POTATO_GAME) {
                            popUpTo(AliasRoutes.HOME)
                        }
                    } else {
                        viewModel.startNewMatch()
                        navController.navigate(AliasRoutes.ROUND_PREP) {
                            popUpTo(AliasRoutes.HOME)
                        }
                    }
                },
                onBackHome = {
                    viewModel.stopTimerAndReset()
                    navController.navigate(AliasRoutes.HOME) {
                        popUpTo(AliasRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}
