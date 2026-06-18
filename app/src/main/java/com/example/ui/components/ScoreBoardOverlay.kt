package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.MatchState
import org.json.JSONArray
import java.util.Locale

@Composable
fun ScoreBoardOverlay(
    matchState: MatchState,
    modifier: Modifier = Modifier
) {
    val isTeamABatting = (matchState.currentInnings == 1 && matchState.battingFirstTeam == 1) ||
                        (matchState.currentInnings == 2 && matchState.battingFirstTeam == 2)

    val activeTeamName = if (isTeamABatting) matchState.teamAName else matchState.teamBName
    val activeRuns = if (isTeamABatting) matchState.teamARuns else matchState.teamBRuns
    val activeWickets = if (isTeamABatting) matchState.teamAWickets else matchState.teamBWickets
    val activeBalls = if (isTeamABatting) matchState.teamABalls else matchState.teamBBalls

    val oversStr = ballsToOvers(activeBalls)
    val crr = calculateRunRate(activeRuns, activeBalls)

    val lastBalls = remember(matchState.lastBallsJson) {
        try {
            val arr = JSONArray(matchState.lastBallsJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList<String>()
        }
    }

    // Main Scoreboard Overlay container
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF2B2930))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        // Row 1: Team & Main Match Score + Innings details
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)) // Glowing Green dot for LIVE
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE BROADCAST",
                        color = Color(0xFF10B981),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = activeTeamName.uppercase(Locale.getDefault()),
                        color = Color(0xFFE6E1E5),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$activeRuns/$activeWickets",
                        color = Color(0xFFD0BCFF), // Premium Lavender Score
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Overs: $oversStr",
                    color = Color(0xFFE6E1E5),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "CRR: $crr",
                    color = Color(0xFFCAC4D0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Divider(
            color = Color.White.copy(alpha = 0.05f),
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Row 2: Active Batsman scores
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Batsman 1
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (matchState.isStrikerBatter1) "🏏 " else "  ",
                    fontSize = 14.sp
                )
                Column {
                    Text(
                        text = matchState.currentBatter1Name,
                        color = if (matchState.isStrikerBatter1) Color(0xFFE6E1E5) else Color(0xFF938F99),
                        fontSize = 13.sp,
                        fontWeight = if (matchState.isStrikerBatter1) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                    Text(
                        text = "${matchState.currentBatter1Runs}* (${matchState.currentBatter1Balls}b)",
                        color = if (matchState.isStrikerBatter1) Color(0xFFD0BCFF) else Color(0xFF938F99).copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Batsman 2
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (!matchState.isStrikerBatter1) "🏏 " else "  ",
                    fontSize = 14.sp
                )
                Column {
                    Text(
                        text = matchState.currentBatter2Name,
                        color = if (!matchState.isStrikerBatter1) Color(0xFFE6E1E5) else Color(0xFF938F99),
                        fontSize = 13.sp,
                        fontWeight = if (!matchState.isStrikerBatter1) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                    Text(
                        text = "${matchState.currentBatter2Runs}* (${matchState.currentBatter2Balls}b)",
                        color = if (!matchState.isStrikerBatter1) Color(0xFFD0BCFF) else Color(0xFF938F99).copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 3: Bowler Stat Panel & Ball Ticker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Bowler
            Column {
                Text(
                    text = "BOWLER",
                    color = Color(0xFF938F99),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
                Text(
                    text = matchState.currentBowlerName,
                    color = Color(0xFFE6E1E5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Bowler Figures
            val bOvers = ballsToOvers(matchState.currentBowlerBalls)
            Text(
                text = "$bOvers ov • ${matchState.currentBowlerWickets} wkts • ${matchState.currentBowlerRuns} runs",
                color = Color(0xFFCAC4D0),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Row 4: Recent Ball Ticker log
        if (lastBalls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "THIS OVER: ",
                    color = Color(0xFF938F99),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    lastBalls.forEach { ball ->
                        val isWicket = ball == "W"
                        val isBoundary = ball == "4" || ball == "6"
                        val isExtra = ball == "Wd" || ball == "wd" || ball == "Nb" || ball == "nb" || ball == "B" || ball == "Lb"
                        
                        val ballBgColor = when {
                            isWicket -> Color(0xFF8C1D18) // Deep Alert Red
                            ball == "6" -> Color(0xFFD0BCFF) // Purple accent
                            ball == "4" -> Color(0xFFEADDFF) // Lighter/Muted Purple
                            isExtra -> Color(0xFF625B71) // Muted warm grey for extras
                            else -> Color(0xFF1D1B20) // Very dark circle for dot/singles
                        }

                        val ballTextColor = when {
                            ball == "6" -> Color(0xFF381E72)
                            ball == "4" -> Color(0xFF4F378B)
                            else -> Color(0xFFE6E1E5)
                        }

                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(ballBgColor)
                                .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ball,
                                color = ballTextColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Row 5: Innings Target or Game Condition Overlay
        if (matchState.currentInnings == 2 && matchState.target > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            val currentScore = if (isTeamABatting) matchState.teamARuns else matchState.teamBRuns
            val remainingRuns = maxOf(0, matchState.target - currentScore)
            val currentBallsIn = if (isTeamABatting) matchState.teamABalls else matchState.teamBBalls
            val remainingBalls = maxOf(0, (matchState.oversLimit * 6) - currentBallsIn)
            val reqRunRate = calculateRequiredRunRate(remainingRuns, remainingBalls)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF4F378B).copy(alpha = 0.25f)) // Lavender container
                    .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TARGET: ${matchState.target}",
                    color = Color(0xFFD0BCFF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "Need $remainingRuns off $remainingBalls balls",
                    color = Color(0xFFE6E1E5),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
                Text(
                    text = "RRR: $reqRunRate",
                    color = Color(0xFFCAC4D0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        } else if (matchState.status == "COMPLETED") {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F52BA).copy(alpha = 0.4f))
                    .border(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MATCH COMPLETED",
                    color = Color(0xFFD0BCFF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// Helper methods
fun ballsToOvers(balls: Int): String {
    val overs = balls / 6
    val remainder = balls % 6
    return "$overs.$remainder"
}

fun calculateRunRate(runs: Int, balls: Int): String {
    if (balls == 0) return "0.00"
    val rate = (runs.toFloat() / balls.toFloat()) * 6f
    return String.format(Locale.US, "%.2f", rate)
}

fun calculateRequiredRunRate(runsNeeded: Int, ballsRemaining: Int): String {
    if (ballsRemaining <= 0) return "N/A"
    val rate = (runsNeeded.toFloat() / ballsRemaining.toFloat()) * 6f
    return String.format(Locale.US, "%.2f", rate)
}
