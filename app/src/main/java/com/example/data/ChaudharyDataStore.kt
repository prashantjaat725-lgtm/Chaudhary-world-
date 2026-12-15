package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chaudhary_world_prefs")

data class PersistedProfile(
    val coins: Long = 50_200L,
    val playerName: String = "Prashant Chaudhary",
    val vipLevel: Int = 6,
    val vipPoints: Long = 140_000L,
    val vipDaysRemaining: Int = 6,
    val lastVipDailyCoinsEpochDay: Long = -1L,
    val claimedLoginDay: Int = 0,
    val lastLoginClaimEpochDay: Long = -1L,
    val completedTasks: Set<String> = setOf("add_friend", "send_gift", "receive_gift", "post_moment", "spend_vr", "daily_login"),
    val walkWorldMinutes: Int = 0,
    val vrMinutes: Int = 30,
    val claimedChests: Set<String> = emptySet(),
    val equippedFrame: String = "Chaudhary",
    val equippedEntrance: String = "Hoverboard",
    val unlockedFrames: Set<String> = setOf("Classic", "Chaudhary"),
    val unlockedEntrances: Set<String> = setOf("Hoverboard"),
    val ownedRings: Set<String> = emptySet(),
    val equippedRingId: String = "",
    val ownedRedPackets: Map<String, Int> = emptyMap(),
    val purchaseHistory: List<PurchaseRecord> = emptyList(),
    val hasClaimedWelcomeRedPacket: Boolean = false,
    val friendIds: Set<String> = emptySet(),
    val handle: String = "@Prashantjaat007",
    val userId: String = "60036895",
    val gender: String = "Male",
    val birthday: String = "2007/07/23",
    val region: String = "India",
    val signature: String = "come back jaldi hoga",
    val priceTag: String = "1 Flower",
    val titleTag: String = "Voice King",
    val level: Int = 39,
    val avatarPath: String = "",
    val profileTags: Set<String> = setOf("Chill Player", "Funny"),
    val language: String = "English",
    val notificationsEnabled: Boolean = true,
    val appSoundsEnabled: Boolean = true,
    val photoProtection: Boolean = true,
    val parentalControl: Boolean = false,
    val privacyOnlineStatus: String = "Everyone",
    val privacyStats: String = "Everyone",
    val privacyVoiceRoom: String = "Everyone",
    val hideLocationInfo: Boolean = false,
    val doNotRecommendMe: Boolean = false,
    val postsCannotBeShared: Boolean = false,
    val joinApprovalForInvites: Boolean = false,
    val incognitoVisit: Boolean = false,
    val hideRecentGifts: Boolean = false,
    val hideGuardianBoard: Boolean = false,
    val cpPartnerId: String = "",
    val cpPartnerName: String = "",
    val cpRingId: String = "",
    val guardPointsMap: Map<String, Int> = emptyMap(),
    val userPages: List<UserPage> = emptyList(),
    val gameStatsMap: Map<String, GameStatRecord> = emptyMap(),
    val recentMatches: List<RecentMatchRecord> = emptyList(),
    val moments: List<MomentPost> = emptyList(),
    val ownedPackageGifts: Map<String, Int> = DefaultPackageGiftQuantities,
    val joinedFamilyId: String = "",
    val customFamilies: List<ChaudharyFamily> = emptyList(),
    val familyActivenessBoostMap: Map<String, Int> = emptyMap(),
    val familyAnnouncementsMap: Map<String, String> = emptyMap()
)

class ChaudharyDataStore(private val context: Context) {

    private object Keys {
        val COINS = longPreferencesKey("coins")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val VIP_LEVEL = intPreferencesKey("vip_level")
        val VIP_POINTS = longPreferencesKey("vip_points")
        val VIP_DAYS_REMAINING = intPreferencesKey("vip_days_remaining")
        val LAST_VIP_COINS_EPOCH = longPreferencesKey("last_vip_coins_epoch")
        val CLAIMED_LOGIN_DAY = intPreferencesKey("claimed_login_day")
        val LAST_LOGIN_EPOCH_DAY = longPreferencesKey("last_login_epoch_day")
        val COMPLETED_TASKS = stringSetPreferencesKey("completed_tasks")
        val WALK_WORLD_MINUTES = intPreferencesKey("walk_world_minutes")
        val VR_MINUTES = intPreferencesKey("vr_minutes")
        val CLAIMED_CHESTS = stringSetPreferencesKey("claimed_chests")
        val EQUIPPED_FRAME = stringPreferencesKey("equipped_frame")
        val EQUIPPED_ENTRANCE = stringPreferencesKey("equipped_entrance")
        val UNLOCKED_FRAMES = stringSetPreferencesKey("unlocked_frames")
        val UNLOCKED_ENTRANCES = stringSetPreferencesKey("unlocked_entrances")
        val OWNED_RINGS = stringSetPreferencesKey("owned_rings")
        val EQUIPPED_RING_ID = stringPreferencesKey("equipped_ring_id")
        val OWNED_RED_PACKETS = stringPreferencesKey("owned_red_packets")
        val PURCHASE_HISTORY = stringPreferencesKey("purchase_history")
        val WELCOME_RED_PACKET_CLAIMED = booleanPreferencesKey("welcome_red_packet_claimed")
        val FRIEND_IDS = stringSetPreferencesKey("friend_ids")

        val HANDLE = stringPreferencesKey("profile_handle")
        val USER_ID = stringPreferencesKey("profile_user_id")
        val GENDER = stringPreferencesKey("profile_gender")
        val BIRTHDAY = stringPreferencesKey("profile_birthday")
        val REGION = stringPreferencesKey("profile_region")
        val SIGNATURE = stringPreferencesKey("profile_signature")
        val PRICE_TAG = stringPreferencesKey("profile_price_tag")
        val TITLE_TAG = stringPreferencesKey("profile_title_tag")
        val AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
        val PROFILE_TAGS = stringSetPreferencesKey("profile_tags")
        val LANGUAGE = stringPreferencesKey("setting_language")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("setting_notifications")
        val APP_SOUNDS_ENABLED = booleanPreferencesKey("setting_app_sounds")
        val PHOTO_PROTECTION = booleanPreferencesKey("setting_photo_protection")
        val PARENTAL_CONTROL = booleanPreferencesKey("setting_parental_control")
        val PRIVACY_ONLINE = stringPreferencesKey("privacy_online_status")
        val PRIVACY_STATS = stringPreferencesKey("privacy_stats")
        val PRIVACY_VOICE_ROOM = stringPreferencesKey("privacy_voice_room")
        val HIDE_LOCATION = booleanPreferencesKey("privacy_hide_location")
        val DO_NOT_RECOMMEND = booleanPreferencesKey("privacy_do_not_recommend")
        val POSTS_NO_SHARE = booleanPreferencesKey("privacy_posts_no_share")
        val JOIN_APPROVAL = booleanPreferencesKey("privacy_join_approval")
        val INCOGNITO_VISIT = booleanPreferencesKey("privacy_incognito_visit")
        val HIDE_RECENT_GIFTS = booleanPreferencesKey("privacy_hide_gifts")
        val HIDE_GUARDIAN_BOARD = booleanPreferencesKey("privacy_hide_guardian")
        val CP_PARTNER_ID = stringPreferencesKey("cp_partner_id")
        val CP_PARTNER_NAME = stringPreferencesKey("cp_partner_name")
        val CP_RING_ID = stringPreferencesKey("cp_ring_id")
        val GUARD_POINTS_MAP = stringPreferencesKey("guard_points_map")
        val USER_PAGES = stringPreferencesKey("user_pages")
        val GAME_STATS = stringPreferencesKey("game_stats")
        val RECENT_MATCHES = stringPreferencesKey("recent_matches")
        val MOMENTS_LIST = stringPreferencesKey("moments_list")
        val OWNED_PACKAGE_GIFTS = stringPreferencesKey("owned_package_gifts")
        val JOINED_FAMILY_ID = stringPreferencesKey("joined_family_id")
        val CUSTOM_FAMILIES = stringPreferencesKey("custom_families")
        val FAMILY_ACTIVENESS_MAP = stringPreferencesKey("family_activeness_map")
        val FAMILY_ANNOUNCEMENTS_MAP = stringPreferencesKey("family_announcements_map")
    }

    val profileFlow: Flow<PersistedProfile> = context.dataStore.data.map { prefs ->
        PersistedProfile(
            coins = prefs[Keys.COINS] ?: 50_200L,
            playerName = prefs[Keys.PLAYER_NAME] ?: "Prashant Chaudhary",
            vipLevel = prefs[Keys.VIP_LEVEL] ?: 6,
            vipPoints = prefs[Keys.VIP_POINTS] ?: 140_000L,
            vipDaysRemaining = prefs[Keys.VIP_DAYS_REMAINING] ?: 6,
            lastVipDailyCoinsEpochDay = prefs[Keys.LAST_VIP_COINS_EPOCH] ?: -1L,
            claimedLoginDay = prefs[Keys.CLAIMED_LOGIN_DAY] ?: 0,
            lastLoginClaimEpochDay = prefs[Keys.LAST_LOGIN_EPOCH_DAY] ?: -1L,
            completedTasks = prefs[Keys.COMPLETED_TASKS] ?: setOf(
                "add_friend", "send_gift", "receive_gift", "post_moment", "spend_vr", "daily_login"
            ),
            walkWorldMinutes = prefs[Keys.WALK_WORLD_MINUTES] ?: 0,
            vrMinutes = prefs[Keys.VR_MINUTES] ?: 30,
            claimedChests = prefs[Keys.CLAIMED_CHESTS] ?: emptySet(),
            equippedFrame = prefs[Keys.EQUIPPED_FRAME] ?: "Chaudhary",
            equippedEntrance = prefs[Keys.EQUIPPED_ENTRANCE] ?: "Hoverboard",
            unlockedFrames = prefs[Keys.UNLOCKED_FRAMES] ?: setOf("Classic", "Chaudhary"),
            unlockedEntrances = prefs[Keys.UNLOCKED_ENTRANCES] ?: setOf("Hoverboard"),
            ownedRings = prefs[Keys.OWNED_RINGS] ?: emptySet(),
            equippedRingId = prefs[Keys.EQUIPPED_RING_ID] ?: "",
            ownedRedPackets = decodePacketMap(prefs[Keys.OWNED_RED_PACKETS]),
            purchaseHistory = decodeHistory(prefs[Keys.PURCHASE_HISTORY]),
            hasClaimedWelcomeRedPacket = prefs[Keys.WELCOME_RED_PACKET_CLAIMED] ?: false,
            friendIds = prefs[Keys.FRIEND_IDS] ?: emptySet(),
            handle = prefs[Keys.HANDLE] ?: "@Prashantjaat007",
            userId = prefs[Keys.USER_ID] ?: "60036895",
            gender = prefs[Keys.GENDER] ?: "Male",
            birthday = prefs[Keys.BIRTHDAY] ?: "2007/07/23",
            region = prefs[Keys.REGION] ?: "India",
            signature = prefs[Keys.SIGNATURE] ?: "come back jaldi hoga",
            priceTag = prefs[Keys.PRICE_TAG] ?: "1 Flower",
            titleTag = prefs[Keys.TITLE_TAG] ?: "Voice King",
            level = 39,
            avatarPath = prefs[Keys.AVATAR_PATH] ?: "",
            profileTags = prefs[Keys.PROFILE_TAGS] ?: setOf("Chill Player", "Funny"),
            language = prefs[Keys.LANGUAGE] ?: "English",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            appSoundsEnabled = prefs[Keys.APP_SOUNDS_ENABLED] ?: true,
            photoProtection = prefs[Keys.PHOTO_PROTECTION] ?: true,
            parentalControl = prefs[Keys.PARENTAL_CONTROL] ?: false,
            privacyOnlineStatus = prefs[Keys.PRIVACY_ONLINE] ?: "Everyone",
            privacyStats = prefs[Keys.PRIVACY_STATS] ?: "Everyone",
            privacyVoiceRoom = prefs[Keys.PRIVACY_VOICE_ROOM] ?: "Everyone",
            hideLocationInfo = prefs[Keys.HIDE_LOCATION] ?: false,
            doNotRecommendMe = prefs[Keys.DO_NOT_RECOMMEND] ?: false,
            postsCannotBeShared = prefs[Keys.POSTS_NO_SHARE] ?: false,
            joinApprovalForInvites = prefs[Keys.JOIN_APPROVAL] ?: false,
            incognitoVisit = prefs[Keys.INCOGNITO_VISIT] ?: false,
            hideRecentGifts = prefs[Keys.HIDE_RECENT_GIFTS] ?: false,
            hideGuardianBoard = prefs[Keys.HIDE_GUARDIAN_BOARD] ?: false,
            cpPartnerId = prefs[Keys.CP_PARTNER_ID] ?: "",
            cpPartnerName = prefs[Keys.CP_PARTNER_NAME] ?: "",
            cpRingId = prefs[Keys.CP_RING_ID] ?: "",
            guardPointsMap = decodePacketMap(prefs[Keys.GUARD_POINTS_MAP]),
            userPages = decodeUserPages(prefs[Keys.USER_PAGES]),
            gameStatsMap = decodeGameStats(prefs[Keys.GAME_STATS]),
            recentMatches = decodeRecentMatches(prefs[Keys.RECENT_MATCHES]),
            moments = decodeMoments(prefs[Keys.MOMENTS_LIST]),
            ownedPackageGifts = prefs[Keys.OWNED_PACKAGE_GIFTS]?.let { decodePacketMap(it) } ?: DefaultPackageGiftQuantities,
            joinedFamilyId = prefs[Keys.JOINED_FAMILY_ID] ?: "",
            customFamilies = decodeCustomFamilies(prefs[Keys.CUSTOM_FAMILIES]),
            familyActivenessBoostMap = decodePacketMap(prefs[Keys.FAMILY_ACTIVENESS_MAP]),
            familyAnnouncementsMap = decodeStringMap(prefs[Keys.FAMILY_ANNOUNCEMENTS_MAP])
        )
    }

    suspend fun addCoins(delta: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 50_200L
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0L)
        }
    }

    suspend fun sendGiftTransaction(
        gift: GiftCatalogItem,
        comboCount: Int,
        luckyCoinBonus: Long
    ): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val userVip = prefs[Keys.VIP_LEVEL] ?: 6
            if (gift.requiredVip > 0 && userVip < gift.requiredVip) {
                return@edit
            }
            if (gift.tab == GiftTrayTab.PACKAGE) {
                val bag = (prefs[Keys.OWNED_PACKAGE_GIFTS]?.let { decodePacketMap(it) } ?: DefaultPackageGiftQuantities).toMutableMap()
                val have = bag[gift.id] ?: 0
                if (have < comboCount) return@edit
                bag[gift.id] = (have - comboCount).coerceAtLeast(0)
                prefs[Keys.OWNED_PACKAGE_GIFTS] = encodePacketMap(bag)
                val currentCoins = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = currentCoins + luckyCoinBonus
                success = true
            } else {
                val totalCost = gift.price * comboCount.toLong()
                val currentCoins = prefs[Keys.COINS] ?: 50_200L
                if (currentCoins < totalCost) return@edit
                prefs[Keys.COINS] = (currentCoins - totalCost + luckyCoinBonus).coerceAtLeast(0L)
                success = true
            }
        }
        return success
    }

    suspend fun setPlayerName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = name.trim().ifEmpty { "Prashant Chaudhary" }
        }
    }

    suspend fun claimDailyLogin(day: Int, epochDay: Long, rewardCoins: Long, bonusTitle: String, bonusType: String, secondaryTitle: String?) {
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 50_200L
            prefs[Keys.COINS] = currentCoins + rewardCoins
            prefs[Keys.CLAIMED_LOGIN_DAY] = day
            prefs[Keys.LAST_LOGIN_EPOCH_DAY] = epochDay
            val tasks = (prefs[Keys.COMPLETED_TASKS] ?: setOf(
                "add_friend", "send_gift", "receive_gift", "post_moment", "spend_vr", "daily_login"
            )).toMutableSet()
            tasks.add("daily_login")
            prefs[Keys.COMPLETED_TASKS] = tasks

            if (bonusType.contains("frame", ignoreCase = true)) {
                val frames = (prefs[Keys.UNLOCKED_FRAMES] ?: setOf("Classic", "Chaudhary")).toMutableSet()
                frames.add(bonusTitle)
                prefs[Keys.UNLOCKED_FRAMES] = frames
                prefs[Keys.EQUIPPED_FRAME] = bonusTitle
            }
            if (bonusType.contains("Entrance", ignoreCase = true) || secondaryTitle != null) {
                val entrances = (prefs[Keys.UNLOCKED_ENTRANCES] ?: setOf("Hoverboard")).toMutableSet()
                if (bonusType.contains("Entrance", ignoreCase = true)) {
                    entrances.add(bonusTitle)
                    prefs[Keys.EQUIPPED_ENTRANCE] = bonusTitle
                }
                if (secondaryTitle != null) {
                    entrances.add(secondaryTitle)
                    prefs[Keys.EQUIPPED_ENTRANCE] = secondaryTitle
                }
                prefs[Keys.UNLOCKED_ENTRANCES] = entrances
            }
        }
    }

    suspend fun completeTask(taskId: String, rewardCoins: Int) {
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.COMPLETED_TASKS] ?: setOf(
                "add_friend", "send_gift", "receive_gift", "post_moment", "spend_vr", "daily_login"
            )
            if (taskId !in existing) {
                prefs[Keys.COMPLETED_TASKS] = existing + taskId
                val current = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = current + rewardCoins
            }
        }
    }

    suspend fun advanceWalkWorld(minutesToAdd: Int) {
        context.dataStore.edit { prefs ->
            val currentMin = prefs[Keys.WALK_WORLD_MINUTES] ?: 0
            val nextMin = (currentMin + minutesToAdd).coerceAtMost(30)
            prefs[Keys.WALK_WORLD_MINUTES] = nextMin
            if (nextMin >= 30) {
                val existing = prefs[Keys.COMPLETED_TASKS] ?: setOf(
                    "add_friend", "send_gift", "receive_gift", "post_moment", "spend_vr", "daily_login"
                )
                if ("walk_world" !in existing) {
                    prefs[Keys.COMPLETED_TASKS] = existing + "walk_world"
                    val current = prefs[Keys.COINS] ?: 50_200L
                    prefs[Keys.COINS] = current + 999L
                }
            }
        }
    }

    suspend fun claimMilestoneChest(chestKey: String, coinsReward: Long) {
        context.dataStore.edit { prefs ->
            val claimed = prefs[Keys.CLAIMED_CHESTS] ?: emptySet()
            if (chestKey !in claimed) {
                prefs[Keys.CLAIMED_CHESTS] = claimed + chestKey
                val current = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = current + coinsReward
            }
        }
    }

    suspend fun equipFrame(frame: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EQUIPPED_FRAME] = frame
        }
    }

    suspend fun equipEntrance(entrance: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EQUIPPED_ENTRANCE] = entrance
        }
    }

    suspend fun equipRing(ringId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EQUIPPED_RING_ID] = ringId
        }
    }

    suspend fun applyPaidOrder(order: PendingPaymentOrder, methodLabel: String, timestampLabel: String) {
        context.dataStore.edit { prefs ->
            // 1. Coins credit
            if (order.rewardCoins > 0L) {
                val currentCoins = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = currentCoins + order.rewardCoins
            }

            // 2. VIP Days & VIP Points progression
            val addedPoints = order.amountInr * 250L
            val nextPoints = (prefs[Keys.VIP_POINTS] ?: 140_000L) + addedPoints
            prefs[Keys.VIP_POINTS] = nextPoints
            val computedVip = when {
                nextPoints >= 2_000_000L -> 10
                nextPoints >= 1_000_000L -> 9
                nextPoints >= 600_000L -> 8
                nextPoints >= 300_000L -> 7
                else -> 6
            }
            val currentVip = prefs[Keys.VIP_LEVEL] ?: 6
            prefs[Keys.VIP_LEVEL] = maxOf(currentVip, computedVip)

            if (order.vipDays > 0) {
                val curDays = prefs[Keys.VIP_DAYS_REMAINING] ?: 6
                prefs[Keys.VIP_DAYS_REMAINING] = curDays + order.vipDays
            }

            // 3. Avatar Frames & Entrance Effects
            if (order.rewardFrames.isNotEmpty()) {
                val frames = (prefs[Keys.UNLOCKED_FRAMES] ?: setOf("Classic", "Chaudhary")).toMutableSet()
                frames.addAll(order.rewardFrames)
                prefs[Keys.UNLOCKED_FRAMES] = frames
                prefs[Keys.EQUIPPED_FRAME] = order.rewardFrames.first()
            }
            if (order.rewardEntrances.isNotEmpty()) {
                val entrances = (prefs[Keys.UNLOCKED_ENTRANCES] ?: setOf("Hoverboard")).toMutableSet()
                entrances.addAll(order.rewardEntrances)
                prefs[Keys.UNLOCKED_ENTRANCES] = entrances
                prefs[Keys.EQUIPPED_ENTRANCE] = order.rewardEntrances.first()
            }

            // 4. Red Packets inventory
            if (order.orderType == PaymentOrderType.RED_PACKET && order.redPacketPackId != null) {
                val packets = decodePacketMap(prefs[Keys.OWNED_RED_PACKETS]).toMutableMap()
                packets[order.redPacketPackId] = (packets[order.redPacketPackId] ?: 0) + order.quantity
                prefs[Keys.OWNED_RED_PACKETS] = encodePacketMap(packets)
            }

            // 5. History entry
            val history = decodeHistory(prefs[Keys.PURCHASE_HISTORY]).toMutableList()
            history.add(
                0,
                PurchaseRecord(
                    orderId = order.orderId,
                    title = order.title,
                    amountLabel = "₹${order.amountInr}",
                    methodLabel = methodLabel,
                    status = "Paid",
                    timestampLabel = timestampLabel
                )
            )
            prefs[Keys.PURCHASE_HISTORY] = encodeHistory(history.take(40))
        }
    }

    suspend fun claimVipDailyCoins(epochDay: Long, coinsAmount: Long): Boolean {
        var claimed = false
        context.dataStore.edit { prefs ->
            val lastEpoch = prefs[Keys.LAST_VIP_COINS_EPOCH] ?: -1L
            if (lastEpoch != epochDay) {
                prefs[Keys.LAST_VIP_COINS_EPOCH] = epochDay
                val current = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = current + coinsAmount
                claimed = true
            }
        }
        return claimed
    }

    suspend fun buyRingWithCoins(ring: ShopRingItem, timestampLabel: String): Boolean {
        val price = ring.priceCoins ?: return false
        var bought = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 50_200L
            val owned = (prefs[Keys.OWNED_RINGS] ?: emptySet()).toMutableSet()
            if (ring.id in owned) {
                prefs[Keys.EQUIPPED_RING_ID] = ring.id
                bought = true
            } else if (currentCoins >= price) {
                prefs[Keys.COINS] = currentCoins - price
                owned.add(ring.id)
                prefs[Keys.OWNED_RINGS] = owned
                prefs[Keys.EQUIPPED_RING_ID] = ring.id

                val history = decodeHistory(prefs[Keys.PURCHASE_HISTORY]).toMutableList()
                history.add(
                    0,
                    PurchaseRecord(
                        orderId = "RNG-${System.currentTimeMillis() % 100000}",
                        title = "${ring.name} (Ring)",
                        amountLabel = "$price Coins",
                        methodLabel = "Coin Balance",
                        status = "Owned",
                        timestampLabel = timestampLabel
                    )
                )
                prefs[Keys.PURCHASE_HISTORY] = encodeHistory(history.take(40))
                bought = true
            }
        }
        return bought
    }

    suspend fun consumeRedPacket(packId: String): Boolean {
        var ok = false
        context.dataStore.edit { prefs ->
            val packets = decodePacketMap(prefs[Keys.OWNED_RED_PACKETS]).toMutableMap()
            val cur = packets[packId] ?: 0
            if (cur > 0) {
                if (cur == 1) packets.remove(packId) else packets[packId] = cur - 1
                prefs[Keys.OWNED_RED_PACKETS] = encodePacketMap(packets)
                ok = true
            }
        }
        return ok
    }

    suspend fun consumeRingForProposal(ringId: String): Boolean {
        var ok = false
        context.dataStore.edit { prefs ->
            val owned = (prefs[Keys.OWNED_RINGS] ?: emptySet()).toMutableSet()
            if (ringId in owned) {
                owned.remove(ringId)
                prefs[Keys.OWNED_RINGS] = owned
                if (prefs[Keys.EQUIPPED_RING_ID] == ringId) {
                    prefs[Keys.EQUIPPED_RING_ID] = owned.firstOrNull() ?: ""
                }
                ok = true
            }
        }
        return ok
    }

    suspend fun claimWelcomeRedPacket(timestampLabel: String): Boolean {
        var claimedNow = false
        context.dataStore.edit { prefs ->
            val already = prefs[Keys.WELCOME_RED_PACKET_CLAIMED] ?: false
            if (!already) {
                prefs[Keys.WELCOME_RED_PACKET_CLAIMED] = true
                val currentCoins = prefs[Keys.COINS] ?: 50_200L
                prefs[Keys.COINS] = currentCoins + 3_000_000L

                val history = decodeHistory(prefs[Keys.PURCHASE_HISTORY]).toMutableList()
                history.add(
                    0,
                    PurchaseRecord(
                        orderId = "WEL-3M",
                        title = "Chaudhary World 3M Welcome Red Packet",
                        amountLabel = "Free",
                        methodLabel = "New Member Gift",
                        status = "Claimed",
                        timestampLabel = timestampLabel
                    )
                )
                prefs[Keys.PURCHASE_HISTORY] = encodeHistory(history.take(40))
                claimedNow = true
            }
        }
        return claimedNow
    }

    suspend fun toggleFriendId(playerId: String): Boolean {
        var isNowFriend = false
        context.dataStore.edit { prefs ->
            val friends = (prefs[Keys.FRIEND_IDS] ?: emptySet()).toMutableSet()
            if (playerId in friends) {
                friends.remove(playerId)
                isNowFriend = false
            } else {
                friends.add(playerId)
                isNowFriend = true
            }
            prefs[Keys.FRIEND_IDS] = friends
        }
        return isNowFriend
    }

    suspend fun addFriendId(playerId: String): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val friends = (prefs[Keys.FRIEND_IDS] ?: emptySet()).toMutableSet()
            if (playerId !in friends) {
                friends.add(playerId)
                prefs[Keys.FRIEND_IDS] = friends
                added = true
            }
        }
        return added
    }

    suspend fun updateProfileString(fieldKey: String, value: String) {
        context.dataStore.edit { prefs ->
            val key = when (fieldKey) {
                "handle" -> Keys.HANDLE
                "gender" -> Keys.GENDER
                "birthday" -> Keys.BIRTHDAY
                "region" -> Keys.REGION
                "signature" -> Keys.SIGNATURE
                "price_tag" -> Keys.PRICE_TAG
                "title_tag" -> Keys.TITLE_TAG
                "avatar_path" -> Keys.AVATAR_PATH
                "language" -> Keys.LANGUAGE
                "privacy_online" -> Keys.PRIVACY_ONLINE
                "privacy_stats" -> Keys.PRIVACY_STATS
                "privacy_voice_room" -> Keys.PRIVACY_VOICE_ROOM
                else -> null
            }
            if (key != null) {
                prefs[key] = value
            }
        }
    }

    suspend fun updateProfileBool(fieldKey: String, value: Boolean) {
        context.dataStore.edit { prefs ->
            val key = when (fieldKey) {
                "notifications" -> Keys.NOTIFICATIONS_ENABLED
                "app_sounds" -> Keys.APP_SOUNDS_ENABLED
                "photo_protection" -> Keys.PHOTO_PROTECTION
                "parental_control" -> Keys.PARENTAL_CONTROL
                "hide_location" -> Keys.HIDE_LOCATION
                "do_not_recommend" -> Keys.DO_NOT_RECOMMEND
                "posts_no_share" -> Keys.POSTS_NO_SHARE
                "join_approval" -> Keys.JOIN_APPROVAL
                "incognito_visit" -> Keys.INCOGNITO_VISIT
                "hide_recent_gifts" -> Keys.HIDE_RECENT_GIFTS
                "hide_guardian_board" -> Keys.HIDE_GUARDIAN_BOARD
                else -> null
            }
            if (key != null) {
                prefs[key] = value
            }
        }
    }

    suspend fun toggleProfileTag(tag: String) {
        context.dataStore.edit { prefs ->
            val cur = (prefs[Keys.PROFILE_TAGS] ?: setOf("Chill Player", "Funny")).toMutableSet()
            if (tag in cur) {
                if (cur.size > 1) cur.remove(tag)
            } else {
                cur.add(tag)
            }
            prefs[Keys.PROFILE_TAGS] = cur
        }
    }

    suspend fun boostGuardPoints(
        playerId: String,
        baseGuardPoints: Int,
        guardGain: Int,
        coinCost: Long
    ): Int? {
        var nextGuard: Int? = null
        context.dataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 50_200L
            if (coins >= coinCost) {
                prefs[Keys.COINS] = coins - coinCost
                val map = decodePacketMap(prefs[Keys.GUARD_POINTS_MAP]).toMutableMap()
                val cur = map[playerId] ?: baseGuardPoints
                val updated = cur + guardGain
                map[playerId] = updated
                prefs[Keys.GUARD_POINTS_MAP] = encodePacketMap(map)
                nextGuard = updated
            }
        }
        return nextGuard
    }

    suspend fun proposeCpWithRingAndGift(
        playerId: String,
        playerName: String,
        ringId: String,
        ringName: String,
        gift: CpGiftOption,
        timestampLabel: String
    ): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val coins = prefs[Keys.COINS] ?: 50_200L
            val ownedRings = (prefs[Keys.OWNED_RINGS] ?: emptySet()).toMutableSet()
            if (ringId in ownedRings && coins >= gift.coinCost) {
                prefs[Keys.COINS] = coins - gift.coinCost
                ownedRings.remove(ringId)
                prefs[Keys.OWNED_RINGS] = ownedRings
                if (prefs[Keys.EQUIPPED_RING_ID] == ringId) {
                    prefs[Keys.EQUIPPED_RING_ID] = ownedRings.firstOrNull() ?: ""
                }
                prefs[Keys.CP_PARTNER_ID] = playerId
                prefs[Keys.CP_PARTNER_NAME] = playerName
                prefs[Keys.CP_RING_ID] = ringId

                val history = decodeHistory(prefs[Keys.PURCHASE_HISTORY]).toMutableList()
                history.add(
                    0,
                    PurchaseRecord(
                        orderId = "CP-${System.currentTimeMillis() % 100000}",
                        title = "CP Proposal: $playerName ($ringName + ${gift.name})",
                        amountLabel = "${gift.coinCost} Coins",
                        methodLabel = "Ring + Gift",
                        status = "Paired",
                        timestampLabel = timestampLabel
                    )
                )
                prefs[Keys.PURCHASE_HISTORY] = encodeHistory(history.take(40))
                success = true
            }
        }
        return success
    }

    suspend fun dissolveCp() {
        context.dataStore.edit { prefs ->
            prefs[Keys.CP_PARTNER_ID] = ""
            prefs[Keys.CP_PARTNER_NAME] = ""
            prefs[Keys.CP_RING_ID] = ""
        }
    }

    suspend fun createUserPage(
        name: String,
        about: String,
        themeId: String,
        sticker: String,
        coverImagePath: String,
        createdLabel: String
    ): Boolean {
        var created = false
        context.dataStore.edit { prefs ->
            val current = decodeUserPages(prefs[Keys.USER_PAGES]).toMutableList()
            if (current.size < 3) {
                current.add(
                    0,
                    UserPage(
                        id = "page_${System.currentTimeMillis()}",
                        name = name.trim().ifEmpty { "My Story Page" },
                        about = about.trim().ifEmpty { "Stories, thoughts & Chaudhary World memories" },
                        themeId = themeId,
                        sticker = sticker,
                        coverImagePath = coverImagePath,
                        posts = emptyList(),
                        createdLabel = createdLabel
                    )
                )
                prefs[Keys.USER_PAGES] = encodeUserPages(current)
                created = true
            }
        }
        return created
    }

    suspend fun addPageStory(pageId: String, storyText: String) {
        val clean = storyText.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = decodeUserPages(prefs[Keys.USER_PAGES]).map { page ->
                if (page.id == pageId) page.copy(posts = listOf(clean) + page.posts) else page
            }
            prefs[Keys.USER_PAGES] = encodeUserPages(current)
        }
    }

    suspend fun deleteUserPage(pageId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeUserPages(prefs[Keys.USER_PAGES]).filterNot { it.id == pageId }
            prefs[Keys.USER_PAGES] = encodeUserPages(current)
        }
    }

    suspend fun recordGameMatch(
        gameIdName: String,
        won: Boolean,
        bonusCoins: Int,
        timestampLabel: String
    ) {
        context.dataStore.edit { prefs ->
            val stats = decodeGameStats(prefs[Keys.GAME_STATS]).toMutableMap()
            val prev = stats[gameIdName] ?: GameStatRecord(gameIdName = gameIdName)
            stats[gameIdName] = prev.copy(
                played = prev.played + 1,
                won = prev.won + if (won) 1 else 0,
                maxBonus = maxOf(prev.maxBonus, bonusCoins)
            )
            prefs[Keys.GAME_STATS] = encodeGameStats(stats)

            val recents = decodeRecentMatches(prefs[Keys.RECENT_MATCHES]).toMutableList()
            recents.add(
                0,
                RecentMatchRecord(
                    id = "match_${System.currentTimeMillis()}_${recents.size}",
                    gameIdName = gameIdName,
                    won = won,
                    bonusCoins = bonusCoins,
                    timestampLabel = timestampLabel
                )
            )
            prefs[Keys.RECENT_MATCHES] = encodeRecentMatches(recents.take(40))
        }
    }

    suspend fun addMomentPost(post: MomentPost) {
        context.dataStore.edit { prefs ->
            val cur = decodeMoments(prefs[Keys.MOMENTS_LIST]).toMutableList()
            cur.add(0, post)
            prefs[Keys.MOMENTS_LIST] = encodeMoments(cur.take(50))
        }
    }

    suspend fun toggleLikeMoment(momentId: String, playerName: String) {
        context.dataStore.edit { prefs ->
            val updated = decodeMoments(prefs[Keys.MOMENTS_LIST]).map { m ->
                if (m.id == momentId) {
                    val nextLiked = !m.likedByMe
                    val nextNames = if (nextLiked) {
                        (listOf(playerName) + m.likedByNames).distinct()
                    } else {
                        m.likedByNames.filterNot { it == playerName }
                    }
                    m.copy(
                        likedByMe = nextLiked,
                        likes = if (nextLiked) m.likes + 1 else (m.likes - 1).coerceAtLeast(0),
                        likedByNames = nextNames
                    )
                } else m
            }
            prefs[Keys.MOMENTS_LIST] = encodeMoments(updated)
        }
    }

    suspend fun addMomentComment(momentId: String, commentEntry: String) {
        val clean = commentEntry.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val updated = decodeMoments(prefs[Keys.MOMENTS_LIST]).map { m ->
                if (m.id == momentId) m.copy(comments = m.comments + clean) else m
            }
            prefs[Keys.MOMENTS_LIST] = encodeMoments(updated)
        }
    }

    suspend fun deleteMomentPost(momentId: String) {
        context.dataStore.edit { prefs ->
            val updated = decodeMoments(prefs[Keys.MOMENTS_LIST]).filterNot { it.id == momentId }
            prefs[Keys.MOMENTS_LIST] = encodeMoments(updated)
        }
    }

    suspend fun joinFamily(familyId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.JOINED_FAMILY_ID] = familyId
        }
    }

    suspend fun leaveFamily() {
        context.dataStore.edit { prefs ->
            prefs[Keys.JOINED_FAMILY_ID] = ""
        }
    }

    suspend fun createFamilyTransaction(
        family: ChaudharyFamily,
        costCoins: Long
    ): Boolean {
        var created = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 50_200L
            if (currentCoins < costCoins) return@edit
            prefs[Keys.COINS] = (currentCoins - costCoins).coerceAtLeast(0L)
            val existing = decodeCustomFamilies(prefs[Keys.CUSTOM_FAMILIES]).toMutableList()
            existing.add(0, family)
            prefs[Keys.CUSTOM_FAMILIES] = encodeCustomFamilies(existing)
            prefs[Keys.JOINED_FAMILY_ID] = family.id
            created = true
        }
        return created
    }

    suspend fun donateToFamilyTransaction(
        familyId: String,
        donateCoins: Long,
        activenessGain: Int
    ): Boolean {
        var ok = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 50_200L
            if (currentCoins < donateCoins) return@edit
            prefs[Keys.COINS] = (currentCoins - donateCoins).coerceAtLeast(0L)
            val boostMap = decodePacketMap(prefs[Keys.FAMILY_ACTIVENESS_MAP]).toMutableMap()
            boostMap[familyId] = (boostMap[familyId] ?: 0) + activenessGain
            prefs[Keys.FAMILY_ACTIVENESS_MAP] = encodePacketMap(boostMap)
            ok = true
        }
        return ok
    }

    suspend fun updateFamilyAnnouncement(familyId: String, announcement: String) {
        val clean = sanitizeField(announcement.trim())
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val map = decodeStringMap(prefs[Keys.FAMILY_ANNOUNCEMENTS_MAP]).toMutableMap()
            map[familyId] = clean
            prefs[Keys.FAMILY_ANNOUNCEMENTS_MAP] = encodeStringMap(map)
        }
    }

    private fun decodePacketMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val count = parts[1].toIntOrNull()
                if (count != null && count > 0) parts[0] to count else null
            } else null
        }.toMap()
    }

    private fun encodePacketMap(map: Map<String, Int>): String {
        return map.entries.filter { it.value > 0 }.joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun decodeHistory(raw: String?): List<PurchaseRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 6) {
                PurchaseRecord(
                    orderId = cols[0],
                    title = cols[1],
                    amountLabel = cols[2],
                    methodLabel = cols[3],
                    status = cols[4],
                    timestampLabel = cols[5]
                )
            } else null
        }
    }

    private fun encodeHistory(list: List<PurchaseRecord>): String {
        return list.joinToString(";;") { rec ->
            listOf(
                rec.orderId.replace("|", ""),
                rec.title.replace("|", ""),
                rec.amountLabel.replace("|", ""),
                rec.methodLabel.replace("|", ""),
                rec.status.replace("|", ""),
                rec.timestampLabel.replace("|", "")
            ).joinToString("|")
        }
    }

    private fun sanitizeField(value: String): String =
        value.replace("|", " ").replace(";;", " ").replace("~~", " ").replace("\n", " ")

    private fun decodeUserPages(raw: String?): List<UserPage> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 8) {
                UserPage(
                    id = cols[0],
                    name = cols[1],
                    about = cols[2],
                    themeId = cols[3],
                    sticker = cols[4],
                    coverImagePath = cols[5],
                    posts = if (cols[6].isBlank()) emptyList() else cols[6].split("~~").filter { it.isNotBlank() },
                    createdLabel = cols[7]
                )
            } else null
        }
    }

    private fun encodeUserPages(list: List<UserPage>): String {
        return list.joinToString(";;") { p ->
            listOf(
                sanitizeField(p.id),
                sanitizeField(p.name),
                sanitizeField(p.about),
                sanitizeField(p.themeId),
                sanitizeField(p.sticker),
                sanitizeField(p.coverImagePath),
                p.posts.joinToString("~~") { sanitizeField(it) },
                sanitizeField(p.createdLabel)
            ).joinToString("|")
        }
    }

    private fun decodeGameStats(raw: String?): Map<String, GameStatRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 4) {
                val played = cols[1].toIntOrNull() ?: 0
                val won = cols[2].toIntOrNull() ?: 0
                val maxBonus = cols[3].toIntOrNull() ?: 0
                if (played > 0) {
                    cols[0] to GameStatRecord(cols[0], played, won, maxBonus)
                } else null
            } else null
        }.toMap()
    }

    private fun encodeGameStats(map: Map<String, GameStatRecord>): String {
        return map.values.filter { it.played > 0 }.joinToString(";;") { s ->
            "${s.gameIdName}|${s.played}|${s.won}|${s.maxBonus}"
        }
    }

    private fun decodeRecentMatches(raw: String?): List<RecentMatchRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 5) {
                RecentMatchRecord(
                    id = cols[0],
                    gameIdName = cols[1],
                    won = cols[2] == "1",
                    bonusCoins = cols[3].toIntOrNull() ?: 0,
                    timestampLabel = cols[4]
                )
            } else null
        }
    }

    private fun encodeRecentMatches(list: List<RecentMatchRecord>): String {
        return list.joinToString(";;") { m ->
            "${sanitizeField(m.id)}|${sanitizeField(m.gameIdName)}|${if (m.won) "1" else "0"}|${m.bonusCoins}|${sanitizeField(m.timestampLabel)}"
        }
    }

    private fun decodeMoments(raw: String?): List<MomentPost> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 10) {
                MomentPost(
                    id = cols[0],
                    author = cols[1],
                    avatarColor = androidx.compose.ui.graphics.Color(0xFFFF4D9E),
                    timeAgo = cols[2],
                    content = cols[3],
                    gameTag = cols[4],
                    likes = cols[5].toIntOrNull() ?: 0,
                    likedByMe = cols[6] == "1",
                    imagePath = cols[7],
                    comments = if (cols[8].isBlank()) emptyList() else cols[8].split("~~").filter { it.isNotBlank() },
                    likedByNames = if (cols[9].isBlank()) emptyList() else cols[9].split("~~").filter { it.isNotBlank() }
                )
            } else null
        }
    }

    private fun encodeMoments(list: List<MomentPost>): String {
        return list.joinToString(";;") { m ->
            listOf(
                sanitizeField(m.id),
                sanitizeField(m.author),
                sanitizeField(m.timeAgo),
                sanitizeField(m.content),
                sanitizeField(m.gameTag),
                m.likes.toString(),
                if (m.likedByMe) "1" else "0",
                sanitizeField(m.imagePath),
                m.comments.joinToString("~~") { sanitizeField(it) },
                m.likedByNames.joinToString("~~") { sanitizeField(it) }
            ).joinToString("|")
        }
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 2) cols[0] to cols[1] else null
        }.toMap()
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        return map.entries.joinToString(";;") { (k, v) ->
            "${sanitizeField(k)}|${sanitizeField(v)}"
        }
    }

    private fun decodeCustomFamilies(raw: String?): List<ChaudharyFamily> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val cols = row.split("|")
            if (cols.size >= 8) {
                ChaudharyFamily(
                    id = cols[0],
                    name = cols[1],
                    sign = cols[2],
                    level = cols[3].toIntOrNull() ?: 1,
                    intro = cols[4].replace("~~", "\n"),
                    announcement = cols[5],
                    leaderName = cols[6],
                    memberCount = 1,
                    maxMembers = 120,
                    weeklyRank = 99,
                    activeness = 1_000L,
                    activenessGoal = 100_000L,
                    weeklyActiveness = 1_000L,
                    joinPolicy = if (cols[7] == "APPROVAL") FamilyJoinPolicy.BY_APPROVAL else FamilyJoinPolicy.ANYONE,
                    accentColor = androidx.compose.ui.graphics.Color(0xFF7C3AED),
                    avatarImagePath = cols.getOrElse(8) { "" },
                    isCustom = true
                )
            } else null
        }
    }

    private fun encodeCustomFamilies(list: List<ChaudharyFamily>): String {
        return list.joinToString(";;") { f ->
            listOf(
                sanitizeField(f.id),
                sanitizeField(f.name),
                sanitizeField(f.sign),
                f.level.toString(),
                f.intro.replace("\n", "~~").let { sanitizeField(it) },
                sanitizeField(f.announcement),
                sanitizeField(f.leaderName),
                if (f.joinPolicy == FamilyJoinPolicy.BY_APPROVAL) "APPROVAL" else "ANYONE",
                sanitizeField(f.avatarImagePath)
            ).joinToString("|")
        }
    }
}
