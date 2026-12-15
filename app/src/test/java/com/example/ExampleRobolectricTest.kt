package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Chaudhary World", appName)
    }

    @Test
    fun `app launches and navigates across shop payment flow tabs and games`() {
        composeRule.waitForIdle()
        // Claim and close Daily Login (grants +2,50,000 coins => 3,00,200 total)
        composeRule.onNodeWithTag("daily_login_action_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("daily_login_action_btn") and androidx.compose.ui.test.hasText("Done")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("close_daily_login_btn").performClick()
        composeRule.waitForIdle()

        // Test Ranking, Tasks, Friends quick tiles on Home
        composeRule.onNodeWithTag("home_quick_ranking").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("close_ranking_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_quick_tasks").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("close_daily_tasks_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_quick_friends").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("close_friends_btn").performClick()
        composeRule.waitForIdle()

        // Open Shop and verify all 4 tabs + Payment Checkout gating
        composeRule.onNodeWithTag("home_quick_shop").performClick()
        composeRule.waitForIdle()

        // 1. Gold tab: verify discounted ₹60 price & Payment Checkout cancel + confirm
        composeRule.onNodeWithText("₹60").assertIsDisplayed()
        composeRule.onNodeWithTag("buy_gold_starter_60").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("payment_checkout_dialog").assertIsDisplayed()
        // Cancel first: balance must remain 3,00,200 (never credited on cancel)
        composeRule.onNodeWithTag("payment_cancel_btn").performClick()
        composeRule.waitForIdle()
        val balText = composeRule.onNodeWithTag("shop_balance_text").fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
        assertEquals("3,00,200", balText)

        // Confirm payment: 5,00,000 coins credited only after payment verification
        composeRule.onNodeWithTag("buy_gold_starter_60").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("payment_confirm_btn").performClick()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(1500))
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("payment_receipt_done_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("payment_receipt_done_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("shop_balance_text") and androidx.compose.ui.test.hasText("8,00,200")).fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Red Packets tab: verify ₹39, ₹99, ₹299 and purchase flow
        composeRule.onNodeWithTag("shop_tab_red_packets").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("₹39").assertIsDisplayed()
        composeRule.onNodeWithText("₹99").assertIsDisplayed()
        composeRule.onNodeWithText("₹299").assertIsDisplayed()
        composeRule.onNodeWithTag("buy_rp_500k").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("payment_confirm_btn").performClick()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(1500))
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("payment_receipt_done_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("payment_receipt_done_btn").performClick()
        composeRule.waitForIdle()

        // 3. VIP tab: verify ₹39, ₹149, ₹249
        composeRule.onNodeWithTag("shop_tab_vip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("₹39").assertIsDisplayed()
        composeRule.onNodeWithText("₹149").assertIsDisplayed()
        composeRule.onNodeWithText("₹249").assertIsDisplayed()

        // 4. Rings tab: preview & buy Flower Ring (5,200 coins)
        composeRule.onNodeWithTag("shop_tab_rings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ring_card_ring_flower").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ring_buy_confirm_btn").performClick()
        composeRule.waitForIdle()

        // Check History & My Items dialogs
        composeRule.onNodeWithTag("shop_history_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_history_dialog").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("shop_my_items_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shop_my_items_dialog").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("close_shop_btn").performClick()
        composeRule.waitForIdle()

        // Launch & exit all 8 games from Home
        val gameTags = listOf(
            "game_card_whos_the_spy",
            "game_card_oh_my_card",
            "game_card_mic_grab",
            "game_card_ludo",
            "game_card_jackaroo",
            "game_card_pool",
            "game_card_chess",
            "game_card_astra"
        )
        gameTags.forEach { tag ->
            composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag(tag))
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithContentDescription("Back to Home").performClick()
            composeRule.waitForIdle()
        }

        // Navigate across all 5 bottom tabs + Rooms screen interactions
        composeRule.onNodeWithTag("nav_tab_rooms").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_tab_recents").performClick()
        composeRule.onNodeWithTag("room_tab_joined").performClick()
        composeRule.onNodeWithTag("room_tab_games").performClick()
        composeRule.onNodeWithTag("room_tab_events").performClick()
        composeRule.onNodeWithTag("room_tab_online").performClick()
        composeRule.onNodeWithTag("your_room_enter_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Leave Room").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_chat").performClick()
        composeRule.waitForIdle()

        // New member initially sees only Chaudhary World chat (no pre-added friend chats)
        composeRule.onNodeWithTag("chat_row_chat_chaudhary_world").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("chat_row_chat_friend_p1").fetchSemanticsNodes().size)

        // Open Chaudhary World chat & claim one-time 3M Gold Red Packet
        composeRule.onNodeWithTag("chat_row_chat_chaudhary_world").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_red_packet_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("claim_welcome_red_packet_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText("3M Gold Claimed ✓")).fetchSemanticsNodes().isNotEmpty()
        }

        // Second tap must NOT open claim dialog again (works only first time)
        composeRule.onNodeWithTag("welcome_red_packet_card").performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("claim_welcome_red_packet_btn").fetchSemanticsNodes().size)

        composeRule.onNodeWithTag("chat_detail_back_btn").performClick()
        composeRule.waitForIdle()

        // Open Friends Directory -> New Friends -> Add Aarohi -> Verify chat unlocks
        composeRule.onNodeWithTag("chat_friends_directory_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("new_friends_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dir_add_friend_p1").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("dir_add_friend_p1").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("friends_dir_lazy_column").performScrollToNode(hasTestTag("friend_row_p1"))
        composeRule.onNodeWithTag("friend_row_p1").assertIsDisplayed()
        composeRule.onNodeWithTag("friends_dir_back_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("chat_row_chat_friend_p1").fetchSemanticsNodes().isNotEmpty()
        }

        // Open unlocked friend chat & send a message
        composeRule.onNodeWithTag("chat_row_chat_friend_p1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_message_input").performTextInput("Hello Aarohi")
        composeRule.onNodeWithTag("chat_send_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText("Hello Aarohi")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("chat_detail_back_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_discover").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_moments_card").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_church_card").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_family_card").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_nearby_card").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_moments_card").performClick()
        composeRule.waitForIdle()
        // Moments start empty with zero pre-filled fake posts
        composeRule.onNodeWithTag("moments_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("post_moment_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("moment_composer_input").performTextInput("First evening win in Chaudhary World!")
        composeRule.onNodeWithTag("moment_publish_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText("First evening win in Chaudhary World!")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("discover_sub_back_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText("37,95,000 COINS")).fetchSemanticsNodes().isNotEmpty()
        }

        // Verify Daily Login / Tasks & My Room are removed from Profile, replaced by CP Life
        assertEquals(0, composeRule.onAllNodesWithText("Daily Login").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_tasks_btn").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_tile_my_room").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("profile_tile_cp_life").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_tile_cp_life").performClick()
        composeRule.waitForIdle()

        // Propose CP to Friend Aarohi (5,280 Guard Pts >= 5,000) with owned Ring + Gift
        composeRule.onNodeWithTag("cp_propose_btn_p1").assertIsDisplayed()
        composeRule.onNodeWithTag("cp_propose_btn_p1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cp_propose_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("cp_send_proposal_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("My CP ♥").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cp_life_back_btn").performClick()
        composeRule.waitForIdle()

        // Verify Stats starts at 0 rounds with no fake game history
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_stats_row"))
        composeRule.onNodeWithTag("profile_stats_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("my_statistics_overlay").assertIsDisplayed()
        val initialRoundsText = composeRule.onNodeWithTag("stats_total_rounds_text").fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
        assertEquals("0", initialRoundsText)
        composeRule.onNodeWithTag("stats_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_tab_recent").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stats_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_share_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stats_share_card_dialog").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("WePlay", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("stats_share_moments_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("moments_feed_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("moments_overlay_back_btn").performClick()
        composeRule.waitForIdle()

        // Verify My Pages -> Create Page + Add Story
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_my_pages_row"))
        composeRule.onNodeWithTag("profile_my_pages_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("my_pages_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("my_pages_create_cta").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_page_name_input").performTextInput("Moonlit Diaries")
        composeRule.onNodeWithTag("create_page_about_input").performTextInput("Stories and late night chai")
        composeRule.onNodeWithTag("create_page_submit_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Moonlit Diaries").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Moonlit Diaries").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("page_story_input").performTextInput("Rainy evening chapter 1")
        composeRule.onNodeWithTag("page_publish_story_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Rainy evening chapter 1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("my_pages_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("my_pages_back_btn").performClick()
        composeRule.waitForIdle()

        // Verify Profile -> Moments opens the shared Moments feed with our published post
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_moments_row"))
        composeRule.onNodeWithTag("profile_moments_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("moments_feed_screen").assertIsDisplayed()
        composeRule.onNodeWithText("First evening win in Chaudhary World!").assertIsDisplayed()
        composeRule.onNodeWithTag("moments_overlay_back_btn").performClick()
        composeRule.waitForIdle()

        // Open Profile Settings -> Privacy -> Toggle Hide Location & Incognito Visit
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_settings_btn"))
        composeRule.onNodeWithTag("profile_settings_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_privacy_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("privacy_hide_location_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("privacy_back_btn").performClick()
        composeRule.waitForIdle()

        // Settings -> Edit Profile -> Verify Signature & User ID fields -> Back to Profile
        composeRule.onNodeWithTag("settings_edit_profile_row").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("edit_profile_signature_row").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_profile_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_settings_btn").assertIsDisplayed()

        // Finish 1 real round of Who's The Spy and verify Stats records exactly 1 real round
        composeRule.onNodeWithTag("nav_tab_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("game_card_whos_the_spy"))
        composeRule.onNodeWithTag("game_card_whos_the_spy").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("spy_clue_btn_0").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(androidx.compose.ui.test.hasText("Spidey") and androidx.compose.ui.test.hasClickAction()).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Back to Home").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_stats_row"))
        composeRule.onNodeWithTag("profile_stats_row").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("stats_total_rounds_text") and androidx.compose.ui.test.hasText("1")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stats_lazy_column").performScrollToNode(hasTestTag("stats_game_row_WHOS_THE_SPY"))
        composeRule.onNodeWithTag("stats_game_row_WHOS_THE_SPY").assertIsDisplayed()
        composeRule.onNodeWithText("Who's the Spy").assertIsDisplayed()
        composeRule.onNodeWithText("Played: 1 round").assertIsDisplayed()
        composeRule.onNodeWithTag("stats_back_btn").performClick()
        composeRule.waitForIdle()

        // 10. Open Voice Room and verify 5-Tab Gift Tray, Combo (1..99), Market 1500..3500, Meme, VIP lock, Package, Gold gating, and 3D Animation
        composeRule.onNodeWithTag("nav_tab_rooms").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("your_room_enter_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_open_gift_tray_btn").performClick()
        composeRule.waitForIdle()

        // Verify all 5 tabs: Gift, Market, Meme, Package, VIP
        composeRule.onNodeWithTag("gift_tray_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_tab_gift").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_tab_market").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_tab_meme").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_tab_package").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_tab_vip").assertIsDisplayed()

        // Verify Gold Gating: Beyond the Walls (299,999 coins) x 30 (89,99,970) > ~37,95,000 balance => shows "Get Gold"
        composeRule.onNodeWithTag("gift_grid").performScrollToNode(hasTestTag("gift_card_g_beyond_walls"))
        composeRule.onNodeWithTag("gift_card_g_beyond_walls").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_combo_selector_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_combo_opt_30").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasTestTag("gift_send_confirm_btn") and androidx.compose.ui.test.hasText("Get Gold")
        ).assertIsDisplayed()

        // Verify Market tab: low-coin + meme items and 1500..3500 range gifts
        composeRule.onNodeWithTag("gift_tab_market").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_card_m_cutting_chai").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_grid").performScrollToNode(hasTestTag("gift_card_m_maharaja"))
        composeRule.onNodeWithTag("gift_card_m_maharaja").assertIsDisplayed()
        composeRule.onNodeWithText("3,500").assertIsDisplayed()

        // Verify Meme tab + all 8 Combo Multipliers (1, 3, 7, 10, 15, 30, 65, 99) + 3D celebration send
        composeRule.onNodeWithTag("gift_tab_meme").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_card_mm_d4").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_combo_selector_btn").performClick()
        composeRule.waitForIdle()
        listOf(1, 3, 7, 10, 15, 30, 65, 99).forEach { count ->
            composeRule.onNodeWithTag("gift_combo_opt_$count").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("gift_combo_opt_3").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_send_confirm_btn").performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("gift_3d_celebration_overlay").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("gift_3d_celebration_overlay").performClick()
        composeRule.waitForIdle()

        // Verify VIP tab gating: VIP7 Magic Lamp is locked ("VIP 7") for VIP6 user, VIP3 VR Headset can Send
        composeRule.onNodeWithTag("room_open_gift_tray_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_tab_vip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_card_vip_lamp").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasTestTag("gift_send_confirm_btn") and androidx.compose.ui.test.hasText("VIP 7")
        ).assertIsDisplayed()

        composeRule.onNodeWithTag("gift_card_vip_vr").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasTestTag("gift_send_confirm_btn") and androidx.compose.ui.test.hasText("Send")
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("gift_send_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("gift_3d_celebration_overlay").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("gift_3d_celebration_overlay").performClick()
        composeRule.waitForIdle()

        // Verify Package tab sends owned bag item (Pills x2 -> x1) for 0 extra gold
        composeRule.onNodeWithTag("room_open_gift_tray_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_tab_package").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_card_pkg_pills").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            hasTestTag("gift_card_pkg_pills") and androidx.compose.ui.test.hasText("x2", substring = true)
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("gift_send_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("gift_3d_celebration_overlay").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("gift_3d_celebration_overlay").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("Leave Room").performClick()
        composeRule.waitForIdle()

        // 11. Send a gift from unlocked Friend Chat Gift Tray & verify 3D celebration overlay
        composeRule.onNodeWithTag("nav_tab_chat").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_row_chat_friend_p1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_open_gift_tray_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_tab_market").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_card_m_cutting_chai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_send_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("gift_3d_celebration_overlay").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("gift_3d_celebration_overlay").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_detail_back_btn").performClick()
        composeRule.waitForIdle()

        // 12. Discover -> Chaudhary Family Hub -> Search -> Join Bhaichara -> Donate -> Create New Family (50,000 coins)
        composeRule.onNodeWithTag("nav_tab_discover").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_pill_family").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_family_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("family_hub_overlay").assertIsDisplayed()
        composeRule.onNodeWithText("Start your own Family").assertIsDisplayed()
        composeRule.onNodeWithTag("family_search_input").performTextInput("Bhaichara")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("family_row_391695").performClick()
        composeRule.waitForIdle()

        // Verify Family Detail Profile/Members/News tabs + Join + Donate
        composeRule.onNodeWithTag("family_detail_view").assertIsDisplayed()
        composeRule.onNodeWithTag("family_join_leave_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("family_donate_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("family_donate_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("family_detail_tab_members").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("family_members_list").assertIsDisplayed()
        composeRule.onNodeWithTag("family_detail_tab_news").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("family_news_list").assertIsDisplayed()
        composeRule.onNodeWithTag("family_detail_back_btn").performClick()
        composeRule.waitForIdle()

        // Create New Family (50,000 coins) with custom Name + Sign badge
        composeRule.onNodeWithTag("family_open_create_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_family_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("create_family_name_input").performTextInput("Chaudhary Sher")
        composeRule.onNodeWithTag("create_family_sign_input").performTextInput("SHER")
        composeRule.onNodeWithTag("create_family_intro_input").performTextInput("Chaudhary Family unite for daily wins!")
        composeRule.onNodeWithTag("family_policy_approval").performClick()
        composeRule.onNodeWithTag("create_family_confirm_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasText("Chaudhary Sher")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("family_detail_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("family_hub_back_btn").performClick()
        composeRule.waitForIdle()

        // Verify Profile displays newly created Chaudhary Family card & zero forbidden text
        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_lazy_column").performScrollToNode(hasTestTag("profile_family_card"))
        composeRule.onNode(
            hasTestTag("profile_family_card") and androidx.compose.ui.test.hasText("Chaudhary Sher", substring = true)
        ).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("WePlay", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
    }
}
