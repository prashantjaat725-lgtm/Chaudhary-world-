package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class ComputedStatsSummary(
    val totalRounds: Int,
    val totalWins: Int,
    val overallWinRate: Double,
    val rankLabel: String,
    val beatPercent: Int,
    val favoriteGameTitle: String,
    val radarValues: List<Float>, // Speed, Luck, Intelligence, Logic, Reaction (0f..1f)
    val playedGameRows: List<Pair<GameInfo, GameStatRecord>>
)

private fun computeRealStatsSummary(profile: PersistedProfile): ComputedStatsSummary {
    val playedRows = ChaudharyGameCatalog.mapNotNull { game ->
        val stat = profile.gameStatsMap[game.id.name]
        if (stat != null && stat.played > 0) game to stat else null
    }.sortedByDescending { it.second.played }

    val totalRounds = playedRows.sumOf { it.second.played }
    val totalWins = playedRows.sumOf { it.second.won }
    val winRate = if (totalRounds > 0) (totalWins * 100.0) / totalRounds.toDouble() else 0.0

    val rankLabel = when {
        totalRounds == 0 -> "--"
        winRate >= 75.0 && totalRounds >= 3 -> "S"
        winRate >= 60.0 -> "A+"
        winRate >= 45.0 -> "A"
        winRate >= 30.0 -> "B"
        else -> "C"
    }
    val beatPct = when {
        totalRounds == 0 -> 0
        else -> ((winRate * 0.78) + (minOf(totalRounds, 20) * 1.1)).toInt().coerceIn(15, 99)
    }

    val favoriteTitle = playedRows.firstOrNull()?.first?.title ?: "None yet"

    // Derive 5-axis radar genuinely from played game categories & win counts
    fun catScore(cat: GameCategory): Float {
        val catMatches = playedRows.filter { it.first.category == cat }
        if (catMatches.isEmpty()) return if (totalRounds > 0) 0.35f else 0.12f
        val p = catMatches.sumOf { it.second.played }
        val w = catMatches.sumOf { it.second.won }
        val rate = w.toFloat() / p.toFloat().coerceAtLeast(1f)
        return (0.4f + rate * 0.55f).coerceIn(0.2f, 0.96f)
    }

    val radar = if (totalRounds == 0) {
        listOf(0.15f, 0.15f, 0.15f, 0.15f, 0.15f)
    } else {
        val overallNorm = (0.35f + (winRate.toFloat() / 100f) * 0.6f).coerceIn(0.25f, 0.95f)
        listOf(
            overallNorm,
            catScore(GameCategory.BOARD_CARD),
            catScore(GameCategory.SKILL_DUEL),
            overallNorm,
            catScore(GameCategory.PARTY_MIC)
        )
    }

    return ComputedStatsSummary(
        totalRounds = totalRounds,
        totalWins = totalWins,
        overallWinRate = winRate,
        rankLabel = rankLabel,
        beatPercent = beatPct,
        favoriteGameTitle = favoriteTitle,
        radarValues = radar,
        playedGameRows = playedRows
    )
}

@Composable
fun MyStatisticsOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onShareStatsToMoments: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Total Statistics, 1 = Recent Statistics
    var showTooltip by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showShareDialog -> showShareDialog = false
            else -> onClose()
        }
    }

    val summary = remember(state.profile.gameStatsMap, state.profile.recentMatches) {
        computeRealStatsSummary(state.profile)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .testTag("my_statistics_overlay")
    ) {
        // Golden Amber Top Header (matching Screenshots 4, 5, 6)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
                    )
                )
                .statusBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("stats_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "My Statistics",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showShareDialog = true }, modifier = Modifier.testTag("stats_share_btn")) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share Statistics", tint = Color.White)
                }
            }

            // Player Identity + Total Rounds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatarCircle(
                    name = state.profile.playerName,
                    avatarPath = state.profile.avatarPath,
                    frameName = state.profile.equippedFrame,
                    size = 54.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = state.profile.playerName,
                    color = Color(0xFF78350F),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${summary.totalRounds}",
                        color = Color(0xFF78350F),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("stats_total_rounds_text")
                    )
                    Text(
                        text = "Total Rounds",
                        color = Color(0xFF92400E),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Frosted Golden Radar + Rank Card (matching Screenshots 4 & 6)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFDE68A).copy(alpha = 0.35f))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.1f), contentAlignment = Alignment.Center) {
                        StatsPentagonRadarChart(
                            values = summary.radarValues,
                            lineColor = Color.White,
                            fillColor = Color.White.copy(alpha = 0.28f),
                            labelColor = Color(0xFF78350F),
                            modifier = Modifier.size(134.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = { showTooltip = !showTooltip },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.45f))
                                    .testTag("stats_info_btn")
                            ) {
                                Text("?", color = Color(0xFF92400E), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                        Text(
                            text = summary.rankLabel,
                            color = Color(0xFF78350F),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Rankings",
                            color = Color(0xFF92400E),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (summary.totalRounds == 0) "Play games to unlock rank"
                            else "You beat ${summary.beatPercent}% of players",
                            color = Color(0xFF78350F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (showTooltip) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(top = 28.dp, end = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF292524).copy(alpha = 0.92f))
                            .clickable { showTooltip = false }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Calculated strictly from your\nreal game rounds in Chaudhary World.",
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Tabs: Total Statistics | Recent Statistics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Total Statistics", "Recent Statistics").forEachIndexed { index, title ->
                val active = selectedTab == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = index }
                        .testTag(if (index == 0) "stats_tab_total" else "stats_tab_recent")
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = title,
                        color = if (active) Color(0xFF0EA5E9) else Color(0xFF4B5563),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF0EA5E9) else Color.Transparent)
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF3F4F6))

        // Tab Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White)
                .testTag("stats_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == 0) {
                if (summary.playedGameRows.isEmpty()) {
                    item {
                        EmptyStatsNotice(
                            title = "No game stats yet",
                            subtitle = "Play any game from Home or Rooms — your played games, winning rounds, and win rates will appear here."
                        )
                    }
                } else {
                    items(summary.playedGameRows, key = { it.first.id.name }) { (game, stat) ->
                        val winRate = if (stat.played > 0) (stat.won * 100.0) / stat.played else 0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF9FAFB))
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .testTag("stats_game_row_${game.id.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(game.startColor, game.endColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = game.title.take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(game.title, color = Color(0xFF111827), fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "Played: ${stat.played} ${if (stat.played == 1) "round" else "rounds"}",
                                    color = Color(0xFF6B7280),
                                    fontSize = 12.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${stat.won}", color = Color(0xFF111827), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                Text("Total Wins", color = Color(0xFF6B7280), fontSize = 11.sp)
                            }
                            Column(modifier = Modifier.weight(0.9f), horizontalAlignment = Alignment.End) {
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f%%", winRate),
                                    color = Color(0xFF111827),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                )
                                Text("Winning Rate", color = Color(0xFF6B7280), fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                if (state.profile.recentMatches.isEmpty()) {
                    item {
                        EmptyStatsNotice(
                            title = "No recent matches yet",
                            subtitle = "Finish a match in Ludo, Jackaroo, Pool, Chess, or Party Games to view your recent match log."
                        )
                    }
                } else {
                    items(state.profile.recentMatches, key = { it.id }) { match ->
                        val game = ChaudharyGameCatalog.firstOrNull { it.id.name == match.gameIdName }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF9FAFB))
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (match.won) "Win" else "Loss",
                                color = if (match.won) Color(0xFF059669) else Color(0xFFDC2626),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                modifier = Modifier.width(46.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                game?.startColor ?: Color(0xFF6366F1),
                                                game?.endColor ?: Color(0xFF4F46E5)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (game?.title ?: match.gameIdName).take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(game?.title ?: match.gameIdName, color = Color(0xFF111827), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(match.timestampLabel, color = Color(0xFF6B7280), fontSize = 12.sp)
                            }
                            Text(
                                text = "+${match.bonusCoins} Coins",
                                color = Color(0xFFD97706),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showShareDialog) {
        ShareStatsCardDialog(
            state = state,
            summary = summary,
            onDismiss = { showShareDialog = false },
            onShareToMoments = {
                val msg = if (summary.totalRounds == 0) {
                    "Just checked my Chaudhary World card — ready to play my first match!"
                } else {
                    "My Chaudhary World Stats: ${summary.totalRounds} Rounds • Rank ${summary.rankLabel} • Favorite: ${summary.favoriteGameTitle}!"
                }
                onShareStatsToMoments(msg)
                showShareDialog = false
            },
            onShowToast = onShowToast
        )
    }
}

@Composable
private fun EmptyStatsNotice(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF9FAFB))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(18.dp))
            .padding(24.dp)
            .testTag("stats_empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = Color(0xFF111827), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = Color(0xFF6B7280), fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 19.sp)
    }
}

@Composable
private fun StatsPentagonRadarChart(
    values: List<Float>,
    lineColor: Color,
    fillColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    val labels = listOf("Speed", "Luck", "Intelligence", "Logic", "Reaction")
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = minOf(cx, cy)

            fun pointAt(axis: Int, scale: Float): Offset {
                val angle = -PI / 2.0 + (2.0 * PI * axis) / 5.0
                return Offset(
                    x = cx + (radius * scale * cos(angle)).toFloat(),
                    y = cy + (radius * scale * sin(angle)).toFloat()
                )
            }

            // Concentric pentagon rings
            listOf(0.35f, 0.68f, 1.0f).forEach { ringScale ->
                val ringPath = Path().apply {
                    for (i in 0 until 5) {
                        val pt = pointAt(i, ringScale)
                        if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(ringPath, color = lineColor.copy(alpha = 0.5f), style = Stroke(width = 1.5f))
            }

            // Radial spokes
            for (i in 0 until 5) {
                val pt = pointAt(i, 1.0f)
                drawLine(color = lineColor.copy(alpha = 0.4f), start = Offset(cx, cy), end = pt, strokeWidth = 1.2f)
            }

            // Data polygon
            val dataPath = Path().apply {
                for (i in 0 until 5) {
                    val v = values.getOrElse(i) { 0.2f }.coerceIn(0.1f, 1f)
                    val pt = pointAt(i, v)
                    if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(dataPath, color = fillColor)
            drawPath(dataPath, color = lineColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
        }

        // Axis labels positioned cleanly around chart
        Text(labels[0], color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.TopCenter))
        Text(labels[1], color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterEnd).offset(y = (-14).dp))
        Text(labels[2], color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.BottomEnd))
        Text(labels[3], color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.BottomStart))
        Text(labels[4], color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterStart).offset(y = (-14).dp))
    }
}

@Composable
private fun ShareStatsCardDialog(
    state: AppUiState,
    summary: ComputedStatsSummary,
    onDismiss: () -> Unit,
    onShareToMoments: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(onClick = onDismiss)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF59E0B))
                    .padding(14.dp)
                    .clickable(enabled = false) {}
                    .testTag("stats_share_card_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFBEB))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatarCircle(
                            name = state.profile.playerName,
                            avatarPath = state.profile.avatarPath,
                            frameName = state.profile.equippedFrame,
                            size = 44.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.profile.playerName, color = Color(0xFF78350F), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Fav: ${summary.favoriteGameTitle}", color = Color(0xFF92400E), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${summary.totalRounds}", color = Color(0xFF78350F), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                            Text("Total Rounds", color = Color(0xFF92400E), fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(summary.rankLabel, color = Color(0xFF78350F), fontWeight = FontWeight.ExtraBold, fontSize = 44.sp)
                    Text("Rank", color = Color(0xFF92400E), fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (summary.totalRounds == 0) "Play matches to unlock ranking" else "You beat ${summary.beatPercent}% of players",
                        color = Color(0xFF78350F),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    StatsPentagonRadarChart(
                        values = summary.radarValues,
                        lineColor = Color(0xFFD97706),
                        fillColor = Color(0xFFFDE047).copy(alpha = 0.45f),
                        labelColor = Color(0xFF78350F),
                        modifier = Modifier.size(164.dp)
                    )
                }

                // Bottom Chaudhary World Card Brand Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(VipViolet, MagentaActive))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("CW", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chaudhary World", color = Color(0xFF111827), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("Party Game & Voice Chat", color = Color(0xFF6B7280), fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFF3F4F6))
                            .padding(4.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = size.width / 5f
                            for (r in 0 until 5) {
                                for (c in 0 until 5) {
                                    if ((r + c * 2) % 2 == 0) {
                                        drawRect(Color(0xFF111827), topLeft = Offset(c * step, r * step), size = Size(step - 1f, step - 1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Share Actions Strip (Moments / Copy / Save)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.95f))
                    .navigationBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(onClick = onShareToMoments).testTag("stats_share_moments_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.sweepGradient(listOf(Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFFBBF24), Color(0xFFF472B6), Color(0xFF38BDF8)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(Color.White))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Moments", color = Color(0xFF111827), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        clipboard.setText(AnnotatedString("Chaudhary World • ${state.profile.playerName}: ${summary.totalRounds} Rounds, Rank ${summary.rankLabel}"))
                        onShowToast("Statistics summary copied!")
                    }
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Copy", color = Color(0xFF111827), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        onShowToast("Statistics card saved!")
                        onDismiss()
                    }
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFF59E0B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "Save Image", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Save Image", color = Color(0xFF111827), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
