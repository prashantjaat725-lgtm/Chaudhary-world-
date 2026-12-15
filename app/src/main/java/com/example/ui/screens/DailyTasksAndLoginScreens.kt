package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun DailyTasksOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onOpenDailyLogin: () -> Unit,
    onClaimChest: (String, Int, Long) -> Unit,
    onOpenGame: (GameId) -> Unit,
    onOpenWorldRoam: () -> Unit,
    onGoToDiscover: () -> Unit,
    onGoToRooms: () -> Unit,
    onCopyInviteCode: () -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header (matching Screenshots 3 & 4)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Daily Tasks",
                color = TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCardElevated)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenDailyLogin)
                        .testTag("tasks_daily_login_btn")
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Daily login", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BgCardElevated)
                        .clickable(onClick = onClose)
                        .testTag("close_daily_tasks_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Progress & 3 Milestone Chests (2, 5, 8)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Today's tasks ${state.completedTaskCount}/9",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Resets at 00:00",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(14.dp))

                    // Progress track behind chests
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val progressFrac = (state.completedTaskCount / 9f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp, start = 20.dp, end = 20.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(BgCardElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFrac)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Brush.horizontalGradient(listOf(VipViolet, MagentaActive)))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            MilestoneChestItem(
                                countLabel = "2",
                                rewardLabel = "500",
                                unlocked = state.completedTaskCount >= 2,
                                claimed = "2" in state.profile.claimedChests,
                                chestColor = Color(0xFF4ADE80),
                                onClick = { onClaimChest("2", 2, 500L) }
                            )
                            MilestoneChestItem(
                                countLabel = "5",
                                rewardLabel = "10K",
                                unlocked = state.completedTaskCount >= 5,
                                claimed = "5" in state.profile.claimedChests,
                                chestColor = Color(0xFF93C5FD),
                                onClick = { onClaimChest("5", 5, 10_000L) }
                            )
                            MilestoneChestItem(
                                countLabel = "8",
                                rewardLabel = "Gift",
                                unlocked = state.completedTaskCount >= 8,
                                claimed = "8" in state.profile.claimedChests,
                                chestColor = Color(0xFFD97706),
                                onClick = { onClaimChest("8", 8, 25_000L) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = BgBorderSubtle.copy(alpha = 0.5f))
                }
            }

            // 9 Tasks List
            items(state.tasks, key = { it.id }) { task ->
                DailyTaskRowItem(
                    task = task,
                    onAction = {
                        when (task.id) {
                            "play_ludo" -> onOpenGame(GameId.LUDO)
                            "walk_world", "catch_companion" -> onOpenWorldRoam()
                            "post_moment" -> {
                                onClose()
                                onGoToDiscover()
                            }
                            "spend_vr", "send_gift" -> {
                                onClose()
                                onGoToRooms()
                            }
                            "daily_login" -> onOpenDailyLogin()
                            else -> onClose()
                        }
                    }
                )
                HorizontalDivider(
                    color = BgBorderSubtle.copy(alpha = 0.35f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Invite a friend bottom card (matching Screenshot 4)
            item {
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Invite a friend",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "You both get a 15,000 coin red packet when they sign up with your code.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgDeep)
                            .border(1.dp, BgBorderSubtle, RoundedCornerShape(14.dp))
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "59N3QW",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = 2.sp
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BgCardElevated)
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Chaudhary World Invite", "Join Chaudhary World with code 59N3QW!"))
                                    onCopyInviteCode()
                                }
                                .testTag("copy_invite_link_btn")
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy link", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneChestItem(
    countLabel: String,
    rewardLabel: String,
    unlocked: Boolean,
    claimed: Boolean,
    chestColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (unlocked) chestColor.copy(alpha = 0.22f) else BgCard)
                .border(
                    1.5.dp,
                    if (claimed) EmeraldLive else if (unlocked) GoldBright else BgBorderSubtle,
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.Inventory2,
                contentDescription = "Chest $countLabel",
                tint = if (claimed) EmeraldLive else if (unlocked) chestColor else TextMuted,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(countLabel, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Text(if (claimed) "Claimed" else rewardLabel, color = if (claimed) EmeraldLive else TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun DailyTaskRowItem(
    task: DailyTask,
    onAction: () -> Unit
) {
    val alpha = if (task.isCompleted) 0.62f else 1f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAction)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                color = TextPrimary.copy(alpha = alpha),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = task.description,
                color = TextSecondary.copy(alpha = alpha),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoyalCoinIcon(size = 16.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "x${formatCoinsIndian(task.rewardCoins.toLong())}",
                    color = GoldBright.copy(alpha = alpha),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (task.isCompleted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Check, contentDescription = "Done", tint = EmeraldLive, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Done", color = EmeraldLive, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCard)
                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${task.progress}/${task.target}${task.unitSuffix}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun DailyLoginDialog(
    state: AppUiState,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeDay = state.displayLoginDay
    val todayReward = DailyLoginSchedule.first { it.day == activeDay }
    val alreadyClaimed = !state.canClaimTodayLogin

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF331C57), Color(0xFF19112A), Color(0xFF140E21))
                    )
                )
                .border(1.2.dp, VipViolet.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "DAILY LOGIN",
                            color = Color(0xFFD6BCFA),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (alreadyClaimed) "Day $activeDay claimed" else "Day $activeDay reward",
                            color = TextPrimary,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "New day at 12:00 AM • Chaudhary World",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable(onClick = onDismiss)
                            .testTag("close_daily_login_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 7-day stepper (matching Screenshot 5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (d in 1..7) {
                        val isCurrent = d == activeDay
                        val isPast = d < activeDay || (isCurrent && alreadyClaimed)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> Color.White
                                            isPast -> EmeraldLive
                                            d == 7 -> GoldPrimary.copy(alpha = 0.25f)
                                            else -> BgCardElevated
                                        }
                                    )
                                    .border(
                                        1.5.dp,
                                        if (isCurrent) VipViolet else if (d == 7) GoldPrimary else BgBorderSubtle,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isPast -> Icon(Icons.Rounded.Check, contentDescription = null, tint = BgDeep, modifier = Modifier.size(16.dp))
                                    d == 7 -> Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                    else -> Text("$d", color = if (isCurrent) BgDeep else TextSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isCurrent) "Today" else "Day $d",
                                color = if (isCurrent) TextPrimary else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Big Main Reward Card (matching Screenshot 5)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF281948))
                        .border(1.dp, VipViolet.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalCoinIcon(size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = todayReward.coinsLabel,
                                color = GoldBright,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "COINS",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LoginBonusItemCard(
                            title = todayReward.bonusTitle,
                            subtitle = todayReward.bonusType,
                            isFrame = true,
                            modifier = Modifier.weight(1f)
                        )
                        LoginBonusItemCard(
                            title = todayReward.secondaryTitle ?: "Hoverboard",
                            subtitle = todayReward.secondaryType ?: "Entrance",
                            isFrame = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Coming Up Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("COMING UP", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    Text("miss a day, lose that day", color = TextMuted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyLoginSchedule.filter { it.day > activeDay }.forEach { upcoming ->
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgCard)
                                .border(1.dp, BgBorderSubtle, RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("DAY ${upcoming.day}", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BgCardElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = upcoming.bonusTitle.take(4),
                                    color = GoldBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RoyalCoinIcon(size = 13.dp)
                                Spacer(Modifier.width(4.dp))
                                Text(upcoming.coinsLabel, color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Claim / Done Button
                Button(
                    onClick = {
                        if (!alreadyClaimed) onClaim() else onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (alreadyClaimed) Color(0xFFF3F0FA) else GoldPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("daily_login_action_btn")
                ) {
                    Text(
                        text = if (alreadyClaimed) "Done" else "Claim ${todayReward.coinsLabel} Coins",
                        color = BgDeep,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Come back tomorrow for day ${(activeDay % 7) + 1}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun LoginBonusItemCard(
    title: String,
    subtitle: String,
    isFrame: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1B1232))
            .border(1.dp, BgBorderSubtle, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(8.dp))
                .background(BgCardElevated)
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text("1 day", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(modifier = Modifier.size(64.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                if (isFrame) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(CyanGlow, MagentaActive, GoldBright, CyanGlow)),
                        radius = size.minDimension * 0.42f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 9f)
                    )
                    drawCircle(
                        color = Color(0xFF3E3563),
                        radius = size.minDimension * 0.34f,
                        center = Offset(cx, cy)
                    )
                } else {
                    // Hoverboard + neon trail
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(CyanGlow, MagentaActive, Color.Transparent)),
                        start = Offset(cx - 10f, cy + 16f),
                        end = Offset(size.width, cy + 16f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(CyanGlow, VipViolet)),
                        topLeft = Offset(cx - 42f, cy + 6f),
                        size = Size(54f, 12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(color = GoldBright, radius = 14f, center = Offset(cx - 15f, cy - 12f))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun WorldRoamOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onLogWalk: (Int) -> Unit,
    onCatchCompanion: (String) -> Unit
) {
    BackHandler { onClose() }
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var playerY by remember { mutableFloatStateOf(0.55f) }
    var creatureX by remember { mutableFloatStateOf(0.25f) }
    var creatureY by remember { mutableFloatStateOf(0.32f) }
    var creatureName by remember { mutableStateOf("Golden Peacock") }
    val animX by animateFloatAsState(playerX, tween(320), label = "px")
    val animY by animateFloatAsState(playerY, tween(320), label = "py")

    val companions = remember { listOf("Golden Peacock", "Royal Tiger Cub", "Starlight Falcon", "Emerald Deer") }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2200)
            creatureX = (0.15f + Math.random().toFloat() * 0.7f)
            creatureY = (0.2f + Math.random().toFloat() * 0.6f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Walk the Chaudhary World", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("Explore checkpoints (${state.profile.walkWorldMinutes}/30 min) & catch companions", color = TextSecondary, fontSize = 12.sp)
            }
        }

        // Interactive Plaza Map
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF2B1C4C), Color(0xFF140D26))
                    )
                )
                .border(1.5.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Plaza paths
                drawCircle(color = GoldPrimary.copy(alpha = 0.14f), radius = w * 0.35f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 4f))
                drawCircle(color = VipViolet.copy(alpha = 0.25f), radius = w * 0.14f, center = Offset(w / 2f, h / 2f))

                // Roaming Companion
                val cx = creatureX * w
                val cy = creatureY * h
                drawCircle(color = EmeraldLive.copy(alpha = 0.25f), radius = 36f, center = Offset(cx, cy))
                drawCircle(color = GoldBright, radius = 22f, center = Offset(cx, cy))

                // Player Avatar
                val px = animX * w
                val py = animY * h
                drawCircle(color = MagentaActive.copy(alpha = 0.3f), radius = 38f, center = Offset(px, py))
                drawCircle(color = MagentaActive, radius = 22f, center = Offset(px, py))
                drawCircle(color = Color.White, radius = 22f, center = Offset(px, py), style = Stroke(width = 4f))
            }

            // Action chips over plaza
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            playerX = (0.2f + Math.random().toFloat() * 0.6f)
                            playerY = (0.25f + Math.random().toFloat() * 0.55f)
                            onLogWalk(10)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VipViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Roam (+10m)", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            playerX = creatureX
                            playerY = creatureY
                            onCatchCompanion(creatureName)
                            creatureName = companions.random()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = BgDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Catch $creatureName", color = BgDeep, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
