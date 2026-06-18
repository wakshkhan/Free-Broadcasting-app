package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.CameraAngle
import com.example.data.database.MatchDatabase
import com.example.data.database.MatchState
import com.example.data.repository.MatchRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import org.json.JSONArray
import java.util.UUID

class MatchViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private var simulationJob: Job? = null

    fun toggleSimulation() {
        if (_isSimulating.value) {
            stopSimulation()
        } else {
            startSimulation()
        }
    }

    fun startSimulation() {
        if (_isSimulating.value) return
        _isSimulating.value = true
        simulationJob = viewModelScope.launch {
            addChatMessage("System Scorer", "Auto live simulation has started!")
            while (_isSimulating.value) {
                delay(3000)
                val current = repository.getMatchStateDirect() ?: MatchState()
                if (current.status == "COMPLETED") {
                    stopSimulation()
                    addChatMessage("System Scorer", "Match is completed. Stopping live simulation.")
                    break
                }
                
                // Choose random event: Run (75%), Wicket (10%), Extra (15%)
                val rand = (1..100).random()
                when {
                    rand <= 75 -> {
                        // Choose runs: 0 (25%), 1 (40%), 2 (15%), 3 (2%), 4 (12%), 6 (6%)
                        val runRand = (1..100).random()
                        val runs = when {
                            runRand <= 25 -> 0
                            runRand <= 65 -> 1
                            runRand <= 80 -> 2
                            runRand <= 82 -> 3
                            runRand <= 94 -> 4
                            else -> 6
                        }
                        addRuns(runs)
                    }
                    rand <= 85 -> {
                        // Wicket dismissal
                        val wicketTypes = listOf("Bowled", "Caught", "LBW", "Run Out", "Stumped")
                        val nextBatters = listOf("Steve Smith", "Virat Kohli", "Joe Root", "Kane Williamson", "Babar Azam", "Rohit Sharma", "K L Rahul", "Rishabh Pant", "Ravindra Jadeja")
                        addWicket(wicketTypes.random(), nextBatters.random())
                    }
                    else -> {
                        // Extra delivery
                        val extraTypes = listOf("Wide", "No Ball", "Bye", "Leg Bye")
                        addExtra(extraTypes.random())
                    }
                }
            }
        }
    }

    fun stopSimulation() {
        if (!_isSimulating.value) return
        _isSimulating.value = false
        simulationJob?.cancel()
        simulationJob = null
        viewModelScope.launch {
            addChatMessage("System Scorer", "Auto live simulation paused.")
        }
    }

    val matchState: StateFlow<MatchState> = repository.matchState
        .map { it ?: MatchState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MatchState()
        )

    val cameraAngles: StateFlow<List<CameraAngle>> = repository.cameraAngles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun startNewMatch(
        teamA: String,
        teamB: String,
        batter1: String,
        batter2: String,
        bowler: String,
        overs: Int
    ) {
        stopSimulation()
        viewModelScope.launch {
            val newState = MatchState(
                id = 1,
                teamAName = teamA,
                teamBName = teamB,
                teamARuns = 0,
                teamAWickets = 0,
                teamABalls = 0,
                teamBRuns = 0,
                teamBWickets = 0,
                teamBBalls = 0,
                currentBatter1Name = batter1,
                currentBatter1Runs = 0,
                currentBatter1Balls = 0,
                currentBatter2Name = batter2,
                currentBatter2Runs = 0,
                currentBatter2Balls = 0,
                currentBowlerName = bowler,
                currentBowlerBalls = 0,
                currentBowlerRuns = 0,
                currentBowlerWickets = 0,
                currentBowlerMaidens = 0,
                battingFirstTeam = 1,
                currentInnings = 1,
                target = 0,
                isStrikerBatter1 = true,
                oversLimit = overs,
                lastBallsJson = "[]",
                chatMessagesJson = "[]",
                isBroadcasting = false,
                status = "LIVE"
            )
            repository.saveMatchState(newState)
            // Add a welcome chat message
            addChatMessage("System Scorer", "Match started! Welcome to $teamA vs $teamB live coverage.")
        }
    }

    fun setBroadcastingState(isBroadcasting: Boolean) {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            repository.saveMatchState(current.copy(isBroadcasting = isBroadcasting))
            addChatMessage("System Broadcaster", if (isBroadcasting) "Live broadcast stream has started!" else "Live broadcast stopped.")
        }
    }

    fun changeActiveAngle(angleId: String) {
        viewModelScope.launch {
            repository.updateActiveAngle(angleId)
            val angles = cameraAngles.value
            val angleName = angles.find { it.id == angleId }?.name ?: angleId
            addChatMessage("System Camera", "Broadcaster switched live angle to: $angleName")
        }
    }

    fun toggleCameraAngleConnection(angleId: String, isConnected: Boolean) {
        viewModelScope.launch {
            repository.updateAngleConnection(angleId, isConnected)
        }
    }

    fun registerNewCameraAngle(name: String, location: String) {
        viewModelScope.launch {
            val randomId = "angle_" + java.util.UUID.randomUUID().toString().take(6)
            val newAngle = CameraAngle(
                id = randomId,
                name = name,
                type = "BOUNDARY",
                isConnected = true,
                location = location
            )
            repository.insertCameraAngle(newAngle)
            addChatMessage("System Camera", "Remote camera angle joined: $name ($location)")
        }
    }

    fun addRuns(runs: Int) {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            if (current.status == "COMPLETED") return@launch

            // 1. Update batsman active stats
            val currentBatter1Runs = if (current.isStrikerBatter1) current.currentBatter1Runs + runs else current.currentBatter1Runs
            val currentBatter1Balls = if (current.isStrikerBatter1) current.currentBatter1Balls + 1 else current.currentBatter1Balls
            val currentBatter2Runs = if (!current.isStrikerBatter1) current.currentBatter2Runs + runs else current.currentBatter2Runs
            val currentBatter2Balls = if (!current.isStrikerBatter1) current.currentBatter2Balls + 1 else current.currentBatter2Balls

            // 2. Striker rotation on singles or 3s
            var nextStrikerBatter1 = current.isStrikerBatter1
            if (runs == 1 || runs == 3) {
                nextStrikerBatter1 = !nextStrikerBatter1
            }

            // 3. Update team score and balls
            val isTeamABatting = (current.currentInnings == 1 && current.battingFirstTeam == 1) ||
                                (current.currentInnings == 2 && current.battingFirstTeam == 2)
            
            val updatedABalls = if (isTeamABatting) current.teamABalls + 1 else current.teamABalls
            val updatedARuns = if (isTeamABatting) current.teamARuns + runs else current.teamARuns
            
            val updatedBBalls = if (!isTeamABatting) current.teamBBalls + 1 else current.teamBBalls
            val updatedBRuns = if (!isTeamABatting) current.teamBRuns + runs else current.teamBRuns

            val currentInningsBalls = if (isTeamABatting) updatedABalls else updatedBBalls

            // 4. Over end strike rotation (6 legal balls)
            val completedThisOver = currentInningsBalls % 6 == 0
            if (completedThisOver) {
                nextStrikerBatter1 = !nextStrikerBatter1
            }

            // Update bowler bowler stats
            val bBalls = current.currentBowlerBalls + 1
            val bRuns = current.currentBowlerRuns + runs

            // Last ball details list
            val lastBalls = getListFromJson(current.lastBallsJson).toMutableList()
            if (lastBalls.size >= 6 || (currentInningsBalls - 1) % 6 == 0) {
                // If it's a new over, clear the ticker or manage list size
                if ((currentInningsBalls - 1) % 6 == 0) {
                    lastBalls.clear()
                }
            }
            lastBalls.add(runs.toString())

            // Build comments automatically
            val activeBatterName = if (current.isStrikerBatter1) current.currentBatter1Name else current.currentBatter2Name
            val chatUser = listOf("CricketFan_8", "WicketLover", "SpinDoctor", "SeamSensation", "ScoreGuru").random()
            val scoreComments = when (runs) {
                4 -> listOf("Smacked into the boundary! Brilliant cover drive!", "Precision timing, four more runs!", "Gorgeous stroke, the crowd goes wild!")
                6 -> listOf("Out of the stadium! Magnificent shot!", "High and deep, that is a clean sixer!", "That is massive! Power playing at its finest!")
                1 -> listOf("Quick single, good running between the wickets", "Tapped into deep midwicket for a single", "Pushed to off-side for a runs-tick.")
                0 -> listOf("Solid defense, no run.", "Beaten by the swing!", "Play and a miss, Cummins looking sharp.")
                else -> listOf("Gently played for a couple")
            }
            
            // Check for match completion
            var status = current.status
            var teamBScoreRuns = updatedBRuns
            var teamAScoreRuns = updatedARuns
            if (current.currentInnings == 2 && current.target > 0) {
                val secondInningsRuns = if (isTeamABatting) updatedARuns else updatedBRuns
                if (secondInningsRuns >= current.target) {
                    status = "COMPLETED"
                    addChatMessage("System Scorer", "Match Finished! $activeBatterName hits the winning runs.")
                } else if (currentInningsBalls >= current.oversLimit * 6) {
                    status = "COMPLETED"
                    addChatMessage("System Scorer", "Match overs completed! Defensive side wins.")
                }
            }

            val updatedState = current.copy(
                teamARuns = updatedARuns,
                teamABalls = updatedABalls,
                teamBRuns = updatedBRuns,
                teamBBalls = updatedBBalls,
                currentBatter1Runs = currentBatter1Runs,
                currentBatter1Balls = currentBatter1Balls,
                currentBatter2Runs = currentBatter2Runs,
                currentBatter2Balls = currentBatter2Balls,
                isStrikerBatter1 = nextStrikerBatter1,
                currentBowlerBalls = bBalls,
                currentBowlerRuns = bRuns,
                lastBallsJson = writeListToJson(lastBalls),
                status = status
            )

            repository.saveMatchState(updatedState)
            addChatMessage(chatUser, "$activeBatterName scores $runs runs. ${scoreComments.random()}")
            
            if (completedThisOver) {
                addChatMessage("System Scorer", "Over completed! ${currentInningsBalls / 6} overs done. Score is ${if (isTeamABatting) updatedARuns else updatedBRuns}/${if (isTeamABatting) current.teamAWickets else current.teamBWickets}")
            }
        }
    }

    fun addWicket(type: String, newBatterName: String) {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            if (current.status == "COMPLETED") return@launch

            val isTeamABatting = (current.currentInnings == 1 && current.battingFirstTeam == 1) ||
                                (current.currentInnings == 2 && current.battingFirstTeam == 2)
            
            val updatedAWickets = if (isTeamABatting) current.teamAWickets + 1 else current.teamAWickets
            val updatedBWickets = if (!isTeamABatting) current.teamBWickets + 1 else current.teamBWickets
            
            val updatedBallsA = if (isTeamABatting) current.teamABalls + 1 else current.teamABalls
            val updatedBallsB = if (!isTeamABatting) current.teamBBalls + 1 else current.teamBBalls

            val currentWickets = if (isTeamABatting) updatedAWickets else updatedBWickets
            val currentBalls = if (isTeamABatting) updatedBallsA else updatedBallsB

            // Out batsmen details
            val outgoingBatter = if (current.isStrikerBatter1) current.currentBatter1Name else current.currentBatter2Name
            
            // New batter setup
            val nextBatter1Name = if (current.isStrikerBatter1) newBatterName else current.currentBatter1Name
            val nextBatter1Runs = if (current.isStrikerBatter1) 0 else current.currentBatter1Runs
            val nextBatter1Balls = if (current.isStrikerBatter1) 0 else current.currentBatter1Balls

            val nextBatter2Name = if (!current.isStrikerBatter1) newBatterName else current.currentBatter2Name
            val nextBatter2Runs = if (!current.isStrikerBatter1) 0 else current.currentBatter2Runs
            val nextBatter2Balls = if (!current.isStrikerBatter1) 0 else current.currentBatter2Balls

            // Update ticker
            val lastBalls = getListFromJson(current.lastBallsJson).toMutableList()
            if (lastBalls.size >= 6 || (currentBalls - 1) % 6 == 0) {
                if ((currentBalls - 1) % 6 == 0) lastBalls.clear()
            }
            lastBalls.add("W")

            // Check if all out (10 wickets) or target match complete
            var status = current.status
            if (currentWickets >= 10) {
                if (current.currentInnings == 1) {
                    // First innings finishes
                    val firstInningsRuns = if (isTeamABatting) current.teamARuns else current.teamBRuns
                    val targetScore = firstInningsRuns + 1
                    
                    val updatedState = current.copy(
                        teamAWickets = updatedAWickets,
                        teamBWickets = updatedBWickets,
                        teamABalls = updatedBallsA,
                        teamBBalls = updatedBallsB,
                        currentInnings = 2,
                        target = targetScore,
                        currentBatter1Name = "Batter X",
                        currentBatter1Runs = 0,
                        currentBatter1Balls = 0,
                        currentBatter2Name = "Batter Y",
                        currentBatter2Runs = 0,
                        currentBatter2Balls = 0,
                        currentBowlerName = "New Bowler",
                        currentBowlerWickets = 0,
                        currentBowlerRuns = 0,
                        currentBowlerBalls = 0,
                        lastBallsJson = "[]"
                    )
                    repository.saveMatchState(updatedState)
                    addChatMessage("System Scorer", "Innings over! Team all out. Target is set to $targetScore runs.")
                    return@launch
                } else {
                    status = "COMPLETED"
                    addChatMessage("System Scorer", "Match Finished! All batsmen are out. Bowling team wins!")
                }
            }

            // Bowler stats update
            val bWickets = current.currentBowlerWickets + 1
            val bBalls = current.currentBowlerBalls + 1

            // Strike rotations if over completes
            var nextStrikerBatter1 = current.isStrikerBatter1
            if (currentBalls % 6 == 0) {
                nextStrikerBatter1 = !nextStrikerBatter1
            }

            val updatedState = current.copy(
                teamAWickets = updatedAWickets,
                teamBWickets = updatedBWickets,
                teamABalls = updatedBallsA,
                teamBBalls = updatedBallsB,
                currentBatter1Name = nextBatter1Name,
                currentBatter1Runs = nextBatter1Runs,
                currentBatter1Balls = nextBatter1Balls,
                currentBatter2Name = nextBatter2Name,
                currentBatter2Runs = nextBatter2Runs,
                currentBatter2Balls = nextBatter2Balls,
                isStrikerBatter1 = nextStrikerBatter1,
                currentBowlerWickets = bWickets,
                currentBowlerBalls = bBalls,
                lastBallsJson = writeListToJson(lastBalls),
                status = status
            )

            repository.saveMatchState(updatedState)
            addChatMessage("WicketTaker_3", "OUT! $outgoingBatter is dismissed: $type. What a crucial breakthrough!")
            addChatMessage("System Scorer", "$newBatterName walks out to bat.")
        }
    }

    fun addExtra(extraType: String) {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            if (current.status == "COMPLETED") return@launch

            val isTeamABatting = (current.currentInnings == 1 && current.battingFirstTeam == 1) ||
                                (current.currentInnings == 2 && current.battingFirstTeam == 2)

            val isBallLegal = (extraType == "Bye" || extraType == "Leg Bye")
            
            // Runs to add: Wides and No Balls add 1 run directly to team totals.
            val teamRunsAdd = if (extraType == "Wide" || extraType == "No Ball") 1 else 0

            val updatedARuns = if (isTeamABatting) current.teamARuns + teamRunsAdd else current.teamARuns
            val updatedBRuns = if (!isTeamABatting) current.teamBRuns + teamRunsAdd else current.teamBRuns

            // If it is legal (Bye/Leg bye), we increment balls
            val updatedBallsA = if (isTeamABatting && isBallLegal) current.teamABalls + 1 else current.teamABalls
            val updatedBallsB = if (!isTeamABatting && isBallLegal) current.teamBBalls + 1 else current.teamBBalls
            
            val currentInningsBalls = if (isTeamABatting) updatedBallsA else updatedBallsB

            // Pitch tick log extra
            val lastBalls = getListFromJson(current.lastBallsJson).toMutableList()
            if (lastBalls.size >= 6 || (currentInningsBalls - 1) % 6 == 0 && isBallLegal) {
                if ((currentInningsBalls - 1) % 6 == 0 && isBallLegal) lastBalls.clear()
            }
            
            val tickerCode = when (extraType) {
                "Wide" -> "Wd"
                "No Ball" -> "Nb"
                "Bye" -> "B"
                else -> "Lb"
            }
            lastBalls.add(tickerCode)

            // Bowler figures update
            val bBalls = if (isBallLegal) current.currentBowlerBalls + 1 else current.currentBowlerBalls
            val bRuns = current.currentBowlerRuns + teamRunsAdd

            // End of over check (only if legal ball)
            var nextStrikerBatter1 = current.isStrikerBatter1
            if (isBallLegal && currentInningsBalls % 6 == 0) {
                nextStrikerBatter1 = !nextStrikerBatter1
            }

            val updatedState = current.copy(
                teamARuns = updatedARuns,
                teamBRuns = updatedBRuns,
                teamABalls = updatedBallsA,
                teamBBalls = updatedBallsB,
                isStrikerBatter1 = nextStrikerBatter1,
                currentBowlerBalls = bBalls,
                currentBowlerRuns = bRuns,
                lastBallsJson = writeListToJson(lastBalls)
            )

            repository.saveMatchState(updatedState)
            addChatMessage("System Scorer", "Extra added: $extraType (+1 runs to score)")
        }
    }

    fun endInnings() {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            if (current.currentInnings == 1) {
                val firstInningsRuns = if (current.battingFirstTeam == 1) current.teamARuns else current.teamBRuns
                val targetScore = firstInningsRuns + 1
                
                val updatedState = current.copy(
                    currentInnings = 2,
                    target = targetScore,
                    currentBatter1Name = "Aron Finch",
                    currentBatter1Runs = 0,
                    currentBatter1Balls = 0,
                    currentBatter2Name = "David Warner",
                    currentBatter2Runs = 0,
                    currentBatter2Balls = 0,
                    currentBowlerName = "Jasprit Bumrah",
                    currentBowlerWickets = 0,
                    currentBowlerRuns = 0,
                    currentBowlerBalls = 0,
                    lastBallsJson = "[]"
                )
                repository.saveMatchState(updatedState)
                addChatMessage("System Scorer", "First Innings declared over! Target to win: $targetScore runs in ${current.oversLimit} overs.")
            } else {
                // Done
                repository.saveMatchState(current.copy(status = "COMPLETED"))
                addChatMessage("System Scorer", "Match ended! Scorer declared second innings completed.")
            }
        }
    }

    fun addChatMessage(user: String, message: String) {
        viewModelScope.launch {
            val current = repository.getMatchStateDirect() ?: MatchState()
            val list = getListFromJson(current.chatMessagesJson).toMutableList()
            if (list.size > 20) {
                list.removeAt(0)
            }
            list.add("$user: $message")
            repository.saveMatchState(current.copy(chatMessagesJson = writeListToJson(list)))
        }
    }

    // JSON String helper to avoid moshi/gson compilation bugs
    private fun getListFromJson(json: String): List<String> {
        if (json.isEmpty() || json == "[]") return emptyList()
        return try {
            val array = JSONArray(json)
            val result = mutableListOf<String>()
            for (i in 0 until array.length()) {
                result.add(array.getString(i))
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeListToJson(list: List<String>): String {
        val array = JSONArray()
        list.forEach { array.put(it) }
        return array.toString()
    }

    companion object {
        fun provideFactory(context: android.content.Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = MatchDatabase.getDatabase(context.applicationContext, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO))
                val repo = MatchRepository(db.matchDao())
                return MatchViewModel(repo) as T
            }
        }
    }
}
