package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.horizontalScroll
import com.example.data.*
import com.example.ui.components.AvatarWithFrame
import com.example.ui.components.GiftRecipientCandidate
import com.example.ui.components.GiftTraySheetModal
import com.example.ui.theme.*

@Composable
fun RoomsScreen(
    state: AppUiState,
    onOpenRoom: (VoiceRoom) -> Unit,
    onEnterPersonalRoom: () -> Unit,
    onSelectRoomCategory: (RoomCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCreateRoom: (String, GameId) -> Unit
) {
    var roomViewTab by remember { mutableIntStateOf(1) } // 0=Related, 1=All, 2=Popular
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdvancedDialog by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }

    val baseRooms = when (state.selectedRoomCategory) {
        RoomCategory.RECENTS -> state.recentRoomIds.mapNotNull { id -> state.rooms.firstOrNull { it.id == id } }
        RoomCategory.ONLINE -> state.rooms
        RoomCategory.JOINED -> state.rooms.filter { it.isJoined }
        RoomCategory.GAMES -> state.rooms.filter { it.category == RoomCategory.GAMES || it.tag in listOf("Party", "Arena", "Club") }
        RoomCategory.EVENTS -> state.rooms.filter { it.category == RoomCategory.EVENTS || it.isHot }
    }
    val filteredRooms = if (state.roomSearchQuery.isBlank()) {
        baseRooms
    } else {
        baseRooms.filter {
            it.title.contains(state.roomSearchQuery, ignoreCase = true) ||
                it.hostName.contains(state.roomSearchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
    ) {
        // Top Header: Related | All | Popular + Search Icon Circle + "+" Button (matching Screenshots 1 & 2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Related", "All", "Popular").forEachIndexed { idx, label ->
                    val selected = roomViewTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { roomViewTab = idx }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) TextPrimary else TextMuted,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = if (selected) 20.sp else 16.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color(0xFF0EA5E9) else Color.Transparent)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BgCardElevated)
                        .border(1.dp, BgBorderSubtle, CircleShape)
                        .clickable {
                            showSearchBar = !showSearchBar
                            if (!showSearchBar) onSearchQueryChange("")
                        }
                        .testTag("rooms_search_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search Rooms",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00C7FF))
                        .clickable { showCreateDialog = true }
                        .testTag("create_room_plus_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Create Room",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        if (showSearchBar) {
            OutlinedTextField(
                value = state.roomSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search Chaudhary World rooms...", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // "Create Voice Room" Banner Card (matching Screenshot 2)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF7DD3FC))
                    )
                )
                .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(20.dp))
                .clickable { showCreateDialog = true }
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Create Voice Room",
                        color = Color(0xFF0369A1),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Have a party with friends",
                        color = Color(0xFF0284C7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF0369A1),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Category Tabs: Recents | Online | Joined | Games | Events
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RoomCategory.entries.forEach { category ->
                val selected = state.selectedRoomCategory == category
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectRoomCategory(category) }
                        .testTag("room_tab_${category.name.lowercase()}")
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category.label,
                        color = if (selected) TextPrimary else TextSecondary,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) Color(0xFFD8B4FE) else Color.Transparent)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        if (filteredRooms.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No rooms in ${state.selectedRoomCategory.label} yet. Tap + to start one!",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredRooms, key = { it.id }) { room ->
                    RoomDirectoryRow(room = room, onClick = { onOpenRoom(room) })
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateVoiceRoomDialog(
            onDismiss = { showCreateDialog = false },
            onCreateRoom = { title, game ->
                onCreateRoom(title, game)
                showCreateDialog = false
            },
            onOpenAdvancedRoom = {
                showCreateDialog = false
                showAdvancedDialog = true
            }
        )
    }

    if (showAdvancedDialog) {
        AdvancedVoiceRoomDialog(
            onDismiss = { showAdvancedDialog = false },
            onSubscribeAdvanced = {
                onCreateRoom("Advanced Voice Room VIP", GameId.LUDO)
            }
        )
    }
}

@Composable
fun CreateVoiceRoomDialog(
    onDismiss: () -> Unit,
    onCreateRoom: (String, GameId) -> Unit,
    onOpenAdvancedRoom: () -> Unit
) {
    var roomTitle by remember { mutableStateOf("") }
    var passwordEnabled by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf("Normal") }
    var selectedTag by remember { mutableStateOf("Friends") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF1E293B))
                    }
                    Text("Create Voice Room", color = Color(0xFF1E293B), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Spacer(Modifier.width(36.dp))
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = roomTitle,
                    onValueChange = { roomTitle = it },
                    placeholder = { Text("Enter room title", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0EA5E9),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Password", color = Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Switch(checked = passwordEnabled, onCheckedChange = { passwordEnabled = it })
                }

                Spacer(Modifier.height(14.dp))

                Text("Room mode", color = Color(0xFF64748B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Normal", "Auction", "Video", "Games").forEach { mode ->
                        val sel = selectedMode == mode
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) Color(0xFFE0F2FE) else Color(0xFFF8FAFC))
                                .border(1.2.dp, if (sel) Color(0xFF0EA5E9) else Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                .clickable { selectedMode = mode }
                                .padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    "Normal" -> Icons.Rounded.Home
                                    "Auction" -> Icons.Rounded.Gavel
                                    "Video" -> Icons.Rounded.Videocam
                                    else -> Icons.Rounded.SportsEsports
                                },
                                contentDescription = null,
                                tint = if (sel) Color(0xFF0284C7) else Color(0xFF64748B),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(mode, color = if (sel) Color(0xFF0369A1) else Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text("Select Room Tag", color = Color(0xFF64748B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Friends", "Music", "Game", "Chats").forEach { tag ->
                        val sel = selectedTag == tag
                        FilterChip(
                            selected = sel,
                            onClick = { selectedTag = tag },
                            label = { Text(tag) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                TextButton(
                    onClick = onOpenAdvancedRoom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Advanced Voice Room >", color = Color(0xFFD97706), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        onCreateRoom(roomTitle.ifBlank { "Chaudhary Normal Room" }, GameId.LUDO)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C7FF)),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Confirm", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun AdvancedVoiceRoomDialog(
    onDismiss: () -> Unit,
    onSubscribeAdvanced: () -> Unit
) {
    var selectedFeatureIndex by remember { mutableIntStateOf(0) }
    val features = listOf(
        "Room Level" to "Stay in the advanced Voice Room or send gifts to gain experience and improve room level.",
        "Follow & Rally" to "Advanced Voice Room can be followed and owner can rally followers.",
        "Rec Card" to "Use Recommendation Card 2 times daily to become more popular easily.",
        "Admin" to "Advanced Voice Room can have up to 3 admins to manage moderators.",
        "Room Guard" to "Every 5 Gold worth of gifts in room grants 1 Guardian Pt.",
        "Mic Order" to "Advanced Voice Room supports opening Order function to manage speakers.",
        "Fixed ID" to "Advanced Voice Room has a fixed ID of 6 digits.",
        "High Quality" to "Provides higher audio quality and streaming fidelity.",
        "Time Limit" to "Rooms remain active indefinitely with elite retention privileges.",
        "Room BG" to "Access to exquisite voice room backgrounds and customized artwork."
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                    }
                    Text("Subscribe Advanced Voice Room", color = Color(0xFF1E293B), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(Modifier.width(36.dp))
                }

                Spacer(Modifier.height(10.dp))
                Text("Advanced Voice Room has more features that can help the owner run it better:", color = Color(0xFF64748B), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    features.forEachIndexed { idx, pair ->
                        val sel = selectedFeatureIndex == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) Color(0xFFE0F2FE) else Color(0xFFF8FAFC))
                                .border(1.dp, if (sel) Color(0xFF0EA5E9) else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .clickable { selectedFeatureIndex = idx }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pair.first, color = if (sel) Color(0xFF0369A1) else Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(features[selectedFeatureIndex].first, color = Color(0xFF1E293B), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(features[selectedFeatureIndex].second, color = Color(0xFF64748B), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        onSubscribeAdvanced()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C7FF)),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("1999 Gold", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Charm must reach 10 to subscribe",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RoomDirectoryRow(
    room: VoiceRoom,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(room.accentColor.copy(alpha = 0.9f), BgCardElevated)
                    )
                )
                .border(1.dp, room.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = room.hostName.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (room.badgeLabel != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (room.badgeLabel == "PK" || room.badgeLabel == "HOT") Color(0xFF471F2C)
                                else VipViolet.copy(alpha = 0.28f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = room.badgeLabel,
                            color = if (room.badgeLabel == "PK" || room.badgeLabel == "HOT") Color(0xFFF87171) else Color(0xFFD6BCFA),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(EmeraldLive)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${room.listeners} online",
                    color = EmeraldLive,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun VoiceRoomOverlay(
    room: VoiceRoom,
    state: AppUiState,
    onClose: () -> Unit,
    onToggleMic: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (String, Int) -> Unit,
    onSendRichGift: (GiftCatalogItem, Int, String) -> Unit,
    onThrowRedPacket: (String) -> Unit,
    onProposeRing: (String, String) -> Unit,
    onOpenShopTab: (ShopTab) -> Unit,
    onDismissRoomBanner: () -> Unit,
    onLaunchGame: (GameId) -> Unit
) {
    BackHandler { onClose() }
    var chatInput by remember { mutableStateOf("") }
    var showGiftTray by remember { mutableStateOf(false) }
    val featuredGame = ChaudharyGameCatalog.first { it.id == room.featuredGame }
    val ownedPacket = ChaudharyRedPacketPacks.firstOrNull { (state.profile.ownedRedPackets[it.id] ?: 0) > 0 }
    val ownedRing = ChaudharyRingsCatalog.firstOrNull { it.id in state.profile.ownedRings }
    val roomRecipients = remember(room, state.onlinePlayers) {
        val list = mutableListOf(
            GiftRecipientCandidate("host_${room.id}", room.hostName, room.accentColor)
        )
        room.seats.filter { it != "Open" && !it.equals(room.hostName, ignoreCase = true) }
            .forEachIndexed { idx, seatName ->
                list += GiftRecipientCandidate("seat_$idx", seatName, VipViolet)
            }
        state.onlinePlayers.take(4).forEach { p ->
            if (list.none { it.name.equals(p.name, ignoreCase = true) }) {
                list += GiftRecipientCandidate("p_${p.id}", p.name, p.avatarColor)
            }
        }
        list
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF21123A), BgDeep)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave Room", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(room.title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Host: ${room.hostName} • ${room.listeners} listening", color = TextSecondary, fontSize = 12.sp)
            }
            Button(
                onClick = { onLaunchGame(room.featuredGame) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Play ${featuredGame.title}", color = BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }

        state.activeRoomRedPacketBanner?.let { banner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFD97706))))
                    .clickable(onClick = onDismissRoomBanner)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Celebration, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(banner, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        // 6 Voice Seats Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(BgCard.copy(alpha = 0.85f))
                .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Text("Voice Seats", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            val seatRows = room.seats.chunked(3)
            seatRows.forEachIndexed { rIdx, rowSeats ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    rowSeats.forEachIndexed { cIdx, occupant ->
                        val seatNum = rIdx * 3 + cIdx + 1
                        val isMe = state.isMicOn && seatNum == 6
                        val label = if (isMe) state.profile.playerName.substringBefore(" ") else occupant
                        val occupied = label != "Open"
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(86.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(if (occupied) VipViolet.copy(alpha = 0.45f) else BgCardElevated)
                                    .border(
                                        2.dp,
                                        if (isMe) EmeraldLive else if (occupied) GoldPrimary else BgBorderSubtle,
                                        CircleShape
                                    )
                                    .clickable { if (seatNum == 6) onToggleMic() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (occupied) {
                                    Text(label.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                } else {
                                    Icon(Icons.Rounded.MicNone, contentDescription = "Take Seat", tint = TextMuted)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(label, color = if (occupied) TextPrimary else TextMuted, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
                if (rIdx == 0) Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        // Quick Gift Tray + Quick Rose + Red Packet + Ring Proposal Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color(0xFF4C1D95),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.15f)
                    .clickable { showGiftTray = true }
                    .testTag("room_open_gift_tray_btn")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Gifts • 3D", color = Color(0xFFF9A8D4), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    Text("5 Tabs & Combo", color = GoldBright, fontSize = 10.sp, maxLines = 1)
                }
            }
            Surface(
                color = BgCardElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.85f)
                    .clickable { onSendGift("Rose", 200) }
                    .testTag("room_quick_rose_btn")
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Rose", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("200 coins", color = TextSecondary, fontSize = 10.sp)
                }
            }
            Surface(
                color = Color(0xFF7F1D1D),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        if (ownedPacket != null) onThrowRedPacket(ownedPacket.id)
                        else onOpenShopTab(ShopTab.RED_PACKETS)
                    }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Red Packet", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(
                        text = if (ownedPacket != null) "Throw now" else "Get in Shop",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp
                    )
                }
            }
            Surface(
                color = Color(0xFF3B1A69),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        if (ownedRing != null) onProposeRing(ownedRing.id, room.hostName)
                        else onOpenShopTab(ShopTab.RINGS)
                    }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Propose", color = Color(0xFFF9A8D4), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(
                        text = ownedRing?.name?.take(10) ?: "Buy Ring",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Room Live Chat
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(state.roomMessages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (msg.isSystem) GoldPrimary.copy(alpha = 0.16f) else BgCard)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (msg.isSystem) msg.text else "${msg.sender}: ${msg.text}",
                        color = if (msg.isSystem) GoldBright else TextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Bottom Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMic,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (state.isMicOn) EmeraldLive else BgCardElevated)
            ) {
                Icon(
                    imageVector = if (state.isMicOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    contentDescription = "Toggle Mic",
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Say something...", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    onSendMessage(chatInput)
                    chatInput = ""
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MagentaActive)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }

    if (showGiftTray) {
        GiftTraySheetModal(
            state = state,
            recipients = roomRecipients,
            defaultRecipientName = room.hostName,
            onDismiss = { showGiftTray = false },
            onSendGift = { gift, combo, recipient ->
                showGiftTray = false
                onSendRichGift(gift, combo, recipient)
            },
            onOpenShopTab = { tab ->
                showGiftTray = false
                onOpenShopTab(tab)
            }
        )
    }
}

@Composable
fun DiscoverScreen(
    state: AppUiState,
    onPostMoment: (String, String, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddMomentComment: (String, String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit,
    onOpenCpLife: () -> Unit,
    onOpenFamilyHub: (String?) -> Unit,
    onEnterPersonalRoom: () -> Unit,
    onToggleFriend: (String) -> Unit
) {
    var discoverSubView by remember { mutableStateOf<String?>(null) }

    if (discoverSubView != null) {
        BackHandler { discoverSubView = null }
    }

    if (discoverSubView == "moments") {
        MomentsFeedContent(
            state = state,
            onBack = { discoverSubView = null },
            backButtonTestTag = "discover_sub_back_btn",
            onPostMoment = onPostMoment,
            onToggleLike = onToggleLike,
            onAddComment = onAddMomentComment,
            onDeleteMoment = onDeleteMoment,
            onPickImagePath = onPickImagePath,
            onShowToast = onShowToast
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
    ) {
        when (discoverSubView) {
            null -> {
                // Main Discover Hub (Header + Notice/Moments/Family pills + Moments banner + Church/Family/Nearby)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Discover",
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = { discoverSubView = "notice" }) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "Notices", tint = GoldBright)
                    }
                }

                // Top Pills matching Screenshot 1 (Notice | Moments | Family)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = BgCard,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                            .clickable { discoverSubView = "notice" }
                            .testTag("discover_pill_notice")
                    ) {
                        Text("Notice", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                    Surface(
                        color = BgCard,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                            .clickable { discoverSubView = "moments" }
                            .testTag("discover_pill_moments")
                    ) {
                        Text("Moments", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                    Surface(
                        color = Color(0xFF7C3AED),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .clickable { onOpenFamilyHub(null) }
                            .testTag("discover_pill_family")
                    ) {
                        Text("Family", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Top Moments Row Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                        .clickable { discoverSubView = "moments" }
                        .testTag("discover_moments_card")
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Colorful Swirl Ring Emblem
                    androidx.compose.foundation.Canvas(modifier = Modifier.size(34.dp)) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFF38BDF8),
                                    Color(0xFF34D399),
                                    Color(0xFFFBBF24),
                                    Color(0xFFF472B6),
                                    Color(0xFFA78BFA),
                                    Color(0xFF38BDF8)
                                )
                            ),
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Moments",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${state.moments.size} posts from Chaudhary World",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Moments",
                        tint = TextMuted
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 3 Square Shortcut Cards: Church | Family | Nearby
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscoverSquareCard(
                        label = "Church",
                        icon = Icons.Rounded.Favorite,
                        iconTint = Color(0xFFF472B6),
                        medallionColors = listOf(Color(0xFF831843), Color(0xFFEC4899)),
                        testTag = "discover_church_card",
                        modifier = Modifier.weight(1f),
                        onClick = { discoverSubView = "church" }
                    )
                    DiscoverSquareCard(
                        label = "Family",
                        icon = Icons.Rounded.Shield,
                        iconTint = Color(0xFFFBBF24),
                        medallionColors = listOf(Color(0xFF78350F), Color(0xFFF59E0B)),
                        testTag = "discover_family_card",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenFamilyHub(null) }
                    )
                    DiscoverSquareCard(
                        label = "Nearby",
                        icon = Icons.Rounded.LocationOn,
                        iconTint = Color(0xFF34D399),
                        medallionColors = listOf(Color(0xFF064E3B), Color(0xFF10B981)),
                        testTag = "discover_nearby_card",
                        modifier = Modifier.weight(1f),
                        onClick = { discoverSubView = "nearby" }
                    )
                }
            }

            "notice" -> {
                DiscoverSubHeader(title = "Notice • Chaudhary World", onBack = { discoverSubView = null })
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(
                        "Create your own Chaudhary Family for 50,000 Gold Coins — unlock your custom Sign badge & group chat!" to "Featured",
                        "Weekly Family Activeness Chest opens Sunday for active donors." to "Family",
                        "Claim your 3M Gold Free Welcome Red Packet in Chaudhary World Chat!" to "Welcome"
                    ).forEach { (body, badge) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(BgCard)
                                .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Text(badge.uppercase(), color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(4.dp))
                            Text(body, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }

            "church" -> {
                DiscoverSubHeader(title = "Church • CP Hall", onBack = { discoverSubView = null })
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF4A1836), BgCard)))
                            .border(1.2.dp, Color(0xFFF472B6).copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFF472B6), modifier = Modifier.size(46.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (state.profile.cpPartnerName.isNotBlank())
                                "Paired with ${state.profile.cpPartnerName}"
                            else "Chaudhary World CP Ceremony",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Only Friends with 5,000+ Guard Points can become CP by proposing with a Ring and Gift.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onOpenCpLife,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("church_open_cp_btn")
                        ) {
                            Text("Open CP Life & Propose", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            "nearby" -> {
                DiscoverSubHeader(title = "Nearby Players", onBack = { discoverSubView = null })
                if (state.profile.hideLocationInfo) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(BgCard)
                            .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.LocationOff, contentDescription = null, tint = GoldBright, modifier = Modifier.size(38.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Location Info is Hidden", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Turn off 'Hide Location Info' in Profile Settings -> Privacy to view nearby players.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.onlinePlayers, key = { it.id }) { player ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarWithFrame(name = player.name, avatarColor = player.avatarColor, size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(player.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("${player.distanceKm} away • ${player.status}", color = Color(0xFF34D399), fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { onToggleFriend(player.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (player.isFriend) BgCardElevated else MagentaActive
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = if (player.isFriend) "Friend ✓" else "Add",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverSquareCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    medallionColors: List<Color>,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(20.dp))
            .background(BgCard)
            .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(medallionColors))
                .border(1.dp, iconTint.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DiscoverSubHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("discover_sub_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
        }
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}


