package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_state")
data class MatchState(
    @PrimaryKey val id: Int = 1,
    val teamAName: String = "India",
    val teamBName: String = "Australia",
    val teamARuns: Int = 118,
    val teamAWickets: Int = 3,
    val teamABalls: Int = 84, // 14 overs (14 * 6)
    val teamBRuns: Int = 0,
    val teamBWickets: Int = 0,
    val teamBBalls: Int = 0,
    
    val currentBatter1Name: String = "Virat Kohli",
    val currentBatter1Runs: Int = 42,
    val currentBatter1Balls: Int = 28,
    
    val currentBatter2Name: String = "Hardik Pandya",
    val currentBatter2Runs: Int = 18,
    val currentBatter2Balls: Int = 12,
    
    val currentBowlerName: String = "Pat Cummins",
    val currentBowlerBalls: Int = 16, // Under current spelling: balls bowled
    val currentBowlerMaidens: Int = 0,
    val currentBowlerRuns: Int = 18,
    val currentBowlerWickets: Int = 1,
    
    val battingFirstTeam: Int = 1, // 1 = Team A, 2 = Team B
    val currentInnings: Int = 1, // 1 or 2
    val target: Int = 0,
    val isStrikerBatter1: Boolean = true,
    val oversLimit: Int = 20,
    val lastBallsJson: String = "[\"1\", \"4\", \"0\", \"wd\", \"2\", \"W\", \"6\"]",
    val chatMessagesJson: String = "[]",
    val isBroadcasting: Boolean = false,
    val activeAngleId: String = "main_cam",
    val status: String = "LIVE" // "UPCOMING", "LIVE", "COMPLETED"
)

@Entity(tableName = "camera_angles")
data class CameraAngle(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "LOCAL", "PITCH", "WICKET", "BOUNDARY"
    val isConnected: Boolean = true,
    val location: String = "Stadium East Stand"
)
