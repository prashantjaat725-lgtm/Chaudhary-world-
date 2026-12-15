package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.*

@Composable
fun ProfileSettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onUpdateBoolSetting: (String, Boolean, String?) -> Unit,
    onUpdateStringField: (String, String, String?) -> Unit,
    onOpenSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current
    var dialogKind by remember { mutableStateOf<String?>(null) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Settings", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Core Account & Preferences Card (matching Screenshots 3 & 7)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    SettingsNavRow(
                        icon = Icons.Rounded.Edit,
                        title = "Edit Profile",
                        testTag = "settings_edit_profile_row",
                        onClick = onOpenEditProfile
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.ContentCopy,
                        title = "Copy World Code • CW-QM56T",
                        onClick = {
                            clipboard.setText(AnnotatedString("CW-QM56T"))
                            onShowToast("World Code CW-QM56T copied!")
                        }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.ManageAccounts,
                        title = "Account Management",
                        trailing = "ID ${state.profile.userId}",
                        onClick = { dialogKind = "account" }
                    )
                    ProfileRowDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.NotificationsNone,
                        title = "Message Notification",
                        subtitle = if (state.profile.notificationsEnabled) "Notifications on" else "Muted",
                        checked = state.profile.notificationsEnabled,
                        testTag = "settings_notifications_switch",
                        onCheckedChange = {
                            onUpdateBoolSetting(
                                "notifications",
                                it,
                                if (it) "Message notifications enabled" else "Message notifications muted"
                            )
                        }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Lock,
                        title = "Privacy",
                        testTag = "settings_privacy_row",
                        onClick = onOpenPrivacy
                    )
                    ProfileRowDivider()
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "App Sounds",
                        subtitle = "Rewards and popups play a short sound",
                        checked = state.profile.appSoundsEnabled,
                        testTag = "settings_app_sounds_switch",
                        onCheckedChange = {
                            onUpdateBoolSetting(
                                "app_sounds",
                                it,
                                if (it) "App sounds turned on" else "App sounds muted"
                            )
                        }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Tune,
                        title = "General",
                        trailing = state.profile.language,
                        onClick = { dialogKind = "general" }
                    )
                }
            }

            // Maintenance & Network Tools Card (matching Screenshots 3 & 7)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    SettingsNavRow(
                        icon = Icons.Rounded.Mic,
                        title = "Fix Mic & Sound Issues",
                        onClick = { onShowToast("Audio engine & mic route reset cleanly!") }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Clear Cache",
                        trailing = "24.8 MB",
                        onClick = { onShowToast("Cleared 24.8 MB cache!") }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.BuildCircle,
                        title = "Quick Repair",
                        onClick = { onShowToast("Profile, wallet & rooms synced cleanly!") }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.NetworkCheck,
                        title = "Test Network",
                        onClick = { onShowToast("Chaudhary World Server: 26 ms • Connected") }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.CloudUpload,
                        title = "Upload Log",
                        onClick = { onShowToast("Diagnostic log uploaded (#CW-LOG-204).") }
                    )
                }
            }

            // Support & About Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    SettingsNavRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help & Support",
                        onClick = { dialogKind = "help" }
                    )
                    ProfileRowDivider()
                    SettingsNavRow(
                        icon = Icons.Rounded.Info,
                        title = "About Us",
                        trailing = "V 2.0.0",
                        onClick = { onShowToast("Chaudhary World v2.0.0") }
                    )
                }
            }

            // Switch Account / Sign Out / Delete Account (matching Screenshots 3 & 7)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { dialogKind = "switch_account" },
                        colors = ButtonDefaults.buttonColors(containerColor = BgCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Switch Account", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Button(
                        onClick = { dialogKind = "sign_out" },
                        colors = ButtonDefaults.buttonColors(containerColor = BgCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Sign Out", color = CrimsonAlert, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    TextButton(
                        onClick = { dialogKind = "delete_account" },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete Account", color = CrimsonAlert, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    when (dialogKind) {
        "account" -> {
            AlertDialog(
                onDismissRequest = { dialogKind = null },
                containerColor = BgCard,
                title = { Text("Account Management", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("User ID: ${state.profile.userId}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Handle: ${state.profile.handle}", color = TextSecondary, fontSize = 13.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Photo Protection", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Nobody else can upload your photos", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = state.profile.photoProtection,
                                onCheckedChange = { onUpdateBoolSetting("photo_protection", it, "Photo Protection updated") }
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                dialogKind = null
                                onShowToast("Password reset link sent to your verified account.")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Change Password (Signs out other devices)", color = GoldBright, fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { dialogKind = null }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) {
                        Text("Done")
                    }
                }
            )
        }
        "general" -> {
            AlertDialog(
                onDismissRequest = { dialogKind = null },
                containerColor = BgCard,
                title = { Text("General Preferences", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Language", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "Hindi", "Hinglish").forEach { lang ->
                                FilterChip(
                                    selected = state.profile.language == lang,
                                    onClick = { onUpdateStringField("language", lang, "Language set to $lang") },
                                    label = { Text(lang) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { dialogKind = null }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) {
                        Text("Save")
                    }
                }
            )
        }
        "help" -> HelpSupportDialog(onDismiss = { dialogKind = null }, onShowToast = onShowToast)
        "switch_account", "sign_out", "delete_account" -> {
            val title = when (dialogKind) {
                "switch_account" -> "Switch Account"
                "sign_out" -> "Sign Out"
                else -> "Delete Account"
            }
            val body = when (dialogKind) {
                "switch_account" -> "Currently signed in as ${state.profile.playerName} (${state.profile.userId}). Switch or keep this active profile?"
                "sign_out" -> "Your ${formatCoinsIndian(state.profile.coins)} coins and VIP ${state.profile.vipLevel} items are safely stored on this device."
                else -> "Account deletion requests undergo a 7-day cooling period in Chaudhary World."
            }
            AlertDialog(
                onDismissRequest = { dialogKind = null },
                containerColor = BgCard,
                title = { Text(title, color = if (dialogKind == "delete_account") CrimsonAlert else TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text(body, color = TextSecondary, fontSize = 13.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            val k = dialogKind
                            dialogKind = null
                            when (k) {
                                "switch_account" -> onOpenSwitchAccount()
                                "sign_out" -> onSignOut()
                                "delete_account" -> onDeleteAccount(state.profile.userId)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dialogKind == "delete_account") CrimsonAlert else MagentaActive
                        )
                    ) { Text("Confirm") }
                },
                dismissButton = {
                    TextButton(onClick = { dialogKind = null }) { Text("Cancel", color = TextSecondary) }
                }
            )
        }
    }
}

@Composable
fun PrivacySettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onUpdateStringField: (String, String, String?) -> Unit,
    onUpdateBoolSetting: (String, Boolean, String?) -> Unit,
    onOpenShopVip: () -> Unit,
    onShowToast: (String) -> Unit
) {
    BackHandler { onBack() }
    var visibilityTargetKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var blacklistTitle by remember { mutableStateOf<String?>(null) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Privacy", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Personal Information (matching Screenshot 8)
            item {
                Text("Personal Information", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    PrivacyChoiceRow("Online Status", state.profile.privacyOnlineStatus) {
                        visibilityTargetKey = "privacy_online" to "Online Status"
                    }
                    ProfileRowDivider()
                    PrivacyChoiceRow("Stats", state.profile.privacyStats) {
                        visibilityTargetKey = "privacy_stats" to "Stats"
                    }
                    ProfileRowDivider()
                    PrivacyChoiceRow("The Voice Room I Joined", state.profile.privacyVoiceRoom) {
                        visibilityTargetKey = "privacy_voice_room" to "The Voice Room I Joined"
                    }
                    ProfileRowDivider()
                    PrivacySwitchRow(
                        title = "Hide Location Info",
                        description = "Do not show me in People Nearby or location",
                        checked = state.profile.hideLocationInfo,
                        testTag = "privacy_hide_location_switch",
                        onCheckedChange = { onUpdateBoolSetting("hide_location", it, null) }
                    )
                    ProfileRowDivider()
                    PrivacySwitchRow(
                        title = "Do Not Recommend Me",
                        description = "Do not show me in the Recommended Friends list",
                        checked = state.profile.doNotRecommendMe,
                        testTag = "privacy_do_not_recommend_switch",
                        onCheckedChange = { onUpdateBoolSetting("do_not_recommend", it, null) }
                    )
                    ProfileRowDivider()
                    PrivacySwitchRow(
                        title = "This post cannot be shared",
                        description = "Once enabled, your posts cannot be shared by others",
                        checked = state.profile.postsCannotBeShared,
                        testTag = "privacy_posts_no_share_switch",
                        onCheckedChange = { onUpdateBoolSetting("posts_no_share", it, null) }
                    )
                    ProfileRowDivider()
                    PrivacySwitchRow(
                        title = "Join Approval for Invites",
                        description = "When enabled, your friends need your approval before adding you to a group chat.",
                        checked = state.profile.joinApprovalForInvites,
                        testTag = "privacy_join_approval_switch",
                        onCheckedChange = { onUpdateBoolSetting("join_approval", it, null) }
                    )
                }
            }

            // Interactive (V6, V7, V8 VIP badges matching Screenshot 9)
            item {
                Text("Interactive", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    PrivacyVipSwitchRow(
                        title = "Incognito visit",
                        description = "After enabling it, visiting other people's homepage will not leave a record",
                        requiredVip = 6,
                        currentVip = state.profile.vipLevel,
                        checked = state.profile.incognitoVisit,
                        testTag = "privacy_incognito_switch",
                        onCheckedChange = { next ->
                            if (state.profile.vipLevel >= 6) {
                                onUpdateBoolSetting("incognito_visit", next, null)
                            } else {
                                onShowToast("Requires VIP 6 — tap VIP Center to unlock!")
                            }
                        }
                    )
                    ProfileRowDivider()
                    PrivacyVipSwitchRow(
                        title = "Hide recent gifts",
                        description = "After enabling it, others cannot view your recent gifts.",
                        requiredVip = 7,
                        currentVip = state.profile.vipLevel,
                        checked = state.profile.hideRecentGifts,
                        testTag = "privacy_hide_gifts_switch",
                        onCheckedChange = { next ->
                            if (state.profile.vipLevel >= 7) {
                                onUpdateBoolSetting("hide_recent_gifts", next, null)
                            } else {
                                onShowToast("Requires VIP 7! Upgrade VIP in Shop.")
                                onOpenShopVip()
                            }
                        }
                    )
                    ProfileRowDivider()
                    PrivacyVipSwitchRow(
                        title = "Hide Guardian board",
                        description = "After enabling it, your Guardian board will not display player information.",
                        requiredVip = 8,
                        currentVip = state.profile.vipLevel,
                        checked = state.profile.hideGuardianBoard,
                        testTag = "privacy_hide_guardian_switch",
                        onCheckedChange = { next ->
                            if (state.profile.vipLevel >= 8) {
                                onUpdateBoolSetting("hide_guardian_board", next, null)
                            } else {
                                onShowToast("Requires VIP 8! Upgrade VIP in Shop.")
                                onOpenShopVip()
                            }
                        }
                    )
                }
            }

            // Blacklist (matching Screenshot 9)
            item {
                Text("Blacklist", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgCard)
                        .border(1.dp, BgBorderSubtle, RoundedCornerShape(20.dp))
                ) {
                    PrivacyChoiceRow("Message Blacklist", "0 blocked") { blacklistTitle = "Message Blacklist" }
                    ProfileRowDivider()
                    PrivacyChoiceRow("Game Invitation Blacklist", "0 blocked") { blacklistTitle = "Game Invitation Blacklist" }
                }
            }
        }
    }

    visibilityTargetKey?.let { (fieldKey, label) ->
        AlertDialog(
            onDismissRequest = { visibilityTargetKey = null },
            containerColor = BgCard,
            title = { Text("Who can see: $label", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Everyone", "Friends Only", "Nobody").forEach { opt ->
                        Button(
                            onClick = {
                                onUpdateStringField(fieldKey, opt, "$label visibility: $opt")
                                visibilityTargetKey = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(opt, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { visibilityTargetKey = null }) { Text("Close", color = TextSecondary) }
            }
        )
    }

    blacklistTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { blacklistTitle = null },
            containerColor = BgCard,
            title = { Text(title, color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text("No players in your $title yet. You can block spammers from any chat or game invite.", color = TextSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                Button(onClick = { blacklistTitle = null }, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    trailing: String? = null,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFC4B5FD), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(trailing, color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.width(4.dp))
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFC4B5FD), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PrivacyChoiceRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(value, color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun PrivacySwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
        Text(description, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun PrivacyVipSwitchRow(
    title: String,
    description: String,
    requiredVip: Int,
    currentVip: Int,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val badgeGradient = if (requiredVip == 6) {
        listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
    } else {
        listOf(Color(0xFFE879F9), Color(0xFF9333EA))
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(badgeGradient))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "V$requiredVip",
                    color = if (requiredVip == 6) Color(0xFF422006) else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
        Text(
            text = if (currentVip >= requiredVip) description else "$description (Unlocks at VIP $requiredVip)",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
internal fun EditFieldDialog(
    key: String,
    profile: PersistedProfile,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit,
    onSaveField: (String, String, String?) -> Unit
) {
    when (key) {
        "gender" -> ChoiceListDialog("Select Gender", listOf("Male", "Female", "Other"), onDismiss) {
            onSaveField("gender", it, "Gender updated to $it")
        }
        "region" -> ChoiceListDialog("Select Region", listOf("India", "USA", "UK", "UAE"), onDismiss) {
            onSaveField("region", it, "Region updated to $it")
        }
        "price_tag" -> ChoiceListDialog("Select Price Tag", listOf("1 Flower", "1 Rose", "1 Crown", "1 Diamond"), onDismiss) {
            onSaveField("price_tag", it, "Price Tag set to $it")
        }
        "title_tag" -> ChoiceListDialog("Select Title", listOf("Voice King", "Ludo Master", "Royal Host", "None"), onDismiss) {
            onSaveField("title_tag", if (it == "None") "" else it, "Title updated!")
        }
        "badge_info" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Equipped Badges", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("1. Royal Founder\n2. Voice King\n3. Lucky Collector", color = TextSecondary, fontSize = 14.sp) },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Done") }
            }
        )
        else -> {
            val initial = when (key) {
                "nickname" -> profile.playerName
                "birthday" -> profile.birthday
                else -> profile.signature
            }
            val label = when (key) {
                "nickname" -> "Nickname"
                "birthday" -> "Birthday (YYYY/MM/DD)"
                else -> "Signature"
            }
            var text by remember { mutableStateOf(initial) }
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = BgCard,
                title = { Text("Update $label", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        label = { Text(label) },
                        modifier = Modifier.fillMaxWidth().testTag("edit_field_input")
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (key == "nickname") onSaveName(text)
                            else onSaveField(key, text.trim(), "$label updated!")
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                        modifier = Modifier.testTag("edit_field_save_btn")
                    ) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                }
            )
        }
    }
}

@Composable
private fun ChoiceListDialog(
    title: String,
    options: List<String>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        title = { Text(title, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { opt ->
                    Button(
                        onClick = {
                            onSelect(opt)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(opt, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
internal fun QrContactCardDialog(
    profile: PersistedProfile,
    onDismiss: () -> Unit,
    onCopyCode: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = BgCard,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Chaudhary World Contact Card", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
                Text("${profile.playerName} • ID ${profile.userId}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .size(154.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(14.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cells = 7
                        val cell = size.width / cells
                        val seed = profile.userId.hashCode()
                        for (r in 0 until cells) {
                            for (c in 0 until cells) {
                                val corner = (r < 2 && c < 2) || (r < 2 && c >= cells - 2) || (r >= cells - 2 && c < 2)
                                val filled = corner || ((r * 31 + c * 17 + seed) % 3 == 0)
                                if (filled) {
                                    drawRect(
                                        color = Color(0xFF1E1B4B),
                                        topLeft = Offset(c * cell + 1f, r * cell + 1f),
                                        size = Size(cell - 2f, cell - 2f)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Friends can search ${profile.userId} or scan to add you", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close", color = TextSecondary)
                    }
                    Button(
                        onClick = onCopyCode,
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Copy ID", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProfileFeatureModalHost(
    modalKey: String?,
    state: AppUiState,
    onDismiss: () -> Unit,
    onToggleTag: (String) -> Unit,
    onUpdateStringField: (String, String, String?) -> Unit,
    onUpdateBoolSetting: (String, Boolean, String?) -> Unit,
    onOpenShopTab: (ShopTab) -> Unit,
    onShowToast: (String) -> Unit
) {
    when (modalKey) {
        "tags" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Profile Tags", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tap to toggle tags shown on your profile:", color = TextSecondary, fontSize = 12.sp)
                    listOf("Chill Player", "Funny", "Ludo Pro", "Night Owl", "Voice King", "VIP Host").chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { tag ->
                                FilterChip(
                                    selected = tag in state.profile.profileTags,
                                    onClick = { onToggleTag(tag) },
                                    label = { Text(tag, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Done") }
            }
        )
        "clan" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Bhaichara Family • Lv.7", color = GoldBright, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "Sign: CHDY\nMembers: 18 active players\nWeekly Family Rank: #119 in Chaudhary World\nPerks: +10% Room XP & Family Sign Badge",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Close") }
            }
        )
        "visitors" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Profile Visitors (+102 new)", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Aarohi • 2m ago", "Spidey • 9m ago", "Chaudhary Saab • 24m ago", "Vinasha • 1h ago").forEach { v ->
                        Text("• $v", color = TextPrimary, fontSize = 13.sp)
                    }
                    if (state.profile.incognitoVisit) {
                        Text("Incognito visit is ON — your own visits leave no trace.", color = GoldBright, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Close") }
            }
        )
        "invite" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Invite Friends", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Text("Invite code CW-59N3QW copied! Share it with friends so they join Chaudhary World and earn bonus coins.", color = TextSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Done") }
            }
        )
        "badges" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Your Identity Badges", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Text("• Royal Founder (Gold Shield)\n• Voice Room King (Studio Mic)\n• Chaudhary World VIP ${state.profile.vipLevel}", color = TextPrimary, fontSize = 13.sp, lineHeight = 20.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenShopTab(ShopTab.RINGS)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)
                ) { Text("Shop Rings") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) } }
        )
        "contribution" -> {
            var idea by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = BgCard,
                title = { Text("Contribution & Music Box", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    OutlinedTextField(
                        value = idea,
                        onValueChange = { idea = it },
                        label = { Text("Suggest a game, track, or feature") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDismiss()
                            onShowToast("Thanks! Your Chaudhary World suggestion was submitted.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)
                    ) { Text("Submit") }
                },
                dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
            )
        }
        "language" -> ChoiceListDialog("Select Language", listOf("English", "Hindi", "Hinglish"), onDismiss) {
            onUpdateStringField("language", it, "Language updated to $it")
        }
        "parental" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Parental Control Mode", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Limit spending & late-night voice rooms", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = state.profile.parentalControl,
                        onCheckedChange = {
                            onUpdateBoolSetting(
                                "parental_control",
                                it,
                                if (it) "Parental Control Mode enabled" else "Parental Control Mode disabled"
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Done") }
            }
        )
        "help" -> HelpSupportDialog(onDismiss = onDismiss, onShowToast = onShowToast)
        "security" -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = BgCard,
            title = { Text("Security Center", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Photo Protection", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Nobody else can upload your photos", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = state.profile.photoProtection,
                            onCheckedChange = { onUpdateBoolSetting("photo_protection", it, "Photo Protection updated") }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onShowToast("All other sessions signed out safely.")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Change Password & Sign Out Other Devices", color = TextPrimary, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)) { Text("Done") }
            }
        )
    }
}

@Composable
internal fun HelpSupportDialog(
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        title = { Text("Help Center & Support", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("FAQ: Top-ups, Red Packets & Room Mic issues are answered within minutes by the Chaudhary World team.", color = TextSecondary, fontSize = 12.sp)
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Describe your question") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onShowToast("Support ticket sent to Chaudhary World team!")
                },
                colors = ButtonDefaults.buttonColors(containerColor = MagentaActive)
            ) { Text("Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) } }
    )
}
