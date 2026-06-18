package com.example.ui.components

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.database.MatchState

@Composable
fun CameraXPreview(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    
    var hasCameraError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (hasCameraError) {
            CameraFallbackView(message = "Simulated Broadcaster Camera Feed")
        } else {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }

                    try {
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().apply {
                                setSurfaceProvider(previewView.surfaceProvider)
                            }

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview
                            )
                        }, ContextCompat.getMainExecutor(ctx))
                    } catch (e: Exception) {
                        hasCameraError = true
                    }

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // On-air overlay
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Red.copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ON AIR",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CameraFallbackView(message: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2B2930), Color(0xFF1C1B1F)),
                    radius = 800f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Draw grid patterns
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 60f
            for (x in 0..size.width.toInt() step gridSpacing.toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.04f),
                    start = Offset(x.toFloat(), 0f),
                    end = Offset(x.toFloat(), size.height),
                    strokeWidth = 2f
                )
            }
            for (y in 0..size.height.toInt() step gridSpacing.toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.04f),
                    start = Offset(0f, y.toFloat()),
                    end = Offset(size.width, y.toFloat()),
                    strokeWidth = 2f
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = "Video",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ANGLE LIVE STREAM",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun SimulatedPitchView(matchState: MatchState) {
    val infiniteTransition = rememberInfiniteTransition(label = "pitchAnim")
    
    // Animate a cricket ball flying on runs
    val ballSpeed = when(matchState.lastBallsJson.substringAfterLast("\"", "").substringBefore("\"", "")) {
        "4" -> 2000
        "6" -> 2500
        else -> 1200
    }
    
    val ballProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(ballSpeed, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ballProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E3A1E))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            // Draw field circle
            drawCircle(
                color = Color(0x22FFFFFF),
                radius = minOf(width, height) * 0.45f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 3f)
            )

            // Draw concrete pitch
            val pitchW = 70f
            val pitchH = height * 0.5f
            drawRoundRect(
                color = Color(0xFFC2B280), // Clay/Sand Pitch
                size = Size(pitchW, pitchH),
                topLeft = Offset(centerX - pitchW / 2, centerY - pitchH / 2),
                cornerRadius = CornerRadius(8f)
            )

            // Bowling Crease Lines
            drawLine(
                color = Color.White,
                start = Offset(centerX - 45f, centerY - pitchH / 2 + 30f),
                end = Offset(centerX + 45f, centerY - pitchH / 2 + 30f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color.White,
                start = Offset(centerX - 45f, centerY + pitchH / 2 - 30f),
                end = Offset(centerX + 45f, centerY + pitchH / 2 - 30f),
                strokeWidth = 4f
            )

            // Draw wickets
            // Bowler end
            drawRect(color = Color.White, topLeft = Offset(centerX - 8f, centerY - pitchH / 2 + 25f), size = Size(16f, 6f))
            // Batter end
            drawRect(color = Color.White, topLeft = Offset(centerX - 8f, centerY + pitchH / 2 - 28f), size = Size(16f, 6f))

            // Field Players dots
            val players = listOf(
                Offset(centerX - 100f, centerY - 150f), // Mid-off
                Offset(centerX + 120f, centerY - 140f), // Mid-on
                Offset(centerX - 240f, centerY + 80f),  // Cover
                Offset(centerX + 230f, centerY + 60f),  // Midwicket
                Offset(centerX - 40f, centerY + 180f),  // Wicket Keeper
                Offset(centerX - 320f, centerY - 80f)   // Third man
            )
            players.forEach { pos ->
                drawCircle(color = Color(0xFFF1C40F), radius = 10f, center = pos)
            }

            // Draw Batsman (Red) and Bowler (Blue)
            drawCircle(color = Color(0xFFE74C3C), radius = 12f, center = Offset(centerX, centerY + pitchH / 2 - 40f)) // Striker
            drawCircle(color = Color(0xFFE74C3C), radius = 10f, center = Offset(centerX - 40f, centerY - pitchH / 2 + 40f)) // Non striker
            drawCircle(color = Color(0xFF3498DB), radius = 12f, center = Offset(centerX, centerY - pitchH / 2 - 20f)) // Bowler

            // Animate Ball pathway depending on runs
            val isBoundary = matchState.lastBallsJson.contains("4") || matchState.lastBallsJson.contains("6")
            val targetY = if (isBoundary) centerY - (height * 0.45f) else centerY + pitchH / 2 - 40f
            val targetX = if (isBoundary) centerX + (width * 0.35f) else centerX

            val currentBallX = centerX + (targetX - centerX) * ballProgress
            val currentBallY = (centerY - pitchH / 2 - 20f) + (targetY - (centerY - pitchH / 2 - 20f)) * ballProgress

            drawCircle(
                color = Color.White,
                radius = 8f,
                center = Offset(currentBallX, currentBallY)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(6.dp)
        ) {
            Text("PITCH VIEW CAMERA (Simulated Feed)", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SimulatedWicketView(matchState: MatchState) {
    val infiniteTransition = rememberInfiniteTransition(label = "wicketAnim")
    val swingOffset by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swing"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF4A2511), Color(0xFF1C0D02))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            // Draw visual pitch turf perspective
            drawRect(
                color = Color(0xFF27AE60).copy(alpha = 0.6f),
                topLeft = Offset(0f, centerY),
                size = Size(width, height / 2)
            )

            // Draw 3 Stumps in Perspective
            val stumpWidth = 24f
            val stumpHeight = height * 0.6f
            val spacing = 70f

            // Left Stump
            drawRoundRect(
                color = Color(0xFFE2B07E),
                topLeft = Offset(centerX - spacing - stumpWidth / 2, centerY - stumpHeight / 3),
                size = Size(stumpWidth, stumpHeight),
                cornerRadius = CornerRadius(5f)
            )
            // Center Stump
            drawRoundRect(
                color = Color(0xFFC79867),
                topLeft = Offset(centerX - stumpWidth / 2, centerY - stumpHeight / 3),
                size = Size(stumpWidth, stumpHeight),
                cornerRadius = CornerRadius(5f)
            )
            // Right Stump
            drawRoundRect(
                color = Color(0xFFE2B07E),
                topLeft = Offset(centerX + spacing - stumpWidth / 2, centerY - stumpHeight / 3),
                size = Size(stumpWidth, stumpHeight),
                cornerRadius = CornerRadius(5f)
            )

            // Draw Bails (horizontal logs at the top)
            drawRoundRect(
                color = Color(0xFF8E44AD), // Led lit up bails
                topLeft = Offset(centerX - spacing - 14f, centerY - stumpHeight / 3 - 25f),
                size = Size(spacing + 8f, 15f),
                cornerRadius = CornerRadius(3f)
            )
            drawRoundRect(
                color = Color(0xFF8E44AD),
                topLeft = Offset(centerX + 6f, centerY - stumpHeight / 3 - 25f),
                size = Size(spacing + 8f, 15f),
                cornerRadius = CornerRadius(3f)
            )

            // Draw incoming ball path
            drawCircle(
                color = Color(0xFFC0392B), // Leather red ball
                radius = 45f + (swingOffset / 10),
                center = Offset(centerX + swingOffset, centerY + height / 4)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(6.dp)
        ) {
            Text("STUMP VIEW CAM (Simulated Feed)", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SimulatedBoundaryView(matchState: MatchState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1B1F))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            // Draw green grassy oval out of focus
            drawOval(
                color = Color(0xFF1E4620),
                size = Size(width * 1.5f, height * 0.8f),
                topLeft = Offset(-width * 0.25f, centerY - height * 0.2f)
            )

            // Draw grandstands in background
            drawRect(
                color = Color(0xFF334155),
                topLeft = Offset(0f, 0f),
                size = Size(width, centerY - height * 0.1f)
            )

            // Floodlights
            drawCircle(color = Color.White.copy(alpha = 0.6f), radius = 50f, center = Offset(100f, 100f))
            drawCircle(color = Color.White.copy(alpha = 0.6f), radius = 50f, center = Offset(width - 100f, 100f))
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.SportsCricket,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BOUNDARY CAMERA (Simulated Feed)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "Tracking Deep Mid-Wicket Fielders",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}
