package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CameraAngle
import com.example.data.database.MatchState
import com.example.ui.components.*
import org.json.JSONArray
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(
    matchState: MatchState,
    cameraAngles: List<CameraAngle>,
    onBack: () -> Unit,
    onChangeAngle: (String) -> Unit,
    onSendChatMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var inputMessage by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()

    val chatMessages = remember(matchState.chatMessagesJson) {
        try {
            val arr = JSONArray(matchState.chatMessagesJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList<String>()
        }
    }

    // Scroll to bottom of chat automatically when messages update
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CricCast Watch Arena", fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFE6E1E5))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1C1B1F))
            )
        },
        containerColor = Color(0xFF1C1B1F)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF1C1B1F))
        ) {
            // Section 1: Massive Widescreen Player Frame + Scoreboard overlay pinned inside
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(Color.Black)
            ) {
                // Determine which camera angle stream to display
                when (matchState.activeAngleId) {
                    "main_cam" -> {
                        // Main local cameraX feed fallback if permissions are not active
                        CameraXPreview()
                    }
                    "pitch_cam" -> {
                        SimulatedPitchView(matchState = matchState)
                    }
                    "wicket_cam" -> {
                        SimulatedWicketView(matchState = matchState)
                    }
                    "boundary_cam" -> {
                        SimulatedBoundaryView(matchState = matchState)
                    }
                    else -> {
                        CameraFallbackView(message = "Simulated Multiangle Guest Streaming...")
                    }
                }

                // Small layout badge indicating active channel
                val activeAngleName = cameraAngles.find { it.id == matchState.activeAngleId }?.name ?: "Vantage Cam"
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.FlipCameraAndroid, contentDescription = null, tint = Color(0xFFD0BCFF), modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(activeAngleName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Section 2: Real-time score overlay placed elegantly under player
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                ScoreBoardOverlay(matchState = matchState)
            }

            // Section 3: Live View Multiangle switcher panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SWITCH CAMERA ANGLES",
                    color = Color(0xFF938F99),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cameraAngles.forEach { angle ->
                        val isSelected = matchState.activeAngleId == angle.id
                        val activeColor = if (isSelected) Color(0xFFD0BCFF) else Color(0xFF2B2930)
                        val textColor = if (isSelected) Color(0xFF381E72) else Color(0xFFE6E1E5)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(activeColor)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = angle.isConnected) {
                                    onChangeAngle(angle.id)
                                    Toast.makeText(context, "Switched to ${angle.name}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = when (angle.type) {
                                        "LOCAL" -> Icons.Default.Videocam
                                        "PITCH" -> Icons.Default.SportsCricket
                                        "WICKET" -> Icons.Default.FilterList
                                        else -> Icons.Default.PhotoCamera
                                    },
                                    contentDescription = null,
                                    tint = if (angle.isConnected) (if (isSelected) Color(0xFF381E72) else Color(0xFFD0BCFF)) else Color(0xFF938F99).copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when(angle.type) {
                                        "LOCAL" -> "Cam 1"
                                        "PITCH" -> "Pitch"
                                        "WICKET" -> "Stump"
                                        else -> "Wide"
                                    },
                                    color = if (angle.isConnected) textColor else Color(0xFF938F99).copy(alpha = 0.4f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!angle.isConnected) {
                                    Text("PAIRED", color = Color(0xFF938F99).copy(alpha = 0.4f), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Section 4: Live crowd reactions Scrollable Chat view
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Text(
                        text = "LIVE VIEWER STREAM CHAT",
                        color = Color(0xFF938F99),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        state = chatListState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (chatMessages.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillParentMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(imageVector = Icons.Default.Forum, contentDescription = null, tint = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(40.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Chat is empty. Start typing below!", color = Color.White.copy(alpha = 0.3f), fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            items(chatMessages) { chat ->
                                val user = chat.substringBefore(":")
                                val msg = chat.substringAfter(":")
                                val isSys = user.contains("System")
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSys) Color(0xFF1E3A1E).copy(alpha = 0.3f) else Color.Transparent)
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "$user: ",
                                        color = if (isSys) Color(0xFF10B981) else Color(0xFF60A5FA),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = msg,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Input Row to Chat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputMessage,
                            onValueChange = { inputMessage = it },
                            placeholder = { Text("Add comment...", color = Color(0xFF938F99), fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("viewer_chat_text_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFFE6E1E5),
                                unfocusedTextColor = Color(0xFFE6E1E5),
                                focusedBorderColor = Color(0xFFD0BCFF).copy(alpha = 0.5f),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (inputMessage.isNotEmpty()) {
                                    onSendChatMessage(inputMessage)
                                    inputMessage = ""
                                }
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD0BCFF))
                                .testTag("submit_chat_log_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF381E72), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
