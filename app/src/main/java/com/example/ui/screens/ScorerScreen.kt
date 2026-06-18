package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.MatchState
import com.example.ui.components.ballsToOvers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorerScreen(
    matchState: MatchState,
    onBack: () -> Unit,
    onStartNewMatch: (String, String, String, String, String, Int) -> Unit,
    onAddRuns: (Int) -> Unit,
    onAddWicket: (String, String) -> Unit,
    onAddExtra: (String) -> Unit,
    onEndInnings: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Setup Form States
    var showSetupForm by remember { mutableStateOf(matchState.status == "UPCOMING" || matchState.teamARuns == 118 && matchState.teamAWickets == 3) } // Trigger default setup on reset state
    var inputTeamA by remember { mutableStateOf(matchState.teamAName) }
    var inputTeamB by remember { mutableStateOf(matchState.teamBName) }
    var inputBatter1 by remember { mutableStateOf(matchState.currentBatter1Name) }
    var inputBatter2 by remember { mutableStateOf(matchState.currentBatter2Name) }
    var inputBowler by remember { mutableStateOf(matchState.currentBowlerName) }
    var inputOvers by remember { mutableStateOf(matchState.oversLimit.toString()) }

    // Wicket Dialog States
    var showWicketDialog by remember { mutableStateOf(false) }
    var selectedWicketType by remember { mutableStateOf("Caught") }
    var nextBatterName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Scorer Center", fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFE6E1E5))
                    }
                },
                actions = {
                    IconButton(onClick = { showSetupForm = !showSetupForm }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Config Match", tint = Color(0xFFE6E1E5))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1C1B1F))
            )
        },
        containerColor = Color(0xFF1C1B1F)
    ) { paddingValues ->
        if (showSetupForm) {
            // MATCH CONFIG FORM
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFF1C1B1F))
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "INITIALIZE MATCH DETAILS",
                    color = Color(0xFFE6E1E5),
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Define the competing cricket team profiles, batsman on strike, and bowler to reset real-time database.",
                    color = Color(0xFFCAC4D0),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = inputTeamA,
                    onValueChange = { inputTeamA = it },
                    label = { Text("Team A Name (Batting first)", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("team_a_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inputTeamB,
                    onValueChange = { inputTeamB = it },
                    label = { Text("Team B Name", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("team_b_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inputBatter1,
                    onValueChange = { inputBatter1 = it },
                    label = { Text("Striker Batter Name", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("batter_1_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inputBatter2,
                    onValueChange = { inputBatter2 = it },
                    label = { Text("Runner Batter Name", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("batter_2_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inputBowler,
                    onValueChange = { inputBowler = it },
                    label = { Text("Active Bowler Name", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("bowler_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = inputOvers,
                    onValueChange = { inputOvers = it },
                    label = { Text("Overs Limit", color = Color(0xFF938F99)) },
                    modifier = Modifier.fillMaxWidth().testTag("overs_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFE6E1E5),
                        unfocusedTextColor = Color(0xFFE6E1E5),
                        focusedLabelColor = Color(0xFFD0BCFF),
                        unfocusedLabelColor = Color(0xFF938F99),
                        focusedBorderColor = Color(0xFFD0BCFF),
                        unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val overs = inputOvers.toIntOrNull() ?: 20
                        if (inputTeamA.isNotEmpty() && inputTeamB.isNotEmpty() && inputBatter1.isNotEmpty() && inputBatter2.isNotEmpty()) {
                            onStartNewMatch(inputTeamA, inputTeamB, inputBatter1, inputBatter2, inputBowler.ifEmpty { "Bowler" }, overs)
                            showSetupForm = false
                            Toast.makeText(context, "Match Initialized Successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please fill in all team and batter names.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_match_setup"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4F378B),
                        contentColor = Color(0xFFEADDFF)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("START MATCH & ACTIVATE", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                if (matchState.id == 1) {
                    TextButton(
                        onClick = { showSetupForm = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Keep Current Match State", color = Color(0xFFD0BCFF))
                    }
                }
            }
        } else {
            // INTERACTIVE SCORER CONSOLEBOARD
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFF1C1B1F))
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Live Status Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE INNINGS SCOREBOARD",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (matchState.currentInnings == 1) "Innings 1" else "Innings 2",
                                    color = Color(0xFF10B981),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val runs = if (matchState.currentInnings == 1) matchState.teamARuns else matchState.teamBRuns
                        val wickets = if (matchState.currentInnings == 1) matchState.teamAWickets else matchState.teamBWickets
                        val balls = if (matchState.currentInnings == 1) matchState.teamABalls else matchState.teamBBalls
                        val battingTeam = if (matchState.currentInnings == 1) matchState.teamAName else matchState.teamBName

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "${battingTeam.uppercase()}  $runs/$wickets",
                                color = Color(0xFFE6E1E5),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Overs: ${ballsToOvers(balls)} / ${matchState.oversLimit}",
                                color = Color(0xFFCAC4D0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Section 2: Batsmen status lists
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ACTIVE BATSMEN", color = Color(0xFF938F99), fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        // Striker 1
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (matchState.isStrikerBatter1) Color(0xFF381E72).copy(alpha = 0.25f) else Color.Transparent)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (matchState.isStrikerBatter1) "🏏" else "   ", modifier = Modifier.width(32.dp))
                                Text(matchState.currentBatter1Name, color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text("${matchState.currentBatter1Runs} runs (${matchState.currentBatter1Balls} balls)", color = Color(0xFFCAC4D0), fontSize = 13.sp)
                        }

                        // Striker 2
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (!matchState.isStrikerBatter1) Color(0xFF381E72).copy(alpha = 0.25f) else Color.Transparent)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (!matchState.isStrikerBatter1) "🏏" else "   ", modifier = Modifier.width(32.dp))
                                Text(matchState.currentBatter2Name, color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Text("${matchState.currentBatter2Runs} runs (${matchState.currentBatter2Balls} balls)", color = Color(0xFFCAC4D0), fontSize = 13.sp)
                        }
                    }
                }

                // Section 3: Keyboard Run Controller Matrix
                Text(
                    text = "SCORE LOG MATRIX",
                    color = Color(0xFF938F99),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )

                // Grid layout for Runs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreKeyboardButton(text = "0 runs (Dot)", modifier = Modifier.weight(1f), containerColor = Color(0xFF2B2930), contentColor = Color(0xFFCAC4D0), testTag = "score_btn_0") { onAddRuns(0) }
                    ScoreKeyboardButton(text = "+1 Run", modifier = Modifier.weight(1f), containerColor = Color(0xFF4F378B).copy(alpha = 0.25f), contentColor = Color(0xFFD0BCFF), testTag = "score_btn_1") { onAddRuns(1) }
                    ScoreKeyboardButton(text = "+2 Runs", modifier = Modifier.weight(1f), containerColor = Color(0xFF4F378B).copy(alpha = 0.25f), contentColor = Color(0xFFD0BCFF), testTag = "score_btn_2") { onAddRuns(2) }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreKeyboardButton(text = "+3 Runs", modifier = Modifier.weight(1f), containerColor = Color(0xFF4F378B).copy(alpha = 0.25f), contentColor = Color(0xFFD0BCFF), testTag = "score_btn_3") { onAddRuns(3) }
                    ScoreKeyboardButton(text = "FOUR (4)", modifier = Modifier.weight(1f), containerColor = Color(0xFFEADDFF), contentColor = Color(0xFF4F378B), testTag = "score_btn_4") { onAddRuns(4) }
                    ScoreKeyboardButton(text = "SIXER (6)", modifier = Modifier.weight(1f), containerColor = Color(0xFFD0BCFF), contentColor = Color(0xFF381E72), testTag = "score_btn_6") { onAddRuns(6) }
                }

                // Section 4: Extra logs and Wicket triggers
                Text(
                    text = "EXTRAS AND WICKETS",
                    color = Color(0xFF938F99),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScoreKeyboardButton(text = "Wide (+1)", modifier = Modifier.weight(1f), containerColor = Color(0xFF625B71), contentColor = Color(0xFFE6E1E5), testTag = "extra_btn_wd") { onAddExtra("Wide") }
                    ScoreKeyboardButton(text = "No Ball (+1)", modifier = Modifier.weight(1f), containerColor = Color(0xFF625B71), contentColor = Color(0xFFE6E1E5), testTag = "extra_btn_nb") { onAddExtra("No Ball") }
                    ScoreKeyboardButton(text = "Bye / Leg Bye", modifier = Modifier.weight(1f), containerColor = Color(0xFF2B2930), contentColor = Color(0xFFCAC4D0), testTag = "extra_btn_bye") { onAddExtra("Bye") }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // BIG RED WICKET TRIGGER BUTTON
                Button(
                    onClick = { showWicketDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("dismiss_wicket_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8C1D18),
                        contentColor = Color(0xFFFFDAD6)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Cancel, contentDescription = null)
                        Text("WICKET / OUT EVENT DISMISSAL!", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Row for ending innings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onEndInnings,
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF381E72).copy(alpha = 0.2f),
                            contentColor = Color(0xFFD0BCFF)
                        ),
                        border = CardStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f))
                    ) {
                        Text(if (matchState.currentInnings == 1) "Declare Innings 1" else "Finish Match", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = { showSetupForm = true },
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2B2930),
                            contentColor = Color(0xFFCAC4D0)
                        )
                    ) {
                        Text("Reset / Edit Match", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dismissal Dialog
    if (showWicketDialog) {
        AlertDialog(
            onDismissRequest = { showWicketDialog = false },
            title = { Text("Batter Dismissal Form", color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Batter Out: ${if (matchState.isStrikerBatter1) matchState.currentBatter1Name else matchState.currentBatter2Name}",
                        color = Color(0xFFF87171),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Text("Wicket Dismissal Type:", color = Color(0xFFCAC4D0), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Caught", "Bowled", "LBW", "Run Out").forEach { type ->
                            val isSel = selectedWicketType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color(0xFFD0BCFF) else Color(0xFF1D1B20))
                                    .clickable { selectedWicketType = type }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    color = if (isSel) Color(0xFF381E72) else Color(0xFFCAC4D0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = nextBatterName,
                        onValueChange = { nextBatterName = it },
                        label = { Text("New Batter Walking In", color = Color(0xFF938F99)) },
                        modifier = Modifier.fillMaxWidth().testTag("new_batter_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nextBatterName.isNotEmpty()) {
                            onAddWicket(selectedWicketType, nextBatterName)
                            showWicketDialog = false
                            nextBatterName = ""
                            Toast.makeText(context, "Scorecard Wicket updated!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please write new batter name", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8C1D18),
                        contentColor = Color(0xFFFFDAD6)
                    )
                ) {
                    Text("Confirm OUT", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWicketDialog = false }) {
                    Text("Cancel", color = Color(0xFFD0BCFF))
                }
            },
            containerColor = Color(0xFF2B2930)
        )
    }
}

@Composable
fun ScoreKeyboardButton(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color = Color.White,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .testTag(testTag),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(12.dp),
        border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
