package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ChaudharyViewModel
import com.example.data.MainTab
import com.example.data.ProfileSubPage
import com.example.ui.components.ChaudharyBottomBar
import com.example.ui.components.Gift3DCelebrationOverlay
import com.example.ui.components.GiftBroadcastTopBanner
import com.example.ui.games.GameHostScreen
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ChaudharyWorldTheme {
                ChaudharyWorldApp()
            }
        }
    }
}

@Composable
fun ChaudharyWorldApp(viewModel: ChaudharyViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (!state.isLoggedIn) {
        LoginScreen(
            state = state,
            onLoginSuccess = viewModel::loginWithProvider,
            onShowToast = viewModel::showToast
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        Scaffold(
            containerColor = BgDeep,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (state.activeGame == null && state.activeRoom == null && !state.showDailyTasks && !state.showWorldRoam && !state.showRanking && !state.showFriends && !state.showShop && !state.showCpLife && !state.showFamilyHub && !state.showMyPages && !state.showMyStats && !state.showMomentsOverlay && !(state.currentTab == MainTab.PROFILE && state.profileSubPage != ProfileSubPage.MAIN)) {
                    ChaudharyBottomBar(
                        currentTab = state.currentTab,
                        unreadChatCount = state.unreadChatCount,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (state.currentTab) {
                    MainTab.HOME -> HomeScreen(
                        state = state,
                        onSelectCategory = viewModel::selectCategory,
                        onOpenGame = viewModel::openGame,
                        onOpenRoom = viewModel::openRoom,
                        onOpenDailyTasks = viewModel::openDailyTasks,
                        onOpenDailyLogin = viewModel::openDailyLogin,
                        onOpenRanking = viewModel::openRanking,
                        onOpenFriends = viewModel::openFriends,
                        onOpenShop = viewModel::openShop,
                        onToggleFriend = viewModel::toggleFriend,
                        onToggleJoinClub = viewModel::toggleJoinClub,
                        onViewAllRooms = { viewModel.selectTab(MainTab.ROOMS) }
                    )
                    MainTab.ROOMS -> RoomsScreen(
                        state = state,
                        onOpenRoom = viewModel::openRoom,
                        onEnterPersonalRoom = viewModel::enterPersonalRoom,
                        onSelectRoomCategory = viewModel::selectRoomCategory,
                        onSearchQueryChange = viewModel::updateRoomSearch,
                        onCreateRoom = viewModel::createVoiceRoom
                    )
                    MainTab.CHAT -> ChatScreen(
                        state = state,
                        onOpenChat = viewModel::openChat,
                        onCloseChat = viewModel::closeChat,
                        onSendChatMessage = viewModel::sendChatMessage,
                        onSendRichGift = viewModel::sendRichGift,
                        onOpenShopTab = viewModel::openShop,
                        onClaimWelcomeRedPacket = viewModel::claimWelcomeChatRedPacket,
                        onClearAllUnread = viewModel::clearAllUnreadChats,
                        onToggleFriend = viewModel::toggleFriend,
                        onOpenOrStartFriendChat = viewModel::openOrStartFriendChat,
                        onAddFriendByQuery = viewModel::addFriendByQuery,
                        onJoinGroup = viewModel::joinDiscoverableGroup,
                        onCreateGroup = viewModel::createGroupChat,
                        onSendVoiceAudioMessage = viewModel::sendVoiceAudioChatMessage,
                        onSendImageMessage = viewModel::sendImageChatMessage,
                        onSendVideoMessage = viewModel::sendVideoChatMessage,
                        onSendGameInviteMessage = viewModel::sendGameInviteChatMessage,
                        onSendGiftForAll = viewModel::sendGiftForAllChatMessage,
                        onSendRedPacket = viewModel::sendRedPacketChatMessage,
                        onOpenFamilyProfile = viewModel::openFamilyHub,
                        onOpenGame = viewModel::openGame
                    )
                    MainTab.DISCOVER -> DiscoverScreen(
                        state = state,
                        onPostMoment = viewModel::postMoment,
                        onToggleLike = viewModel::toggleLikeMoment,
                        onAddMomentComment = viewModel::addMomentComment,
                        onDeleteMoment = viewModel::deleteMoment,
                        onPickImagePath = viewModel::savePickedImageToAppStorage,
                        onShowToast = viewModel::showToast,
                        onOpenCpLife = viewModel::openCpLife,
                        onOpenFamilyHub = viewModel::openFamilyHub,
                        onEnterPersonalRoom = viewModel::enterPersonalRoom,
                        onToggleFriend = viewModel::toggleFriend
                    )
                    MainTab.PROFILE -> ProfileScreen(
                        state = state,
                        onOpenShopTab = viewModel::openShop,
                        onOpenCpLife = viewModel::openCpLife,
                        onOpenFamilyHub = viewModel::openFamilyHub,
                        onOpenMoments = viewModel::openMomentsOverlay,
                        onOpenMyPages = viewModel::openMyPages,
                        onOpenMyStats = viewModel::openMyStats,
                        onUpdateName = viewModel::updatePlayerName,
                        onEquipFrame = viewModel::equipFrame,
                        onEquipEntrance = viewModel::equipEntrance,
                        onOpenSubPage = viewModel::openProfileSubPage,
                        onNavigateBackSubPage = viewModel::navigateBackFromProfileSubPage,
                        onUpdateStringField = viewModel::updateProfileStringField,
                        onUpdateBoolSetting = viewModel::updateProfileBoolSetting,
                        onToggleProfileTag = viewModel::toggleProfileTag,
                        onPickAvatarUri = viewModel::savePickedAvatarUri,
                        onOpenSwitchAccount = { viewModel.openSwitchAccountDialog(true) },
                        onSignOut = viewModel::signOut,
                        onDeleteAccount = viewModel::deleteAccount,
                        onShowToast = viewModel::showToast
                    )
                }
            }
        }

        // Voice Room Overlay
        state.activeRoom?.let { room ->
            VoiceRoomOverlay(
                room = room,
                state = state,
                onClose = viewModel::closeRoom,
                onToggleMic = viewModel::toggleMic,
                onSendMessage = viewModel::sendRoomMessage,
                onSendGift = viewModel::sendRoomGift,
                onSendRichGift = { gift, combo, recipient ->
                    viewModel.sendRichGift(gift, combo, recipient, null)
                },
                onThrowRedPacket = viewModel::throwRedPacketInRoom,
                onProposeRing = viewModel::proposeRingInRoom,
                onOpenShopTab = { tab -> viewModel.openShop(tab) },
                onDismissRoomBanner = viewModel::dismissRoomBanner,
                onLaunchGame = viewModel::openGame
            )
        }

        // Active Mini-Game Overlay
        state.activeGame?.let { gameId ->
            GameHostScreen(
                gameId = gameId,
                coins = state.profile.coins,
                onClose = viewModel::closeGame,
                onGameFinished = viewModel::onGameCompleted
            )
        }

        // Daily Tasks Full-Screen Overlay
        if (state.showDailyTasks) {
            DailyTasksOverlay(
                state = state,
                onClose = viewModel::closeDailyTasks,
                onOpenDailyLogin = viewModel::openDailyLogin,
                onClaimChest = viewModel::claimChest,
                onOpenGame = viewModel::openGame,
                onOpenWorldRoam = viewModel::openWorldRoam,
                onGoToDiscover = { viewModel.selectTab(MainTab.DISCOVER) },
                onGoToRooms = { viewModel.selectTab(MainTab.ROOMS) },
                onCopyInviteCode = { viewModel.showToast("Invite link copied! Code: 59N3QW") }
            )
        }

        // World Roam Mini-Map Overlay (Walk the Chaudhary World + Catch World Companion)
        if (state.showWorldRoam) {
            WorldRoamOverlay(
                state = state,
                onClose = viewModel::closeWorldRoam,
                onLogWalk = viewModel::logWorldWalkProgress,
                onCatchCompanion = viewModel::catchCompanion
            )
        }

        // Daily Login Reward Popup
        if (state.showDailyLogin) {
            DailyLoginDialog(
                state = state,
                onClaim = viewModel::claimDailyLoginReward,
                onDismiss = viewModel::closeDailyLogin
            )
        }

        // Ranking Overlay
        if (state.showRanking) {
            RankingOverlay(
                state = state,
                onClose = viewModel::closeRanking
            )
        }

        // Friends Overlay
        if (state.showFriends) {
            FriendsOverlay(
                state = state,
                onClose = viewModel::closeFriends,
                onToggleFriend = viewModel::toggleFriend,
                onOpenFriendChat = { player ->
                    viewModel.closeFriends()
                    viewModel.openOrStartFriendChat(player)
                }
            )
        }

        // CP Life Overlay
        if (state.showCpLife) {
            CpLifeOverlay(
                state = state,
                onClose = viewModel::closeCpLife,
                onToggleFriend = viewModel::toggleFriend,
                onBoostGuardWithGift = viewModel::boostGuardWithGift,
                onProposeCpWithRingAndGift = viewModel::proposeCpWithRingAndGift,
                onDissolveCp = viewModel::dissolveCp,
                onOpenShopTab = viewModel::openShop,
                onEnterCoupleRoom = viewModel::enterPersonalRoom
            )
        }

        // Chaudhary Family Hub & Detail Overlay
        if (state.showFamilyHub) {
            FamilyHubOverlay(
                state = state,
                onCloseHub = viewModel::closeFamilyHub,
                onSelectFamilyDetail = viewModel::openFamilyDetail,
                onJoinFamily = viewModel::joinFamily,
                onLeaveFamily = viewModel::leaveFamily,
                onCreateFamily = viewModel::createFamily,
                onDonateToFamily = viewModel::donateToFamily,
                onUpdateAnnouncement = viewModel::updateFamilyAnnouncement,
                onOpenFamilyChat = viewModel::openFamilyChat,
                onEnterFamilyRoom = {
                    viewModel.closeFamilyHub()
                    viewModel.enterPersonalRoom()
                },
                onPickImagePath = viewModel::savePickedImageToAppStorage,
                onShowToast = viewModel::showToast,
                onSpinGacha = viewModel::spinFamilyGacha,
                onBuyGachaCards = viewModel::buyGachaCards,
                onDonateTreasuryGold = viewModel::donateTreasuryGold,
                onClaimChest = viewModel::claimFamilyChest,
                onOpenGachaDialog = viewModel::setShowingFamilyGacha
            )
        }

        // My Pages Overlay
        if (state.showMyPages) {
            MyPagesOverlay(
                state = state,
                onClose = viewModel::closeMyPages,
                onCreatePage = viewModel::createUserPage,
                onAddPageStory = viewModel::addPageStory,
                onDeletePage = viewModel::deleteUserPage,
                onPickImagePath = viewModel::savePickedImageToAppStorage,
                onShowToast = viewModel::showToast
            )
        }

        // My Statistics Overlay
        if (state.showMyStats) {
            MyStatisticsOverlay(
                state = state,
                onClose = viewModel::closeMyStats,
                onShareStatsToMoments = { summaryMsg ->
                    viewModel.postMoment(summaryMsg, "Stats Highlight")
                    viewModel.closeMyStats()
                    viewModel.openMomentsOverlay()
                },
                onShowToast = viewModel::showToast
            )
        }

        // Moments Overlay
        if (state.showMomentsOverlay) {
            MomentsOverlay(
                state = state,
                onClose = viewModel::closeMomentsOverlay,
                onPostMoment = viewModel::postMoment,
                onToggleLike = viewModel::toggleLikeMoment,
                onAddComment = viewModel::addMomentComment,
                onDeleteMoment = viewModel::deleteMoment,
                onPickImagePath = viewModel::savePickedImageToAppStorage,
                onShowToast = viewModel::showToast
            )
        }

        // Shop Overlay
        if (state.showShop) {
            ShopOverlay(
                state = state,
                onClose = viewModel::closeShop,
                onSelectTab = viewModel::selectShopTab,
                onBuyGoldPack = viewModel::startGoldPackCheckout,
                onBuyRedPacket = viewModel::startRedPacketCheckout,
                onBuyVipPass = viewModel::startVipPassCheckout,
                onBuyOrEquipRing = viewModel::buyOrEquipRing,
                onClaimVipDailyCoins = viewModel::claimVipDailyCoins,
                onConfirmPayment = viewModel::confirmPendingPayment,
                onCancelPayment = viewModel::cancelPendingPayment,
                onDismissReceipt = viewModel::dismissPaymentReceipt,
                onThrowRedPacket = viewModel::throwRedPacketInRoom,
                onProposeRing = viewModel::proposeRingInRoom,
                onEquipFrame = viewModel::equipFrame,
                onEquipEntrance = viewModel::equipEntrance
            )
        }

        // 3D Full-Screen Gift Celebration Overlay
        state.activeGiftShowcase?.let { showcase ->
            Gift3DCelebrationOverlay(
                showcase = showcase,
                onDismiss = viewModel::dismissGiftShowcase
            )
        }

        // Top Gift Broadcast Marquee Banner (sits cleanly below header back button)
        AnimatedVisibility(
            visible = state.topGiftBroadcast != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp)
        ) {
            state.topGiftBroadcast?.let { showcase ->
                GiftBroadcastTopBanner(
                    showcase = showcase,
                    onDismiss = viewModel::dismissTopGiftBroadcast
                )
            }
        }

        // Switch Account Dialog Overlay
        if (state.showSwitchAccount) {
            SwitchAccountDialog(
                state = state,
                onDismiss = { viewModel.openSwitchAccountDialog(false) },
                onSwitchAccount = viewModel::switchToAccount,
                onAddNewAccount = { viewModel.openSwitchAccountDialog(false); viewModel.signOut() },
                onDeleteAccount = viewModel::deleteAccount,
                onShowToast = viewModel::showToast
            )
        }

        // Top Floating Feedback Toast
        AnimatedVisibility(
            visible = state.statusBannerMessage != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2B1C4C))
                    .border(1.2.dp, GoldPrimary, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = state.statusBannerMessage.orEmpty(),
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
