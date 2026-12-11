package com.example.dynamicisland

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun DynamicIslandView() {
    val mode by IslandStateHolder.mode.collectAsState()
    val idleWidthDp by IslandStateHolder.idleWidthDp.collectAsState()
    val latestNotif by IslandStateHolder.latestNotification.collectAsState()
    var isPlaying by remember { mutableStateOf(true) }

    // Tự động thu gọn sau 4 giây khi có thông báo mới ở chế độ BANNER
    LaunchedEffect(mode, latestNotif?.timestamp) {
        if (mode == IslandMode.BANNER) {
            delay(4000)
            if (IslandStateHolder.mode.value == IslandMode.BANNER) {
                IslandStateHolder.setMode(IslandMode.IDLE)
            }
        }
    }

    val springSpec = spring<androidx.compose.ui.unit.Dp>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    val targetWidth = when (mode) {
        IslandMode.IDLE -> idleWidthDp.dp
        IslandMode.BANNER -> 310.dp
        IslandMode.EXPANDED -> 346.dp
    }

    val targetHeight = when (mode) {
        IslandMode.IDLE -> 34.dp
        IslandMode.BANNER -> 64.dp
        IslandMode.EXPANDED -> 144.dp
    }

    val targetCorner = when (mode) {
        IslandMode.IDLE -> 20.dp
        IslandMode.BANNER -> 30.dp
        IslandMode.EXPANDED -> 36.dp
    }

    val width by animateDpAsState(targetValue = targetWidth, animationSpec = springSpec, label = "w")
    val height by animateDpAsState(targetValue = targetHeight, animationSpec = springSpec, label = "h")
    val corner by animateDpAsState(targetValue = targetCorner, animationSpec = springSpec, label = "c")

    Box(
        modifier = Modifier
            .wrapContentSize()
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .clip(RoundedCornerShape(corner))
                .background(Color.Black)
                .border(
                    width = 0.8.dp,
                    color = if (mode != IslandMode.IDLE) Color(0x44FFFFFF) else Color(0x22FFFFFF),
                    shape = RoundedCornerShape(corner)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    val next = if (mode == IslandMode.EXPANDED) IslandMode.IDLE else IslandMode.EXPANDED
                    IslandStateHolder.setMode(next)
                }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // 1. Trạng thái thu gọn (IDLE)
            AnimatedVisibility(visible = mode == IslandMode.IDLE, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (latestNotif != null) Icons.Rounded.Notifications else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (latestNotif != null) Color(0xFF38BDF8) else Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (latestNotif != null) Color(0xFF38BDF8) else Color(0xFF4CAF50))
                    )
                }
            }

            // 2. Trạng thái hiện thông báo nhanh (BANNER)
            AnimatedVisibility(visible = mode == IslandMode.BANNER, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = latestNotif?.title ?: "Thông báo mới",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = latestNotif?.text ?: "",
                            color = Color(0xFFB0B0B0),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. Trạng thái mở rộng đầy đủ (EXPANDED)
            AnimatedVisibility(visible = mode == IslandMode.EXPANDED, enter = fadeIn(), exit = fadeOut()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1F2937)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (latestNotif != null) Icons.Rounded.Notifications else Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestNotif?.title ?: "One UI Dynamic Island",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = latestNotif?.text?.ifEmpty { latestNotif?.appName ?: "" }
                                    ?: "Chạm để thu gọn",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { IslandStateHolder.clearNotification() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Đóng",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { IslandStateHolder.setMode(IslandMode.IDLE) }) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
