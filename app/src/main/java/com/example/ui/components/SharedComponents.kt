package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameId
import com.example.data.GameInfo
import com.example.data.MainTab
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

fun formatCoinsCompact(coins: Long): String {
    return when {
        coins >= 100_000L -> {
            val lakhs = coins / 100_000.0
            if (lakhs % 1.0 == 0.0) "${lakhs.toInt()}L" else String.format(java.util.Locale.US, "%.2fL", lakhs)
        }
        coins >= 1_000L -> String.format(java.util.Locale.US, "%.1fK", coins / 1_000.0)
        else -> coins.toString()
    }
}

fun formatCoinsIndian(coins: Long): String {
    val s = coins.toString()
    if (s.length <= 3) return s
    val lastThree = s.takeLast(3)
    var rest = s.dropLast(3)
    val parts = mutableListOf<String>()
    while (rest.length > 2) {
        parts.add(0, rest.takeLast(2))
        rest = rest.dropLast(2)
    }
    if (rest.isNotEmpty()) parts.add(0, rest)
    return parts.joinToString(",") + "," + lastThree
}

@Composable
fun RoyalCoinIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldBright, GoldPrimary, GoldDark),
                center = Offset(center.x - r * 0.25f, center.y - r * 0.25f)
            ),
            radius = r,
            center = center
        )
        drawCircle(
            color = Color(0xFFFFF2B2),
            radius = r * 0.78f,
            center = center,
            style = Stroke(width = r * 0.1f)
        )
        // Crown/Lotus emblem in the coin
        val path = Path().apply {
            moveTo(center.x, center.y - r * 0.42f)
            lineTo(center.x + r * 0.3f, center.y + r * 0.28f)
            lineTo(center.x - r * 0.3f, center.y + r * 0.28f)
            close()
        }
        drawPath(path, color = GoldDark.copy(alpha = 0.75f))
    }
}

@Composable
fun AvatarWithFrame(
    name: String,
    avatarColor: Color,
    frameName: String = "Chaudhary",
    size: Dp = 46.dp,
    showOnlineDot: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "frame_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "alpha"
    )

    val ringColors = when (frameName) {
        "Chaudhary" -> listOf(CyanGlow.copy(alpha = glowAlpha), MagentaActive, GoldBright)
        "Blaze" -> listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF7DD3FC))
        else -> listOf(GoldPrimary, VipViolet)
    }

    Box(modifier = Modifier.size(size + 8.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size + 6.dp)
                .clip(CircleShape)
                .border(
                    width = 2.5.dp,
                    brush = Brush.sweepGradient(ringColors),
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(avatarColor, avatarColor.copy(alpha = 0.65f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.trim().take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.42f).sp
            )
        }
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(BgDeep)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(EmeraldLive)
            )
        }
    }
}

@Composable
fun GameArcadeBannerCard(
    game: GameInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(game.startColor, game.endColor)))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(listOf(GoldBright.copy(alpha = 0.85f), GoldDark.copy(alpha = 0.6f))),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id.name.lowercase()}")
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Custom arcade illustration on the right
        GameArtworkMini(
            gameId = game.id,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(64.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.68f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (game.badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (game.badge) {
                                "New" -> GoldPrimary
                                "Hot", "Live" -> Color(0xFF1A0F2E).copy(alpha = 0.65f)
                                else -> Color.Black.copy(alpha = 0.35f)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = game.badge,
                        color = if (game.badge == "New") BgDeep else GoldBright,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = game.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${game.activePlayers} playing",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GameArtworkMini(gameId: GameId, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        when (gameId) {
            GameId.WHOS_THE_SPY -> {
                // Magnifying glass + spy hat silhouette
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = w * 0.42f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = GoldBright,
                    radius = w * 0.24f,
                    center = Offset(cx - w * 0.06f, cy - h * 0.06f),
                    style = Stroke(width = w * 0.08f)
                )
                drawLine(
                    color = GoldBright,
                    start = Offset(cx + w * 0.1f, cy + h * 0.1f),
                    end = Offset(cx + w * 0.32f, cy + h * 0.32f),
                    strokeWidth = w * 0.1f,
                    cap = StrokeCap.Round
                )
            }
            GameId.OH_MY_CARD -> {
                // Fanned UNO-style cards
                drawRoundRect(
                    color = CrimsonAlert,
                    topLeft = Offset(cx - w * 0.28f, cy - h * 0.3f),
                    size = Size(w * 0.42f, h * 0.56f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = GoldPrimary,
                    topLeft = Offset(cx - w * 0.1f, cy - h * 0.24f),
                    size = Size(w * 0.42f, h * 0.56f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = w * 0.11f,
                    center = Offset(cx + w * 0.11f, cy + h * 0.04f)
                )
            }
            GameId.MIC_GRAB -> {
                // Golden studio mic
                drawRoundRect(
                    color = GoldBright,
                    topLeft = Offset(cx - w * 0.15f, cy - h * 0.36f),
                    size = Size(w * 0.3f, h * 0.4f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawLine(
                    color = Color.White,
                    start = Offset(cx, cy + h * 0.04f),
                    end = Offset(cx, cy + h * 0.34f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(cx - w * 0.18f, cy + h * 0.34f),
                    end = Offset(cx + w * 0.18f, cy + h * 0.34f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
            }
            GameId.LUDO -> {
                // Die + crown pawn
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(cx - w * 0.32f, cy - h * 0.25f),
                    size = Size(w * 0.44f, h * 0.44f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawCircle(color = BgDeep, radius = w * 0.045f, center = Offset(cx - w * 0.18f, cy - h * 0.11f))
                drawCircle(color = BgDeep, radius = w * 0.045f, center = Offset(cx - w * 0.02f, cy + h * 0.05f))
                drawCircle(color = CrimsonAlert, radius = w * 0.18f, center = Offset(cx + w * 0.18f, cy + h * 0.14f))
            }
            GameId.JACKAROO -> {
                // Marbles + card diamond
                drawCircle(color = CyanGlow, radius = w * 0.16f, center = Offset(cx - w * 0.16f, cy - h * 0.12f))
                drawCircle(color = CrimsonAlert, radius = w * 0.16f, center = Offset(cx + w * 0.16f, cy - h * 0.08f))
                drawCircle(color = GoldBright, radius = w * 0.16f, center = Offset(cx, cy + h * 0.18f))
            }
            GameId.POOL -> {
                // 8-ball
                drawCircle(color = Color(0xFF111827), radius = w * 0.34f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = w * 0.16f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF111827), radius = w * 0.06f, center = Offset(cx, cy - h * 0.04f))
                drawCircle(color = Color(0xFF111827), radius = w * 0.06f, center = Offset(cx, cy + h * 0.05f))
            }
            GameId.CHESS -> {
                // Crowned King/Pawn silhouette
                drawCircle(color = GoldBright, radius = w * 0.14f, center = Offset(cx, cy - h * 0.22f))
                val body = Path().apply {
                    moveTo(cx - w * 0.14f, cy - h * 0.06f)
                    lineTo(cx + w * 0.14f, cy - h * 0.06f)
                    lineTo(cx + w * 0.24f, cy + h * 0.32f)
                    lineTo(cx - w * 0.24f, cy + h * 0.32f)
                    close()
                }
                drawPath(body, color = Color.White.copy(alpha = 0.92f))
            }
            GameId.ASTRA -> {
                // Radiant 6-point star
                val star = Path()
                val outer = w * 0.38f
                val inner = w * 0.17f
                for (i in 0 until 12) {
                    val angle = Math.toRadians((i * 30 - 90).toDouble())
                    val r = if (i % 2 == 0) outer else inner
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                drawPath(star, color = GoldBright)
            }
        }
    }
}

@Composable
fun ChaudharyBottomBar(
    currentTab: MainTab,
    unreadChatCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            color = Color(0xFF1E172D),
            tonalElevation = 10.dp,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.08f), shape = RoundedCornerShape(28.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val icon: ImageVector = when (tab) {
                        MainTab.HOME -> if (isSelected) Icons.Rounded.Home else Icons.Outlined.Home
                        MainTab.ROOMS -> if (isSelected) Icons.Rounded.MeetingRoom else Icons.Outlined.MeetingRoom
                        MainTab.CHAT -> if (isSelected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                        MainTab.DISCOVER -> if (isSelected) Icons.Rounded.Explore else Icons.Outlined.Explore
                        MainTab.PROFILE -> if (isSelected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isSelected) Brush.horizontalGradient(listOf(MagentaActive, Color(0xFFF472B6)))
                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .padding(horizontal = 15.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (tab == MainTab.CHAT && unreadChatCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-2).dp, y = (-4).dp)
                                        .clip(CircleShape)
                                        .background(CrimsonAlert)
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unreadChatCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
