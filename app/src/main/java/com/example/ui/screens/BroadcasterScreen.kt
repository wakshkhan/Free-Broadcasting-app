package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CameraAngle
import com.example.data.database.MatchState
import com.example.ui.components.CameraFallbackView
import com.example.ui.components.CameraXPreview
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BroadcasterScreen(
    matchState: MatchState,
    cameraAngles: List<CameraAngle>,
    onBack: () -> Unit,
    onToggleBroadcast: (Boolean) -> Unit,
    onToggleAngleConnection: (String, Boolean) -> Unit,
    onAddNewAngle: (String, String) -> Unit,
    onChangeActiveAngle: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val watchLink = "https://criccast.live/watch/match_1_live"

    // Accompanist Camera permission handling
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    var showAddCameraDialog by remember { mutableStateOf(false) }
    var newCameraName by remember { mutableStateOf("") }
    var newCameraLocation by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Broadcaster Studio", fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF1C1B1F))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Main Stream Preview Screen
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (cameraPermissionState.status.isGranted) {
                            if (matchState.isBroadcasting) {
                                CameraXPreview()
                            } else {
                                CameraFallbackView(message = "Broadcast is currently offline. Turn On Air/Live below.")
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Camera Required",
                                    tint = Color(0xFF938F99),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Camera Permission Required",
                                    color = Color(0xFFE6E1E5),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "We need local camera access to broadcast your main feed.",
                                    color = Color(0xFFCAC4D0),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { cameraPermissionState.launchPermissionRequest() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFD0BCFF),
                                        contentColor = Color(0xFF381E72)
                                    )
                                ) {
                                    Text("Grant Permission", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Stream Live Switcher controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BROADCAST STATUS",
                            color = Color(0xFF938F99),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (matchState.isBroadcasting) Color(0xFF10B981) else Color(0xFF8C1D18))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (matchState.isBroadcasting) "Stream Live & Active" else "Streaming Paused",
                                color = Color(0xFFE6E1E5),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = { onToggleBroadcast(!matchState.isBroadcasting) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (matchState.isBroadcasting) Color(0xFF8C1D18) else Color(0xFF4F378B),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("toggle_broadcast_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (matchState.isBroadcasting) Icons.Default.PortableWifiOff else Icons.Default.Podcasts,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(if (matchState.isBroadcasting) "Stop Stream" else "Go Live Now")
                        }
                    }
                }
            }

            // Section 3: Viewer Link / Share Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    border = CardStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color(0xFFD0BCFF), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share Watcher Invite Link", color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Viewers can open this link to watch the match and dynamically toggle between all connected phone cameras.",
                            color = Color(0xFFCAC4D0),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = watchLink,
                                color = Color(0xFFD0BCFF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                             )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(watchLink))
                                    Toast.makeText(context, "Watcher Link Copied!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color(0xFFCAC4D0), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Section 4: Multi-Camera Remote Connection Center
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CONNECTED CAMERAS",
                            color = Color(0xFF938F99),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add multiple phone views as custom angles",
                            color = Color(0xFFCAC4D0),
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = { showAddCameraDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4F378B))
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Camera", tint = Color(0xFFEADDFF), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Camera angles list
            items(cameraAngles) { angle ->
                val isActiveAngle = matchState.activeAngleId == angle.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isActiveAngle) 1.5.dp else 1.dp,
                            color = if (isActiveAngle) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActiveAngle) Color(0xFF381E72).copy(alpha = 0.25f) else Color(0xFF2B2930)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (angle.isConnected) Color(0xFF10B981) else Color(0xFF938F99).copy(alpha = 0.4f))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = angle.name,
                                        color = Color(0xFFE6E1E5),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isActiveAngle) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFD0BCFF).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("ON AIR", color = Color(0xFFD0BCFF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(
                                    text = "Location: ${angle.location} • type: ${angle.type}",
                                    color = Color(0xFFCAC4D0),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Switches for connection status simulation
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (angle.isConnected) {
                                TextButton(
                                    onClick = { onChangeActiveAngle(angle.id) },
                                    enabled = angle.isConnected,
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD0BCFF))
                                ) {
                                    Text("Set On Air", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Switch(
                                checked = angle.isConnected,
                                onCheckedChange = { isConnected ->
                                    onToggleAngleConnection(angle.id, isConnected)
                                    Toast.makeText(
                                        context,
                                        if (isConnected) "Guest camera connected!" else "Guest camera disconnected.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF10B981),
                                    checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.3f),
                                    uncheckedThumbColor = Color(0xFF938F99),
                                    uncheckedTrackColor = Color(0xFF2B2930)
                                )
                            )
                        }
                    }
                }
            }

            // Quick Simulate Request item
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    border = CardStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = Color(0xFFD0BCFF))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simulate Guest Phone Connect", color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nearby users can scan and request to connect their device cameras as different vantage feeds. Tap below to simulate a connection request.",
                            color = Color(0xFFCAC4D0),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val guestNames = listOf("Pavilion Stand Cam", "Wicket keeper Side Cam", "Square Leg Cam X", "Umpire Chest Cam")
                                val locs = listOf("South Pavilion Stand", "Crease 2 End", "Deep Leg Midwicket Boundary", "Leg Umpire Back Hand")
                                val chosenIndex = (0..3).random()
                                onAddNewAngle(guestNames[chosenIndex], locs[chosenIndex])
                                Toast.makeText(context, "New Guest camera stream connected asynchronously!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F378B), contentColor = Color(0xFFEADDFF)),
                            modifier = Modifier.fillMaxWidth().testTag("add_guest_camera_test")
                        ) {
                            Text("Simulate Guest Camera Connection", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Add camera dialog
    if (showAddCameraDialog) {
        AlertDialog(
            onDismissRequest = { showAddCameraDialog = false },
            title = { Text("Add Remote Camera Feed", color = Color(0xFFE6E1E5), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Register another phone camera and obtain peer configuration.", color = Color(0xFFCAC4D0), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newCameraName,
                        onValueChange = { newCameraName = it },
                        label = { Text("Camera Name (e.g. Wicket Cam)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                        )
                    )
                    OutlinedTextField(
                        value = newCameraLocation,
                        onValueChange = { newCameraLocation = it },
                        label = { Text("Location Area (e.g. Boundary West)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFFE6E1E5),
                            unfocusedTextColor = Color(0xFFE6E1E5),
                            focusedLabelColor = Color(0xFFD0BCFF),
                            unfocusedLabelColor = Color(0xFF938F99),
                            focusedBorderColor = Color(0xFFD0BCFF),
                            unfocusedBorderColor = Color(0xFF938F99).copy(alpha = 0.5f)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCameraName.isNotEmpty()) {
                            onAddNewAngle(newCameraName, newCameraLocation.ifEmpty { "Field Side" })
                            newCameraName = ""
                            newCameraLocation = ""
                            showAddCameraDialog = false
                            Toast.makeText(context, "Camera Angle Added Successfully!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F378B), contentColor = Color(0xFFEADDFF))
                ) {
                    Text("Add Feed")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCameraDialog = false }) {
                    Text("Cancel", color = Color(0xFFD0BCFF))
                }
            },
            containerColor = Color(0xFF2B2930)
        )
    }
}
