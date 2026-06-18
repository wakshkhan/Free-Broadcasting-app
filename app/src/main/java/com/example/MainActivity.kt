package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MatchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: MatchViewModel = viewModel(
                    factory = MatchViewModel.provideFactory(LocalContext.current)
                )

                 val matchState by viewModel.matchState.collectAsStateWithLifecycle()
                val cameraAngles by viewModel.cameraAngles.collectAsStateWithLifecycle()
                val isSimulating by viewModel.isSimulating.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                matchState = matchState,
                                isSimulating = isSimulating,
                                onToggleSimulation = { viewModel.toggleSimulation() },
                                onNavigateToBroadcaster = { navController.navigate("broadcaster") },
                                onNavigateToScorer = { navController.navigate("scorer") },
                                onNavigateToViewer = { navController.navigate("viewer") },
                                onResetDefaults = {
                                    viewModel.startNewMatch(
                                        teamA = "India",
                                        teamB = "Australia",
                                        batter1 = "Virat Kohli",
                                        batter2 = "Hardik Pandya",
                                        bowler = "Pat Cummins",
                                        overs = 20
                                    )
                                }
                            )
                        }

                        composable("broadcaster") {
                            BroadcasterScreen(
                                matchState = matchState,
                                cameraAngles = cameraAngles,
                                onBack = { navController.popBackStack() },
                                onToggleBroadcast = { active -> viewModel.setBroadcastingState(active) },
                                onToggleAngleConnection = { angleId, connected -> 
                                    viewModel.toggleCameraAngleConnection(angleId, connected) 
                                },
                                onAddNewAngle = { name, loc -> 
                                    viewModel.registerNewCameraAngle(name, loc)
                                },
                                onChangeActiveAngle = { angleId -> 
                                    viewModel.changeActiveAngle(angleId)
                                }
                            )
                        }

                        composable("scorer") {
                            ScorerScreen(
                                matchState = matchState,
                                onBack = { navController.popBackStack() },
                                onStartNewMatch = { teamA, teamB, b1, b2, bowler, overs ->
                                    viewModel.startNewMatch(teamA, teamB, b1, b2, bowler, overs)
                                },
                                onAddRuns = { runs -> viewModel.addRuns(runs) },
                                onAddWicket = { type, newBatter -> viewModel.addWicket(type, newBatter) },
                                onAddExtra = { extra -> viewModel.addExtra(extra) },
                                onEndInnings = { viewModel.endInnings() }
                            )
                        }

                        composable("viewer") {
                            ViewerScreen(
                                matchState = matchState,
                                cameraAngles = cameraAngles,
                                onBack = { navController.popBackStack() },
                                onChangeAngle = { angleId -> viewModel.changeActiveAngle(angleId) },
                                onSendChatMessage = { msg -> viewModel.addChatMessage("Viewer", msg) }
                            )
                        }
                    }
                }
            }
        }
    }
}

