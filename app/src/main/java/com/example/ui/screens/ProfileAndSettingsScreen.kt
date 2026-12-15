package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsCompact
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.*
import java.io.File

@Composable
fun ProfileScreen(
    state: AppUiState,
    onOpenShopTab: (ShopTab) -> Unit,
    onOpenCpLife: () -> Unit,
    onOpenFamilyHub: (String?) -> Unit,
    onOpenMoments: () -> Unit,
    onOpenMyPages: () -> Unit,
    onOpenMyStats: () -> Unit,
    onUpdateName: (String) -> Unit,
    onEquipFrame: (String) -> Unit,
    onEquipEntrance: (String) -> Unit,
    onOpenSubPage: (ProfileSubPage, Boolean) -> Unit,
    onNavigateBackSubPage: () -> Unit,
    onUpdateStringField: (String, String, String?) -> Unit,
    onUpdateBoolSetting: (String, Boolean, String?) -> Unit,
    onToggleProfileTag: (String) -> Unit,
    onPickAvatarUri: (android.net.Uri) -> Unit,
    onOpenSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    when (state.profileSubPage) {
        ProfileSubPage.SETTINGS -> {
            ProfileSettingsScreen(
                state = state,
                onBack = onNavigateBackSubPage,
                onOpenEditProfile = { onOpenSubPage(ProfileSubPage.EDIT_PROFILE, true) },
                onOpenPrivacy = { onOpenSubPage(ProfileSubPage.PRIVACY, true) },
                onUpdateBoolSetting = onUpdateBoolSetting,
                onUpdateStringField = onUpdateStringField,
                onOpenSwitchAccount = onOpenSwitchAccount,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                onShowToast = onShowToast
            )
            return
        }
        ProfileSubPage.EDIT_PROFILE -> {
            EditProfileScreen(
                state = state,
                onBack = onNavigateBackSubPage,
                onUpdateName = onUpdateName,
                onEquipFrame = onEquipFrame,
                onEquipEntrance = onEquipEntrance,
                onUpdateStringField = onUpdateStringField,
                onPickAvatarUri = onPickAvatarUri,
                onShowToast = onShowToast
            )
            return
        }
        ProfileSubPage.PRIVACY -> {
            PrivacySettingsScreen(
                state = state,
                onBack = onNavigateBackSubPage,
                onUpdateStringField = onUpdateStringField,
                onUpdateBoolSetting = onUpdateBoolSetting,
                onOpenShopVip = { onOpenShopTab(ShopTab.VIP) },
                onShowToast = onShowToast
            )
            return
        }
        ProfileSubPage.MAIN -> Unit
    }

    val clipboard = LocalClipboardManager.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickAvatarUri(uri)
    }

    var activeModal by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
            .testTag("profile_lazy_column"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header: Title + Settings gear button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    color = TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(
                    onClick = { onOpenSubPage(ProfileSubPage.SETTINGS, false) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BgCardElevated)
                        .border(1.dp, BgBorderSubtle, CircleShape)
                        .testTag("profile_settings_btn")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Profile Settings", tint = TextPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Rich Identity Hero Card (matching Screenshot 1 & 3)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF2D1C4D), Color(0xFF19132B))))
                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(74.dp)) {
                        ProfileAvatarCircle(
                            name = state.profile.playerName,
                            avatarPath = state.profile.avatarPath,
                            frameName = state.profile.equippedFrame,
                            size = 68.dp
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE9D5FF))
                                .border(2.dp, Color(0xFF19132B), CircleShape)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("profile_avatar_edit_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Change Avatar",
                                tint = Color(0xFF4C1D95),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.profile.playerName,
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "V${state.profile.vipLevel}",
                                    color = Color(0xFF271300),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            IconButton(
                                onClick = { onOpenSubPage(ProfileSubPage.EDIT_PROFILE, false) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("profile_header_edit_btn")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = GoldBright, modifier = Modifier.size(15.dp))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.profile.handle,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy ID",
                                tint = TextMuted,
                                modifier = Modifier
                                    .size(13.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(state.profile.userId))
                                        onShowToast("Copied User ID ${state.profile.userId}")
                                    }
                            )
                            Text(
                                text = "Lv.${state.profile.level}",
                                color = Color(0xFFFBBF24),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${regionFlag(state.profile.region)} ${state.profile.region}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        if (state.profile.signature.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "\"${state.profile.signature}\"",
                                color = Color(0xFFC4B5FD),
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Coins + Clan Rank + Level Progress bar (combining Screenshot 1 & Screenshot 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgDeep.copy(alpha = 0.72f))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalCoinIcon(size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${formatCoinsIndian(state.profile.coins)} COINS",
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("profile_coins_badge")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), Color(0xFF7E22CE))))
                            .border(1.dp, Color(0xFFC084FC), RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MilitaryTech, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${state.joinedFamily?.sign ?: "CHDY"} • ${formatCoinsCompact(state.profile.coins)}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // VIP Member + Voice King + optional CP Partner Honor Pills
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF78350F), Color(0xFFB45309))))
                            .border(1.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                            .clickable { onOpenShopTab(ShopTab.VIP) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("VIP Member", color = Color(0xFFFEF3C7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7))))
                            .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(20.dp))
                            .clickable { onOpenSubPage(ProfileSubPage.EDIT_PROFILE, false) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(state.profile.titleTag.ifBlank { "Voice King" }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (state.profile.cpPartnerName.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF831843), Color(0xFFBE185D))))
                                .border(1.dp, Color(0xFFF472B6), RoundedCornerShape(20.dp))
                                .clickable(onClick = onOpenCpLife)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFBCFE8), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("CP: ${state.profile.cpPartnerName}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Personality Tags + Level progress (tappable to toggle tags!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    state.profile.profileTags.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                                .clickable { activeModal = "tags" }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(tag, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MagentaActive.copy(alpha = 0.18f))
                            .border(1.dp, MagentaActive.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .clickable { activeModal = "tags" }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("+ Tag", color = Color(0xFFF9A8D4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4-Column Quick Hub (VIP Center, Shop, CP Life, Avatar)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgCard)
                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                ProfileHubTile(
                    label = "VIP Center",
                    icon = Icons.Rounded.Diamond,
                    iconTint = Color(0xFFFBBF24),
                    circleBg = Color(0xFF451A03),
                    testTag = "profile_tile_vip",
                    onClick = { onOpenShopTab(ShopTab.VIP) }
                )
                ProfileHubTile(
                    label = "Shop",
                    icon = Icons.Rounded.ShoppingBag,
                    iconTint = Color(0xFFF472B6),
                    circleBg = Color(0xFF500724),
                    testTag = "profile_tile_shop",
                    onClick = { onOpenShopTab(ShopTab.GOLD) }
                )
                ProfileHubTile(
                    label = "CP Life",
                    icon = Icons.Rounded.Favorite,
                    iconTint = Color(0xFFFB7185),
                    circleBg = Color(0xFF4C1D35),
                    testTag = "profile_tile_cp_life",
                    onClick = onOpenCpLife
                )
                ProfileHubTile(
                    label = "Avatar",
                    icon = Icons.Rounded.Person,
                    iconTint = Color(0xFFC084FC),
                    circleBg = Color(0xFF3B0764),
                    testTag = "profile_tile_avatar",
                    onClick = { onOpenSubPage(ProfileSubPage.EDIT_PROFILE, false) }
                )
            }
        }

        // CHAUDHARY FAMILY Section
        item {
            val myFamily = state.joinedFamily
            ProfileSectionHeader("CHAUDHARY FAMILY")
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCard)
                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                    .clickable { onOpenFamilyHub(myFamily?.id) }
                    .testTag("profile_family_card")
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF1E1B4B)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = myFamily?.name ?: "Chaudhary Family",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFCA8A04))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = if (myFamily != null) "Lv.${myFamily.level}" else "NEW",
                                color = Color(0xFF1F1100),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF6D28D9))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = myFamily?.sign ?: "CHDY",
                                color = GoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (myFamily != null) {
                            val roleLabel = if (myFamily.leaderName.equals(state.profile.playerName, ignoreCase = true)) "Leader" else "Member"
                            "${myFamily.memberCount} members • $roleLabel"
                        } else {
                            "Join a Family or create yours for 50,000 coins"
                        },
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
            }
        }

        // ACTIVITY Section (Moments, My Pages, Stats, Visitors +102 new)
        item {
            ProfileSectionHeader("ACTIVITY")
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgCard)
                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
            ) {
                ProfileMenuRow(
                    icon = Icons.Rounded.PhotoLibrary,
                    iconBg = Color(0xFF3B2854),
                    iconTint = Color(0xFFC084FC),
                    title = "Moments",
                    subtitle = if (state.moments.isEmpty()) "Share your Chaudhary World journey" else "${state.moments.size} moment(s) posted",
                    testTag = "profile_moments_row",
                    onClick = onOpenMoments
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.AutoStories,
                    iconBg = Color(0xFF452E15),
                    iconTint = Color(0xFFFBBF24),
                    title = "My Pages",
                    subtitle = if (state.profile.userPages.isEmpty()) "Make your page & post stories" else "${state.profile.userPages.size}/3 page(s) created",
                    testTag = "profile_my_pages_row",
                    onClick = onOpenMyPages
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.EmojiEvents,
                    iconBg = Color(0xFF123B40),
                    iconTint = Color(0xFF2DD4BF),
                    title = "Stats",
                    subtitle = if (state.profile.recentMatches.isEmpty()) "No games played yet" else "${state.profile.recentMatches.size} round(s) recorded",
                    testTag = "profile_stats_row",
                    onClick = onOpenMyStats
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Visibility,
                    iconBg = Color(0xFF4A1836),
                    iconTint = Color(0xFFF472B6),
                    title = "Visitors",
                    subtitle = "See who visited your profile",
                    trailingBadge = "+102 new",
                    onClick = { activeModal = "visitors" }
                )
            }
        }

        // MORE Section (Invite Friends, Badge, Contribution, Language, Parental Control, Help, Security, Settings, Clear Cache)
        item {
            ProfileSectionHeader("MORE")
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BgCard)
                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
            ) {
                ProfileMenuRow(
                    icon = Icons.Rounded.PersonAddAlt1,
                    iconBg = Color(0xFF322C59),
                    iconTint = Color(0xFFA78BFA),
                    title = "Invite Friends",
                    subtitle = "Bring more friends to Chaudhary World",
                    onClick = {
                        clipboard.setText(AnnotatedString("CW-59N3QW"))
                        activeModal = "invite"
                    }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Shield,
                    iconBg = Color(0xFF453015),
                    iconTint = Color(0xFFFBBF24),
                    title = "Badge",
                    subtitle = "Show your unique identity",
                    trailingText = "3 Badges",
                    onClick = { activeModal = "badges" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Lightbulb,
                    iconBg = Color(0xFF133A42),
                    iconTint = Color(0xFF22D3EE),
                    title = "Contribution",
                    subtitle = "Suggestion box & add music",
                    onClick = { activeModal = "contribution" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Language,
                    iconBg = Color(0xFF1D3557),
                    iconTint = Color(0xFF60A5FA),
                    title = "Language",
                    subtitle = "Display language preference",
                    trailingText = state.profile.language,
                    onClick = { activeModal = "language" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Spa,
                    iconBg = Color(0xFF143D2B),
                    iconTint = Color(0xFF34D399),
                    title = "Parental Control Mode",
                    subtitle = "Screen time & spend guardrails",
                    trailingText = if (state.profile.parentalControl) "On" else "Off",
                    onClick = { activeModal = "parental" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    iconBg = Color(0xFF4B1835),
                    iconTint = Color(0xFFFB7185),
                    title = "Help Center & Support",
                    subtitle = "FAQ and chat with Chaudhary World team",
                    onClick = { activeModal = "help" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.VerifiedUser,
                    iconBg = Color(0xFF282652),
                    iconTint = Color(0xFF818CF8),
                    title = "Security Center",
                    subtitle = "Photo protection & account safety",
                    onClick = { activeModal = "security" }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Settings,
                    iconBg = Color(0xFF272747),
                    iconTint = Color(0xFFC4B5FD),
                    title = "Settings",
                    subtitle = "Account, Privacy, Sound & Diagnostics",
                    testTag = "profile_open_settings_row",
                    onClick = { onOpenSubPage(ProfileSubPage.SETTINGS, false) }
                )
                ProfileRowDivider()
                ProfileMenuRow(
                    icon = Icons.Rounded.Autorenew,
                    iconBg = Color(0xFF2D254C),
                    iconTint = Color(0xFFA78BFA),
                    title = "Clear Cache",
                    subtitle = "App not loading or not updating?",
                    onClick = { onShowToast("Cleared 24.8 MB temporary cache!") }
                )
            }
        }

        // Version Footer
        item {
            Text(
                text = "Chaudhary World • Android v2.0.0",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
        }
    }

    // Sub-Dialogs for Activity & More rows
    ProfileFeatureModalHost(
        modalKey = activeModal,
        state = state,
        onDismiss = { activeModal = null },
        onToggleTag = onToggleProfileTag,
        onUpdateStringField = onUpdateStringField,
        onUpdateBoolSetting = onUpdateBoolSetting,
        onOpenShopTab = onOpenShopTab,
        onShowToast = onShowToast
    )
}

@Composable
fun EditProfileScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onUpdateName: (String) -> Unit,
    onEquipFrame: (String) -> Unit,
    onEquipEntrance: (String) -> Unit,
    onUpdateStringField: (String, String, String?) -> Unit,
    onPickAvatarUri: (android.net.Uri) -> Unit,
    onShowToast: (String) -> Unit
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickAvatarUri(uri)
    }

    var editDialogKey by remember { mutableStateOf<String?>(null) }
    var showQrCard by remember { mutableStateOf(false) }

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
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("edit_profile_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity Section (matching Screenshot 6)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Avatar", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        ProfileAvatarCircle(
                            name = state.profile.playerName,
                            avatarPath = state.profile.avatarPath,
                            frameName = state.profile.equippedFrame,
                            size = 42.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                    }
                    ProfileRowDivider()
                    EditProfileKeyValueRow(
                        label = "Nickname",
                        value = state.profile.playerName,
                        testTag = "edit_profile_nickname_row",
                        onClick = { editDialogKey = "nickname" }
                    )
                    ProfileRowDivider()
                    EditProfileKeyValueRow(
                        label = "User ID",
                        value = state.profile.userId,
                        onClick = {
                            clipboard.setText(AnnotatedString(state.profile.userId))
                            onShowToast("Copied User ID: ${state.profile.userId}")
                        }
                    )
                    ProfileRowDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showQrCard = true }
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("QR Code Contact Card", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.QrCode2, contentDescription = "QR Code", tint = GoldBright, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                    }
                }
            }

            // Personal Details Section (matching Screenshot 6)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    EditProfileKeyValueRow("Gender", state.profile.gender) { editDialogKey = "gender" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow("Birthday", state.profile.birthday) { editDialogKey = "birthday" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow("Region", "${regionFlag(state.profile.region)} ${state.profile.region}") { editDialogKey = "region" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow(
                        label = "Signature",
                        value = state.profile.signature,
                        testTag = "edit_profile_signature_row",
                        onClick = { editDialogKey = "signature" }
                    )
                }
            }

            // Honors & Tags Section (matching Screenshot 6)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    EditProfileKeyValueRow("Price Tag", state.profile.priceTag) { editDialogKey = "price_tag" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow("Title", state.profile.titleTag.ifBlank { "None" }) { editDialogKey = "title_tag" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow("Badge", "3 Equipped") { editDialogKey = "badge_info" }
                    ProfileRowDivider()
                    EditProfileKeyValueRow("Level", "Lv.${state.profile.level}") {
                        onShowToast("Level ${state.profile.level} (415/440 XP to Lv.${state.profile.level + 1})")
                    }
                }
            }

            // Avatar Frames & Room Entrance Effects
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Avatar Frames", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (state.profile.unlockedFrames + setOf("Chaudhary", "Blaze", "Classic")).forEach { frame ->
                            FilterChip(
                                selected = state.profile.equippedFrame == frame,
                                onClick = { onEquipFrame(frame) },
                                label = { Text(frame) }
                            )
                        }
                    }
                    Text("Room Entrance Effects", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (state.profile.unlockedEntrances + setOf("Hoverboard", "Royal Crown", "None")).forEach { ent ->
                            FilterChip(
                                selected = state.profile.equippedEntrance == ent,
                                onClick = { onEquipEntrance(ent) },
                                label = { Text(ent) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (editDialogKey != null) {
        EditFieldDialog(
            key = editDialogKey!!,
            profile = state.profile,
            onDismiss = { editDialogKey = null },
            onSaveName = onUpdateName,
            onSaveField = onUpdateStringField
        )
    }

    if (showQrCard) {
        QrContactCardDialog(
            profile = state.profile,
            onDismiss = { showQrCard = false },
            onCopyCode = {
                clipboard.setText(AnnotatedString(state.profile.userId))
                onShowToast("Copied User ID ${state.profile.userId}!")
            }
        )
    }
}

@Composable
internal fun ProfileAvatarCircle(
    name: String,
    avatarPath: String,
    frameName: String,
    size: Dp
) {
    val cleanPath = avatarPath.substringBefore("?")
    val bitmap: ImageBitmap? = remember(avatarPath) {
        if (cleanPath.isBlank()) null
        else runCatching {
            val file = File(cleanPath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
    }
    val ringColors = when (frameName) {
        "Chaudhary" -> listOf(CyanGlow, MagentaActive, GoldBright)
        "Blaze" -> listOf(Color(0xFF38BDF8), Color(0xFF2563EB), Color(0xFF7DD3FC))
        else -> listOf(GoldPrimary, VipViolet)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(2.5.dp, Brush.sweepGradient(ringColors), CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(MagentaActive, VipViolet))),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(
                text = name.trim().take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.4f).sp
            )
        }
    }
}

@Composable
private fun ProfileHubTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    circleBg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(circleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileSectionHeader(title: String) {
    Text(
        text = title,
        color = TextMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    trailingBadge: String? = null,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailingBadge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFB7185))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(trailingBadge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(6.dp))
        } else if (trailingText != null) {
            Text(trailingText, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun EditProfileKeyValueRow(
    label: String,
    value: String,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(
            text = value,
            color = TextSecondary,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 190.dp)
        )
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
internal fun ProfileRowDivider() {
    HorizontalDivider(
        color = BgBorderSubtle.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

internal fun regionFlag(region: String): String = when {
    region.contains("India", ignoreCase = true) -> "🇮🇳"
    region.contains("USA", ignoreCase = true) -> "🇺🇸"
    region.contains("UK", ignoreCase = true) -> "🇬🇧"
    region.contains("UAE", ignoreCase = true) -> "🇦🇪"
    else -> "🌍"
}
