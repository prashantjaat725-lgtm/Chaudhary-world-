package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class MainTab(val label: String) {
    HOME("Home"),
    ROOMS("Rooms"),
    CHAT("Chat"),
    DISCOVER("Discover"),
    PROFILE("Profile")
}

enum class GameCategory(val label: String) {
    ALL("All Games"),
    PARTY_MIC("Party & Mic"),
    BOARD_CARD("Board & Card"),
    SKILL_DUEL("Skill & Duel")
}

enum class GameId {
    WHOS_THE_SPY,
    OH_MY_CARD,
    MIC_GRAB,
    LUDO,
    JACKAROO,
    POOL,
    CHESS,
    ASTRA
}

data class GameInfo(
    val id: GameId,
    val title: String,
    val subtitle: String,
    val badge: String?,
    val category: GameCategory,
    val startColor: Color,
    val endColor: Color,
    val activePlayers: Int,
    val rewardCoins: Int
)

enum class RoomCategory(val label: String) {
    RECENTS("Recents"),
    ONLINE("Online"),
    JOINED("Joined"),
    GAMES("Games"),
    EVENTS("Events")
}

data class VoiceRoom(
    val id: String,
    val title: String,
    val hostName: String,
    val tag: String,
    val isHot: Boolean,
    val listeners: Int,
    val featuredGame: GameId,
    val accentColor: Color,
    val seats: List<String>,
    val category: RoomCategory = RoomCategory.ONLINE,
    val isJoined: Boolean = false,
    val badgeLabel: String? = null
)

data class OnlinePlayer(
    val id: String,
    val name: String,
    val status: String,
    val avatarColor: Color,
    val isFriend: Boolean = false,
    val playerCode: String = "CW101",
    val guardPoints: Int = 1200,
    val distanceKm: String = "1.2 km"
)

data class CpGiftOption(
    val id: String,
    val name: String,
    val coinCost: Long,
    val guardGain: Int
)

val ChaudharyCpGifts = listOf(
    CpGiftOption("cp_gift_rose", "Red Rose", 99L, 400),
    CpGiftOption("cp_gift_bouquet", "Love Bouquet", 499L, 1500),
    CpGiftOption("cp_gift_crown", "Royal Crown", 999L, 3500)
)

data class TopPageClub(
    val id: String,
    val name: String,
    val followersLabel: String,
    val tagline: String,
    val badgeText: String,
    val accentColor: Color,
    val joined: Boolean = false
)

data class DailyTask(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val progress: Int,
    val target: Int,
    val unitSuffix: String = "",
    val isCompleted: Boolean = false
)

data class DailyLoginDay(
    val day: Int,
    val coinsLabel: String,
    val coinsAmount: Long,
    val bonusTitle: String,
    val bonusType: String,
    val secondaryTitle: String? = null,
    val secondaryType: String? = null
)

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val time: String,
    val isMe: Boolean,
    val giftCoins: Int? = null,
    val welcomeRedPacketCoins: Long? = null
)

data class ChatConversation(
    val id: String,
    val peerName: String,
    val lastMessage: String,
    val unreadCount: Int,
    val avatarColor: Color,
    val messages: List<ChatMessage>,
    val badgeLabel: String? = null,
    val lastTime: String = "Now",
    val isOfficialWelcome: Boolean = false,
    val isGroup: Boolean = false,
    val friendPlayerId: String? = null
)

data class DiscoverableGroup(
    val id: String,
    val name: String,
    val badge: String,
    val memberCount: Int,
    val tagline: String,
    val accentColor: Color
)

val ChaudharyDiscoverableGroups = listOf(
    DiscoverableGroup("grp_chaudhary", "Chaudhary Squad", "Family", 128, "Official squad lounge, Ludo rooms & gifting", Color(0xFFF59E0B)),
    DiscoverableGroup("grp_ludo_kings", "Royal Ludo Kings", "Games", 84, "Daily 4-player Ludo tournaments & tips", Color(0xFF3B82F6)),
    DiscoverableGroup("grp_mic_stars", "Mic Grab Stars", "Party", 62, "Voice party singers & lyric battles", Color(0xFFEC4899)),
    DiscoverableGroup("grp_jackaroo", "Jackaroo Masters", "Club", 49, "Team Jackaroo strategy & marble duels", Color(0xFF10B981))
)

data class MomentPost(
    val id: String,
    val author: String,
    val avatarColor: Color,
    val timeAgo: String,
    val content: String,
    val gameTag: String,
    val likes: Int,
    val likedByMe: Boolean = false,
    val imagePath: String = "",
    val comments: List<String> = emptyList(),
    val likedByNames: List<String> = emptyList()
)

data class PageThemeOption(
    val id: String,
    val name: String,
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val accentColor: Color
)

val ChaudharyPageThemes = listOf(
    PageThemeOption("sakura", "Sakura", Color(0xFFFDE2EE), Color(0xFFF5B7D2), Color(0xFFC06C9B), Color(0xFFF472B6)),
    PageThemeOption("moon_night", "Moon night", Color(0xFF172554), Color(0xFF1E3A8A), Color(0xFF0F172A), Color(0xFFFDE047)),
    PageThemeOption("neon_tokyo", "Neon Tokyo", Color(0xFF2E1065), Color(0xFF7E22CE), Color(0xFF1E1B4B), Color(0xFF22D3EE)),
    PageThemeOption("golden_hour", "Golden hour", Color(0xFFFB923C), Color(0xFFF472B6), Color(0xFF7C3AED), Color(0xFFFEF08A)),
    PageThemeOption("summer_sea", "Summer sea", Color(0xFF7DD3FC), Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFFFFFFFF)),
    PageThemeOption("matcha", "Matcha", Color(0xFFECFCCB), Color(0xFFA3E635), Color(0xFF4D7C0F), Color(0xFF3F6212)),
    PageThemeOption("galaxy", "Galaxy", Color(0xFF3B0764), Color(0xFF1D4ED8), Color(0xFF090D1F), Color(0xFFE879F9)),
    PageThemeOption("lofi_room", "Lo-fi room", Color(0xFF475569), Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFFFDBA74))
)

val ChaudharyPageStickers = listOf(
    "🌸", "🦊", "🐱", "🌙", "⭐", "🍡", "🎀", "🐉",
    "⛩️", "🍥", "🦋", "🔮", "🍓", "☁️", "⚔️", "💫"
)

data class UserPage(
    val id: String,
    val name: String,
    val about: String,
    val themeId: String,
    val sticker: String,
    val coverImagePath: String = "",
    val posts: List<String> = emptyList(),
    val createdLabel: String = "Just now"
)

data class GameStatRecord(
    val gameIdName: String,
    val played: Int = 0,
    val won: Int = 0,
    val maxBonus: Int = 0
)

data class RecentMatchRecord(
    val id: String,
    val gameIdName: String,
    val won: Boolean,
    val bonusCoins: Int,
    val timestampLabel: String
)

data class RoomChatEntry(
    val id: String,
    val sender: String,
    val text: String,
    val isSystem: Boolean = false
)

enum class ShopTab(val label: String) {
    GOLD("Gold"),
    RED_PACKETS("Red Packets"),
    VIP("VIP"),
    RINGS("Rings")
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI_QR("UPI QR Code", "Scan & pay exact amount"),
    UPI_APP("UPI App", "PhonePe • GPay • Paytm"),
    CARD("Card / Wallet", "Debit, Credit or NetBanking")
}

enum class RingFilter(val label: String) {
    ALL("All"),
    COIN_SHOP("Buyable"),
    ROYAL("Royal"),
    EVENT("From Event")
}

enum class RingDesignType {
    ROSE_GOLD,
    CRYSTAL_SOLITAIRE,
    PLATINUM_TWIN,
    BUTTERFLY,
    RAINBOW_PRISM,
    WOLF_CREST,
    CHERRY_BLOSSOM,
    OCEAN_HEART,
    ANGEL_WINGS,
    SWAN_PAIR,
    DIAMOND_HEART,
    SAKURA_LANTERN,
    CRYSTAL_STAG,
    ENCHANTED_ROSE,
    WINTER_CROWN,
    HOURGLASS,
    TWIN_KOI,
    CROWN_TIARA,
    GALAXY_ORBIT,
    GOLDEN_DRAGON,
    RUBY_ROSE,
    FIRE_AND_ICE,
    SAPPHIRE_CROWN,
    MOON_CRESCENT,
    STAR_GALAXY
}

data class GoldPack(
    val id: String,
    val tierLabel: String,
    val badgeTag: String,
    val baseCoins: Long,
    val bonusPercent: Int,
    val priceInr: Int,
    val originalPriceInr: Int,
    val discountLabel: String?,
    val vipDays: Int = 0,
    val rewardFrames: List<String> = emptyList(),
    val rewardEntrances: List<String> = emptyList(),
    val visualTier: Int = 1 // 1=coins, 2=coins+pouch, 3=gold bag, 4=treasure chest
) {
    val totalCoins: Long get() = baseCoins + (baseCoins * bonusPercent) / 100L
}

data class RedPacketPack(
    val id: String,
    val titleCoins: String,
    val coinsAmount: Long,
    val priceInr: Int,
    val originalPriceInr: Int? = null
)

data class VipPassOption(
    val id: String,
    val days: Int,
    val priceInr: Int,
    val originalPriceInr: Int? = null,
    val isBestValue: Boolean = false
) {
    val perDayLabel: String
        get() = String.format(java.util.Locale.US, "₹%.1f/day", priceInr.toFloat() / days.toFloat())
}

data class VipLevelTier(
    val level: Int,
    val pointsLabel: String,
    val dailyCoins: Long,
    val badgeStart: Color,
    val badgeEnd: Color,
    val entranceTitle: String? = null
)

data class ShopRingItem(
    val id: String,
    val name: String,
    val priceCoins: Long?, // null => From event / activity
    val sourceTag: String? = null,
    val rarity: String,
    val design: RingDesignType,
    val primaryColor: Color,
    val secondaryColor: Color,
    val bandColor: Color,
    val cardBgColor: Color,
    val description: String
)

enum class PaymentOrderType {
    GOLD_PACK,
    RED_PACKET,
    VIP_PASS
}

data class PendingPaymentOrder(
    val orderId: String,
    val orderType: PaymentOrderType,
    val itemId: String,
    val title: String,
    val summary: String,
    val amountInr: Int,
    val quantity: Int = 1,
    val rewardCoins: Long = 0L,
    val vipDays: Int = 0,
    val rewardFrames: List<String> = emptyList(),
    val rewardEntrances: List<String> = emptyList(),
    val redPacketPackId: String? = null
)

data class PurchaseRecord(
    val orderId: String,
    val title: String,
    val amountLabel: String,
    val methodLabel: String,
    val status: String,
    val timestampLabel: String
)

enum class ShopCategory(val label: String) {
    ALL("All"),
    FRAME("Avatar Frame"),
    ENTRANCE("Entrance"),
    BUBBLE("Chat Bubble")
}

data class ShopItem(
    val id: String,
    val title: String,
    val category: ShopCategory,
    val priceCoins: Long,
    val accentColor: Color,
    val description: String
)

data class RankingEntry(
    val rank: Int,
    val name: String,
    val vipLevel: Int,
    val coinsLabel: String,
    val avatarColor: Color
)

val ChaudharyGoldPacks = listOf(
    GoldPack(
        id = "gold_starter_60",
        tierLabel = "STARTER",
        badgeTag = "OFFER",
        baseCoins = 500_000L,
        bonusPercent = 0,
        priceInr = 60,
        originalPriceInr = 99,
        discountLabel = "39% OFF",
        vipDays = 3,
        rewardFrames = listOf("Butterfly Dream"),
        rewardEntrances = listOf("Bunny"),
        visualTier = 1
    ),
    GoldPack(
        id = "gold_starter_130",
        tierLabel = "STARTER",
        badgeTag = "POPULAR",
        baseCoins = 1_000_000L,
        bonusPercent = 10,
        priceInr = 130,
        originalPriceInr = 199,
        discountLabel = "35% OFF",
        vipDays = 0,
        rewardFrames = listOf("Sakura"),
        rewardEntrances = emptyList(),
        visualTier = 2
    ),
    GoldPack(
        id = "gold_mega_349",
        tierLabel = "1,00,00,000",
        badgeTag = "MEGA",
        baseCoins = 10_000_000L,
        bonusPercent = 10,
        priceInr = 349,
        originalPriceInr = 1000,
        discountLabel = "65% OFF",
        vipDays = 10,
        rewardFrames = listOf("Cyber Cat", "Ruby Wings"),
        rewardEntrances = listOf("Bunny", "Fire Rider", "Cool Cat", "Richie Rich", "VIP Elite"),
        visualTier = 3
    ),
    GoldPack(
        id = "gold_vast_549",
        tierLabel = "VAST WEALTH",
        badgeTag = "ROYAL",
        baseCoins = 23_000_000L,
        bonusPercent = 15,
        priceInr = 549,
        originalPriceInr = 1500,
        discountLabel = "63% OFF",
        vipDays = 10,
        rewardFrames = listOf("Ruby Wings", "Cyber Cat"),
        rewardEntrances = listOf("Ocean's Whisper", "VIP Elite", "VIP Legend", "Richie Rich", "Top Spender", "Cool Cat", "Fire Rider", "Bunny"),
        visualTier = 4
    )
)

val ChaudharyRedPacketPacks = listOf(
    RedPacketPack("rp_500k", "500,000", 500_000L, priceInr = 39, originalPriceInr = 49),
    RedPacketPack("rp_1m", "10,00,000", 1_000_000L, priceInr = 99, originalPriceInr = null),
    RedPacketPack("rp_5m", "50,00,000", 5_000_000L, priceInr = 299, originalPriceInr = 499)
)

val ChaudharyVipPasses = listOf(
    VipPassOption("vip_7d", days = 7, priceInr = 39, originalPriceInr = 50, isBestValue = true),
    VipPassOption("vip_30d", days = 30, priceInr = 149, originalPriceInr = null, isBestValue = false),
    VipPassOption("vip_45d", days = 45, priceInr = 249, originalPriceInr = 349, isBestValue = false)
)

val ChaudharyVipLevels = listOf(
    VipLevelTier(1, "1,000 pts", 300L, Color(0xFF60A5FA), Color(0xFF3B82F6), null),
    VipLevelTier(2, "5,000 pts", 500L, Color(0xFF38BDF8), Color(0xFF0284C7), "Royal Silver Entry"),
    VipLevelTier(3, "12,000 pts", 800L, Color(0xFFA78BFA), Color(0xFF7C3AED), null),
    VipLevelTier(4, "25,000 pts", 1_000L, Color(0xFF38BDF8), Color(0xFF2563EB), "Sapphire Meteor"),
    VipLevelTier(5, "60,000 pts", 1_000L, Color(0xFFFBBF24), Color(0xFFD97706), null),
    VipLevelTier(6, "1,40,000 pts", 1_000L, Color(0xFFFDE047), Color(0xFFF59E0B), "Golden Sovereign"),
    VipLevelTier(7, "3,00,000 pts", 1_500L, Color(0xFFFB7185), Color(0xFFE11D48), null),
    VipLevelTier(8, "6,00,000 pts", 2_000L, Color(0xFFEC4899), Color(0xFF9333EA), "Imperial Phoenix"),
    VipLevelTier(9, "10,00,000 pts", 3_000L, Color(0xFF22D3EE), Color(0xFF6366F1), null),
    VipLevelTier(10, "20,00,000 pts", 5_000L, Color(0xFFFDE047), Color(0xFFB45309), "Chaudhary Emperor")
)

val ChaudharyRingsCatalog = listOf(
    ShopRingItem("ring_flower", "Flower Ring", 5_200L, null, "Classic", RingDesignType.ROSE_GOLD, Color(0xFFF472B6), Color(0xFF4ADE80), Color(0xFF86EFAC), Color(0xFFFCE7F3), "Woven spring vine with twin pink blossoms."),
    ShopRingItem("ring_crystal", "Crystal Ring", 8_888L, null, "Classic", RingDesignType.CRYSTAL_SOLITAIRE, Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFFCBD5E1), Color(0xFFE0F2FE), "Pure solitaire diamond ring that catches every light."),
    ShopRingItem("ring_platinum", "Platinum Ring", 13_142L, null, "Classic", RingDesignType.PLATINUM_TWIN, Color(0xFF93C5FD), Color(0xFFC4B5FD), Color(0xFFE2E8F0), Color(0xFFEDE9FE), "Interlocking platinum bands for lifelong allies."),
    ShopRingItem("ring_butterfly", "Butterfly Ring", 34_520L, null, "Romantic", RingDesignType.BUTTERFLY, Color(0xFFFACC15), Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFE0F2FE), "Sculpted golden bow & fluttering diamond wings."),
    ShopRingItem("ring_rainbow", "Rainbow Ring", 52_013L, null, "Vibrant", RingDesignType.RAINBOW_PRISM, Color(0xFF22D3EE), Color(0xFFF43F5E), Color(0xFFE2E8F0), Color(0xFFE0E7FF), "Radiant prism crystals over twin silver arcs."),
    ShopRingItem("ring_wolf_king", "Wolf King Ring", 52_013L, null, "Bold", RingDesignType.WOLF_CREST, Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFCBD5E1), Color(0xFFEDE9FE), "Sapphire square crest carved with the Wolf King."),
    ShopRingItem("ring_cherry", "Cherry Ring", 52_013L, null, "Romantic", RingDesignType.CHERRY_BLOSSOM, Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFF93C5FD), Color(0xFFFCE7F3), "Five-petal pink quartz sakura set on silver."),
    ShopRingItem("ring_ocean", "Ocean Ring", 131_420L, null, "Luxury", RingDesignType.OCEAN_HEART, Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFFE2E8F0), Color(0xFFDBEAFE), "Deep ocean sapphire heart framed in pavé diamonds."),
    ShopRingItem("ring_angel_wings", "Angel's Wings", 131_420L, null, "Luxury", RingDesignType.ANGEL_WINGS, Color(0xFFEC4899), Color(0xFFFBCFE8), Color(0xFFE2E8F0), Color(0xFFF3E8FF), "Feathered silver wings lifting a glowing rose heart."),
    ShopRingItem("ring_swan_love", "Swan Love", 166_666L, null, "Luxury", RingDesignType.SWAN_PAIR, Color(0xFF93C5FD), Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFFFCE7F3), "Crystal-faceted royal swan silhouette band."),
    ShopRingItem("ring_darry", "Darry Ring", 199_999L, null, "Luxury", RingDesignType.DIAMOND_HEART, Color(0xFFBFDBFE), Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFDBEAFE), "Double-halo heart diamond symbolizing true devotion."),
    ShopRingItem("ring_sakura_lantern", "Sakura Lantern", 250_000L, null, "Royal", RingDesignType.SAKURA_LANTERN, Color(0xFFF472B6), Color(0xFFFBBF24), Color(0xFFFDA4AF), Color(0xFFFDF2F8), "Blooming sakura tree band with a warm golden lantern."),
    ShopRingItem("ring_crystal_stag", "Crystal Stag", 250_000L, null, "Royal", RingDesignType.CRYSTAL_STAG, Color(0xFF38BDF8), Color(0xFF6EE7B7), Color(0xFFCBD5E1), Color(0xFFECFEFF), "Ice stag rising amid dewdrop forget-me-not flowers."),
    ShopRingItem("ring_enchanted_rose", "Enchanted Rose", 250_000L, null, "Royal", RingDesignType.ENCHANTED_ROSE, Color(0xFFE11D48), Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFFFF1F2), "Crimson velvet rose preserved inside a crystal dome."),
    ShopRingItem("ring_winter_crown", "Winter Crown", 300_000L, null, "Royal", RingDesignType.WINTER_CROWN, Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFFE2E8F0), Color(0xFFF0F9FF), "Frosted crystalline snowflake spire tiara ring."),
    ShopRingItem("ring_timeless", "Timeless", 300_000L, null, "Royal", RingDesignType.HOURGLASS, Color(0xFFA855F7), Color(0xFFFBBF24), Color(0xFFFDE047), Color(0xFFF5F3FF), "Celestial astrolabe cradling an amethyst hourglass."),
    ShopRingItem("ring_twin_koi", "Twin Koi", 300_000L, null, "Royal", RingDesignType.TWIN_KOI, Color(0xFFF97316), Color(0xFFC084FC), Color(0xFFFCD34D), Color(0xFFFFF7ED), "Twin fortune koi circling a luminous pearl band."),
    ShopRingItem("ring_i_do", "I Do Ring", 334_420L, null, "Wedding", RingDesignType.DIAMOND_HEART, Color(0xFFF472B6), Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFEDE9FE), "Marquise-cut rose diamond flanked by twin rubies."),
    ShopRingItem("ring_angel_heart", "Angel's Heart", 350_000L, null, "Mythic", RingDesignType.ANGEL_WINGS, Color(0xFF38BDF8), Color(0xFFFDE047), Color(0xFFFCD34D), Color(0xFFF3E8FF), "Golden halo & winged sapphire heart drop."),
    ShopRingItem("ring_swan_lake", "Swan Lake", 350_000L, null, "Mythic", RingDesignType.SWAN_PAIR, Color(0xFFF472B6), Color(0xFFFDE047), Color(0xFFFDA4AF), Color(0xFFFDF2F8), "Twin crowned swans kissing over a pink tourmaline."),
    ShopRingItem("ring_moon_fairy", "Moon Fairy", 350_000L, null, "Mythic", RingDesignType.MOON_CRESCENT, Color(0xFFC084FC), Color(0xFF93C5FD), Color(0xFFE2E8F0), Color(0xFFF5F3FF), "Silver crescent moon adorned with fairy butterflies."),
    ShopRingItem("ring_crimson_castle", "Crimson Castle", 400_000L, null, "Mythic", RingDesignType.CROWN_TIARA, Color(0xFFDC2626), Color(0xFF1E293B), Color(0xFFE2E8F0), Color(0xFFFEF2F2), "Gothic spires forged in platinum with a blood ruby."),
    ShopRingItem("ring_frost_wolf", "Frost Wolf", 400_000L, null, "Mythic", RingDesignType.WOLF_CREST, Color(0xFF38BDF8), Color(0xFF60A5FA), Color(0xFFE2E8F0), Color(0xFFEFF6FF), "Glacial wolf crest surrounded by jagged ice shards."),
    ShopRingItem("ring_galaxy_orbit", "Galaxy Orbit", 450_000L, null, "Mythic", RingDesignType.GALAXY_ORBIT, Color(0xFF9333EA), Color(0xFFFDE047), Color(0xFFFCD34D), Color(0xFFF3E8FF), "Swirling nebula orb encircled by golden star rings."),
    ShopRingItem("ring_golden_dragon", "Golden Dragon", 500_000L, null, "Mythic", RingDesignType.GOLDEN_DRAGON, Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFFFFFBEB), "24K dragon coiling around an iridescent pearl."),
    ShopRingItem("ring_crown", "Crown Ring", 520_920L, null, "Wedding", RingDesignType.CROWN_TIARA, Color(0xFFA855F7), Color(0xFFE0E7FF), Color(0xFFE2E8F0), Color(0xFFDBEAFE), "Royal sovereign crown topped with an amethyst heart."),
    ShopRingItem("ring_ruby_rose", "Ruby Rose", 700_000L, null, "Legend", RingDesignType.RUBY_ROSE, Color(0xFFDC2626), Color(0xFF450A0A), Color(0xFFF87171), Color(0xFFFFF1F2), "Velvet crimson roses framing a giant pigeon-blood ruby."),
    ShopRingItem("ring_fire_ice", "Fire & Ice", 800_000L, null, "Legend", RingDesignType.FIRE_AND_ICE, Color(0xFFF97316), Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFFFFF7ED), "Twin flame dragon and frost dragon locked in harmony."),
    ShopRingItem("ring_sapphire_crown", "Sapphire Crown", 1_500_000L, null, "Emperor", RingDesignType.SAPPHIRE_CROWN, Color(0xFF1D4ED8), Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFFEFF6FF), "Imperial golden crown holding the Ocean Heart sapphire."),
    ShopRingItem("ring_moonbound", "Moonbound", null, "From event", "Event", RingDesignType.MOON_CRESCENT, Color(0xFFFDE047), Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFFEFCE8), "Golden crescent moon nestled in starlit clouds."),
    ShopRingItem("ring_angel_devil", "Angel & Devil", null, "From event", "Event", RingDesignType.FIRE_AND_ICE, Color(0xFFDC2626), Color(0xFFFCE7F3), Color(0xFFFDA4AF), Color(0xFFFFF1F2), "Half angel wing, half crimson heart — eternal balance."),
    ShopRingItem("ring_galaxy_star", "Galaxy Star", null, "From event", "Event", RingDesignType.STAR_GALAXY, Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFFDF4FF), "Winged cosmic star filled with aurora stardust.")
)

val ChaudharyShopCatalog = listOf(
    ShopItem("shop_chaudhary", "Chaudhary", ShopCategory.FRAME, 0L, Color(0xFF38BDF8), "Royal neon signature frame"),
    ShopItem("shop_blaze", "Blaze", ShopCategory.FRAME, 15_000L, Color(0xFF3B82F6), "Electric sapphire flame ring"),
    ShopItem("shop_royal_gold", "Royal Gold", ShopCategory.FRAME, 45_000L, Color(0xFFF6C343), "24K crown crest border"),
    ShopItem("shop_hoverboard", "Hoverboard", ShopCategory.ENTRANCE, 0L, Color(0xFFEC4899), "Cyber neon hoverboard trail"),
    ShopItem("shop_chariot", "Royal Crown", ShopCategory.ENTRANCE, 60_000L, Color(0xFF9E6BFF), "Grand royal crown entrance"),
    ShopItem("shop_hi_bubble", "Hi!", ShopCategory.BUBBLE, 12_000L, Color(0xFFFBBF24), "Golden greeting chat bubble")
)

val ChaudharyRankingList = listOf(
    RankingEntry(1, "JAAT", 9, "12.8L", Color(0xFFF59E0B)),
    RankingEntry(2, "Vinasha", 8, "9.4L", Color(0xFFEC4899)),
    RankingEntry(3, "Spidey", 7, "7.2L", Color(0xFFEF4444)),
    RankingEntry(4, "Abhii Rajput", 6, "5.1L", Color(0xFF3B82F6)),
    RankingEntry(5, "Sid", 6, "4.6L", Color(0xFF10B981)),
    RankingEntry(6, "Pathan", 5, "3.9L", Color(0xFF8B5CF6))
)

val ChaudharyGameCatalog = listOf(
    GameInfo(
        id = GameId.WHOS_THE_SPY,
        title = "Who's the Spy",
        subtitle = "Social word deduction",
        badge = "Hot",
        category = GameCategory.PARTY_MIC,
        startColor = BannerSpyStart,
        endColor = BannerSpyEnd,
        activePlayers = 428,
        rewardCoins = 600
    ),
    GameInfo(
        id = GameId.OH_MY_CARD,
        title = "Oh My Card",
        subtitle = "Fast UNO-style clash",
        badge = "Popular",
        category = GameCategory.BOARD_CARD,
        startColor = BannerCardStart,
        endColor = BannerCardEnd,
        activePlayers = 390,
        rewardCoins = 550
    ),
    GameInfo(
        id = GameId.MIC_GRAB,
        title = "Mic Grab",
        subtitle = "Fast lyric buzz battle",
        badge = "Live",
        category = GameCategory.PARTY_MIC,
        startColor = BannerMicStart,
        endColor = BannerMicEnd,
        activePlayers = 315,
        rewardCoins = 700
    ),
    GameInfo(
        id = GameId.LUDO,
        title = "Ludo",
        subtitle = "Classic 4-player race",
        badge = "Task",
        category = GameCategory.BOARD_CARD,
        startColor = BannerLudoStart,
        endColor = BannerLudoEnd,
        activePlayers = 812,
        rewardCoins = 499
    ),
    GameInfo(
        id = GameId.JACKAROO,
        title = "Jackaroo",
        subtitle = "Card & marble strategy",
        badge = "VIP",
        category = GameCategory.BOARD_CARD,
        startColor = BannerJackarooStart,
        endColor = BannerJackarooEnd,
        activePlayers = 276,
        rewardCoins = 750
    ),
    GameInfo(
        id = GameId.POOL,
        title = "Pool",
        subtitle = "8-Ball precision billiards",
        badge = "Club",
        category = GameCategory.SKILL_DUEL,
        startColor = BannerPoolStart,
        endColor = BannerPoolEnd,
        activePlayers = 344,
        rewardCoins = 650
    ),
    GameInfo(
        id = GameId.CHESS,
        title = "Chess",
        subtitle = "Royal 8x8 grandmaster",
        badge = null,
        category = GameCategory.SKILL_DUEL,
        startColor = BannerChessStart,
        endColor = BannerChessEnd,
        activePlayers = 198,
        rewardCoins = 800
    ),
    GameInfo(
        id = GameId.ASTRA,
        title = "Astra",
        subtitle = "Starlight reflex arena",
        badge = "New",
        category = GameCategory.SKILL_DUEL,
        startColor = BannerAstraStart,
        endColor = BannerAstraEnd,
        activePlayers = 264,
        rewardCoins = 620
    )
)

val DailyLoginSchedule = listOf(
    DailyLoginDay(
        day = 1,
        coinsLabel = "2,50,000",
        coinsAmount = 250_000L,
        bonusTitle = "Chaudhary",
        bonusType = "Avatar frame",
        secondaryTitle = "Hoverboard",
        secondaryType = "Entrance"
    ),
    DailyLoginDay(
        day = 2,
        coinsLabel = "1.5L",
        coinsAmount = 150_000L,
        bonusTitle = "Hoverboard",
        bonusType = "Entrance"
    ),
    DailyLoginDay(
        day = 3,
        coinsLabel = "1.5L",
        coinsAmount = 150_000L,
        bonusTitle = "Hi!",
        bonusType = "Chat bubble"
    ),
    DailyLoginDay(
        day = 4,
        coinsLabel = "1.5L",
        coinsAmount = 150_000L,
        bonusTitle = "Voice King",
        bonusType = "Mic badge"
    ),
    DailyLoginDay(
        day = 5,
        coinsLabel = "1.5L",
        coinsAmount = 150_000L,
        bonusTitle = "Blaze",
        bonusType = "Avatar frame"
    ),
    DailyLoginDay(
        day = 6,
        coinsLabel = "2.0L",
        coinsAmount = 200_000L,
        bonusTitle = "Royal Crown",
        bonusType = "Entrance"
    ),
    DailyLoginDay(
        day = 7,
        coinsLabel = "5.0L",
        coinsAmount = 500_000L,
        bonusTitle = "Legend Chest",
        bonusType = "VIP Bundle"
    )
)

enum class GiftTrayTab(val label: String) {
    GIFT("Gift"),
    MARKET("Market"),
    MEME("Meme"),
    PACKAGE("Package"),
    VIP("VIP")
}

enum class GiftRarity(val label: String?) {
    STANDARD(null),
    MARKET("MARKET"),
    MEME("MEME"),
    EPIC("EPIC"),
    LEGENDARY("LEGENDARY"),
    VIP("VIP"),
    PACKAGE("BAG")
}

enum class GiftArtKind {
    PIXEL_HEART,
    ROSE,
    SWORD,
    FAIRY_JAR,
    POTION,
    CHAI,
    SKULL,
    SPACE_STATION,
    FIREWORK,
    WING,
    CHRONO,
    CROWN,
    CAR,
    SHIP,
    SAKURA,
    ASTRA,
    DRAGON,
    MEME_LAUGH,
    MEME_CHAD,
    MEME_POOP,
    MEME_THALA,
    VR,
    MONSTER_BALL,
    LAMP,
    MUSIC_BOX,
    MOTORCYCLE,
    VIP_CARD,
    PILL,
    MASBAHA,
    TROPHY
}

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val tab: GiftTrayTab,
    val price: Long,
    val charmGain: Int,
    val requiredVip: Int = 0,
    val badge: String? = null,
    val rarity: GiftRarity = GiftRarity.STANDARD,
    val primaryColor: Color,
    val secondaryColor: Color,
    val artKind: GiftArtKind
)

data class ActiveGiftShowcase(
    val id: String,
    val gift: GiftCatalogItem,
    val senderName: String,
    val recipientName: String,
    val comboCount: Int,
    val totalCoinsSpent: Long,
    val luckyCoinBonus: Long,
    val charmGain: Int
)

val GiftComboCounts: List<Int> = listOf(1, 3, 7, 10, 15, 30, 65, 99)

val DefaultPackageGiftQuantities: Map<String, Int> = mapOf(
    "pkg_pills" to 2,
    "pkg_roses" to 4,
    "pkg_masbaha" to 1,
    "pkg_love_u" to 2
)

val ChaudharyGiftCatalog: List<GiftCatalogItem> = listOf(
    // ---- GIFT TAB (Low Coin -> Epic -> Legendary) ----
    GiftCatalogItem("g_love_u", "Love U", GiftTrayTab.GIFT, 30L, 10, primaryColor = Color(0xFFFB7185), secondaryColor = Color(0xFFF43F5E), artKind = GiftArtKind.PIXEL_HEART),
    GiftCatalogItem("g_ice_cream", "Ice Cream", GiftTrayTab.GIFT, 50L, 15, primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFFF472B6), artKind = GiftArtKind.POTION),
    GiftCatalogItem("g_finger_heart", "Finger Heart", GiftTrayTab.GIFT, 90L, 25, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFFFB923C), artKind = GiftArtKind.PIXEL_HEART),
    GiftCatalogItem("g_samosa", "Samosa", GiftTrayTab.GIFT, 120L, 32, badge = "NEW", primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFB45309), artKind = GiftArtKind.CHAI),
    GiftCatalogItem("g_pixel_heart", "Pixel Heart", GiftTrayTab.GIFT, 200L, 40, primaryColor = Color(0xFFEF4444), secondaryColor = Color(0xFFEC4899), artKind = GiftArtKind.PIXEL_HEART),
    GiftCatalogItem("g_sword", "Sword", GiftTrayTab.GIFT, 200L, 40, primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFF6366F1), artKind = GiftArtKind.SWORD),
    GiftCatalogItem("g_rose", "Rose", GiftTrayTab.GIFT, 200L, 40, primaryColor = Color(0xFFE11D48), secondaryColor = Color(0xFF10B981), artKind = GiftArtKind.ROSE),
    GiftCatalogItem("g_fairy_jar", "Fairy Jar", GiftTrayTab.GIFT, 250L, 55, primaryColor = Color(0xFFA855F7), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.FAIRY_JAR),
    GiftCatalogItem("g_potion", "Magic Potion", GiftTrayTab.GIFT, 250L, 55, primaryColor = Color(0xFFD946EF), secondaryColor = Color(0xFF8B5CF6), artKind = GiftArtKind.POTION),
    GiftCatalogItem("g_skull", "Skull", GiftTrayTab.GIFT, 300L, 65, primaryColor = Color(0xFF94A3B8), secondaryColor = Color(0xFFF59E0B), artKind = GiftArtKind.SKULL),
    GiftCatalogItem("g_chai", "Desi Chai", GiftTrayTab.GIFT, 300L, 65, badge = "HOT", primaryColor = Color(0xFFD97706), secondaryColor = Color(0xFF78350F), artKind = GiftArtKind.CHAI),
    GiftCatalogItem("g_space", "Space Station", GiftTrayTab.GIFT, 500L, 110, primaryColor = Color(0xFF06B6D4), secondaryColor = Color(0xFF3B82F6), artKind = GiftArtKind.SPACE_STATION),
    GiftCatalogItem("g_heart_glow", "Heart Glow", GiftTrayTab.GIFT, 520L, 120, primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFFF43F5E), artKind = GiftArtKind.PIXEL_HEART),
    GiftCatalogItem("g_deepsea", "Deepsea Chest", GiftTrayTab.GIFT, 999L, 220, badge = "JK", primaryColor = Color(0xFF0EA5E9), secondaryColor = Color(0xFFFBBF24), artKind = GiftArtKind.TROPHY),
    GiftCatalogItem("g_firework", "Firework", GiftTrayTab.GIFT, 2_499L, 550, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFFFACC15), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("g_celestial_wing", "Celestial Wing", GiftTrayTab.GIFT, 4_999L, 1_100, primaryColor = Color(0xFFC084FC), secondaryColor = Color(0xFF38BDF8), artKind = GiftArtKind.WING),
    GiftCatalogItem("g_doomsday", "Doomsday Clock", GiftTrayTab.GIFT, 5_999L, 1_300, primaryColor = Color(0xFF7C3AED), secondaryColor = Color(0xFFF59E0B), artKind = GiftArtKind.CHRONO),
    GiftCatalogItem("g_chairman", "Chairman", GiftTrayTab.GIFT, 9_999L, 2_200, primaryColor = Color(0xFFDC2626), secondaryColor = Color(0xFFFBBF24), artKind = GiftArtKind.CROWN),
    GiftCatalogItem("g_ferrari", "Rainbow Ferrari", GiftTrayTab.GIFT, 9_999L, 2_200, badge = "NEW", primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFFEC4899), artKind = GiftArtKind.CAR),
    GiftCatalogItem("g_moon_elope", "Moon Elope", GiftTrayTab.GIFT, 18_888L, 4_200, primaryColor = Color(0xFF6366F1), secondaryColor = Color(0xFFF472B6), artKind = GiftArtKind.SHIP),
    GiftCatalogItem("g_sakura_kiss", "Sakura Kiss", GiftTrayTab.GIFT, 19_999L, 4_500, primaryColor = Color(0xFFF472B6), secondaryColor = Color(0xFFFDA4AF), artKind = GiftArtKind.SAKURA),
    GiftCatalogItem("g_kamehameha", "Plasma Blast", GiftTrayTab.GIFT, 19_999L, 4_500, primaryColor = Color(0xFF06B6D4), secondaryColor = Color(0xFFF97316), artKind = GiftArtKind.ASTRA),
    GiftCatalogItem("g_kitsune", "Kitsune Blaze", GiftTrayTab.GIFT, 19_999L, 4_500, primaryColor = Color(0xFFEF4444), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("g_cyber", "Cyber Hacker", GiftTrayTab.GIFT, 25_000L, 5_600, primaryColor = Color(0xFF3B82F6), secondaryColor = Color(0xFF22D3EE), artKind = GiftArtKind.SPACE_STATION),
    GiftCatalogItem("g_divya_astra", "Divya Astra", GiftTrayTab.GIFT, 39_999L, 8_800, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFEA580C), artKind = GiftArtKind.ASTRA),
    GiftCatalogItem("g_time_freeze", "Time Freeze", GiftTrayTab.GIFT, 39_999L, 8_800, primaryColor = Color(0xFFFBBF24), secondaryColor = Color(0xFF78350F), artKind = GiftArtKind.CHRONO),
    GiftCatalogItem("g_rose_car", "Rose Car", GiftTrayTab.GIFT, 39_999L, 8_800, primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFFFBCFE8), artKind = GiftArtKind.CAR),
    GiftCatalogItem("g_snap_fire", "Snap Fire", GiftTrayTab.GIFT, 45_000L, 9_500, primaryColor = Color(0xFFFB7185), secondaryColor = Color(0xFF4F46E5), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("g_paradise", "Paradise Ship", GiftTrayTab.GIFT, 54_999L, 12_000, badge = "EPIC", rarity = GiftRarity.EPIC, primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFF1D4ED8), artKind = GiftArtKind.SHIP),
    GiftCatalogItem("g_couple_dance", "Couple Dance", GiftTrayTab.GIFT, 59_999L, 13_500, badge = "EPIC", rarity = GiftRarity.EPIC, primaryColor = Color(0xFF6366F1), secondaryColor = Color(0xFFA855F7), artKind = GiftArtKind.WING),
    GiftCatalogItem("g_shadow_dragon", "Shadow Dragon", GiftTrayTab.GIFT, 70_000L, 16_000, badge = "EPIC", rarity = GiftRarity.EPIC, primaryColor = Color(0xFF7C3AED), secondaryColor = Color(0xFF312E81), artKind = GiftArtKind.DRAGON),
    GiftCatalogItem("g_shadow_throne", "Shadow Throne", GiftTrayTab.GIFT, 129_999L, 28_000, badge = "LEGENDARY", rarity = GiftRarity.LEGENDARY, primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFF3B0764), artKind = GiftArtKind.CROWN),
    GiftCatalogItem("g_make_wish", "Make a Wish", GiftTrayTab.GIFT, 130_000L, 29_000, badge = "LEGENDARY", rarity = GiftRarity.LEGENDARY, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("g_beyond_walls", "Beyond the Walls", GiftTrayTab.GIFT, 299_999L, 65_000, badge = "LEGENDARY", rarity = GiftRarity.LEGENDARY, primaryColor = Color(0xFFF472B6), secondaryColor = Color(0xFFFACC15), artKind = GiftArtKind.SAKURA),
    GiftCatalogItem("g_sakura_shrine", "Sakura Shrine", GiftTrayTab.GIFT, 299_999L, 65_000, badge = "LEGENDARY", rarity = GiftRarity.LEGENDARY, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFF472B6), artKind = GiftArtKind.SAKURA),

    // ---- MARKET TAB (6-8 low-coin + meme picks & special 1500..3500 market gifts) ----
    GiftCatalogItem("m_cutting_chai", "Cutting Chai", GiftTrayTab.MARKET, 80L, 20, badge = "DEAL", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFD97706), secondaryColor = Color(0xFF92400E), artKind = GiftArtKind.CHAI),
    GiftCatalogItem("m_ice_cola", "Ice Cola", GiftTrayTab.MARKET, 120L, 30, badge = "NEW", rarity = GiftRarity.MARKET, primaryColor = Color(0xFF0EA5E9), secondaryColor = Color(0xFF1E3A8A), artKind = GiftArtKind.POTION),
    GiftCatalogItem("m_meme_lol", "XD Laugh", GiftTrayTab.MARKET, 220L, 50, badge = "MEME", rarity = GiftRarity.MEME, primaryColor = Color(0xFFFACC15), secondaryColor = Color(0xFFEA580C), artKind = GiftArtKind.MEME_LAUGH),
    GiftCatalogItem("m_giga_swag", "Swag Shades", GiftTrayTab.MARKET, 350L, 80, badge = "MEME", rarity = GiftRarity.MEME, primaryColor = Color(0xFF334155), secondaryColor = Color(0xFF38BDF8), artKind = GiftArtKind.MEME_CHAD),
    GiftCatalogItem("m_bling_chain", "Gold Bling", GiftTrayTab.MARKET, 499L, 110, badge = "HOT", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFFBBF24), secondaryColor = Color(0xFFB45309), artKind = GiftArtKind.CROWN),
    GiftCatalogItem("m_lucky_bomb", "Bomb Meme", GiftTrayTab.MARKET, 650L, 145, badge = "MEME", rarity = GiftRarity.MEME, primaryColor = Color(0xFFEF4444), secondaryColor = Color(0xFFF59E0B), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("m_bado_badi", "Bado Badi Star", GiftTrayTab.MARKET, 1_500L, 350, badge = "MEME", rarity = GiftRarity.MEME, primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFFFACC15), artKind = GiftArtKind.MEME_LAUGH),
    GiftCatalogItem("m_trophy", "Market Trophy", GiftTrayTab.MARKET, 1_500L, 360, badge = "1.5K", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.TROPHY),
    GiftCatalogItem("m_neon_dj", "Neon DJ Deck", GiftTrayTab.MARKET, 1_888L, 440, badge = "MKT", rarity = GiftRarity.MARKET, primaryColor = Color(0xFF8B5CF6), secondaryColor = Color(0xFF22D3EE), artKind = GiftArtKind.MUSIC_BOX),
    GiftCatalogItem("m_sky_lanterns", "Sky Lanterns", GiftTrayTab.MARKET, 2_000L, 480, badge = "HOT", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFF97316), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.FIREWORK),
    GiftCatalogItem("m_royal_bouquet", "Royal Bouquet", GiftTrayTab.MARKET, 2_499L, 580, badge = "MKT", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFFFB7185), artKind = GiftArtKind.ROSE),
    GiftCatalogItem("m_golden_ride", "Market Mustang", GiftTrayTab.MARKET, 2_800L, 650, badge = "MKT", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFDC2626), artKind = GiftArtKind.CAR),
    GiftCatalogItem("m_disco_star", "Diamond Disco", GiftTrayTab.MARKET, 3_200L, 740, badge = "NEW", rarity = GiftRarity.MARKET, primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFFA855F7), artKind = GiftArtKind.SPACE_STATION),
    GiftCatalogItem("m_maharaja", "Maharaja Crown", GiftTrayTab.MARKET, 3_500L, 850, badge = "MAX", rarity = GiftRarity.MARKET, primaryColor = Color(0xFFFBBF24), secondaryColor = Color(0xFF7C3AED), artKind = GiftArtKind.CROWN),

    // ---- MEME TAB (Funny & Expressive Meme Gifts) ----
    GiftCatalogItem("mm_poop", "Poop Yum", GiftTrayTab.MEME, 10L, 5, badge = "YUM", rarity = GiftRarity.MEME, primaryColor = Color(0xFF92400E), secondaryColor = Color(0xFFFBBF24), artKind = GiftArtKind.MEME_POOP),
    GiftCatalogItem("mm_chai_peelo", "Chai Pee Lo", GiftTrayTab.MEME, 120L, 30, badge = "DESI", rarity = GiftRarity.MEME, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFF78350F), artKind = GiftArtKind.CHAI),
    GiftCatalogItem("mm_moye", "Moye Moye", GiftTrayTab.MEME, 299L, 70, badge = "VIRAL", rarity = GiftRarity.MEME, primaryColor = Color(0xFF6366F1), secondaryColor = Color(0xFFEC4899), artKind = GiftArtKind.MEME_LAUGH),
    GiftCatalogItem("mm_d4", "D4 🤣🤣", GiftTrayTab.MEME, 500L, 120, badge = "HOT", rarity = GiftRarity.MEME, primaryColor = Color(0xFFFACC15), secondaryColor = Color(0xFFEF4444), artKind = GiftArtKind.MEME_LAUGH),
    GiftCatalogItem("mm_thala", "Thala 7", GiftTrayTab.MEME, 777L, 180, badge = "TFAR", rarity = GiftRarity.MEME, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFF2563EB), artKind = GiftArtKind.MEME_THALA),
    GiftCatalogItem("mm_system_hang", "System Hang", GiftTrayTab.MEME, 999L, 240, badge = "MEME", rarity = GiftRarity.MEME, primaryColor = Color(0xFF10B981), secondaryColor = Color(0xFF1E293B), artKind = GiftArtKind.MEME_CHAD),
    GiftCatalogItem("mm_bado_badi", "Bado Badi", GiftTrayTab.MEME, 1_500L, 360, badge = "HIT", rarity = GiftRarity.MEME, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFFFBBF24), artKind = GiftArtKind.MEME_LAUGH),
    GiftCatalogItem("mm_elvish", "Elvish Bhai", GiftTrayTab.MEME, 1_999L, 480, badge = "SYSTM", rarity = GiftRarity.MEME, primaryColor = Color(0xFF7C3AED), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.MEME_CHAD),
    GiftCatalogItem("mm_gigachad", "Giga Chad", GiftTrayTab.MEME, 2_499L, 600, badge = "CHAD", rarity = GiftRarity.MEME, primaryColor = Color(0xFF64748B), secondaryColor = Color(0xFF38BDF8), artKind = GiftArtKind.MEME_CHAD),
    GiftCatalogItem("mm_sigma", "Sigma Boss", GiftTrayTab.MEME, 3_500L, 840, badge = "OP", rarity = GiftRarity.MEME, primaryColor = Color(0xFFDC2626), secondaryColor = Color(0xFFF59E0B), artKind = GiftArtKind.CROWN),

    // ---- PACKAGE TAB (Owned Inventory Gifts - 0 Coin Send) ----
    GiftCatalogItem("pkg_pills", "Pills", GiftTrayTab.PACKAGE, 0L, 20, badge = "BAG", rarity = GiftRarity.PACKAGE, primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.PILL),
    GiftCatalogItem("pkg_roses", "Roses", GiftTrayTab.PACKAGE, 0L, 35, badge = "BAG", rarity = GiftRarity.PACKAGE, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFF10B981), artKind = GiftArtKind.ROSE),
    GiftCatalogItem("pkg_masbaha", "Masbaha", GiftTrayTab.PACKAGE, 0L, 50, badge = "BAG", rarity = GiftRarity.PACKAGE, primaryColor = Color(0xFF94A3B8), secondaryColor = Color(0xFFE2E8F0), artKind = GiftArtKind.MASBAHA),
    GiftCatalogItem("pkg_love_u", "Love U", GiftTrayTab.PACKAGE, 0L, 40, badge = "BAG", rarity = GiftRarity.PACKAGE, primaryColor = Color(0xFFFB7185), secondaryColor = Color(0xFFF43F5E), artKind = GiftArtKind.PIXEL_HEART),

    // ---- VIP TAB (VIP Level Gated + Gold Balance Gated) ----
    GiftCatalogItem("vip_crown", "VIP Crown", GiftTrayTab.VIP, 99L, 30, requiredVip = 1, badge = "VIP1", rarity = GiftRarity.VIP, primaryColor = Color(0xFFFBBF24), secondaryColor = Color(0xFFB45309), artKind = GiftArtKind.CROWN),
    GiftCatalogItem("vip_vr", "VR Headset", GiftTrayTab.VIP, 150L, 45, requiredVip = 3, badge = "VIP3", rarity = GiftRarity.VIP, primaryColor = Color(0xFF38BDF8), secondaryColor = Color(0xFFA855F7), artKind = GiftArtKind.VR),
    GiftCatalogItem("vip_monster", "Monster Ball", GiftTrayTab.VIP, 520L, 140, requiredVip = 5, badge = "VIP5", rarity = GiftRarity.VIP, primaryColor = Color(0xFFEF4444), secondaryColor = Color(0xFFCBD5E1), artKind = GiftArtKind.MONSTER_BALL),
    GiftCatalogItem("vip_lamp", "Magic Lamp", GiftTrayTab.VIP, 2_000L, 520, requiredVip = 7, badge = "VIP7", rarity = GiftRarity.VIP, primaryColor = Color(0xFFFACC15), secondaryColor = Color(0xFF7C3AED), artKind = GiftArtKind.LAMP),
    GiftCatalogItem("vip_music", "Music Box", GiftTrayTab.VIP, 5_200L, 1_300, requiredVip = 9, badge = "VIP9", rarity = GiftRarity.VIP, primaryColor = Color(0xFFC084FC), secondaryColor = Color(0xFFFDE047), artKind = GiftArtKind.MUSIC_BOX),
    GiftCatalogItem("vip_jet", "VIP Jet", GiftTrayTab.VIP, 6_999L, 1_750, requiredVip = 10, badge = "VIP10", rarity = GiftRarity.VIP, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFF1D4ED8), artKind = GiftArtKind.SPACE_STATION),
    GiftCatalogItem("vip_moto", "Motorcycle", GiftTrayTab.VIP, 8_888L, 2_250, requiredVip = 11, badge = "VIP11", rarity = GiftRarity.VIP, primaryColor = Color(0xFFF43F5E), secondaryColor = Color(0xFF64748B), artKind = GiftArtKind.MOTORCYCLE),
    GiftCatalogItem("vip_card", "VIP Card", GiftTrayTab.VIP, 12_000L, 3_200, requiredVip = 12, badge = "VIP12", rarity = GiftRarity.VIP, primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFF78350F), artKind = GiftArtKind.VIP_CARD)
)

const val FAMILY_CREATION_COST_COINS = 50_000L

enum class FamilyJoinPolicy(val label: String) {
    ANYONE("Anyone"),
    BY_APPROVAL("By approval")
}

data class FamilyMember(
    val id: String,
    val name: String,
    val role: String,
    val weeklyPoints: Long,
    val avatarColor: Color
)

data class FamilyNewsEntry(
    val id: String,
    val message: String,
    val timeLabel: String
)

data class ChaudharyFamily(
    val id: String,
    val name: String,
    val sign: String,
    val level: Int,
    val intro: String,
    val announcement: String,
    val leaderName: String,
    val memberCount: Int,
    val maxMembers: Int = 120,
    val weeklyRank: Int,
    val activeness: Long,
    val activenessGoal: Long,
    val weeklyActiveness: Long,
    val joinPolicy: FamilyJoinPolicy = FamilyJoinPolicy.ANYONE,
    val accentColor: Color,
    val avatarImagePath: String = "",
    val isCustom: Boolean = false,
    val members: List<FamilyMember> = emptyList(),
    val news: List<FamilyNewsEntry> = emptyList()
)

val DefaultChaudharyFamilies: List<ChaudharyFamily> = listOf(
    ChaudharyFamily(
        id = "391695",
        name = "Bhaichara",
        sign = "CHDY",
        level = 7,
        intro = "Family rules\n1 Daily free spin & check-in\n2 Send daily Family gifts\n3 Donate 50 Gold for weekly activeness chest",
        announcement = "Welcome to Bhaichara Chaudhary Family! Weekly chest opens Sunday.",
        leaderName = "Chaudhary Saab",
        memberCount = 18,
        maxMembers = 120,
        weeklyRank = 119,
        activeness = 3_921_352L,
        activenessGoal = 6_240_000L,
        weeklyActiveness = 516_000L,
        joinPolicy = FamilyJoinPolicy.ANYONE,
        accentColor = Color(0xFF7C3AED),
        members = listOf(
            FamilyMember("fm1", "Chaudhary Saab", "Leader", 184_500L, Color(0xFFF59E0B)),
            FamilyMember("fm2", "Aarohi", "Deputy", 142_300L, Color(0xFFEC4899)),
            FamilyMember("fm3", "JAAT", "Elder", 98_200L, Color(0xFF3B82F6)),
            FamilyMember("fm4", "Spidey", "Member", 64_000L, Color(0xFFEF4444)),
            FamilyMember("fm5", "Vinasha", "Member", 27_000L, Color(0xFF8B5CF6))
        ),
        news = listOf(
            FamilyNewsEntry("fn1", "Chaudhary Saab boosted Family Activeness +5,000", "12m ago"),
            FamilyNewsEntry("fn2", "Aarohi sent 3D Gift Paradise Ship in Family Room", "38m ago"),
            FamilyNewsEntry("fn3", "JAAT donated 50 Gold for Weekly Activeness Chest", "1h ago")
        )
    ),
    ChaudharyFamily(
        id = "108420",
        name = "Raaj Darbar",
        sign = "RICH",
        level = 10,
        intro = "Welcome to Raaj Darbar — Royal Ludo & Voice PK Family",
        announcement = "Top 3 weekly active members win 50,000 Gold Red Packet!",
        leaderName = "JAAT",
        memberCount = 176,
        maxMembers = 200,
        weeklyRank = 4,
        activeness = 5_840_000L,
        activenessGoal = 6_240_000L,
        weeklyActiveness = 924_000L,
        joinPolicy = FamilyJoinPolicy.ANYONE,
        accentColor = Color(0xFFF59E0B),
        members = listOf(
            FamilyMember("rm1", "JAAT", "Leader", 320_000L, Color(0xFFF59E0B)),
            FamilyMember("rm2", "Abhii Rajput", "Deputy", 210_000L, Color(0xFF3B82F6)),
            FamilyMember("rm3", "Riya", "Member", 145_000L, Color(0xFFEC4899))
        ),
        news = listOf(
            FamilyNewsEntry("rn1", "Raaj Darbar reached Weekly Rank #4 in Chaudhary World", "20m ago"),
            FamilyNewsEntry("rn2", "Abhii Rajput hosted Jackaroo Tournament", "2h ago")
        )
    ),
    ChaudharyFamily(
        id = "770007",
        name = "Chaudhary Squad",
        sign = "ROYAL",
        level = 10,
        intro = "Official Chaudhary Squad for Ludo, Mic Grab & daily chest drops",
        announcement = "Voice PK starts at 9 PM daily — earn double Family points!",
        leaderName = "Pathan",
        memberCount = 174,
        maxMembers = 200,
        weeklyRank = 9,
        activeness = 5_110_200L,
        activenessGoal = 6_240_000L,
        weeklyActiveness = 780_000L,
        joinPolicy = FamilyJoinPolicy.ANYONE,
        accentColor = Color(0xFFEC4899),
        members = listOf(
            FamilyMember("cm1", "Pathan", "Leader", 280_000L, Color(0xFFEA580C)),
            FamilyMember("cm2", "Sid", "Deputy", 176_000L, Color(0xFF8B5CF6)),
            FamilyMember("cm3", "Karan", "Member", 98_500L, Color(0xFF10B981))
        ),
        news = listOf(
            FamilyNewsEntry("cn1", "Pathan launched a 500K Red Packet in Chaudhary Room", "15m ago"),
            FamilyNewsEntry("cn2", "Sid reached 176K Weekly Activeness", "3h ago")
        )
    ),
    ChaudharyFamily(
        id = "442910",
        name = "Gamers Empire",
        sign = "GAMERS",
        level = 9,
        intro = "Welcome to Gamers Empire — Chess, Pool & Who's the Spy Pros",
        announcement = "Recruiting active daily game winners!",
        leaderName = "Spidey",
        memberCount = 137,
        maxMembers = 150,
        weeklyRank = 18,
        activeness = 4_250_800L,
        activenessGoal = 6_240_000L,
        weeklyActiveness = 612_000L,
        joinPolicy = FamilyJoinPolicy.BY_APPROVAL,
        accentColor = Color(0xFF3B82F6),
        members = listOf(
            FamilyMember("gm1", "Spidey", "Leader", 240_000L, Color(0xFFEF4444)),
            FamilyMember("gm2", "Neha", "Deputy", 154_000L, Color(0xFF06B6D4))
        ),
        news = listOf(
            FamilyNewsEntry("gn1", "Spidey won 12 Who's the Spy rounds in a row!", "45m ago")
        )
    ),
    ChaudharyFamily(
        id = "512890",
        name = "Superior Unity",
        sign = "SUPER",
        level = 10,
        intro = "Success is never standing alone — Welcome to Superior Family",
        announcement = "Daily 50 Gold donation unlocks weekend Mega Chest!",
        leaderName = "Vinasha",
        memberCount = 130,
        maxMembers = 160,
        weeklyRank = 24,
        activeness = 3_980_000L,
        activenessGoal = 6_240_000L,
        weeklyActiveness = 540_000L,
        joinPolicy = FamilyJoinPolicy.ANYONE,
        accentColor = Color(0xFF10B981),
        members = listOf(
            FamilyMember("sm1", "Vinasha", "Leader", 215_000L, Color(0xFFDB2777)),
            FamilyMember("sm2", "Kabir", "Member", 118_000L, Color(0xFF22C55E))
        ),
        news = listOf(
            FamilyNewsEntry("sn1", "Vinasha posted new Weekly Rules", "1h ago")
        )
    )
)


