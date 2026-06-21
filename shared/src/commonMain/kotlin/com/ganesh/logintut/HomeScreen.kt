package com.ganesh.logintut

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Custom Vector Icons for Dashboard ---
val LogoutIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Logout",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(9f, 21f)
            lineTo(3f, 21f)
            lineTo(3f, 3f)
            lineTo(9f, 3f)
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(16f, 17f)
            lineTo(21f, 12f)
            lineTo(16f, 7f)
            moveTo(21f, 12f)
            lineTo(9f, 12f)
        }
    }.build()
}

val PlatformIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Platform",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(5f, 2f)
            lineTo(19f, 2f)
            lineTo(19f, 22f)
            lineTo(5f, 22f)
            close()
            moveTo(12f, 18f)
            lineTo(12.01f, 18f)
        }
    }.build()
}

val ActivityIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Activity",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3f, 12f)
            lineTo(6f, 12f)
            lineTo(9f, 4f)
            lineTo(12f, 20f)
            lineTo(15f, 10f)
            lineTo(18f, 14f)
            lineTo(21f, 12f)
        }
    }.build()
}

val SyncIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Sync",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            // Sync arrow head
            moveTo(12f, 4f)
            lineTo(18f, 4f)
            lineTo(18f, 10f)
            
            // Loop shape
            moveTo(18f, 4f)
            quadTo(21f, 12f, 18f, 16f)
            quadTo(12f, 22f, 6f, 16f)
            quadTo(3f, 12f, 6f, 8f)
        }
    }.build()
}

// --- Dynamic Log Feed Entry ---
data class LogEntry(val id: Int, val title: String, val timestamp: String, val category: String)

@Composable
fun HomeScreen(
    userEmail: String,
    onLogout: () -> Unit
) {
    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf("All systems operational") }
    var lastSyncTime by remember { mutableStateOf("Just now") }
    val coroutineScope = rememberCoroutineScope()

    // Sample dynamic activity log entries
    val logFeed = remember {
        mutableStateListOf(
            LogEntry(1, "Secure log-in handshake completed", "1 min ago", "Security"),
            LogEntry(2, "Database local schemas validated", "3 mins ago", "Database"),
            LogEntry(3, "Platform configurations loaded", "5 mins ago", "System"),
            LogEntry(4, "Encrypted biometric keys generated", "12 mins ago", "Security")
        )
    }

    // Rotational animation for sync button
    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isSyncing) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    fun startSync() {
        if (isSyncing) return
        coroutineScope.launch {
            isSyncing = true
            syncMessage = "Synchronizing data clusters..."
            delay(2000) // Simulated sync wait
            isSyncing = false
            syncMessage = "Database sync completed successfully!"
            lastSyncTime = "Seconds ago"
            
            // Add a new activity item
            logFeed.add(0, LogEntry(logFeed.size + 1, "Data synchronized across cloud clusters", "Just now", "Sync"))
            delay(3000)
            syncMessage = "All systems operational"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(24.dp)
        ) {
            // --- TOP NAVIGATION HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Dashboard",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = userEmail,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                // Logout Button
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = LogoutIcon,
                        contentDescription = "Log Out",
                        tint = Color.White
                    )
                }
            }

            // --- MAIN DASHBOARD BODY (ADAPTIVE) ---
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val isWideScreen = maxWidth >= 600.dp

                if (isWideScreen) {
                    // Split screen: Column 1 (Stats & Control) | Column 2 (Log Feed)
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            PlatformCard()
                            SyncControlCard(
                                isSyncing = isSyncing,
                                angle = angle,
                                syncMessage = syncMessage,
                                lastSyncTime = lastSyncTime,
                                onSyncClick = { startSync() }
                            )
                        }

                        // Feed Section on the Right
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "System Activities",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                ActivityFeedList(logFeed = logFeed)
                            }
                        }
                    }
                } else {
                    // Mobile Stacked view
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        PlatformCard()
                        SyncControlCard(
                            isSyncing = isSyncing,
                            angle = angle,
                            syncMessage = syncMessage,
                            lastSyncTime = lastSyncTime,
                            onSyncClick = { startSync() }
                        )

                        // Mobile feed container
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "System Activities",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                ActivityFeedList(logFeed = logFeed)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Platform Diagnostic Component ---
@Composable
fun PlatformCard() {
    val platformName = remember { getPlatform().name }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3498DB).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = PlatformIcon,
                    contentDescription = "Platform Info",
                    tint = Color(0xFF3498DB),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "System Node",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Running on $platformName",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Compose Multiplatform Engine v1.11",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

// --- Cloud Synchronization Control Component ---
@Composable
fun SyncControlCard(
    isSyncing: Boolean,
    angle: Float,
    syncMessage: String,
    lastSyncTime: String,
    onSyncClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Data Synchronization",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Last synced: $lastSyncTime",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }

                // Sync action button with rotation animation
                IconButton(
                    onClick = onSyncClick,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF2ECC71).copy(alpha = if (isSyncing) 0.1f else 0.2f))
                        .border(1.dp, Color(0xFF2ECC71).copy(alpha = 0.3f), CircleShape)
                        .size(46.dp)
                ) {
                    Icon(
                        imageVector = SyncIcon,
                        contentDescription = "Sync Now",
                        tint = Color(0xFF2ECC71),
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(angle)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sync Status Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isSyncing) Color(0xFFF1C40F) else Color(0xFF2ECC71))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = syncMessage,
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// --- Feed List Component ---
@Composable
fun ActivityFeedList(logFeed: List<LogEntry>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(logFeed, key = { it.id }) { log ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Tag/Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (log.category) {
                                "Security" -> Color(0xFFE74C3C).copy(alpha = 0.15f)
                                "Database" -> Color(0xFF9B59B6).copy(alpha = 0.15f)
                                "System" -> Color(0xFF3498DB).copy(alpha = 0.15f)
                                else -> Color(0xFF2ECC71).copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = log.category.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (log.category) {
                            "Security" -> Color(0xFFE74C3C)
                            "Database" -> Color(0xFF9B59B6)
                            "System" -> Color(0xFF3498DB)
                            else -> Color(0xFF2ECC71)
                        }
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Title and Timestamp
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = log.timestamp,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}
