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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.GiftRecipientCandidate
import com.example.ui.components.GiftTraySheetModal
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

private val ChatBg = Color(0xFFFFFFFF)
private val ChatSurfaceSoft = Color(0xFFF5F6FA)
private val ChatInk = Color(0xFF171625)
private val ChatMuted = Color(0xFF7B8092)
private val ChatAccent = Color(0xFF06B6D4)
private val ChatRedBadge = Color(0xFFF43F5E)
private val ChatDivider = Color(0xFFF0F1F5)

@Composable
fun ChatScreen(
    state: AppUiState,
    onOpenChat: (String) -> Unit,
    onCloseChat: () -> Unit,
    onSendChatMessage: (String, String) -> Unit,
    onSendRichGift: (GiftCatalogItem, Int, String, String?) -> Unit,
    onOpenShopTab: (ShopTab) -> Unit,
    onClaimWelcomeRedPacket: () -> Unit,
    onClearAllUnread: () -> Unit,
    onToggleFriend: (String) -> Unit,
    onOpenOrStartFriendChat: (OnlinePlayer) -> Unit,
    onAddFriendByQuery: (String) -> Boolean,
    onJoinGroup: (DiscoverableGroup) -> Unit,
    onCreateGroup: (String, List<String>) -> Unit,
    onSendVoiceAudioMessage: (String, Int) -> Unit = { _, _ -> },
    onSendImageMessage: (String, String) -> Unit = { _, _ -> },
    onSendVideoMessage: (String, String, Int) -> Unit = { _, _, _ -> },
    onSendGameInviteMessage: (String, String) -> Unit = { _, _ -> },
    onSendGiftForAll: (String, GiftCatalogItem) -> Unit = { _, _ -> },
    onSendRedPacket: (String, Long) -> Unit = { _, _ -> },
    onOpenFamilyProfile: (String) -> Unit = {},
    onOpenGame: (GameId) -> Unit = {}
) {
    var showFriendsDirectory by remember { mutableStateOf(false) }
    var directoryInitialTab by remember { mutableIntStateOf(0) } // 0 = Friends, 1 = Group Chat
    var showNewFriendsOnly by remember { mutableStateOf(false) }
    var showPlusMenu by remember { mutableStateOf(false) }
    var showAddByCodeDialog by remember { mutableStateOf(false) }
    var showSearchGroupDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }

    val activeConv = state.conversations.firstOrNull { it.id == state.selectedChatId }

    when {
        activeConv != null -> {
            ChatConversationDetailView(
                state = state,
                conv = activeConv,
                hasClaimedWelcomeRedPacket = state.profile.hasClaimedWelcomeRedPacket,
                onBack = onCloseChat,
                onSendMessage = { text -> onSendChatMessage(activeConv.id, text) },
                onSendVoiceAudio = { dur -> onSendVoiceAudioMessage(activeConv.id, dur) },
                onSendImage = { uri -> onSendImageMessage(activeConv.id, uri) },
                onSendVideo = { uri, dur -> onSendVideoMessage(activeConv.id, uri, dur) },
                onSendGameInvite = { title -> onSendGameInviteMessage(activeConv.id, title) },
                onSendGiftForAll = { gift -> onSendGiftForAll(activeConv.id, gift) },
                onSendRedPacket = { coins -> onSendRedPacket(activeConv.id, coins) },
                onSendRichGift = { gift, combo, recipient ->
                    onSendRichGift(gift, combo, recipient, activeConv.id)
                },
                onOpenShopTab = onOpenShopTab,
                onClaimWelcomeRedPacket = onClaimWelcomeRedPacket,
                onOpenAddFriends = {
                    onCloseChat()
                    directoryInitialTab = 0
                    showNewFriendsOnly = true
                    showFriendsDirectory = true
                },
                onOpenFamilyProfile = onOpenFamilyProfile,
                onOpenGame = onOpenGame
            )
        }
        showFriendsDirectory -> {
            FriendsAndGroupDirectoryScreen(
                state = state,
                initialTab = directoryInitialTab,
                startInNewFriends = showNewFriendsOnly,
                onBack = {
                    showFriendsDirectory = false
                    showNewFriendsOnly = false
                },
                onToggleFriend = onToggleFriend,
                onOpenFriendChat = { player ->
                    showFriendsDirectory = false
                    showNewFriendsOnly = false
                    onOpenOrStartFriendChat(player)
                },
                onOpenGroupChat = { convId ->
                    showFriendsDirectory = false
                    onOpenChat(convId)
                },
                onOpenSearchGroup = { showSearchGroupDialog = true },
                onOpenCreateGroup = { showCreateGroupDialog = true }
            )
        }
        else -> {
            // Main Chats List View (matching Screenshot 1)
            val addedFriendsCount = state.onlinePlayers.count { it.isFriend }
            val availableToAddCount = state.onlinePlayers.count { !it.isFriend }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChatBg)
                    .statusBarsPadding()
            ) {
                // Top Bar: Chats + Clean sweep + Contacts icon + '+' Menu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Chats",
                            color = ChatInk,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ChatSurfaceSoft)
                                .clickable(onClick = onClearAllUnread)
                                .testTag("chat_clear_unread_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = "Clear unread",
                                tint = ChatMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    directoryInitialTab = 0
                                    showNewFriendsOnly = false
                                    showFriendsDirectory = true
                                },
                                modifier = Modifier.testTag("chat_friends_directory_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PeopleOutline,
                                    contentDescription = "Friends & Groups",
                                    tint = ChatInk,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(
                                onClick = { showPlusMenu = true },
                                modifier = Modifier.testTag("chat_plus_menu_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "More chat options",
                                    tint = ChatInk,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showPlusMenu,
                            onDismissRequest = { showPlusMenu = false },
                            containerColor = ChatBg,
                            modifier = Modifier.width(196.dp)
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.PersonAddAlt1, contentDescription = null, tint = ChatInk) },
                                text = { Text("Add Friend", color = ChatInk, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    showPlusMenu = false
                                    directoryInitialTab = 0
                                    showNewFriendsOnly = true
                                    showFriendsDirectory = true
                                },
                                modifier = Modifier.testTag("menu_add_friend")
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ManageSearch, contentDescription = null, tint = ChatInk) },
                                text = { Text("Search Group", color = ChatInk, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    showPlusMenu = false
                                    showSearchGroupDialog = true
                                },
                                modifier = Modifier.testTag("menu_search_group")
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.Forum, contentDescription = null, tint = ChatInk) },
                                text = { Text("Create Group", color = ChatInk, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    showPlusMenu = false
                                    showCreateGroupDialog = true
                                },
                                modifier = Modifier.testTag("menu_create_group")
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = ChatInk) },
                                text = { Text("Invite Code", color = ChatInk, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    showPlusMenu = false
                                    showAddByCodeDialog = true
                                },
                                modifier = Modifier.testTag("menu_invite_code")
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(state.conversations, key = { it.id }) { conv ->
                        ChatRowItem(
                            conv = conv,
                            onClick = { onOpenChat(conv.id) }
                        )
                        HorizontalDivider(
                            color = ChatDivider,
                            modifier = Modifier.padding(start = 82.dp, end = 16.dp)
                        )
                    }

                    // Show friendly "Add a friend to start chatting" card when user hasn't added any friends yet
                    if (addedFriendsCount == 0) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(ChatSurfaceSoft)
                                    .border(1.dp, ChatDivider, RoundedCornerShape(20.dp))
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE0F2FE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAddAlt1,
                                        contentDescription = null,
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Add Friends to Start Chatting",
                                    color = ChatInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Tap the Chaudhary World chat above for your free 3M Gold Red Packet, then add from $availableToAddCount active players to unlock 1-on-1 chats.",
                                    color = ChatMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        directoryInitialTab = 0
                                        showNewFriendsOnly = true
                                        showFriendsDirectory = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("empty_chats_add_friend_btn")
                                ) {
                                    Text("Add Friend", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddByCodeDialog) {
        AddFriendByCodeDialog(
            onDismiss = { showAddByCodeDialog = false },
            onAdd = { query ->
                if (onAddFriendByQuery(query)) {
                    showAddByCodeDialog = false
                }
            }
        )
    }

    if (showSearchGroupDialog) {
        SearchGroupDialog(
            onDismiss = { showSearchGroupDialog = false },
            onJoinGroup = { group ->
                showSearchGroupDialog = false
                onJoinGroup(group)
            }
        )
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            friends = state.onlinePlayers.filter { it.isFriend },
            onDismiss = { showCreateGroupDialog = false },
            onCreate = { name, selectedNames ->
                showCreateGroupDialog = false
                onCreateGroup(name, selectedNames)
            }
        )
}

@Composable
private fun ChatActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChatRowItem(
    conv: ChatConversation,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("chat_row_${conv.id}")
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(56.dp)) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (conv.isOfficialWelcome) {
                            Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFDB2777)))
                        } else {
                            Brush.linearGradient(listOf(conv.avatarColor, conv.avatarColor.copy(alpha = 0.72f)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (conv.isOfficialWelcome) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                } else {
                    Text(
                        text = conv.peerName.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
            }
            if (conv.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                        .clip(CircleShape)
                        .background(ChatRedBadge)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = conv.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = conv.peerName,
                        color = ChatInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (conv.badgeLabel != null) {
                        Spacer(Modifier.width(6.dp))
                        val isOfficial = conv.badgeLabel == "Official"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (isOfficial) ChatAccent else Color(0xFFF59E0B),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = conv.badgeLabel,
                                color = if (isOfficial) ChatAccent else Color(0xFFD97706),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = conv.lastTime,
                    color = ChatMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = conv.lastMessage,
                color = ChatMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChatConversationDetailView(
    state: AppUiState,
    conv: ChatConversation,
    hasClaimedWelcomeRedPacket: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendVoiceAudio: (Int) -> Unit,
    onSendImage: (String) -> Unit,
    onSendVideo: (String, Int) -> Unit,
    onSendGameInvite: (String) -> Unit,
    onSendGiftForAll: (GiftCatalogItem) -> Unit,
    onSendRedPacket: (Long) -> Unit,
    onSendRichGift: (GiftCatalogItem, Int, String) -> Unit,
    onOpenShopTab: (ShopTab) -> Unit,
    onClaimWelcomeRedPacket: () -> Unit,
    onOpenAddFriends: () -> Unit,
    onOpenFamilyProfile: (String) -> Unit,
    onOpenGame: (GameId) -> Unit
) {
    BackHandler { onBack() }
    var draft by remember { mutableStateOf("") }
    var showRedPacketPopup by remember { mutableStateOf(false) }
    var showGiftTray by remember { mutableStateOf(false) }
    var showActionSheet by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showVoiceRecordDialog by remember { mutableStateOf(false) }
    var showCameraPermissionDialog by remember { mutableStateOf(false) }
    var showAlbumPermissionDialog by remember { mutableStateOf(false) }
    var showVideoPickerModal by remember { mutableStateOf(false) }
    var showGameInviteModal by remember { mutableStateOf(false) }
    var showGiftForAllModal by remember { mutableStateOf(false) }
    var showDropRedPacketModal by remember { mutableStateOf(false) }
    var showFamilySettingsDialog by remember { mutableStateOf(false) }
    var videoErrorNotice by remember { mutableStateOf<String?>(null) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val isFamily = conv.isFamilyChat || conv.familyId != null
    val chatThemeBg = if (isFamily) Color(0xFF13121D) else ChatSurfaceSoft
    val headerBg = if (isFamily) Color(0xFF181726) else ChatBg
    val headerInk = if (isFamily) Color.White else ChatInk

    val chatRecipients = remember(conv, state.onlinePlayers) {
        val list = mutableListOf(
            GiftRecipientCandidate(conv.id, conv.peerName, conv.avatarColor)
        )
        state.onlinePlayers.take(5).forEach { p ->
            if (list.none { it.name.equals(p.name, ignoreCase = true) }) {
                list += GiftRecipientCandidate("p_${p.id}", p.name, p.avatarColor)
            }
        }
        list
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(chatThemeBg)
            .statusBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("chat_detail_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = headerInk)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(conv.avatarColor),
                contentAlignment = Alignment.Center
            ) {
                if (conv.isOfficialWelcome) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                } else {
                    Text(conv.peerName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(conv.peerName, color = headerInk, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    if (conv.badgeLabel != null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isFamily) Color(0xFFA855F7) else ChatAccent, RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(conv.badgeLabel, color = if (isFamily) Color(0xFFA855F7) else ChatAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    text = if (conv.isOfficialWelcome) "Official Welcome Channel" else if (isFamily) "Chaudhary Family Group" else "Online in Chaudhary World",
                    color = if (isFamily) Color(0xFFA1A1AA) else if (conv.isOfficialWelcome) ChatMuted else Color(0xFF16A34A),
                    fontSize = 11.sp
                )
            }

            // Top right header icons (House icon and Settings gear icon for Family Chat)
            if (isFamily) {
                IconButton(
                    onClick = {
                        val targetFamilyId = conv.familyId ?: state.profile.joinedFamilyId.ifBlank { "391695" }
                        onOpenFamilyProfile(targetFamilyId)
                    },
                    modifier = Modifier.testTag("family_chat_house_btn")
                ) {
                    Icon(
                        Icons.Rounded.Home,
                        contentDescription = "Family Profile",
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = { showFamilySettingsDialog = true },
                    modifier = Modifier.testTag("family_chat_settings_btn")
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = "Family Settings",
                        tint = Color(0xFFA1A1AA),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = if (isFamily) Color(0xFF272635) else ChatDivider)

        // Top announcement banner (Matching Screenshot 1 for Family Chat)
        if (isFamily) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1C1A2E))
                    .border(1.2.dp, Color(0xFFFBBF24), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "❤️ Priya@ has sent Magic Potion",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Receiver's Gold +48,550, Charm +26,000",
                            color = Color(0xFFA1A1AA),
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = { showGiftTray = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("family_banner_join_gift_btn")
                    ) {
                        Text("Join", color = Color(0xFF18181B), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(conv.messages, key = { it.id }) { msg ->
                if (msg.welcomeRedPacketCoins != null) {
                    WelcomeRedPacketBubble(
                        claimed = hasClaimedWelcomeRedPacket,
                        onOpenPacket = {
                            if (!hasClaimedWelcomeRedPacket) {
                                showRedPacketPopup = true
                            } else {
                                onClaimWelcomeRedPacket()
                            }
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start
                    ) {
                        if (!msg.isMe) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF7C3AED)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    msg.sender.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                        }

                        Column(
                            modifier = Modifier
                                .widthIn(max = 295.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (msg.isMe) Color(0xFF7C3AED) else if (isFamily) Color(0xFF1E1D2D) else ChatBg
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (msg.isMe) Color.Transparent else if (isFamily) Color(0xFF333147) else ChatDivider,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            if (!msg.isMe) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = msg.sender,
                                        color = Color(0xFFC084FC),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (msg.sender == "SATURU GOJO") {
                                        Spacer(Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF4C1D95))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("Deputy", color = Color(0xFFE9D5FF), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                            }

                            // Voice Audio Message
                            if (msg.voiceAudioDurationSec != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFBBF24)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text("0:${msg.voiceAudioDurationSec.toString().padStart(2, '0')}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("••••••••••••", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                                }
                            }
                            // Video Message (strictly limited to ≤ 60s)
                            else if (msg.videoUri != null) {
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF0F172A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayCircleFilled, contentDescription = "Play Video", tint = Color.White, modifier = Modifier.size(44.dp))
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(6.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.Black.copy(alpha = 0.7f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("0:${(msg.videoDurationSec ?: 30).toString().padStart(2, '0')} (≤ 1 min)", color = Color.White, fontSize = 9.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(msg.text, color = Color.White, fontSize = 12.sp)
                                }
                            }
                            // Photo / Image Message
                            else if (msg.imageUri != null) {
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF334155)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Image, contentDescription = "Photo", tint = Color(0xFF94A3B8), modifier = Modifier.size(40.dp))
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(msg.text, color = Color.White, fontSize = 12.sp)
                                }
                            }
                            // Game Invite Message
                            else if (msg.gameInviteTitle != null) {
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("${msg.gameInviteTitle} Challenge!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            val targetGame = when (msg.gameInviteTitle.lowercase()) {
                                                "jackaroo" -> GameId.JACKAROO
                                                "pool" -> GameId.POOL
                                                "chess" -> GameId.CHESS
                                                "astra" -> GameId.ASTRA
                                                "mic grab" -> GameId.MIC_GRAB
                                                else -> GameId.LUDO
                                            }
                                            onOpenGame(targetGame)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Join Game", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                            // Gift For All Celebration Message
                            else if (msg.isGiftForAll) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFF43F5E), modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(msg.text, color = Color(0xFFFDE047), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            // Red Packet Message
                            else if (msg.redPacketCoins != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFB91C1C))
                                        .padding(8.dp)
                                ) {
                                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Family Red Packet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("${msg.redPacketCoins} Gold Coins", color = Color(0xFFFDE047), fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { showRedPacketPopup = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text("Grab", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                            // Normal Text Message
                            else {
                                Text(
                                    text = msg.text,
                                    color = if (msg.isMe || isFamily) Color.White else ChatInk,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp
                                )
                            }

                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = msg.time,
                                color = if (msg.isMe) Color.White.copy(alpha = 0.7f) else Color(0xFFA1A1AA),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick Emoji Picker Row
        if (showEmojiPicker) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isFamily) Color(0xFF1E1D2D) else Color(0xFFF3F4F6))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("❤️", "🔥", "🤣", "😂", "👏", "👍", "🎉", "💖", "👑", "💯", "🥳", "✨").forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 20.sp,
                        modifier = Modifier
                            .clickable {
                                draft += emoji
                            }
                            .padding(4.dp)
                    )
                }
            }
        }

        // Plus Action Tray (Grid of Camera, Album, Video, Game Invite, Gift For All, Red Packet, 3D Gifts)
        if (showActionSheet) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isFamily) Color(0xFF1A1928) else Color.White)
                    .padding(14.dp)
            ) {
                Text(
                    "Send to Family Chat",
                    color = if (isFamily) Color.White else ChatInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ChatActionTile(
                        icon = Icons.Rounded.CameraAlt,
                        label = "Camera",
                        tint = Color(0xFF38BDF8),
                        onClick = {
                            showActionSheet = false
                            showCameraPermissionDialog = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.PhotoLibrary,
                        label = "Album",
                        tint = Color(0xFF4ADE80),
                        onClick = {
                            showActionSheet = false
                            showAlbumPermissionDialog = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.Videocam,
                        label = "Video (≤1m)",
                        tint = Color(0xFFF43F5E),
                        onClick = {
                            showActionSheet = false
                            showVideoPickerModal = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.SportsEsports,
                        label = "Game Invite",
                        tint = Color(0xFFF59E0B),
                        onClick = {
                            showActionSheet = false
                            showGameInviteModal = true
                        }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ChatActionTile(
                        icon = Icons.Rounded.CardGiftcard,
                        label = "Gift for All",
                        tint = Color(0xFFEC4899),
                        onClick = {
                            showActionSheet = false
                            showGiftForAllModal = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.MonetizationOn,
                        label = "Red Packet",
                        tint = Color(0xFFEF4444),
                        onClick = {
                            showActionSheet = false
                            showDropRedPacketModal = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "3D Gifts",
                        tint = Color(0xFFA855F7),
                        onClick = {
                            showActionSheet = false
                            showGiftTray = true
                        }
                    )
                    ChatActionTile(
                        icon = Icons.Rounded.Mic,
                        label = "Voice Audio",
                        tint = Color(0xFFFBBF24),
                        onClick = {
                            showActionSheet = false
                            showVoiceRecordDialog = true
                        }
                    )
                }
            }
        }

        // Bottom Input Bar
        if (conv.isOfficialWelcome) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ChatBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Add a friend to unlock 1-on-1 chat",
                    color = ChatMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onOpenAddFriends,
                    colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("welcome_chat_add_friend_btn")
                ) {
                    Text("Add Friends", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isFamily) Color(0xFF181726) else ChatBg)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Voice Mic Button
                IconButton(
                    onClick = { showVoiceRecordDialog = true },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isFamily) Color(0xFF242238) else Color(0xFFF3F4F6))
                        .testTag("chat_voice_mic_btn")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice Record", tint = if (isFamily) Color(0xFFFBBF24) else ChatInk)
                }

                Spacer(Modifier.width(6.dp))

                // Text Input Field
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            "Message ${conv.peerName}...",
                            fontSize = 13.sp,
                            color = if (isFamily) Color(0xFF71717A) else ChatMuted
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (isFamily) Color.White else ChatInk,
                        unfocusedTextColor = if (isFamily) Color.White else ChatInk,
                        focusedContainerColor = if (isFamily) Color(0xFF242238) else Color.Transparent,
                        unfocusedContainerColor = if (isFamily) Color(0xFF242238) else Color.Transparent,
                        focusedBorderColor = if (isFamily) Color(0xFF7C3AED) else ShopPurple,
                        unfocusedBorderColor = if (isFamily) Color(0xFF333147) else ChatDivider
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                Spacer(Modifier.width(6.dp))

                // Emoji Button
                IconButton(
                    onClick = { showEmojiPicker = !showEmojiPicker },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isFamily) Color(0xFF242238) else Color(0xFFF3F4F6))
                        .testTag("chat_emoji_btn")
                ) {
                    Icon(Icons.Rounded.SentimentSatisfied, contentDescription = "Emoji Picker", tint = if (isFamily) Color(0xFFFBBF24) else ChatInk)
                }

                Spacer(Modifier.width(6.dp))

                // Send or Plus button
                if (draft.isNotBlank()) {
                    IconButton(
                        onClick = {
                            onSendMessage(draft)
                            draft = ""
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED))
                            .testTag("chat_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                    }
                } else {
                    IconButton(
                        onClick = { showActionSheet = !showActionSheet },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isFamily) Color(0xFF7C3AED) else ShopPurple)
                            .testTag("chat_plus_actions_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "More Actions", tint = Color.White)
                    }
                }
            }
        }
    }

    // Camera Permission Dialog
    if (showCameraPermissionDialog) {
        Dialog(onDismissRequest = { showCameraPermissionDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Camera Access Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Allow Chaudhary World to access your camera to take and send photos in family chat?",
                        color = Color(0xFFA1A1AA),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = {
                                showCameraPermissionDialog = false
                                permissionNotice = "Camera access denied"
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Don't allow", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = {
                                showCameraPermissionDialog = false
                                onSendImage("camera_photo_${System.currentTimeMillis()}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Allow", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Album Permission Dialog
    if (showAlbumPermissionDialog) {
        Dialog(onDismissRequest = { showAlbumPermissionDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Photos & Media Access", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Allow Chaudhary World to access photos and images on this device to share in chat?",
                        color = Color(0xFFA1A1AA),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(
                            onClick = {
                                showAlbumPermissionDialog = false
                                permissionNotice = "Photos access denied"
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Don't allow", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = {
                                showAlbumPermissionDialog = false
                                onSendImage("album_photo_${System.currentTimeMillis()}")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4ADE80)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Allow", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Video Selection Modal with 1-Minute Duration Rule Check
    if (showVideoPickerModal) {
        Dialog(onDismissRequest = { showVideoPickerModal = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Select Video (Max 1 min)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Videos over 60 seconds cannot be uploaded", color = Color(0xFFA1A1AA), fontSize = 11.sp)
                    Spacer(Modifier.height(14.dp))

                    // Option 1: 0:35 (Valid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF272635))
                            .clickable {
                                showVideoPickerModal = false
                                onSendVideo("video_highlight_35s", 35)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color(0xFF4ADE80))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Family Highlights.mp4", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Duration: 0:35 ✓ Under 1 min", color = Color(0xFF4ADE80), fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Option 2: 0:50 (Valid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF272635))
                            .clickable {
                                showVideoPickerModal = false
                                onSendVideo("video_victory_50s", 50)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color(0xFF4ADE80))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ludo Victory Celebration.mp4", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Duration: 0:50 ✓ Under 1 min", color = Color(0xFF4ADE80), fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Option 3: 2:15 (Over 1 min -> Disallowed)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF272635).copy(alpha = 0.5f))
                            .clickable {
                                videoErrorNotice = "Video is 2:15! Only videos under 1 minute (60s) are allowed."
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color(0xFFEF4444))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tournament Stream.mp4", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                            Text("Duration: 2:15 ✗ Exceeds 1 min limit", color = Color(0xFFEF4444), fontSize = 11.sp)
                        }
                    }

                    if (videoErrorNotice != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(videoErrorNotice ?: "", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { showVideoPickerModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333147)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel", color = Color.White)
                    }
                }
            }
        }
    }

    // Voice Recorder Simulated Dialog
    if (showVoiceRecordDialog) {
        Dialog(onDismissRequest = { showVoiceRecordDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED).copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Voice Audio Recording", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("0:05 / 0:60 (Max 1 min)", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            showVoiceRecordDialog = false
                            onSendVoiceAudio(5)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Audio Message", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showVoiceRecordDialog = false },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel", color = Color(0xFFA1A1AA))
                    }
                }
            }
        }
    }

    // Game Invite Modal
    if (showGameInviteModal) {
        Dialog(onDismissRequest = { showGameInviteModal = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Invite Family to Game", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(14.dp))
                    listOf("Ludo", "Jackaroo", "Who's the Spy", "Mic Grab").forEach { game ->
                        Button(
                            onClick = {
                                showGameInviteModal = false
                                onSendGameInvite(game)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF272635)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text("Send $game Invite", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Gift for All Modal
    if (showGiftForAllModal) {
        Dialog(onDismissRequest = { showGiftForAllModal = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Gift for All Members", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Sends a celebratory gift to all members in family!", color = Color(0xFFA1A1AA), fontSize = 11.sp)
                    Spacer(Modifier.height(14.dp))

                    val options = ChaudharyGiftCatalog.filter { it.price in 100L..1500L }.take(4)
                    options.forEach { g ->
                        Button(
                            onClick = {
                                showGiftForAllModal = false
                                onSendGiftForAll(g)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text("${g.name} (${g.price * 10} Coins for all)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Drop Red Packet Modal
    if (showDropRedPacketModal) {
        Dialog(onDismissRequest = { showDropRedPacketModal = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Drop Family Red Packet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Members can tap and claim lucky coins!", color = Color(0xFFA1A1AA), fontSize = 11.sp)
                    Spacer(Modifier.height(14.dp))

                    listOf(10_000L, 50_000L, 100_000L, 500_000L).forEach { amount ->
                        Button(
                            onClick = {
                                showDropRedPacketModal = false
                                onSendRedPacket(amount)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text("Drop $amount Gold Coins", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Family Info Dialog from Gear Settings Icon
    if (showFamilySettingsDialog) {
        Dialog(onDismissRequest = { showFamilySettingsDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1E1D2D),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Family Group Info", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Group: ${conv.peerName}", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                    Text("Family ID: ${conv.familyId ?: "391695"}", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                    Text("Leader: Chaudhary Saab", color = Color(0xFFA1A1AA), fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            showFamilySettingsDialog = false
                            onOpenFamilyProfile(conv.familyId ?: state.profile.joinedFamilyId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Full Family Profile", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
        GiftTraySheetModal(
            state = state,
            recipients = chatRecipients,
            defaultRecipientName = conv.peerName,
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

    if (showRedPacketPopup) {
        Dialog(onDismissRequest = { showRedPacketPopup = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFFB91C1C),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_red_packet_popup")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFF7F1D1D))
                            )
                        )
                        .border(2.dp, GoldBright, RoundedCornerShape(28.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "FIRST-TIME NEW MEMBER GIFT",
                            color = GoldBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    RedPacketIllustration(modifier = Modifier.size(width = 88.dp, height = 106.dp))
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Chaudhary World Red Packet",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalCoinIcon(size = 26.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "3M GOLD",
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp
                        )
                    }
                    Text(
                        text = "30,00,000 Free Gold Coins",
                        color = Color(0xFFFDE68A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            onClaimWelcomeRedPacket()
                            showRedPacketPopup = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_welcome_red_packet_btn")
                    ) {
                        Text(
                            text = "Claim 3M Gold Free",
                            color = Color(0xFF451A03),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Works once for new members",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeRedPacketBubble(
    claimed: Boolean,
    onOpenPacket: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 290.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (claimed) {
                    Brush.linearGradient(listOf(Color(0xFFFCA5A5), Color(0xFFFECACA)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626)))
                }
            )
            .border(1.5.dp, if (claimed) Color(0xFFFCA5A5) else GoldBright, RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenPacket)
            .testTag("welcome_red_packet_card")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Envelope icon badge
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF991B1B).copy(alpha = if (claimed) 0.35f else 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(34.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(0f, 0f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2.5f)
                    )
                    val flap = Path().apply {
                        moveTo(0f, h * 0.25f)
                        quadraticTo(w * 0.5f, h * 0.55f, w, h * 0.25f)
                    }
                    drawPath(flap, color = GoldBright, style = Stroke(width = 2.5f))
                }
                Text("3M", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (claimed) "3M Gold Claimed ✓" else "3M Gold Red Packet",
                    color = if (claimed) Color(0xFF7F1D1D) else Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (claimed) "30,00,000 Coins credited (First-time gift)" else "Tap to claim 30,00,000 Free Gold!",
                    color = if (claimed) Color(0xFF991B1B) else Color(0xFFFEF08A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = if (claimed) 0.55f else 0.92f))
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = if (claimed) "Chaudhary World Red Packet • Claimed" else "Chaudhary World Free Gift • Tap to Open",
                color = if (claimed) ChatMuted else Color(0xFFB91C1C),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FriendsAndGroupDirectoryScreen(
    state: AppUiState,
    initialTab: Int,
    startInNewFriends: Boolean,
    onBack: () -> Unit,
    onToggleFriend: (String) -> Unit,
    onOpenFriendChat: (OnlinePlayer) -> Unit,
    onOpenGroupChat: (String) -> Unit,
    onOpenSearchGroup: () -> Unit,
    onOpenCreateGroup: () -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(initialTab) } // 0 = Friends, 1 = Group Chat
    var showNewFriendsSection by remember { mutableStateOf(startInNewFriends) }
    var isEditMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val addedFriends = state.onlinePlayers.filter {
        it.isFriend && (searchQuery.isBlank() ||
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.playerCode.contains(searchQuery, ignoreCase = true))
    }
    val nonFriends = state.onlinePlayers.filter {
        !it.isFriend && (searchQuery.isBlank() ||
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.playerCode.contains(searchQuery, ignoreCase = true))
    }
    val groupChats = state.conversations.filter {
        it.isGroup && (searchQuery.isBlank() || it.peerName.contains(searchQuery, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatBg)
            .statusBarsPadding()
    ) {
        // Top Header: <   Friends | Group Chat   Edit (matching Screenshot 2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("friends_dir_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ChatInk)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DirectoryTabLabel(
                    label = "Friends",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    testTag = "dir_tab_friends"
                )
                DirectoryTabLabel(
                    label = "Group Chat",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    testTag = "dir_tab_group_chat"
                )
            }

            TextButton(onClick = { isEditMode = !isEditMode }) {
                Text(
                    text = if (isEditMode) "Done" else "Edit",
                    color = if (isEditMode) ShopPurple else ChatMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }

        // Search Nickname or ID pill
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search Nickname or ID", color = ChatMuted, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ChatMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ChatSurfaceSoft,
                unfocusedContainerColor = ChatSurfaceSoft,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(Modifier.height(8.dp))

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("friends_dir_lazy_column"),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // "New Friends >" row (matching Screenshot 2)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNewFriendsSection = !showNewFriendsSection }
                            .testTag("new_friends_row")
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PersonAddAlt1, contentDescription = null, tint = Color(0xFF0EA5E9))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "New Friends",
                            color = ChatInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (nonFriends.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ChatRedBadge)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("${nonFriends.size}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(6.dp))
                        }
                        Icon(
                            imageVector = if (showNewFriendsSection) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ChatMuted
                        )
                    }
                }

                if (showNewFriendsSection && nonFriends.isNotEmpty()) {
                    item {
                        Text(
                            text = "ADD FRIENDS TO START CHATTING",
                            color = ChatMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    items(nonFriends, key = { "add_${it.id}" }) { player ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(player.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(player.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(player.name, color = ChatInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text("ID: ${player.playerCode} • ${player.status}", color = ChatMuted, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { onToggleFriend(player.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("dir_add_friend_${player.id}")
                            ) {
                                Text("Add +", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    item { HorizontalDivider(color = ChatDivider, modifier = Modifier.padding(vertical = 8.dp)) }
                }

                if (addedFriends.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No friends added yet", color = ChatInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap New Friends above to add friends and start chatting.",
                                color = ChatMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(addedFriends, key = { "fr_${it.id}" }) { friend ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFriendChat(friend) }
                                .testTag("friend_row_${friend.id}")
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(friend.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(friend.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friend.name, color = ChatInk, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                                Text(friend.status, color = ChatMuted, fontSize = 11.sp)
                            }
                            if (isEditMode) {
                                TextButton(onClick = { onToggleFriend(friend.id) }) {
                                    Text("Remove", color = ChatRedBadge, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                Text("Chat >", color = ShopPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Group Chat Tab
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSearchGroup,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Search Group", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onOpenCreateGroup,
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create Group", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (groupChats.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No group chats joined yet. Tap Search Group or Create Group above!",
                            color = ChatMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(groupChats, key = { it.id }) { grp ->
                            ChatRowItem(conv = grp, onClick = { onOpenGroupChat(grp.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectoryTabLabel(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (selected) ChatInk else ChatMuted,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = 18.sp
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) ChatAccent else Color.Transparent)
        )
    }
}

@Composable
private fun AddFriendByCodeDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = ChatBg, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Add Friend by ID / Name", color = ChatInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("Enter nickname or player ID (e.g., CW101, Aarohi, Spidey)", color = ChatMuted, fontSize = 12.sp)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("CW101 or Aarohi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = ChatMuted)
                    }
                    Button(
                        onClick = { onAdd(query) },
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add Friend", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGroupDialog(
    onDismiss: () -> Unit,
    onJoinGroup: (DiscoverableGroup) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = ChaudharyDiscoverableGroups.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true)
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(color = ChatBg, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Search Groups", color = ChatInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChatMuted)
                    }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Chaudhary World groups...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                filtered.forEach { group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ChatSurfaceSoft)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(group.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(group.name.take(1), color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(group.name, color = ChatInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${group.memberCount} members • ${group.tagline}", color = ChatMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = { onJoinGroup(group) },
                            colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Join", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateGroupDialog(
    friends: List<OnlinePlayer>,
    onDismiss: () -> Unit,
    onCreate: (String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val selected = remember { mutableStateMapOf<String, Boolean>() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(color = ChatBg, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Create Group Chat", color = ChatInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Group Name") },
                    placeholder = { Text("e.g., Chaudhary Squad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (friends.isNotEmpty()) {
                    Text("Invite Friends:", color = ChatMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    friends.forEach { f ->
                        val checked = selected[f.id] ?: false
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selected[f.id] = !checked }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { selected[f.id] = it })
                            Text(f.name, color = ChatInk, fontSize = 14.sp)
                        }
                    }
                } else {
                    Text("Tip: Add friends anytime to invite them into your group.", color = ChatMuted, fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = ChatMuted)
                    }
                    Button(
                        onClick = {
                            val names = friends.filter { selected[it.id] == true }.map { it.name }
                            onCreate(name, names)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Create", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
