package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsCompact
import com.example.ui.theme.*
import java.io.File

private val FamilyAccentPurple = Color(0xFF7C3AED)
private val FamilyAccentPink = Color(0xFFEC4899)
private val FamilyGoldStart = Color(0xFFFBBF24)
private val FamilyGoldEnd = Color(0xFFB45309)

@Composable
fun FamilyHubContent(
    state: AppUiState,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenCreateSheet: () -> Unit,
    onEnterFamilyRoom: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredFamilies = remember(state.families, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) state.families
        else state.families.filter {
            it.name.lowercase().contains(q) ||
                it.sign.lowercase().contains(q) ||
                it.id.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("family_hub_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chaudhary Family",
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Text(
                    text = "Join a Family or build your own Sign & Chat",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgCard)
                    .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalCoinIcon(size = 15.dp)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = formatCoinsCompact(state.profile.coins),
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("family_hub_lazy_column"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // If user is already in a Family, show "My Family" quick banner card
            state.joinedFamily?.let { myFam ->
                item(key = "my_family_banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF3B1A69), Color(0xFF1F1633))))
                            .border(1.5.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                            .clickable { onOpenDetail(myFam.id) }
                            .testTag("my_family_banner_card")
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FamilyOrnateAvatar(family = myFam, size = 50.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MY CHAUDHARY FAMILY", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(myFam.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                FamilySignPill(sign = myFam.sign)
                            }
                            Text("${myFam.memberCount}/${myFam.maxMembers} members • Rank #${myFam.weeklyRank}", color = TextSecondary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = onEnterFamilyRoom,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Room", color = BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // "Start your own Family" Hero Card (matching Screenshot 1)
            item(key = "start_family_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF281F44), BgCard)))
                        .border(1.dp, Color(0xFF6D28D9).copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Start your own Family",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Your own group chat and sign",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onOpenCreateSheet,
                        colors = ButtonDefaults.buttonColors(containerColor = FamilyAccentPurple),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("family_open_create_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Create New Family", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalCoinIcon(size = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text("50,000 coins", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Search bar ("Search by name, sign or ID")
            item(key = "family_search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name, sign or ID", fontSize = 13.sp, color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear Search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FamilyAccentPurple,
                        unfocusedBorderColor = BgBorderSubtle,
                        focusedContainerColor = BgCard,
                        unfocusedContainerColor = BgCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_search_input")
                )
            }

            // Ranked Chaudhary Families List
            if (filteredFamilies.isEmpty()) {
                item(key = "empty_search") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No Family found for \"$searchQuery\"", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                items(filteredFamilies, key = { it.id }) { family ->
                    val isJoined = state.profile.joinedFamilyId == family.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(BgCard)
                            .border(
                                width = if (isJoined) 1.5.dp else 1.dp,
                                color = if (isJoined) GoldBright.copy(alpha = 0.7f) else BgBorderSubtle,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onOpenDetail(family.id) }
                            .testTag("family_row_${family.id}")
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FamilyOrnateAvatar(family = family, size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = family.name,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                FamilyLevelShield(level = family.level)
                                FamilySignPill(sign = family.sign)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = family.intro.replace("\n", " • "),
                                color = TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.People, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${family.memberCount}",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun FamilyHubOverlay(
    state: AppUiState,
    onCloseHub: () -> Unit,
    onSelectFamilyDetail: (String?) -> Unit,
    onJoinFamily: (String) -> Unit,
    onLeaveFamily: () -> Unit,
    onCreateFamily: (String, String, String, FamilyJoinPolicy, String, (String) -> Unit) -> Unit,
    onDonateToFamily: (String) -> Unit,
    onUpdateAnnouncement: (String, String) -> Unit,
    onOpenFamilyChat: (ChaudharyFamily) -> Unit,
    onEnterFamilyRoom: () -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit,
    onSpinGacha: (Int) -> Unit = {},
    onBuyGachaCards: (Int) -> Unit = {},
    onDonateTreasuryGold: (Long) -> Unit = {},
    onClaimChest: (FamilyChestTier, String?) -> Unit = { _, _ -> },
    onOpenGachaDialog: (Boolean) -> Unit = {}
) {
    var showCreateModal by remember { mutableStateOf(false) }
    val detailFamily = state.families.firstOrNull { it.id == state.selectedFamilyDetailId }

    BackHandler {
        if (detailFamily != null) onSelectFamilyDetail(null)
        else onCloseHub()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("family_hub_overlay")
    ) {
        if (detailFamily != null) {
            FamilyDetailView(
                family = detailFamily,
                state = state,
                onBack = { onSelectFamilyDetail(null) },
                onJoin = { onJoinFamily(detailFamily.id) },
                onLeave = onLeaveFamily,
                onDonate = { onDonateToFamily(detailFamily.id) },
                onUpdateAnnouncement = { text -> onUpdateAnnouncement(detailFamily.id, text) },
                onOpenChat = { onOpenFamilyChat(detailFamily) },
                onSpinGacha = onSpinGacha,
                onBuyGachaCards = onBuyGachaCards,
                onDonateTreasuryGold = onDonateTreasuryGold,
                onClaimChest = onClaimChest,
                onOpenGachaDialog = onOpenGachaDialog
            )
        } else {
            FamilyHubContent(
                state = state,
                onBack = onCloseHub,
                onOpenDetail = { id -> onSelectFamilyDetail(id) },
                onOpenCreateSheet = { showCreateModal = true },
                onEnterFamilyRoom = onEnterFamilyRoom
            )
        }
    }

    if (showCreateModal) {
        CreateFamilyModal(
            state = state,
            onDismiss = { showCreateModal = false },
            onPickImagePath = onPickImagePath,
            onShowToast = onShowToast,
            onCreate = { name, sign, intro, policy, avatarPath ->
                onCreateFamily(name, sign, intro, policy, avatarPath) { newFamilyId ->
                    showCreateModal = false
                    onSelectFamilyDetail(newFamilyId)
                }
            }
        )
    }
}

@Composable
fun CreateFamilyModal(
    state: AppUiState,
    onDismiss: () -> Unit,
    onPickImagePath: (android.net.Uri, String, (String) -> Unit) -> Unit,
    onShowToast: (String) -> Unit,
    onCreate: (String, String, String, FamilyJoinPolicy, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sign by remember { mutableStateOf("") }
    var intro by remember { mutableStateOf("") }
    var joinPolicy by remember { mutableStateOf(FamilyJoinPolicy.ANYONE) }
    var avatarPath by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickImagePath(uri, "family_${System.currentTimeMillis()}.jpg") { saved ->
                avatarPath = saved
                onShowToast("Family emblem photo selected!")
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = BgCard,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .border(1.dp, FamilyAccentPurple.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
                .testTag("create_family_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Create New Family",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Avatar picker + "Your Family" + Live SIGN preview (matching Screenshot 2)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(FamilyAccentPurple.copy(alpha = 0.25f))
                            .border(2.dp, FamilyAccentPurple, CircleShape)
                            .clickable {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("create_family_photo_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = remember(avatarPath) {
                            if (avatarPath.isNotBlank() && File(avatarPath).exists()) {
                                BitmapFactory.decodeFile(avatarPath)?.asImageBitmap()
                            } else null
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = "Family Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = "Pick Family Photo", tint = Color(0xFFC084FC), modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = name.trim().ifEmpty { "Your Family" },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        val previewSign = sign.trim().uppercase().filter { it.isLetterOrDigit() }.take(8).ifEmpty { "SIGN" }
                        FamilySignPill(sign = previewSign, large = true)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text("Name", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    placeholder = { Text("e.g. Chaudhary Sher", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_family_name_input")
                )

                Spacer(Modifier.height(12.dp))

                Text("Sign (2–8 letters or numbers)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = sign,
                    onValueChange = { raw ->
                        sign = raw.uppercase().filter { it.isLetterOrDigit() }.take(8)
                    },
                    placeholder = { Text("e.g. CHDY", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_family_sign_input")
                )

                Spacer(Modifier.height(12.dp))

                Text("Introduction", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = intro,
                    onValueChange = { if (it.length <= 160) intro = it },
                    placeholder = { Text("What is your Family about?", fontSize = 13.sp) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_family_intro_input")
                )

                Spacer(Modifier.height(12.dp))

                Text("Who can join", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FamilyJoinPolicy.entries.forEach { policy ->
                        val active = joinPolicy == policy
                        val policyTag = if (policy == FamilyJoinPolicy.ANYONE) "family_policy_anyone" else "family_policy_approval"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) FamilyAccentPurple.copy(alpha = 0.25f) else BgCardElevated)
                                .border(
                                    1.2.dp,
                                    if (active) FamilyAccentPurple else BgBorderSubtle,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { joinPolicy = policy }
                                .testTag(policyTag)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = policy.label,
                                color = if (active) Color.White else TextSecondary,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                val canAfford = state.profile.coins >= FAMILY_CREATION_COST_COINS
                Button(
                    onClick = { onCreate(name, sign, intro, joinPolicy, avatarPath) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) Color(0xFFB4810F) else Color(0xFF4B5563)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("create_family_confirm_btn")
                ) {
                    Text("Create  •  ", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    RoyalCoinIcon(size = 16.dp)
                    Spacer(Modifier.width(4.dp))
                    Text("50,000", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("create_family_cancel_btn")
                ) {
                    Text("Cancel", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FamilyDetailView(
    family: ChaudharyFamily,
    state: AppUiState,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onDonate: () -> Unit,
    onUpdateAnnouncement: (String) -> Unit,
    onOpenChat: () -> Unit,
    onSpinGacha: (Int) -> Unit = {},
    onBuyGachaCards: (Int) -> Unit = {},
    onDonateTreasuryGold: (Long) -> Unit = {},
    onClaimChest: (FamilyChestTier, String?) -> Unit = { _, _ -> },
    onOpenGachaDialog: (Boolean) -> Unit = {}
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=Profile, 1=Tasks, 2=Members, 3=News, 4=Manage
    var showEditAnnouncement by remember { mutableStateOf(false) }
    var draftAnnouncement by remember(family.announcement) { mutableStateOf(family.announcement) }
    var membersSubTab by remember { mutableIntStateOf(0) } // 0=Gold Donation, 1=Activity Donation
    var membersPeriodTab by remember { mutableIntStateOf(0) } // 0=Weekly, 1=Total
    var memberSearchQuery by remember { mutableStateOf("") }
    var manageSubTab by remember { mutableIntStateOf(0) } // 0=Basic Info, 1=Application
    var acceptApps by remember { mutableStateOf(true) }
    var freeToJoin by remember { mutableStateOf(false) }
    var stealAccessMode by remember { mutableIntStateOf(0) } // 0=Prohibited, 1=Low activeness forbidden, 2=Allow all
    var showStealDialog by remember { mutableStateOf(false) }
    var showDonateTreasuryDialog by remember { mutableStateOf(false) }
    var showActivenessBoostDialog by remember { mutableStateOf(false) }
    var showBuyGachaCardsDialog by remember { mutableStateOf(false) }
    var selectedChestForClaim by remember { mutableStateOf<FamilyChestTier?>(null) }
    var showSendChestMemberPicker by remember { mutableStateOf(false) }
    var showQuickPlusSheet by remember { mutableStateOf(false) }

    val isJoined = state.profile.joinedFamilyId == family.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .testTag("family_detail_view")
    ) {
        // Top Navigation Bar with Profile | Tasks | Members | News | Manage tabs (matching Screenshots 9 & 10)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("family_detail_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Profile", "Tasks", "Members", "News", "Manage").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .testTag("family_detail_tab_${label.lowercase()}")
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) TextPrimary else TextMuted,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (selected) FamilyAccentPurple else Color.Transparent)
                        )
                    }
                }
            }
        }

        when (activeTab) {
            0 -> {
                // PROFILE TAB
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FamilyOrnateAvatar(family = family, size = 74.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = family.name,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    FamilyLevelShield(level = family.level)
                                    FamilySignPill(sign = family.sign)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("ID: ${family.id}", color = TextSecondary, fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.People, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${family.memberCount}/${family.maxMembers}", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Brush.horizontalGradient(listOf(FamilyGoldStart, FamilyGoldEnd)))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Weekly Rank ${family.weeklyRank}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        if (!isJoined) {
                            Button(
                                onClick = onJoin,
                                colors = ButtonDefaults.buttonColors(containerColor = FamilyAccentPurple),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("family_join_leave_btn")
                            ) {
                                Text(
                                    text = if (family.joinPolicy == FamilyJoinPolicy.BY_APPROVAL) "Join Family (Approval)" else "Join Family",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onOpenChat,
                                        colors = ButtonDefaults.buttonColors(containerColor = FamilyAccentPurple),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("family_open_chat_btn")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Family Chat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Button(
                                        onClick = onDonate,
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("family_donate_btn")
                                    ) {
                                        RoyalCoinIcon(size = 15.dp)
                                        Spacer(Modifier.width(5.dp))
                                        Text("Donate 50", color = BgDeep, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onLeave,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .testTag("family_join_leave_btn")
                                ) {
                                    Text("Leave Family", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(BgCard)
                                .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.width(3.dp).height(16.dp).clip(CircleShape).background(FamilyAccentPurple))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Activeness", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${family.activeness}/${family.activenessGoal}",
                                        color = TextSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.testTag("family_activeness_text")
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { showActivenessBoostDialog = true },
                                        modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFF59E0B))
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Boost Activeness", tint = Color.Black, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (family.activeness.toFloat() / family.activenessGoal.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = Color(0xFFF59E0B),
                                trackColor = BgCardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    // This Week Section & 5 Chests Timeline (Screenshot 3)
                    item {
                        FamilyWeeklyChestsCard(
                            weeklyActiveness = family.weeklyActiveness,
                            claimedChests = state.profile.claimedFamilyChests,
                            onSelectChest = { tier ->
                                selectedChestForClaim = tier
                            }
                        )
                    }

                    // Treasury Section (Screenshot 3)
                    item {
                        FamilyTreasuryCard(
                            barrierPoints = state.profile.berries,
                            treasuryGold = state.profile.familyTreasuryGold,
                            storedChests = state.profile.treasuryStoredChests,
                            onOpenDonate = { showDonateTreasuryDialog = true }
                        )
                    }
                }
            }

            1 -> {
                // TASKS TAB
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Family Daily Tasks", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    items(listOf("Send 3 gifts in family rooms (Reward: 500 Gold)", "Donate 200 gold to family treasury (Reward: 1000 Gold)", "Participate in Family Jackaroo match (Reward: 800 Gold)")) { task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgCard)
                                .border(1.dp, BgBorderSubtle, RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(task, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            2 -> {
                // MEMBERS TAB (matching Screenshot 10)
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    OutlinedTextField(
                        value = memberSearchQuery,
                        onValueChange = { memberSearchQuery = it },
                        placeholder = { Text("Search member...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Gold Donation", "Activity Donation").forEachIndexed { idx, label ->
                                val sel = membersSubTab == idx
                                FilterChip(
                                    selected = sel,
                                    onClick = { membersSubTab = idx },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Weekly", "Total").forEachIndexed { idx, label ->
                                val sel = membersPeriodTab == idx
                                TextButton(onClick = { membersPeriodTab = idx }) {
                                    Text(label, color = if (sel) GoldBright else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val filteredMembers = family.members.filter { it.name.contains(memberSearchQuery, ignoreCase = true) }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("family_members_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredMembers, key = { it.id }) { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(member.avatarColor.copy(alpha = 0.25f))
                                        .border(1.5.dp, member.avatarColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(member.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(member.role, color = if (member.role == "Leader") GoldBright else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (membersSubTab == 0) formatCoinsCompact(if (membersPeriodTab == 0) member.weeklyPoints else member.weeklyPoints * 4) else "${member.weeklyPoints / 10} activeness",
                                        color = GoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    Text(if (membersPeriodTab == 0) "Weekly" else "Total", color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // NEWS TAB
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("family_news_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(family.news, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(BgCard)
                                .border(1.dp, BgBorderSubtle, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.message, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(3.dp))
                                Text(entry.timeLabel, color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            else -> {
                // MANAGE TAB (matching Screenshots 9 & 10)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgCardElevated)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("Basic Info", "Application").forEachIndexed { idx, label ->
                                val sel = manageSubTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (sel) FamilyAccentPurple else Color.Transparent)
                                        .clickable { manageSubTab = idx }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = if (sel) Color.White else TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    if (manageSubTab == 0) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Donation & Rules Notice", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text("• Respect Leader & Deputy's Important Words", color = TextPrimary, fontSize = 13.sp)
                                Text("• Don't use steal without permission of Leader/Deputy", color = TextPrimary, fontSize = 13.sp)
                                Text("• ALLIANCE OF GOD'S FAV", color = TextSecondary, fontSize = 12.sp)
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .clickable { onUpdateAnnouncement("Family sign updated") }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Family Sign", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("(Changing costs 2000 Gold)", color = TextMuted, fontSize = 11.sp)
                                }
                                FamilySignPill(sign = family.sign)
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text("Application Settings", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Accept applications", color = TextPrimary, fontSize = 14.sp)
                                    Switch(checked = acceptApps, onCheckedChange = { acceptApps = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Free to join", color = TextPrimary, fontSize = 14.sp)
                                    Switch(checked = freeToJoin, onCheckedChange = { freeToJoin = it })
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .clickable { showStealDialog = true }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Access to steal", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = when (stealAccessMode) {
                                            0 -> "All family members are prohibited from using stealing"
                                            1 -> "Family members with low activeness are forbidden"
                                            else -> "Allow all family members to use stealing"
                                        },
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
                            }
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BgCard)
                                    .border(1.dp, BgBorderSubtle, RoundedCornerShape(18.dp))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = GoldBright, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(10.dp))
                                Text("No pending membership applications", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("New join requests from players will appear here.", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStealDialog) {
        Dialog(onDismissRequest = { showStealDialog = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = BgCard) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Family stealing", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    listOf(
                        "All family members are prohibited from using stealing",
                        "Family members with low activeness are forbidden to steal",
                        "Allow all family members to use stealing"
                    ).forEachIndexed { idx, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { stealAccessMode = idx; showStealDialog = false }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, color = if (stealAccessMode == idx) GoldBright else TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            RadioButton(selected = stealAccessMode == idx, onClick = { stealAccessMode = idx; showStealDialog = false })
                        }
                    }
                }
            }
        }
    }
    if (showStealDialog) {
        Dialog(onDismissRequest = { showStealDialog = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = BgCard) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Family stealing", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    listOf(
                        "All family members are prohibited from using stealing",
                        "Family members with low activeness are forbidden to steal",
                        "Allow all family members to use stealing"
                    ).forEachIndexed { idx, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { stealAccessMode = idx; showStealDialog = false }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, color = if (stealAccessMode == idx) GoldBright else TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            RadioButton(selected = stealAccessMode == idx, onClick = { stealAccessMode = idx; showStealDialog = false })
                        }
                    }
                }
            }
        }
    }

    if (showEditAnnouncement) {
        Dialog(onDismissRequest = { showEditAnnouncement = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = BgCard) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Family Announcement", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draftAnnouncement,
                        onValueChange = { draftAnnouncement = it },
                        placeholder = { Text("Share Family announcement...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showEditAnnouncement = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                onUpdateAnnouncement(draftAnnouncement)
                                showEditAnnouncement = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FamilyAccentPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FamilyOrnateAvatar(
    family: ChaudharyFamily,
    size: Dp
) {
    val bmp = remember(family.avatarImagePath) {
        if (family.avatarImagePath.isNotBlank() && File(family.avatarImagePath).exists()) {
            BitmapFactory.decodeFile(family.avatarImagePath)?.asImageBitmap()
        } else null
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.sweepGradient(listOf(GoldBright, FamilyAccentPurple, FamilyAccentPink, GoldBright)))
            .padding(3.dp)
            .clip(CircleShape)
            .background(family.accentColor.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = family.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            Text(
                text = family.name.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.34f).sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FamilyLevelShield(level: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (level >= 10) Color(0xFFDC2626) else Color(0xFFCA8A04)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
        Spacer(Modifier.width(2.dp))
        Text("$level", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun FamilySignPill(
    sign: String,
    large: Boolean = false
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), Color(0xFF9333EA))))
            .border(1.dp, GoldBright.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .padding(horizontal = if (large) 10.dp else 7.dp, vertical = if (large) 4.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Shield, contentDescription = null, tint = GoldBright, modifier = Modifier.size(if (large) 13.dp else 10.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text = sign,
            color = GoldBright,
            fontSize = if (large) 12.sp else 9.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
