package com.example.data

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProfileSubPage {
    MAIN,
    SETTINGS,
    EDIT_PROFILE,
    PRIVACY
}

data class AppUiState(
    val profile: PersistedProfile = PersistedProfile(),
    val isLoggedIn: Boolean = true,
    val savedAccounts: List<PersistedProfile> = listOf(PersistedProfile()),
    val showSwitchAccount: Boolean = false,
    val currentTab: MainTab = MainTab.HOME,
    val selectedCategory: GameCategory = GameCategory.ALL,
    val activeGame: GameId? = null,
    val activeRoom: VoiceRoom? = null,
    val showDailyTasks: Boolean = false,
    val showDailyLogin: Boolean = false,
    val showWorldRoam: Boolean = false,
    val isRoamingActive: Boolean = false,
    val rooms: List<VoiceRoom> = emptyList(),
    val onlinePlayers: List<OnlinePlayer> = emptyList(),
    val topPages: List<TopPageClub> = emptyList(),
    val conversations: List<ChatConversation> = emptyList(),
    val selectedChatId: String? = null,
    val moments: List<MomentPost> = emptyList(),
    val roomMessages: List<RoomChatEntry> = emptyList(),
    val isMicOn: Boolean = false,
    val selectedRoomCategory: RoomCategory = RoomCategory.ONLINE,
    val roomSearchQuery: String = "",
    val recentRoomIds: List<String> = listOf("room_1", "room_3"),
    val showRanking: Boolean = false,
    val showFriends: Boolean = false,
    val showShop: Boolean = false,
    val selectedShopTab: ShopTab = ShopTab.GOLD,
    val pendingPayment: PendingPaymentOrder? = null,
    val isPaymentProcessing: Boolean = false,
    val completedPaymentReceipt: PendingPaymentOrder? = null,
    val activeRoomRedPacketBanner: String? = null,
    val statusBannerMessage: String? = null,
    val profileSubPage: ProfileSubPage = ProfileSubPage.MAIN,
    val profileSubReturnToSettings: Boolean = false,
    val showCpLife: Boolean = false,
    val showMyPages: Boolean = false,
    val showMyStats: Boolean = false,
    val showMomentsOverlay: Boolean = false,
    val activeGiftShowcase: ActiveGiftShowcase? = null,
    val topGiftBroadcast: ActiveGiftShowcase? = null,
    val families: List<ChaudharyFamily> = emptyList(),
    val showFamilyHub: Boolean = false,
    val selectedFamilyDetailId: String? = null
) {
    val joinedFamily: ChaudharyFamily?
        get() = families.firstOrNull { it.id == profile.joinedFamilyId }
    val tasks: List<DailyTask>
        get() {
            val done = profile.completedTasks
            return listOf(
                DailyTask(
                    id = "play_ludo",
                    title = "Play a Game of Ludo",
                    description = "Play Ludo to the end in any room",
                    rewardCoins = 499,
                    progress = if ("play_ludo" in done) 1 else 0,
                    target = 1,
                    isCompleted = "play_ludo" in done
                ),
                DailyTask(
                    id = "walk_world",
                    title = "Walk the Chaudhary World",
                    description = "Spend 30 minutes free-roaming Chaudhary World",
                    rewardCoins = 999,
                    progress = if ("walk_world" in done) 30 else profile.walkWorldMinutes,
                    target = 30,
                    unitSuffix = " min",
                    isCompleted = "walk_world" in done
                ),
                DailyTask(
                    id = "catch_companion",
                    title = "Catch a World Companion",
                    description = "Catch any creature roaming Chaudhary World",
                    rewardCoins = 1999,
                    progress = if ("catch_companion" in done) 1 else 0,
                    target = 1,
                    isCompleted = "catch_companion" in done
                ),
                DailyTask(
                    id = "add_friend",
                    title = "Add a Friend",
                    description = "Add anyone to your friends list",
                    rewardCoins = 199,
                    progress = if ("add_friend" in done) 1 else 0,
                    target = 1,
                    isCompleted = "add_friend" in done
                ),
                DailyTask(
                    id = "send_gift",
                    title = "Send a Gift",
                    description = "Send a gift to a friend",
                    rewardCoins = 199,
                    progress = if ("send_gift" in done) 1 else 0,
                    target = 1,
                    isCompleted = "send_gift" in done
                ),
                DailyTask(
                    id = "receive_gift",
                    title = "Receive a Gift",
                    description = "Receive a gift from anyone",
                    rewardCoins = 199,
                    progress = if ("receive_gift" in done) 1 else 0,
                    target = 1,
                    isCompleted = "receive_gift" in done
                ),
                DailyTask(
                    id = "post_moment",
                    title = "Post a Moment",
                    description = "Share a moment on Discover",
                    rewardCoins = 199,
                    progress = if ("post_moment" in done) 1 else 0,
                    target = 1,
                    isCompleted = "post_moment" in done
                ),
                DailyTask(
                    id = "spend_vr",
                    title = "Spend Time in a VR",
                    description = "Spend 30 minutes seated in any voice room",
                    rewardCoins = 999,
                    progress = if ("spend_vr" in done) 30 else profile.vrMinutes,
                    target = 30,
                    unitSuffix = " min",
                    isCompleted = "spend_vr" in done
                ),
                DailyTask(
                    id = "daily_login",
                    title = "Daily Login",
                    description = "Open Chaudhary World today",
                    rewardCoins = 100_000,
                    progress = if ("daily_login" in done) 1 else 0,
                    target = 1,
                    isCompleted = "daily_login" in done
                )
            )
        }

    val completedTaskCount: Int
        get() = tasks.count { it.isCompleted }

    val unreadChatCount: Int
        get() = conversations.sumOf { it.unreadCount }

    val canClaimTodayLogin: Boolean
        get() {
            val todayEpoch = System.currentTimeMillis() / 86_400_000L
            return profile.lastLoginClaimEpochDay != todayEpoch
        }

    val displayLoginDay: Int
        get() {
            val todayEpoch = System.currentTimeMillis() / 86_400_000L
            return if (profile.lastLoginClaimEpochDay == todayEpoch) {
                profile.claimedLoginDay.coerceIn(1, 7)
            } else {
                ((profile.claimedLoginDay % 7) + 1).coerceIn(1, 7)
            }
        }
}

private data class VolatileState(
    val isLoggedIn: Boolean = true,
    val savedAccounts: List<PersistedProfile> = listOf(PersistedProfile()),
    val showSwitchAccount: Boolean = false,
    val currentTab: MainTab = MainTab.HOME,
    val selectedCategory: GameCategory = GameCategory.ALL,
    val activeGame: GameId? = null,
    val activeRoom: VoiceRoom? = null,
    val showDailyTasks: Boolean = false,
    val showDailyLogin: Boolean = false,
    val showWorldRoam: Boolean = false,
    val isRoamingActive: Boolean = false,
    val rooms: List<VoiceRoom> = defaultRooms(),
    val onlinePlayers: List<OnlinePlayer> = defaultPlayers(),
    val topPages: List<TopPageClub> = defaultTopPages(),
    val conversations: List<ChatConversation> = defaultConversations(),
    val selectedChatId: String? = null,
    val moments: List<MomentPost> = emptyList(),
    val roomMessages: List<RoomChatEntry> = defaultRoomMessages(),
    val isMicOn: Boolean = false,
    val selectedRoomCategory: RoomCategory = RoomCategory.ONLINE,
    val roomSearchQuery: String = "",
    val recentRoomIds: List<String> = listOf("room_1", "room_3"),
    val showRanking: Boolean = false,
    val showFriends: Boolean = false,
    val showShop: Boolean = false,
    val selectedShopTab: ShopTab = ShopTab.GOLD,
    val pendingPayment: PendingPaymentOrder? = null,
    val isPaymentProcessing: Boolean = false,
    val completedPaymentReceipt: PendingPaymentOrder? = null,
    val activeRoomRedPacketBanner: String? = null,
    val statusBannerMessage: String? = null,
    val profileSubPage: ProfileSubPage = ProfileSubPage.MAIN,
    val profileSubReturnToSettings: Boolean = false,
    val showCpLife: Boolean = false,
    val showMyPages: Boolean = false,
    val showMyStats: Boolean = false,
    val showMomentsOverlay: Boolean = false,
    val activeGiftShowcase: ActiveGiftShowcase? = null,
    val topGiftBroadcast: ActiveGiftShowcase? = null,
    val showFamilyHub: Boolean = false,
    val selectedFamilyDetailId: String? = null,
    val familyNewsExtras: Map<String, List<FamilyNewsEntry>> = emptyMap()
)

class ChaudharyViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ChaudharyDataStore(application)
    private val volatile = MutableStateFlow(VolatileState())

    val uiState: StateFlow<AppUiState> = combine(store.profileFlow, volatile) { profile, v ->
        val syncedPlayers = v.onlinePlayers.map { p ->
            p.copy(
                isFriend = p.id in profile.friendIds,
                guardPoints = profile.guardPointsMap[p.id] ?: p.guardPoints
            )
        }
        val baseConvs = v.conversations
            .filter { conv ->
                conv.isOfficialWelcome ||
                    conv.isGroup ||
                    (conv.friendPlayerId != null && conv.friendPlayerId in profile.friendIds)
            }
            .map { conv ->
                if (conv.isOfficialWelcome && profile.hasClaimedWelcomeRedPacket) {
                    conv.copy(
                        lastMessage = "3M Gold Red Packet claimed ✓ Add friends to chat!",
                        unreadCount = 0
                    )
                } else {
                    conv
                }
            }
        val extraFriendConvs = syncedPlayers
            .filter { p -> p.isFriend && baseConvs.none { it.friendPlayerId == p.id } }
            .map { p ->
                ChatConversation(
                    id = "chat_friend_${p.id}",
                    peerName = p.name,
                    lastMessage = "Hey! We're friends now in Chaudhary World!",
                    unreadCount = 0,
                    avatarColor = p.avatarColor,
                    badgeLabel = "Friend",
                    lastTime = "Now",
                    friendPlayerId = p.id,
                    messages = listOf(
                        ChatMessage(
                            id = "fm_${p.id}_1",
                            sender = p.name,
                            text = "Hey! Thanks for adding me in Chaudhary World! Ready to play Ludo or Jackaroo?",
                            time = "Now",
                            isMe = false
                        )
                    )
                )
            }
        val syncedConversations = baseConvs + extraFriendConvs
            val syncedFamilies = (profile.customFamilies + DefaultChaudharyFamilies).map { f ->
            val boost = (profile.familyActivenessBoostMap[f.id] ?: 0).toLong()
            val customAnn = profile.familyAnnouncementsMap[f.id]
            val isJoined = profile.joinedFamilyId == f.id
            val baseMembers = if (f.members.isEmpty()) {
                listOf(FamilyMember("ldr_${f.id}", f.leaderName, "Leader", 1_000L + boost, f.accentColor))
            } else f.members
            val mergedMembers = if (isJoined && baseMembers.none { it.id == "me" || it.name.equals(profile.playerName, ignoreCase = true) }) {
                baseMembers + FamilyMember("me", profile.playerName, if (f.isCustom) "Leader" else "Member", boost, Color(0xFFFDE047))
            } else baseMembers
            val mergedNews = (v.familyNewsExtras[f.id].orEmpty() + f.news).ifEmpty {
                listOf(FamilyNewsEntry("init_${f.id}", "${f.leaderName} created Chaudhary Family ${f.name} [${f.sign}]", "Recently"))
            }
            f.copy(
                announcement = customAnn ?: f.announcement,
                memberCount = if (isJoined && !f.isCustom) f.memberCount + 1 else f.memberCount,
                activeness = f.activeness + boost,
                weeklyActiveness = f.weeklyActiveness + boost,
                members = mergedMembers,
                news = mergedNews
            )
        }
        AppUiState(
            profile = profile,
            isLoggedIn = v.isLoggedIn,
            savedAccounts = if (v.savedAccounts.isEmpty()) listOf(profile) else v.savedAccounts,
            showSwitchAccount = v.showSwitchAccount,
            currentTab = v.currentTab,
            selectedCategory = v.selectedCategory,
            activeGame = v.activeGame,
            activeRoom = v.activeRoom,
            showDailyTasks = v.showDailyTasks,
            showDailyLogin = v.showDailyLogin,
            showWorldRoam = v.showWorldRoam,
            isRoamingActive = v.isRoamingActive,
            rooms = v.rooms,
            onlinePlayers = syncedPlayers,
            topPages = v.topPages,
            conversations = syncedConversations,
            selectedChatId = v.selectedChatId,
            moments = profile.moments,
            roomMessages = v.roomMessages,
            isMicOn = v.isMicOn,
            selectedRoomCategory = v.selectedRoomCategory,
            roomSearchQuery = v.roomSearchQuery,
            recentRoomIds = v.recentRoomIds,
            showRanking = v.showRanking,
            showFriends = v.showFriends,
            showShop = v.showShop,
            selectedShopTab = v.selectedShopTab,
            pendingPayment = v.pendingPayment,
            isPaymentProcessing = v.isPaymentProcessing,
            completedPaymentReceipt = v.completedPaymentReceipt,
            activeRoomRedPacketBanner = v.activeRoomRedPacketBanner,
            statusBannerMessage = v.statusBannerMessage,
            profileSubPage = v.profileSubPage,
            profileSubReturnToSettings = v.profileSubReturnToSettings,
            showCpLife = v.showCpLife,
            showMyPages = v.showMyPages,
            showMyStats = v.showMyStats,
            showMomentsOverlay = v.showMomentsOverlay,
            activeGiftShowcase = v.activeGiftShowcase,
            topGiftBroadcast = v.topGiftBroadcast,
            families = syncedFamilies,
            showFamilyHub = v.showFamilyHub,
            selectedFamilyDetailId = v.selectedFamilyDetailId
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    init {
        // Auto-open Daily Login reward showcase once on startup if today's login hasn't been claimed yet
        viewModelScope.launch {
            val prof = store.profileFlow.first()
            val today = System.currentTimeMillis() / 86_400_000L
            if (prof.lastLoginClaimEpochDay != today && prof.claimedLoginDay == 0) {
                volatile.update { it.copy(showDailyLogin = true) }
            }
        }
    }

    fun loginWithProvider(provider: String, identifier: String) {
        val currentAccounts = volatile.value.savedAccounts
        if (currentAccounts.size >= 2 && currentAccounts.none { it.handle == identifier || it.userId.endsWith(identifier.takeLast(4)) }) {
            showToast("Device limit reached: Maximum 2 accounts allowed per device!")
            return
        }
        val existing = currentAccounts.firstOrNull { it.handle == identifier || it.userId.endsWith(identifier.takeLast(4)) }
        if (existing != null) {
            volatile.update { it.copy(isLoggedIn = true, showSwitchAccount = false) }
            showToast("Switched to account ${existing.playerName}")
        } else {
            val newAcc = PersistedProfile(
                playerName = if (provider == "Google") "Prashant G" else "Chaudhary User",
                handle = "@${identifier.substringBefore("@")}",
                userId = (60000000..69999999).random().toString(),
                coins = 50_000L
            )
            val updated = (currentAccounts + newAcc).take(2)
            volatile.update { it.copy(isLoggedIn = true, savedAccounts = updated, showSwitchAccount = false) }
            viewModelScope.launch {
                store.setPlayerName(newAcc.playerName)
            }
            showToast("Logged in successfully via $provider!")
        }
    }

    fun signOut() {
        volatile.update { it.copy(isLoggedIn = false, showSwitchAccount = false) }
        showToast("Signed out successfully.")
    }

    fun switchToAccount(userId: String) {
        val target = volatile.value.savedAccounts.firstOrNull { it.userId == userId }
        if (target != null) {
            volatile.update { it.copy(isLoggedIn = true, showSwitchAccount = false) }
            viewModelScope.launch {
                store.setPlayerName(target.playerName)
            }
            showToast("Switched to ${target.playerName}")
        }
    }

    fun deleteAccount(userId: String) {
        val currentAccounts = volatile.value.savedAccounts
        if (currentAccounts.size <= 1) {
            showToast("Cannot delete your only account on device. Sign out instead.")
            return
        }
        val updated = currentAccounts.filter { it.userId != userId }
        val next = updated.first()
        volatile.update { it.copy(savedAccounts = updated, showSwitchAccount = false) }
        viewModelScope.launch {
            store.setPlayerName(next.playerName)
        }
        showToast("Account deleted from device.")
    }

    fun openSwitchAccountDialog(show: Boolean) {
        volatile.update { it.copy(showSwitchAccount = show) }
    }

    fun selectTab(tab: MainTab) {
        volatile.update { it.copy(currentTab = tab, selectedChatId = null) }
    }

    fun selectCategory(category: GameCategory) {
        volatile.update { it.copy(selectedCategory = category) }
    }

    fun openGame(gameId: GameId) {
        volatile.update { it.copy(activeGame = gameId, showDailyTasks = false, showDailyLogin = false) }
    }

    fun closeGame() {
        volatile.update { it.copy(activeGame = null) }
    }

    fun onGameCompleted(gameId: GameId, won: Boolean, bonusCoins: Int) {
        viewModelScope.launch {
            val coinsEarned = if (won) bonusCoins else (bonusCoins / 4).coerceAtLeast(100)
            store.addCoins(coinsEarned.toLong())
            val ts = java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.US)
                .format(java.util.Date())
            store.recordGameMatch(
                gameIdName = gameId.name,
                won = won,
                bonusCoins = coinsEarned,
                timestampLabel = ts
            )
            if (gameId == GameId.LUDO) {
                store.completeTask("play_ludo", 499)
            }
            showToast(if (won) "Victory! +$coinsEarned coins added!" else "Match complete! +$coinsEarned coins earned.")
        }
    }

    fun selectRoomCategory(category: RoomCategory) {
        volatile.update { it.copy(selectedRoomCategory = category) }
    }

    fun updateRoomSearch(query: String) {
        volatile.update { it.copy(roomSearchQuery = query) }
    }

    fun enterPersonalRoom() {
        val playerName = uiState.value.profile.playerName
        val shortName = playerName.substringBefore(" ")
        val personalRoom = VoiceRoom(
            id = "my_personal_room",
            title = "$playerName ⚔️'s World",
            hostName = shortName,
            tag = "Personal",
            isHot = false,
            listeners = 1,
            featuredGame = GameId.LUDO,
            accentColor = Color(0xFF9E6BFF),
            seats = listOf(shortName, "Open", "Open", "Open", "Open", "Open"),
            category = RoomCategory.JOINED,
            isJoined = true,
            badgeLabel = "HOST"
        )
        openRoom(personalRoom)
    }

    fun openRoom(room: VoiceRoom) {
        volatile.update {
            val updatedRecents = (listOf(room.id) + it.recentRoomIds).distinct().take(10)
            it.copy(
                activeRoom = room,
                recentRoomIds = updatedRecents,
                roomMessages = listOf(
                    RoomChatEntry("sys1", "Chaudhary World", "Welcome to ${room.title}! Tap a game below to play together.", isSystem = true),
                    RoomChatEntry("r1", room.hostName, "Welcome everyone! Grab a mic or join ${ChaudharyGameCatalog.first { g -> g.id == room.featuredGame }.title}!", isSystem = false),
                    RoomChatEntry("r2", "Sid", "Let's start a round right now!", isSystem = false)
                )
            )
        }
    }

    fun closeRoom() {
        volatile.update { it.copy(activeRoom = null, isMicOn = false) }
    }

    fun toggleMic() {
        volatile.update { state ->
            val next = !state.isMicOn
            val msg = RoomChatEntry(
                id = "mic_${System.currentTimeMillis()}",
                sender = "You",
                text = if (next) "Hopped on the mic!" else "Stepped off the mic.",
                isSystem = true
            )
            state.copy(isMicOn = next, roomMessages = state.roomMessages + msg)
        }
    }

    fun sendRoomMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val name = uiState.value.profile.playerName.substringBefore(" ")
        volatile.update { state ->
            state.copy(
                roomMessages = state.roomMessages + RoomChatEntry(
                    id = "msg_${System.currentTimeMillis()}",
                    sender = name,
                    text = clean
                )
            )
        }
    }

    fun dismissGiftShowcase() {
        volatile.update { it.copy(activeGiftShowcase = null) }
    }

    fun dismissTopGiftBroadcast() {
        volatile.update { it.copy(topGiftBroadcast = null) }
    }

    fun sendRichGift(
        gift: GiftCatalogItem,
        comboCount: Int,
        recipientName: String,
        targetChatId: String? = null
    ) {
        val current = uiState.value
        val profile = current.profile
        val safeCombo = if (comboCount in GiftComboCounts) comboCount else 1

        if (gift.requiredVip > 0 && profile.vipLevel < gift.requiredVip) {
            showToast("Requires VIP ${gift.requiredVip} to send ${gift.name} (You are VIP ${profile.vipLevel})")
            return
        }

        if (gift.tab == GiftTrayTab.PACKAGE) {
            val ownedCount = profile.ownedPackageGifts[gift.id] ?: 0
            if (ownedCount < safeCombo) {
                showToast("Only $ownedCount ${gift.name} available in Package!")
                return
            }
        } else {
            val totalCost = gift.price * safeCombo.toLong()
            if (profile.coins < totalCost) {
                showToast("Not enough gold! Need ${totalCost - profile.coins} more coins.")
                return
            }
        }

        val totalCost = if (gift.tab == GiftTrayTab.PACKAGE) 0L else gift.price * safeCombo.toLong()
        val luckyBonus: Long = if (gift.tab == GiftTrayTab.PACKAGE) {
            ((5..25).random() * safeCombo).toLong()
        } else {
            // Combo bonus scales with total gold spent & combo count (sometimes higher, sometimes smaller)
            val rollPct = when {
                safeCombo >= 65 -> (15..45).random()
                safeCombo >= 15 -> (10..38).random()
                safeCombo >= 3 -> (8..30).random()
                else -> (5..20).random()
            }
            ((totalCost * rollPct) / 100L).coerceIn(1L, 150_000L)
        }
        val totalCharm = gift.charmGain * safeCombo
        val senderShort = profile.playerName.substringBefore(" ")

        viewModelScope.launch {
            val committed = store.sendGiftTransaction(
                gift = gift,
                comboCount = safeCombo,
                luckyCoinBonus = luckyBonus
            )
            if (!committed) {
                showToast("Gift could not be sent — check VIP level or Gold balance!")
                return@launch
            }
            store.completeTask("send_gift", 199)
            val showcase = ActiveGiftShowcase(
                id = "gift3d_${System.currentTimeMillis()}",
                gift = gift,
                senderName = senderShort,
                recipientName = recipientName,
                comboCount = safeCombo,
                totalCoinsSpent = totalCost,
                luckyCoinBonus = luckyBonus,
                charmGain = totalCharm
            )
            val summaryText = buildString {
                append("$senderShort sent ${gift.name} x$safeCombo to $recipientName! ")
                append("Receiver's Charm +$totalCharm")
                if (luckyBonus > 0L) append(" • Lucky Bonus +$luckyBonus Gold")
            }

            volatile.update { state ->
                val updatedConvs = if (targetChatId == null) {
                    state.conversations
                } else {
                    state.conversations.map { conv ->
                        if (conv.id == targetChatId) {
                            conv.copy(
                                lastMessage = "🎁 ${gift.name} x$safeCombo",
                                lastTime = "Now",
                                messages = conv.messages + ChatMessage(
                                    id = "cg_${System.currentTimeMillis()}",
                                    sender = senderShort,
                                    text = "Sent ${gift.name} x$safeCombo to $recipientName • Charm +$totalCharm, Lucky +$luckyBonus Gold",
                                    time = "Now",
                                    isMe = true,
                                    giftCoins = totalCost.toInt()
                                )
                            )
                        } else conv
                    }
                }
                state.copy(
                    conversations = updatedConvs,
                    roomMessages = state.roomMessages + RoomChatEntry(
                        id = "gift_${System.currentTimeMillis()}",
                        sender = "Chaudhary World",
                        text = summaryText,
                        isSystem = true
                    ),
                    activeGiftShowcase = showcase,
                    topGiftBroadcast = showcase
                )
            }

            showToast("Sent ${gift.name} x$safeCombo! +$luckyBonus Lucky Gold")
            val activeId = showcase.id
            delay(2500)
            volatile.update { st ->
                if (st.activeGiftShowcase?.id == activeId) st.copy(activeGiftShowcase = null) else st
            }
            delay(2500)
            volatile.update { st ->
                if (st.topGiftBroadcast?.id == activeId) st.copy(topGiftBroadcast = null) else st
            }
        }
    }

    fun sendRoomGift(giftName: String, cost: Int) {
        val matching = ChaudharyGiftCatalog.firstOrNull {
            it.name.equals(giftName, ignoreCase = true) && it.tab == GiftTrayTab.GIFT
        } ?: GiftCatalogItem(
            id = "quick_${giftName.lowercase()}",
            name = giftName,
            tab = GiftTrayTab.GIFT,
            price = cost.toLong(),
            charmGain = (cost / 4).coerceAtLeast(10),
            primaryColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFFF59E0B),
            artKind = GiftArtKind.CROWN
        )
        sendRichGift(
            gift = matching,
            comboCount = 1,
            recipientName = uiState.value.activeRoom?.hostName ?: "Room"
        )
    }

    fun createVoiceRoom(title: String, gameId: GameId) {
        val cleanTitle = title.trim().ifEmpty { "Chaudhary Party Lounge" }
        val host = uiState.value.profile.playerName.substringBefore(" ")
        val newRoom = VoiceRoom(
            id = "room_${System.currentTimeMillis()}",
            title = cleanTitle,
            hostName = host,
            tag = "Club",
            isHot = true,
            listeners = 1,
            featuredGame = gameId,
            accentColor = Color(0xFF9E6BFF),
            seats = listOf(host, "Open", "Open", "Open", "Open", "Open")
        )
        volatile.update { it.copy(rooms = listOf(newRoom) + it.rooms, activeRoom = newRoom) }
    }

    fun openDailyTasks() {
        volatile.update { it.copy(showDailyTasks = true) }
    }

    fun closeDailyTasks() {
        volatile.update { it.copy(showDailyTasks = false) }
    }

    fun openDailyLogin() {
        volatile.update { it.copy(showDailyLogin = true) }
    }

    fun closeDailyLogin() {
        volatile.update { it.copy(showDailyLogin = false) }
    }

    fun openRanking() {
        volatile.update { it.copy(showRanking = true) }
    }

    fun closeRanking() {
        volatile.update { it.copy(showRanking = false) }
    }

    fun openFriends() {
        volatile.update { it.copy(showFriends = true) }
    }

    fun closeFriends() {
        volatile.update { it.copy(showFriends = false) }
    }

    fun openShop(initialTab: ShopTab = ShopTab.GOLD) {
        volatile.update { it.copy(showShop = true, selectedShopTab = initialTab) }
    }

    fun closeShop() {
        volatile.update {
            it.copy(
                showShop = false,
                pendingPayment = null,
                isPaymentProcessing = false,
                completedPaymentReceipt = null
            )
        }
    }

    fun selectShopTab(tab: ShopTab) {
        volatile.update { it.copy(selectedShopTab = tab) }
    }

    fun startGoldPackCheckout(pack: GoldPack) {
        val total = pack.totalCoins
        val extras = buildList {
            if (pack.vipDays > 0) add("VIP ${pack.vipDays}d")
            addAll(pack.rewardFrames)
            addAll(pack.rewardEntrances)
        }.take(4).joinToString(", ")
        val order = PendingPaymentOrder(
            orderId = "CW-${(100000..999999).random()}",
            orderType = PaymentOrderType.GOLD_PACK,
            itemId = pack.id,
            title = "${formatOrderCoins(total)} Gold Coins",
            summary = if (extras.isNotEmpty()) "Includes $extras" else "${pack.tierLabel} Gold Pack",
            amountInr = pack.priceInr,
            quantity = 1,
            rewardCoins = total,
            vipDays = pack.vipDays,
            rewardFrames = pack.rewardFrames,
            rewardEntrances = pack.rewardEntrances
        )
        volatile.update { it.copy(pendingPayment = order, completedPaymentReceipt = null) }
    }

    fun startRedPacketCheckout(pack: RedPacketPack, quantity: Int) {
        val qty = quantity.coerceIn(1, 99)
        val order = PendingPaymentOrder(
            orderId = "RP-${(100000..999999).random()}",
            orderType = PaymentOrderType.RED_PACKET,
            itemId = pack.id,
            title = "${pack.titleCoins} Red Packet x$qty",
            summary = "Throw in any voice room so everyone taps & grabs coins",
            amountInr = pack.priceInr * qty,
            quantity = qty,
            redPacketPackId = pack.id
        )
        volatile.update { it.copy(pendingPayment = order, completedPaymentReceipt = null) }
    }

    fun startVipPassCheckout(pass: VipPassOption) {
        val order = PendingPaymentOrder(
            orderId = "VIP-${(100000..999999).random()}",
            orderType = PaymentOrderType.VIP_PASS,
            itemId = pass.id,
            title = "${pass.days} Days VIP Pass",
            summary = "Daily coins, VIP badge, Golden entry & private rooms",
            amountInr = pass.priceInr,
            quantity = 1,
            vipDays = pass.days
        )
        volatile.update { it.copy(pendingPayment = order, completedPaymentReceipt = null) }
    }

    fun cancelPendingPayment() {
        volatile.update {
            it.copy(pendingPayment = null, isPaymentProcessing = false)
        }
        showToast("Payment cancelled. No charges applied.")
    }

    fun confirmPendingPayment(method: PaymentMethod) {
        val order = volatile.value.pendingPayment ?: return
        if (volatile.value.isPaymentProcessing) return
        volatile.update { it.copy(isPaymentProcessing = true) }
        viewModelScope.launch {
            delay(950)
            val cal = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US)
                .format(java.util.Date())
            store.applyPaidOrder(order, method.label, cal)
            volatile.update {
                it.copy(
                    pendingPayment = null,
                    isPaymentProcessing = false,
                    completedPaymentReceipt = order
                )
            }
            showToast("Payment verified! ${order.title} credited!")
        }
    }

    fun dismissPaymentReceipt() {
        volatile.update { it.copy(completedPaymentReceipt = null) }
    }

    fun buyOrEquipRing(ring: ShopRingItem) {
        val state = uiState.value
        if (ring.id in state.profile.ownedRings) {
            viewModelScope.launch {
                store.equipRing(ring.id)
                showToast("Selected ${ring.name} for proposal!")
            }
            return
        }
        val price = ring.priceCoins
        if (price == null) {
            showToast("${ring.name} unlocks from Chaudhary World events & Daily Tasks!")
            return
        }
        if (state.profile.coins < price) {
            showToast("Need ${formatOrderCoins(price)} coins! Top up in Gold tab.")
            return
        }
        viewModelScope.launch {
            val cal = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US)
                .format(java.util.Date())
            val ok = store.buyRingWithCoins(ring, cal)
            if (ok) {
                showToast("Purchased ${ring.name}! Stored in My items.")
            }
        }
    }

    fun claimVipDailyCoins() {
        val state = uiState.value
        val tier = ChaudharyVipLevels.firstOrNull { it.level == state.profile.vipLevel }
            ?: ChaudharyVipLevels.first()
        val today = System.currentTimeMillis() / 86_400_000L
        viewModelScope.launch {
            val ok = store.claimVipDailyCoins(today, tier.dailyCoins)
            if (ok) {
                showToast("VIP ${state.profile.vipLevel} Daily Bonus: +${tier.dailyCoins} Coins!")
            } else {
                showToast("Today's VIP daily coins already claimed!")
            }
        }
    }

    fun throwRedPacketInRoom(packId: String) {
        val pack = ChaudharyRedPacketPacks.firstOrNull { it.id == packId } ?: return
        viewModelScope.launch {
            if (!store.consumeRedPacket(packId)) {
                showToast("No ${pack.titleCoins} Red Packets left in My items!")
                return@launch
            }
            // If not currently in a room, enter personal room automatically so user sees it rain!
            if (volatile.value.activeRoom == null) {
                enterPersonalRoom()
            }
            val sender = uiState.value.profile.playerName.substringBefore(" ")
            val luckyGrab = (pack.coinsAmount / 10L).coerceAtLeast(10_000L)
            store.addCoins(luckyGrab)
            val banner = "$sender threw a ${pack.titleCoins} Red Packet! You grabbed +${formatOrderCoins(luckyGrab)} coins!"
            volatile.update { state ->
                state.copy(
                    showShop = false,
                    activeRoomRedPacketBanner = banner,
                    roomMessages = state.roomMessages + RoomChatEntry(
                        id = "rp_drop_${System.currentTimeMillis()}",
                        sender = "Red Packet",
                        text = banner,
                        isSystem = true
                    )
                )
            }
            showToast("Red Packet rained in room! Grabbed +${formatOrderCoins(luckyGrab)} coins!")
        }
    }

    fun proposeRingInRoom(ringId: String, partnerName: String) {
        val ring = ChaudharyRingsCatalog.firstOrNull { it.id == ringId } ?: return
        viewModelScope.launch {
            if (!store.consumeRingForProposal(ringId)) {
                showToast("Ring not found in My items!")
                return@launch
            }
            if (volatile.value.activeRoom == null) {
                enterPersonalRoom()
            }
            val sender = uiState.value.profile.playerName.substringBefore(" ")
            val msgText = "$sender proposed to $partnerName with ${ring.name}! Everyone cheered!"
            volatile.update { state ->
                state.copy(
                    showShop = false,
                    activeRoomRedPacketBanner = msgText,
                    roomMessages = state.roomMessages + RoomChatEntry(
                        id = "ring_prop_${System.currentTimeMillis()}",
                        sender = "Proposal",
                        text = msgText,
                        isSystem = true
                    )
                )
            }
            showToast("Proposed to $partnerName with ${ring.name}!")
        }
    }

    fun dismissRoomBanner() {
        volatile.update { it.copy(activeRoomRedPacketBanner = null) }
    }

    private fun formatOrderCoins(coins: Long): String {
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

    fun claimDailyLoginReward() {
        val state = uiState.value
        if (!state.canClaimTodayLogin) {
            closeDailyLogin()
            return
        }
        val dayIndex = state.displayLoginDay
        val reward = DailyLoginSchedule.first { it.day == dayIndex }
        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        viewModelScope.launch {
            store.claimDailyLogin(
                day = dayIndex,
                epochDay = todayEpoch,
                rewardCoins = reward.coinsAmount,
                bonusTitle = reward.bonusTitle,
                bonusType = reward.bonusType,
                secondaryTitle = reward.secondaryTitle
            )
            showToast("Day $dayIndex claimed! +${reward.coinsLabel} Coins & ${reward.bonusTitle}!")
        }
    }

    fun claimChest(chestKey: String, requiredCount: Int, coinsReward: Long) {
        val state = uiState.value
        if (state.completedTaskCount < requiredCount) {
            showToast("Complete $requiredCount daily tasks to unlock this chest!")
            return
        }
        if (chestKey in state.profile.claimedChests) {
            showToast("Chest already claimed today!")
            return
        }
        viewModelScope.launch {
            store.claimMilestoneChest(chestKey, coinsReward)
            showToast("Milestone Chest opened! +$coinsReward Coins!")
        }
    }

    fun openWorldRoam() {
        volatile.update { it.copy(showDailyTasks = false, showWorldRoam = true) }
    }

    fun closeWorldRoam() {
        volatile.update { it.copy(showWorldRoam = false, isRoamingActive = false) }
    }

    fun logWorldWalkProgress(minutes: Int) {
        viewModelScope.launch {
            store.advanceWalkWorld(minutes)
            showToast("Explored Chaudhary World! +$minutes min walk progress.")
        }
    }

    fun catchCompanion(companionName: String) {
        viewModelScope.launch {
            store.completeTask("catch_companion", 1999)
            showToast("Caught $companionName! +1,999 Coins earned!")
        }
    }

    fun toggleFriend(playerId: String) {
        val player = uiState.value.onlinePlayers.firstOrNull { it.id == playerId } ?: return
        viewModelScope.launch {
            val isNowFriend = store.toggleFriendId(playerId)
            if (isNowFriend) {
                store.completeTask("add_friend", 199)
                ensureFriendConversation(player)
                showToast("Added ${player.name}! Chat unlocked in Chats.")
            } else {
                showToast("Removed ${player.name} from friends.")
            }
        }
    }

    fun openOrStartFriendChat(player: OnlinePlayer) {
        viewModelScope.launch {
            store.addFriendId(player.id)
            store.completeTask("add_friend", 199)
            val convId = ensureFriendConversation(player)
            volatile.update { it.copy(currentTab = MainTab.CHAT, selectedChatId = convId) }
        }
    }

    fun addFriendByQuery(query: String): Boolean {
        val clean = query.trim()
        if (clean.isEmpty()) return false
        val match = uiState.value.onlinePlayers.firstOrNull {
            it.name.contains(clean, ignoreCase = true) ||
                it.playerCode.equals(clean, ignoreCase = true)
        }
        if (match != null) {
            viewModelScope.launch {
                store.addFriendId(match.id)
                store.completeTask("add_friend", 199)
                ensureFriendConversation(match)
                showToast("Added ${match.name} (${match.playerCode})! Chat unlocked.")
            }
            return true
        }
        showToast("No player found for \"$clean\". Try Aarohi, Spidey, or CW101.")
        return false
    }

    private fun ensureFriendConversation(player: OnlinePlayer): String {
        val convId = "chat_friend_${player.id}"
        volatile.update { state ->
            val exists = state.conversations.any { it.id == convId }
            if (exists) state else {
                val newConv = ChatConversation(
                    id = convId,
                    peerName = player.name,
                    lastMessage = "Hey! We're friends now in Chaudhary World!",
                    unreadCount = 1,
                    avatarColor = player.avatarColor,
                    badgeLabel = "Friend",
                    lastTime = "Now",
                    friendPlayerId = player.id,
                    messages = listOf(
                        ChatMessage(
                            id = "fm_${player.id}_1",
                            sender = player.name,
                            text = "Hey! Thanks for adding me in Chaudhary World! Ready to play Ludo or Jackaroo?",
                            time = "Now",
                            isMe = false
                        )
                    )
                )
                state.copy(conversations = state.conversations + newConv)
            }
        }
        return convId
    }

    fun claimWelcomeChatRedPacket() {
        viewModelScope.launch {
            val ts = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US)
                .format(java.util.Date())
            val claimedNow = store.claimWelcomeRedPacket(ts)
            if (claimedNow) {
                volatile.update { state ->
                    state.copy(
                        conversations = state.conversations.map { conv ->
                            if (conv.isOfficialWelcome) {
                                conv.copy(
                                    unreadCount = 0,
                                    lastMessage = "3M Gold Red Packet claimed ✓ Add friends to chat!",
                                    messages = conv.messages + ChatMessage(
                                        id = "cw_claimed_${System.currentTimeMillis()}",
                                        sender = "Chaudhary World",
                                        text = "Congratulations! 30,00,000 (3M) Free Gold Coins have been credited to your account. This one-time new member gift is now claimed — add friends to start chatting!",
                                        time = "Now",
                                        isMe = false
                                    )
                                )
                            } else conv
                        }
                    )
                }
                showToast("Claimed 30,00,000 (3M) Free Gold Coins!")
            } else {
                showToast("3M Gold Welcome Red Packet is first-time only (already claimed)!")
            }
        }
    }

    fun clearAllUnreadChats() {
        volatile.update { state ->
            state.copy(conversations = state.conversations.map { it.copy(unreadCount = 0) })
        }
        showToast("All chats marked as read")
    }

    fun joinDiscoverableGroup(group: DiscoverableGroup) {
        val convId = "chat_group_${group.id}"
        volatile.update { state ->
            val existing = state.conversations.firstOrNull { it.id == convId }
            val updated = if (existing != null) state.conversations else {
                state.conversations + ChatConversation(
                    id = convId,
                    peerName = group.name,
                    lastMessage = "${group.memberCount} members • Welcome to ${group.name}!",
                    unreadCount = 1,
                    avatarColor = group.accentColor,
                    badgeLabel = group.badge,
                    lastTime = "Now",
                    isGroup = true,
                    messages = listOf(
                        ChatMessage(
                            id = "gm_${group.id}_1",
                            sender = group.name,
                            text = "Welcome to ${group.name}! ${group.tagline}",
                            time = "Now",
                            isMe = false
                        )
                    )
                )
            }
            state.copy(conversations = updated, selectedChatId = convId)
        }
        showToast("Joined ${group.name}!")
    }

    fun createGroupChat(groupName: String, selectedFriendNames: List<String>) {
        val cleanName = groupName.trim().ifEmpty { "Chaudhary Squad" }
        val convId = "chat_group_${System.currentTimeMillis()}"
        val membersText = if (selectedFriendNames.isEmpty()) "You" else "You, ${selectedFriendNames.joinToString(", ")}"
        val newGroup = ChatConversation(
            id = convId,
            peerName = cleanName,
            lastMessage = "Group created ($membersText)",
            unreadCount = 0,
            avatarColor = Color(0xFF7C3AED),
            badgeLabel = "Group",
            lastTime = "Now",
            isGroup = true,
            messages = listOf(
                ChatMessage(
                    id = "cg_${System.currentTimeMillis()}",
                    sender = "Chaudhary World",
                    text = "$cleanName created! Members: $membersText",
                    time = "Now",
                    isMe = false
                )
            )
        )
        volatile.update { state ->
            state.copy(conversations = state.conversations + newGroup, selectedChatId = convId)
        }
        showToast("Group \"$cleanName\" created!")
    }

    fun toggleJoinClub(clubId: String) {
        volatile.update { state ->
            val updated = state.topPages.map { club ->
                if (club.id == clubId) club.copy(joined = !club.joined) else club
            }
            state.copy(topPages = updated)
        }
    }

    fun openFamilyHub(detailFamilyId: String? = null) {
        volatile.update { it.copy(showFamilyHub = true, selectedFamilyDetailId = detailFamilyId) }
    }

    fun closeFamilyHub() {
        volatile.update { it.copy(showFamilyHub = false, selectedFamilyDetailId = null) }
    }

    fun openFamilyDetail(familyId: String?) {
        volatile.update { it.copy(selectedFamilyDetailId = familyId) }
    }

    fun joinFamily(familyId: String) {
        val fam = uiState.value.families.firstOrNull { it.id == familyId } ?: return
        val playerName = uiState.value.profile.playerName
        viewModelScope.launch {
            store.joinFamily(familyId)
            volatile.update { st ->
                val cur = st.familyNewsExtras[familyId].orEmpty()
                val entry = FamilyNewsEntry("join_${System.currentTimeMillis()}", "$playerName joined ${fam.name} [${fam.sign}]!", "Just now")
                st.copy(familyNewsExtras = st.familyNewsExtras + (familyId to (listOf(entry) + cur)))
            }
            showToast(
                if (fam.joinPolicy == FamilyJoinPolicy.BY_APPROVAL)
                    "Joined ${fam.name} Family! Approval badge active."
                else "Welcome to ${fam.name} Chaudhary Family!"
            )
        }
    }

    fun leaveFamily() {
        viewModelScope.launch {
            store.leaveFamily()
            showToast("Left current Family")
        }
    }

    fun createFamily(
        name: String,
        sign: String,
        intro: String,
        policy: FamilyJoinPolicy,
        avatarImagePath: String,
        onCreated: (String) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanSign = sign.trim().uppercase().filter { it.isLetterOrDigit() }.take(8)
        if (cleanName.length < 2) {
            showToast("Enter a Family name (at least 2 letters)")
            return
        }
        if (cleanSign.length < 2) {
            showToast("Enter a Family Sign (2-8 letters or numbers)")
            return
        }
        val coins = uiState.value.profile.coins
        if (coins < FAMILY_CREATION_COST_COINS) {
            showToast("Need 50,000 Gold Coins to create a Family!")
            openShop(ShopTab.GOLD)
            return
        }
        val famId = ((100_000..999_999).random()).toString()
        val cleanIntro = intro.trim().ifEmpty {
            "Family rules\n1 Daily check-in & Family gifts\n2 Donate 50 Gold for weekly chest"
        }
        val leader = uiState.value.profile.playerName
        val newFamily = ChaudharyFamily(
            id = famId,
            name = cleanName,
            sign = cleanSign,
            level = 1,
            intro = cleanIntro,
            announcement = "Welcome to $cleanName [$cleanSign]! Chaudhary Family founded by $leader.",
            leaderName = leader,
            memberCount = 1,
            maxMembers = 120,
            weeklyRank = 99,
            activeness = 1_000L,
            activenessGoal = 100_000L,
            weeklyActiveness = 1_000L,
            joinPolicy = policy,
            accentColor = Color(0xFF7C3AED),
            avatarImagePath = avatarImagePath,
            isCustom = true
        )
        viewModelScope.launch {
            val ok = store.createFamilyTransaction(newFamily, FAMILY_CREATION_COST_COINS)
            if (!ok) {
                showToast("Need 50,000 Gold Coins to create a Family!")
                return@launch
            }
            val convId = "chat_family_$famId"
            val famChat = ChatConversation(
                id = convId,
                peerName = "$cleanName [$cleanSign]",
                lastMessage = "Family created by $leader!",
                unreadCount = 0,
                avatarColor = Color(0xFF7C3AED),
                badgeLabel = "Family",
                lastTime = "Now",
                isGroup = true,
                messages = listOf(
                    ChatMessage(
                        id = "fc_${System.currentTimeMillis()}",
                        sender = "Chaudhary World",
                        text = "Welcome to $cleanName ($cleanSign) Family group chat! ID: $famId",
                        time = "Now",
                        isMe = false
                    )
                )
            )
            volatile.update { st ->
                st.copy(
                    conversations = listOf(famChat) + st.conversations.filterNot { it.id == convId },
                    selectedFamilyDetailId = famId
                )
            }
            showToast("Family \"$cleanName\" [$cleanSign] created!")
            onCreated(famId)
        }
    }

    fun donateToFamily(familyId: String) {
        val fam = uiState.value.families.firstOrNull { it.id == familyId } ?: return
        val playerName = uiState.value.profile.playerName
        viewModelScope.launch {
            val ok = store.donateToFamilyTransaction(familyId, donateCoins = 50L, activenessGain = 500)
            if (!ok) {
                showToast("Need 50 Gold Coins to donate to Family!")
                return@launch
            }
            volatile.update { st ->
                val cur = st.familyNewsExtras[familyId].orEmpty()
                val entry = FamilyNewsEntry("don_${System.currentTimeMillis()}", "$playerName donated 50 Gold (+500 Activeness)", "Just now")
                st.copy(familyNewsExtras = st.familyNewsExtras + (familyId to (listOf(entry) + cur)))
            }
            showToast("Donated 50 Gold to ${fam.name}! +500 Activeness")
        }
    }

    fun updateFamilyAnnouncement(familyId: String, announcement: String) {
        val clean = announcement.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            store.updateFamilyAnnouncement(familyId, clean)
            volatile.update { st ->
                val cur = st.familyNewsExtras[familyId].orEmpty()
                val entry = FamilyNewsEntry("ann_${System.currentTimeMillis()}", "Announcement updated: $clean", "Just now")
                st.copy(familyNewsExtras = st.familyNewsExtras + (familyId to (listOf(entry) + cur)))
            }
            showToast("Family announcement updated!")
        }
    }

    fun openFamilyChat(family: ChaudharyFamily) {
        val convId = "chat_family_${family.id}"
        volatile.update { st ->
            val exists = st.conversations.any { it.id == convId }
            val updated = if (exists) st.conversations else {
                listOf(
                    ChatConversation(
                        id = convId,
                        peerName = "${family.name} [${family.sign}]",
                        lastMessage = "Welcome to ${family.name} Family Chat!",
                        unreadCount = 0,
                        avatarColor = family.accentColor,
                        badgeLabel = "Family",
                        lastTime = "Now",
                        isGroup = true,
                        messages = listOf(
                            ChatMessage(
                                id = "fcm_${family.id}",
                                sender = family.leaderName,
                                text = "Welcome to ${family.name} (${family.sign}) Family group chat!",
                                time = "Now",
                                isMe = false
                            )
                        )
                    )
                ) + st.conversations
            }
            st.copy(
                conversations = updated,
                selectedChatId = convId,
                currentTab = MainTab.CHAT,
                showFamilyHub = false,
                selectedFamilyDetailId = null
            )
        }
    }

    fun openChat(chatId: String) {
        volatile.update { state ->
            val updated = state.conversations.map { c ->
                if (c.id == chatId) c.copy(unreadCount = 0) else c
            }
            state.copy(selectedChatId = chatId, conversations = updated)
        }
    }

    fun closeChat() {
        volatile.update { it.copy(selectedChatId = null) }
    }

    fun sendChatMessage(chatId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val conv = uiState.value.conversations.firstOrNull { it.id == chatId }
        if (conv?.isOfficialWelcome == true) {
            showToast("Add a friend via + or Contacts to start chatting!")
            return
        }
        volatile.update { state ->
            val updated = state.conversations.map { c ->
                if (c.id == chatId) {
                    val newMsg = ChatMessage(
                        id = "cm_${System.currentTimeMillis()}",
                        sender = "You",
                        text = clean,
                        time = "Now",
                        isMe = true
                    )
                    c.copy(
                        lastMessage = clean,
                        lastTime = "Now",
                        messages = c.messages + newMsg
                    )
                } else c
            }
            state.copy(conversations = updated)
        }
    }

    fun postMoment(content: String, gameTag: String, imagePath: String = "") {
        val clean = content.trim()
        if (clean.isEmpty() && imagePath.isBlank()) return
        val author = uiState.value.profile.playerName
        val dateLabel = java.text.SimpleDateFormat("dd/MM", java.util.Locale.US)
            .format(java.util.Date())
        val newPost = MomentPost(
            id = "m_${System.currentTimeMillis()}",
            author = author,
            avatarColor = Color(0xFFFF4D9E),
            timeAgo = dateLabel,
            content = clean.ifBlank { "Shared a photo moment!" },
            gameTag = gameTag,
            likes = 0,
            likedByMe = false,
            imagePath = imagePath
        )
        viewModelScope.launch {
            store.addMomentPost(newPost)
            store.completeTask("post_moment", 199)
            showToast("Moment posted to Chaudhary World!")
        }
    }

    fun toggleLikeMoment(momentId: String) {
        val name = uiState.value.profile.playerName
        viewModelScope.launch {
            store.toggleLikeMoment(momentId, name)
        }
    }

    fun addMomentComment(momentId: String, commentText: String) {
        val clean = commentText.trim()
        if (clean.isEmpty()) return
        val author = uiState.value.profile.playerName.substringBefore(" ")
        viewModelScope.launch {
            store.addMomentComment(momentId, "$author: $clean")
        }
    }

    fun deleteMoment(momentId: String) {
        viewModelScope.launch {
            store.deleteMomentPost(momentId)
            showToast("Moment deleted.")
        }
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            store.setPlayerName(name)
            showToast("Profile name updated!")
        }
    }

    fun equipFrame(frame: String) {
        viewModelScope.launch {
            store.equipFrame(frame)
            showToast("Equipped $frame avatar frame!")
        }
    }

    fun equipEntrance(entrance: String) {
        viewModelScope.launch {
            store.equipEntrance(entrance)
            showToast("Equipped $entrance entrance effect!")
        }
    }

    fun openProfileSubPage(page: ProfileSubPage, fromSettings: Boolean = false) {
        volatile.update { it.copy(profileSubPage = page, profileSubReturnToSettings = fromSettings) }
    }

    fun navigateBackFromProfileSubPage() {
        volatile.update { state ->
            val next = when (state.profileSubPage) {
                ProfileSubPage.PRIVACY -> ProfileSubPage.SETTINGS
                ProfileSubPage.EDIT_PROFILE -> if (state.profileSubReturnToSettings) ProfileSubPage.SETTINGS else ProfileSubPage.MAIN
                ProfileSubPage.SETTINGS -> ProfileSubPage.MAIN
                ProfileSubPage.MAIN -> ProfileSubPage.MAIN
            }
            state.copy(profileSubPage = next)
        }
    }

    fun updateProfileStringField(fieldKey: String, value: String, toastMessage: String? = null) {
        viewModelScope.launch {
            store.updateProfileString(fieldKey, value)
            if (toastMessage != null) showToast(toastMessage)
        }
    }

    fun updateProfileBoolSetting(fieldKey: String, value: Boolean, toastMessage: String? = null) {
        viewModelScope.launch {
            store.updateProfileBool(fieldKey, value)
            if (toastMessage != null) showToast(toastMessage)
        }
    }

    fun toggleProfileTag(tag: String) {
        viewModelScope.launch {
            store.toggleProfileTag(tag)
        }
    }

    fun savePickedAvatarUri(uri: android.net.Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val savedPath = runCatching {
                val app = getApplication<Application>()
                val outFile = java.io.File(app.filesDir, "cw_avatar.jpg")
                app.contentResolver.openInputStream(uri)?.use { input ->
                    val bmp = android.graphics.BitmapFactory.decodeStream(input)
                    if (bmp != null) {
                        val size = minOf(bmp.width, bmp.height)
                        val x = (bmp.width - size) / 2
                        val y = (bmp.height - size) / 2
                        val cropped = android.graphics.Bitmap.createBitmap(bmp, x, y, size, size)
                        val scaled = android.graphics.Bitmap.createScaledBitmap(cropped, 384, 384, true)
                        java.io.FileOutputStream(outFile).use { fos ->
                            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, fos)
                        }
                        outFile.absolutePath + "?t=" + System.currentTimeMillis()
                    } else null
                }
            }.getOrNull()
            if (savedPath != null) {
                store.updateProfileString("avatar_path", savedPath)
                showToast("Avatar photo updated!")
            } else {
                showToast("Could not load selected photo.")
            }
        }
    }

    fun openCpLife() {
        volatile.update { it.copy(showCpLife = true) }
    }

    fun closeCpLife() {
        volatile.update { it.copy(showCpLife = false) }
    }

    fun boostGuardWithGift(playerId: String, gift: CpGiftOption) {
        val player = uiState.value.onlinePlayers.firstOrNull { it.id == playerId } ?: return
        viewModelScope.launch {
            val next = store.boostGuardPoints(
                playerId = player.id,
                baseGuardPoints = player.guardPoints,
                guardGain = gift.guardGain,
                coinCost = gift.coinCost
            )
            if (next != null) {
                store.completeTask("send_gift", 199)
                showToast("Sent ${gift.name} to ${player.name}! Guard Pts: $next")
            } else {
                showToast("Not enough coins for ${gift.name} (${gift.coinCost} coins).")
            }
        }
    }

    fun proposeCpWithRingAndGift(playerId: String, ringId: String, gift: CpGiftOption) {
        val state = uiState.value
        val player = state.onlinePlayers.firstOrNull { it.id == playerId } ?: return
        if (!player.isFriend) {
            showToast("Add ${player.name} as a friend first to propose CP!")
            return
        }
        if (player.guardPoints < 5000) {
            showToast("Need 5,000 Guard Pts with ${player.name} (currently ${player.guardPoints})!")
            return
        }
        val ring = ChaudharyRingsCatalog.firstOrNull { it.id == ringId } ?: return
        if (ring.id !in state.profile.ownedRings) {
            showToast("Own a Ring first to propose CP!")
            return
        }
        viewModelScope.launch {
            val ts = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US)
                .format(java.util.Date())
            val ok = store.proposeCpWithRingAndGift(
                playerId = player.id,
                playerName = player.name,
                ringId = ring.id,
                ringName = ring.name,
                gift = gift,
                timestampLabel = ts
            )
            if (ok) {
                store.completeTask("send_gift", 199)
                showToast("CP Confirmed! ${player.name} accepted your ${ring.name} + ${gift.name}!")
            } else {
                showToast("Need ${gift.coinCost} coins & ${ring.name} in inventory.")
            }
        }
    }

    fun dissolveCp() {
        viewModelScope.launch {
            store.dissolveCp()
            showToast("CP status ended.")
        }
    }

    fun openMyPages() {
        volatile.update { it.copy(showMyPages = true) }
    }

    fun closeMyPages() {
        volatile.update { it.copy(showMyPages = false) }
    }

    fun openMyStats() {
        volatile.update { it.copy(showMyStats = true) }
    }

    fun closeMyStats() {
        volatile.update { it.copy(showMyStats = false) }
    }

    fun openMomentsOverlay() {
        volatile.update { it.copy(showMomentsOverlay = true) }
    }

    fun closeMomentsOverlay() {
        volatile.update { it.copy(showMomentsOverlay = false) }
    }

    fun createUserPage(
        name: String,
        about: String,
        themeId: String,
        sticker: String,
        coverImagePath: String
    ) {
        viewModelScope.launch {
            val ts = java.text.SimpleDateFormat("dd MMM", java.util.Locale.US)
                .format(java.util.Date())
            val created = store.createUserPage(
                name = name,
                about = about,
                themeId = themeId,
                sticker = sticker,
                coverImagePath = coverImagePath,
                createdLabel = ts
            )
            if (created) {
                showToast("Page \"${name.trim().ifEmpty { "My Story Page" }}\" created!")
            } else {
                showToast("You can have up to 3 pages.")
            }
        }
    }

    fun addPageStory(pageId: String, storyText: String) {
        viewModelScope.launch {
            store.addPageStory(pageId, storyText)
            showToast("Story added to your page!")
        }
    }

    fun deleteUserPage(pageId: String) {
        viewModelScope.launch {
            store.deleteUserPage(pageId)
            showToast("Page deleted.")
        }
    }

    fun savePickedImageToAppStorage(uri: android.net.Uri, prefix: String, onSaved: (String) -> Unit) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val savedPath = runCatching {
                val app = getApplication<Application>()
                val outFile = java.io.File(app.filesDir, "${prefix}_${System.currentTimeMillis()}.jpg")
                app.contentResolver.openInputStream(uri)?.use { input ->
                    val bmp = android.graphics.BitmapFactory.decodeStream(input)
                    if (bmp != null) {
                        val maxDim = 900
                        val scale = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height, 1f)
                        val scaled = if (scale < 1f) {
                            android.graphics.Bitmap.createScaledBitmap(
                                bmp,
                                (bmp.width * scale).toInt().coerceAtLeast(1),
                                (bmp.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        } else bmp
                        java.io.FileOutputStream(outFile).use { fos ->
                            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, fos)
                        }
                        outFile.absolutePath
                    } else null
                }
            }.getOrNull()
            if (savedPath != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    onSaved(savedPath)
                }
            } else {
                showToast("Could not load selected image.")
            }
        }
    }

    fun showToast(message: String) {
        volatile.update { it.copy(statusBannerMessage = message) }
        viewModelScope.launch {
            delay(2600)
            volatile.update { state ->
                if (state.statusBannerMessage == message) state.copy(statusBannerMessage = null) else state
            }
        }
    }
}

private fun defaultRooms(): List<VoiceRoom> = listOf(
    VoiceRoom(
        id = "room_support",
        title = "TOP-UP ISSUE SUPPORT",
        hostName = "HelpDesk",
        tag = "Support",
        isHot = false,
        listeners = 18,
        featuredGame = GameId.CHESS,
        accentColor = Color(0xFF334155),
        seats = listOf("HelpDesk", "Mod", "Open", "Open", "Open", "Open"),
        category = RoomCategory.ONLINE,
        isJoined = true,
        badgeLabel = null
    ),
    VoiceRoom(
        id = "room_pookie",
        title = "Pookie 💕 Kiddo",
        hostName = "Kiddo",
        tag = "Chill",
        isHot = false,
        listeners = 14,
        featuredGame = GameId.OH_MY_CARD,
        accentColor = Color(0xFFEC4899),
        seats = listOf("Kiddo", "Pookie", "Aryan", "Open", "Open", "Open"),
        category = RoomCategory.ONLINE,
        isJoined = false,
        badgeLabel = null
    ),
    VoiceRoom(
        id = "room_sarfira",
        title = "SARFIRA",
        hostName = "Sarfira",
        tag = "VIP",
        isHot = true,
        listeners = 11,
        featuredGame = GameId.WHOS_THE_SPY,
        accentColor = Color(0xFF6366F1),
        seats = listOf("Sarfira", "Kabir", "Riya", "Open", "Open", "Open"),
        category = RoomCategory.ONLINE,
        isJoined = false,
        badgeLabel = "VIP"
    ),
    VoiceRoom(
        id = "room_gvb",
        title = "Girl vs boys ❤️💙",
        hostName = "JAAT",
        tag = "PK",
        isHot = true,
        listeners = 8,
        featuredGame = GameId.MIC_GRAB,
        accentColor = Color(0xFF3B82F6),
        seats = listOf("JAAT", "Vinasha", "Sid", "Meera", "Open", "Open"),
        category = RoomCategory.EVENTS,
        isJoined = true,
        badgeLabel = "PK"
    ),
    VoiceRoom(
        id = "room_vibes",
        title = "✨ vibes 🫶❤️",
        hostName = "Vibes",
        tag = "Music",
        isHot = false,
        listeners = 8,
        featuredGame = GameId.MIC_GRAB,
        accentColor = Color(0xFF8B5CF6),
        seats = listOf("Vibes", "Neha", "Open", "Open", "Open", "Open"),
        category = RoomCategory.ONLINE,
        isJoined = false,
        badgeLabel = null
    ),
    VoiceRoom(
        id = "room_tag10",
        title = "Tag 10 second",
        hostName = "Pathan",
        tag = "Party",
        isHot = false,
        listeners = 7,
        featuredGame = GameId.LUDO,
        accentColor = Color(0xFFEA580C),
        seats = listOf("Pathan", "Spidey", "Open", "Open", "Open", "Open"),
        category = RoomCategory.GAMES,
        isJoined = false,
        badgeLabel = null
    ),
    VoiceRoom(
        id = "room_1",
        title = "Chaudhary Royal Lounge",
        hostName = "Prashant",
        tag = "Club",
        isHot = true,
        listeners = 109,
        featuredGame = GameId.WHOS_THE_SPY,
        accentColor = Color(0xFFFF4D9E),
        seats = listOf("Prashant", "Kajuu", "Sid", "Vinasha", "Rohan", "Open"),
        category = RoomCategory.JOINED,
        isJoined = true,
        badgeLabel = "HOT"
    ),
    VoiceRoom(
        id = "room_3",
        title = "Gifting PK & Jackaroo Arena",
        hostName = "JAAT",
        tag = "Arena",
        isHot = true,
        listeners = 64,
        featuredGame = GameId.JACKAROO,
        accentColor = Color(0xFFF6C343),
        seats = listOf("JAAT", "Abhii", "Dev", "Meera", "Open", "Open"),
        category = RoomCategory.GAMES,
        isJoined = false,
        badgeLabel = "GAME"
    ),
    VoiceRoom(
        id = "room_4",
        title = "8-Ball Pool & Grandmaster Chess",
        hostName = "Kabir",
        tag = "Club",
        isHot = false,
        listeners = 28,
        featuredGame = GameId.POOL,
        accentColor = Color(0xFF22C55E),
        seats = listOf("Kabir", "Neha", "Open", "Open", "Open", "Open"),
        category = RoomCategory.GAMES,
        isJoined = false,
        badgeLabel = "SKILL"
    )
)

private fun defaultPlayers(): List<OnlinePlayer> = listOf(
    OnlinePlayer("p1", "Aarohi", "In a room", Color(0xFFEC4899), isFriend = false, playerCode = "CW101", guardPoints = 5280, distanceKm = "0.6 km"),
    OnlinePlayer("p2", "Chaudhary Saab", "Online", Color(0xFFF59E0B), isFriend = false, playerCode = "CW102", guardPoints = 8632, distanceKm = "1.1 km"),
    OnlinePlayer("p3", "Spidey", "In a room", Color(0xFFEF4444), isFriend = false, playerCode = "CW103", guardPoints = 4650, distanceKm = "1.5 km"),
    OnlinePlayer("p4", "Vinasha", "In a room", Color(0xFFDB2777), isFriend = false, playerCode = "CW104", guardPoints = 2600, distanceKm = "2.1 km"),
    OnlinePlayer("p5", "Abhii Rajput", "In a room", Color(0xFF3B82F6), isFriend = false, playerCode = "CW105", guardPoints = 1450, distanceKm = "2.4 km"),
    OnlinePlayer("p6", "Sid", "In a room", Color(0xFF8B5CF6), isFriend = false, playerCode = "CW106", guardPoints = 950, distanceKm = "2.9 km"),
    OnlinePlayer("p7", "Karan", "Playing Ludo", Color(0xFF10B981), isFriend = false, playerCode = "CW107", guardPoints = 520, distanceKm = "3.4 km"),
    OnlinePlayer("p8", "Riya", "In Jackaroo", Color(0xFF6366F1), isFriend = false, playerCode = "CW108", guardPoints = 3800, distanceKm = "3.9 km")
)

private fun defaultTopPages(): List<TopPageClub> = listOf(
    TopPageClub(
        id = "club_1",
        name = "Chaudhary World",
        followersLabel = "60k followers",
        tagline = "Official hub for tournaments, rewards & VIP drops",
        badgeText = "CW",
        accentColor = Color(0xFFF6C343),
        joined = true
    ),
    TopPageClub(
        id = "club_2",
        name = "Announcements",
        followersLabel = "1.3k followers",
        tagline = "Patch notes, Jackaroo leagues & daily chest bonuses",
        badgeText = "LIVE",
        accentColor = Color(0xFF22C55E),
        joined = false
    ),
    TopPageClub(
        id = "club_3",
        name = "Royal Club",
        followersLabel = "386 followers",
        tagline = "Pool, Chess & Astra weekend championships",
        badgeText = "VIP",
        accentColor = Color(0xFF9E6BFF),
        joined = false
    )
)

private fun defaultConversations(): List<ChatConversation> = listOf(
    ChatConversation(
        id = "chat_chaudhary_world",
        peerName = "Chaudhary World",
        lastMessage = "🎁 Open to claim your 3M Gold Free Red Packet!",
        unreadCount = 1,
        avatarColor = Color(0xFF7C3AED),
        badgeLabel = "Official",
        lastTime = "Now",
        isOfficialWelcome = true,
        messages = listOf(
            ChatMessage(
                id = "cw_m1",
                sender = "Chaudhary World",
                text = "Welcome to Chaudhary World! Open the gift below to claim 3,000,000 (3M) Free Gold Coins. After claiming, add friends via + or Contacts to chat with other players!",
                time = "Today",
                isMe = false
            ),
            ChatMessage(
                id = "cw_m2",
                sender = "Chaudhary World",
                text = "New Member 3M Gold Welcome Red Packet",
                time = "Today",
                isMe = false,
                welcomeRedPacketCoins = 3_000_000L
            )
        )
    )
)

private fun defaultRoomMessages(): List<RoomChatEntry> = listOf(
    RoomChatEntry("rm1", "Chaudhary World", "Voice room connected cleanly.", isSystem = true)
)
