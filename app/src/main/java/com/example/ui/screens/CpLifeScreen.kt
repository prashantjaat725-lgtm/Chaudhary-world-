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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.*

@Composable
fun CpLifeOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onToggleFriend: (String) -> Unit,
    onBoostGuardWithGift: (String, CpGiftOption) -> Unit,
    onProposeCpWithRingAndGift: (String, String, CpGiftOption) -> Unit,
    onDissolveCp: () -> Unit,
    onOpenShopTab: (ShopTab) -> Unit,
    onEnterCoupleRoom: () -> Unit
) {
    BackHandler { onClose() }

    var protectTarget by remember { mutableStateOf<OnlinePlayer?>(null) }
    var proposeTarget by remember { mutableStateOf<OnlinePlayer?>(null) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showQuestDialog by remember { mutableStateOf(false) }

    val cpPartner = state.onlinePlayers.firstOrNull { it.id == state.profile.cpPartnerId }
    val cpRing = ChaudharyRingsCatalog.firstOrNull { it.id == state.profile.cpRingId }
    val sortedPlayers = state.onlinePlayers.sortedByDescending {
        (if (it.isFriend) 100_000 else 0) + it.guardPoints
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .navigationBarsPadding()
    ) {
        // Starlit Romantic CP Hero Banner (matching Screenshots 2 & 3)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1D2246), Color(0xFF2D1E52), BgDeep)
                    )
                )
                .statusBarsPadding()
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stars = listOf(
                    Offset(size.width * 0.14f, size.height * 0.22f) to 3f,
                    Offset(size.width * 0.82f, size.height * 0.18f) to 4f,
                    Offset(size.width * 0.65f, size.height * 0.34f) to 2.5f,
                    Offset(size.width * 0.28f, size.height * 0.68f) to 2.5f,
                    Offset(size.width * 0.90f, size.height * 0.56f) to 3f
                )
                stars.forEach { (pt, r) ->
                    drawCircle(color = GoldBright.copy(alpha = 0.55f), radius = r, center = pt)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose, modifier = Modifier.testTag("cp_life_back_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("CP Life", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    }
                    IconButton(onClick = { showRulesDialog = true }) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "CP Rules", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Twin Avatars + Heartbeat Pulse
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(108.dp)) {
                        ProfileAvatarCircle(
                            name = state.profile.playerName,
                            avatarPath = state.profile.avatarPath,
                            frameName = state.profile.equippedFrame,
                            size = 70.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.profile.playerName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Heartbeat pulse line
                    Canvas(modifier = Modifier.width(72.dp).height(34.dp)) {
                        val w = size.width
                        val h = size.height
                        val mid = h / 2f
                        val path = Path().apply {
                            moveTo(0f, mid)
                            lineTo(w * 0.25f, mid)
                            lineTo(w * 0.36f, h * 0.15f)
                            lineTo(w * 0.50f, h * 0.85f)
                            lineTo(w * 0.64f, h * 0.22f)
                            lineTo(w * 0.74f, mid)
                            lineTo(w, mid)
                        }
                        drawPath(
                            path = path,
                            color = if (cpPartner != null) Color(0xFFF472B6) else GoldBright,
                            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(108.dp)) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(
                                    if (cpPartner != null) cpPartner.avatarColor else Color(0xFF475569).copy(alpha = 0.75f)
                                )
                                .border(2.dp, if (cpPartner != null) Color(0xFFF472B6) else Color.White.copy(alpha = 0.75f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cpPartner?.name?.take(1)?.uppercase() ?: "?",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = cpPartner?.name ?: "CP Partner",
                            color = if (cpPartner != null) Color(0xFFFBCFE8) else Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (cpPartner != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF831843))
                                .border(1.dp, Color(0xFFF472B6), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Paired with ${cpPartner.name} • ${cpRing?.name ?: "CP Ring"}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = onDissolveCp, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                            Text("End CP", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Rule Pill (5,000 Guard Points + Friend + Ring + Gift)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "The person must be your friend & have 5,000 Guard Pts, then propose with a Ring + Gift!",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(12.dp))

                // 4 Quick Tiles (Find CP, Gifts, Couple Room, Couple Quest)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CpQuickTile("Find CP", Icons.Rounded.Search, Color(0xFFA78BFA), Modifier.weight(1f)) {
                        val ready = sortedPlayers.firstOrNull { it.isFriend && it.guardPoints >= 5000 && it.id != state.profile.cpPartnerId }
                        if (ready != null) proposeTarget = ready else showRulesDialog = true
                    }
                    CpQuickTile("Gifts", Icons.Rounded.CardGiftcard, Color(0xFFF472B6), Modifier.weight(1f)) {
                        protectTarget = sortedPlayers.firstOrNull()
                    }
                    CpQuickTile("Couple Room", Icons.Rounded.Favorite, Color(0xFFFB7185), Modifier.weight(1f)) {
                        onClose()
                        onEnterCoupleRoom()
                    }
                    CpQuickTile("Couple Quest", Icons.AutoMirrored.Rounded.Assignment, Color(0xFF38BDF8), Modifier.weight(1f)) {
                        showQuestDialog = true
                    }
                }
            }
        }

        // Bottom List: People & Friends with Guard Points
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("cp_players_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("People you may like", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("Gain Guard Pts through \"Protect\" & Gifts (5,000 needed for CP)", color = TextSecondary, fontSize = 11.sp)
                    }
                    TextButton(onClick = { onOpenShopTab(ShopTab.RINGS) }, modifier = Modifier.testTag("cp_buy_rings_shortcut")) {
                        Text("Rings Shop", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            items(sortedPlayers, key = { it.id }) { player ->
                val canPropose = player.isFriend && player.guardPoints >= 5000
                val isCurrentCp = state.profile.cpPartnerId == player.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BgCard)
                        .border(
                            1.dp,
                            if (canPropose) Color(0xFFF472B6).copy(alpha = 0.55f) else BgBorderSubtle,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(player.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(player.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(player.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (player.isFriend) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmeraldLive.copy(alpha = 0.18f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text("Friend", color = EmeraldLive, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Guard: ${player.guardPoints} / 5000",
                            color = if (player.guardPoints >= 5000) Color(0xFFF472B6) else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    when {
                        isCurrentCp -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF831843))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("My CP ♥", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        !player.isFriend -> {
                            Button(
                                onClick = { onToggleFriend(player.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("cp_add_friend_${player.id}")
                            ) {
                                Text("Add Friend", color = BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                        canPropose -> {
                            Button(
                                onClick = { proposeTarget = player },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("cp_propose_btn_${player.id}")
                            ) {
                                Text("Propose", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { protectTarget = player },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFB7185)),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("cp_protect_btn_${player.id}")
                            ) {
                                Text("Protect", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Protect / Guard Points Gift Booster Dialog
    protectTarget?.let { target ->
        val latest = state.onlinePlayers.firstOrNull { it.id == target.id } ?: target
        Dialog(onDismissRequest = { protectTarget = null }) {
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().border(1.2.dp, GoldPrimary, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Protect ${latest.name}", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Current Guard Points: ${latest.guardPoints} / 5,000", color = Color(0xFFF472B6), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    ChaudharyCpGifts.forEach { gift ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgCardElevated)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(gift.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("+${gift.guardGain} Guard Pts", color = EmeraldLive, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    onBoostGuardWithGift(latest.id, gift)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("cp_boost_${gift.id}")
                            ) {
                                Text("${gift.coinCost} Coins", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { protectTarget = null }) { Text("Close", color = TextSecondary) }
                        if (latest.isFriend && latest.guardPoints >= 5000) {
                            Button(
                                onClick = {
                                    protectTarget = null
                                    proposeTarget = latest
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                            ) { Text("Propose Now") }
                        }
                    }
                }
            }
        }
    }

    // CP Ring + Gift Proposal Dialog (requires Owned Ring + Accompanying Gift)
    proposeTarget?.let { target ->
        val ownedRingsList = ChaudharyRingsCatalog.filter { it.id in state.profile.ownedRings }
        var selectedRingId by remember(ownedRingsList) { mutableStateOf(ownedRingsList.firstOrNull()?.id ?: "") }
        var selectedGift by remember { mutableStateOf(ChaudharyCpGifts.first()) }

        Dialog(onDismissRequest = { proposeTarget = null }) {
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFF472B6), RoundedCornerShape(26.dp))
                    .testTag("cp_propose_dialog")
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Propose CP to ${target.name}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(
                        text = "Guard Points: ${target.guardPoints} ✓ (5,000+ met!)\nSend a Ring along with a Proposal Gift:",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    if (ownedRingsList.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(BgCardElevated)
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("You don't own any Rings yet!", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    proposeTarget = null
                                    onOpenShopTab(ShopTab.RINGS)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Buy Ring in Shop", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text("1. Choose Ring to Send", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        ownedRingsList.take(3).forEach { ring ->
                            val isSel = selectedRingId == ring.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSel) Color(0xFF4C1D95) else BgCardElevated)
                                    .border(
                                        1.dp,
                                        if (isSel) Color(0xFFF472B6) else Color.Transparent,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { selectedRingId = ring.id }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ring.cardBgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RingJewelArtwork(ring = ring, size = 30.dp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ring.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(ring.rarity, color = TextSecondary, fontSize = 11.sp)
                                }
                                RadioButton(selected = isSel, onClick = { selectedRingId = ring.id })
                            }
                        }

                        Text("2. Choose Proposal Gift", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            ChaudharyCpGifts.forEach { gift ->
                                FilterChip(
                                    selected = selectedGift.id == gift.id,
                                    onClick = { selectedGift = gift },
                                    label = { Text("${gift.name} (${gift.coinCost})", fontSize = 10.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoyalCoinIcon(size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Your Coins: ${formatCoinsIndian(state.profile.coins)}", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { proposeTarget = null }, modifier = Modifier.weight(1f)) {
                                Text("Cancel", color = TextSecondary)
                            }
                            Button(
                                onClick = {
                                    onProposeCpWithRingAndGift(target.id, selectedRingId, selectedGift)
                                    proposeTarget = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                                modifier = Modifier.weight(1.3f).testTag("cp_send_proposal_confirm_btn")
                            ) {
                                Text("Send Ring & Gift", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = BgCard,
            title = { Text("How CP Life Works", color = GoldBright, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "1. Add your partner as a Friend.\n2. Reach 5,000 Guard Points by tapping Protect & sending gifts.\n3. Own a Ring from Shop -> Rings.\n4. Tap Propose and send your Ring together with a Gift to unlock CP status & Couple Room!",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(onClick = { showRulesDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Got it") }
            }
        )
    }

    if (showQuestDialog) {
        AlertDialog(
            onDismissRequest = { showQuestDialog = false },
            containerColor = BgCard,
            title = { Text("Couple Quests", color = Color(0xFFF472B6), fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "• Reach 5,000 Guard Points with a friend\n• Propose CP with a Ring & Gift\n• Play Ludo or Jackaroo together in Couple Room",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(onClick = { showQuestDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Close") }
            }
        )
    }
}

@Composable
private fun CpQuickTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
