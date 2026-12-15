package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.ui.theme.*

data class GiftRecipientCandidate(
    val id: String,
    val name: String,
    val accentColor: Color
)

@Composable
fun GiftTraySheetModal(
    state: AppUiState,
    recipients: List<GiftRecipientCandidate>,
    defaultRecipientName: String,
    onDismiss: () -> Unit,
    onSendGift: (GiftCatalogItem, Int, String) -> Unit,
    onOpenShopTab: (ShopTab) -> Unit
) {
    var selectedRecipient by remember(defaultRecipientName) {
        mutableStateOf(defaultRecipientName.ifBlank { recipients.firstOrNull()?.name ?: "Chaudhary" })
    }
    var selectedTab by remember { mutableStateOf(GiftTrayTab.GIFT) }
    var selectedCombo by remember { mutableIntStateOf(1) }
    var showComboMenu by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    LaunchedEffect(selectedTab) {
        gridState.scrollToItem(0)
    }

    val tabItems = remember(selectedTab, state.profile.ownedPackageGifts) {
        if (selectedTab == GiftTrayTab.PACKAGE) {
            ChaudharyGiftCatalog.filter {
                it.tab == GiftTrayTab.PACKAGE && (state.profile.ownedPackageGifts[it.id] ?: 0) > 0
            }
        } else {
            ChaudharyGiftCatalog.filter { it.tab == selectedTab }
        }
    }

    var selectedGiftId by remember(selectedTab) {
        mutableStateOf(tabItems.firstOrNull()?.id ?: ChaudharyGiftCatalog.first().id)
    }
    val selectedGift = tabItems.firstOrNull { it.id == selectedGiftId } ?: tabItems.firstOrNull()

    val ownedBagCount = if (selectedGift?.tab == GiftTrayTab.PACKAGE) {
        state.profile.ownedPackageGifts[selectedGift.id] ?: 0
    } else 0

    val totalCost = if (selectedGift == null || selectedGift.tab == GiftTrayTab.PACKAGE) 0L
    else selectedGift.price * selectedCombo.toLong()

    val vipLocked = selectedGift != null && selectedGift.requiredVip > 0 && state.profile.vipLevel < selectedGift.requiredVip
    val insufficientGold = selectedGift != null && selectedGift.tab != GiftTrayTab.PACKAGE && state.profile.coins < totalCost
    val insufficientBag = selectedGift != null && selectedGift.tab == GiftTrayTab.PACKAGE && ownedBagCount < selectedCombo
    val canSend = selectedGift != null && !vipLocked && !insufficientGold && !insufficientBag

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.76f)
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(Color(0xFF1A1727))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding()
                    .testTag("gift_tray_sheet")
            ) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp, bottom = 6.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )

                // Recipient Selector Row ("Send to" + Avatar Portraits matching Screenshots 1-12)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Send to", color = Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    recipients.distinctBy { it.name }.forEach { person ->
                        val isTarget = selectedRecipient == person.name
                        Box(
                            modifier = Modifier
                                .clickable { selectedRecipient = person.name }
                                .testTag("gift_recipient_${person.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(person.accentColor.copy(alpha = 0.35f))
                                    .border(
                                        width = if (isTarget) 2.5.dp else 1.dp,
                                        color = if (isTarget) Color(0xFFF472B6) else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = person.name.take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            if (isTarget) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF472B6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                }
                            }
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Gift Tray", tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
                    }
                }

                // 5-Tab Strip (Gift | Market | Meme | Package | VIP) + VIP Privileges Badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GiftTrayTab.entries.forEach { tab ->
                            val active = selectedTab == tab
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { selectedTab = tab }
                                    .testTag("gift_tab_${tab.name.lowercase()}")
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (active) Color.White else Color(0xFF9CA3AF),
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 15.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(2.5.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Color(0xFFF472B6) else Color.Transparent)
                                )
                            }
                        }
                    }

                    if (selectedTab == GiftTrayTab.VIP) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .background(Color(0xFF2D2212))
                                .clickable {
                                    onDismiss()
                                    onOpenShopTab(ShopTab.VIP)
                                }
                                .testTag("gift_vip_privileges_btn")
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("VIP ${state.profile.vipLevel}", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Charm + Gold Return Info Row
                val infoText = when {
                    selectedGift == null -> "No gifts available in ${selectedTab.label}"
                    vipLocked -> "Locked: Needs VIP ${selectedGift.requiredVip} (Your VIP is VIP ${state.profile.vipLevel}) • Tap VIP badge to upgrade"
                    selectedGift.tab == GiftTrayTab.PACKAGE -> "Bag item ($ownedBagCount left) • Receiver's Charm +${selectedGift.charmGain * selectedCombo}"
                    else -> {
                        val maxLucky = ((totalCost * 45L) / 100L).coerceIn(10L, 150_000L)
                        "Receiver's charm +${selectedGift.charmGain * selectedCombo} • Combo bonus up to ${formatCoinsCompact(maxLucky)} Gold"
                    }
                }
                Text(
                    text = infoText,
                    color = if (vipLocked || insufficientGold) Color(0xFFFCA5A5) else Color(0xFFD1D5DB),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                // Gift Grid (4 Columns matching Screenshots 1-12)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (tabItems.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFF6B7280), modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("Your Package is empty!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Open Gift, Market, Meme, or VIP tabs to send gifts.", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                        }
                    } else {
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize().testTag("gift_grid")
                        ) {
                            items(tabItems, key = { it.id }) { gift ->
                                val isSelected = selectedGift?.id == gift.id
                                val itemVipLocked = gift.requiredVip > 0 && state.profile.vipLevel < gift.requiredVip
                                val itemTooExpensive = gift.tab != GiftTrayTab.PACKAGE && state.profile.coins < (gift.price * selectedCombo.toLong())
                                val itemBagQty = state.profile.ownedPackageGifts[gift.id] ?: 0

                                val borderBrush = when {
                                    isSelected -> Brush.linearGradient(listOf(Color(0xFFC084FC), Color(0xFFF472B6)))
                                    gift.rarity == GiftRarity.LEGENDARY -> Brush.linearGradient(listOf(GoldBright, Color(0xFFF43F5E)))
                                    gift.rarity == GiftRarity.EPIC -> Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF38BDF8)))
                                    else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f)))
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) Color(0xFF2B2340) else Color(0xFF211E30))
                                        .border(if (isSelected) 2.dp else 1.dp, borderBrush, RoundedCornerShape(14.dp))
                                        .clickable { selectedGiftId = gift.id }
                                        .testTag("gift_card_${gift.id}")
                                        .padding(6.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth().height(54.dp), contentAlignment = Alignment.Center) {
                                            GiftItem3DArtwork(
                                                gift = gift,
                                                isLocked = itemVipLocked,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            // Top badge (EPIC / LEGENDARY / VIPx / xQty / MEME)
                                            val topBadgeText = when {
                                                gift.tab == GiftTrayTab.PACKAGE -> "x$itemBagQty"
                                                gift.badge != null -> gift.badge
                                                else -> null
                                            }
                                            if (topBadgeText != null) {
                                                val badgeBg = when {
                                                    gift.requiredVip > 0 -> GoldPrimary
                                                    gift.rarity == GiftRarity.LEGENDARY -> Color(0xFFEC4899)
                                                    gift.rarity == GiftRarity.EPIC -> Color(0xFF6366F1)
                                                    gift.tab == GiftTrayTab.PACKAGE -> Color(0xFFF97316)
                                                    gift.rarity == GiftRarity.MEME -> Color(0xFFEA580C)
                                                    else -> Color(0xFF0EA5E9)
                                                }
                                                val badgeFg = if (gift.requiredVip > 0) Color(0xFF271300) else Color.White
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(badgeBg)
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(topBadgeText, color = badgeFg, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = gift.name,
                                            color = if (itemVipLocked) Color(0xFF9CA3AF) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        if (gift.tab == GiftTrayTab.PACKAGE) {
                                            Text("Free • Bag", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                RoyalCoinIcon(size = 11.dp)
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = formatGiftPrice(gift.price),
                                                    color = if (itemTooExpensive) Color(0xFFF87171) else GoldBright,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating Combo Count Selector Menu (1, 3, 7, 10, 15, 30, 65, 99)
                    if (showComboMenu && selectedGift != null) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 90.dp, bottom = 6.dp)
                                .width(170.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF28223C))
                                .border(1.5.dp, Color(0xFFC084FC), RoundedCornerShape(18.dp))
                                .padding(8.dp)
                                .testTag("gift_combo_menu"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Select Combo",
                                color = GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            GiftComboCounts.forEach { count ->
                                val neededCoins = if (selectedGift.tab == GiftTrayTab.PACKAGE) 0L else selectedGift.price * count.toLong()
                                val affordable = if (selectedGift.tab == GiftTrayTab.PACKAGE) {
                                    ownedBagCount >= count
                                } else {
                                    state.profile.coins >= neededCoins
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selectedCombo == count) MagentaActive.copy(alpha = 0.3f) else Color.Transparent)
                                        .clickable {
                                            selectedCombo = count
                                            showComboMenu = false
                                        }
                                        .testTag("gift_combo_opt_$count")
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "x$count",
                                        color = if (affordable) Color.White else Color(0xFF6B7280),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (selectedGift.tab == GiftTrayTab.PACKAGE) {
                                            if (affordable) "Bag ✓" else "Need $count"
                                        } else {
                                            formatCoinsCompact(neededCoins)
                                        },
                                        color = if (affordable) GoldBright else Color(0xFFF87171),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Bar: [ Coin Balance + ]   [ Combo v ] [ Send ]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF151221))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gold Balance + Quick Top-up
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF242038))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .clickable {
                                onDismiss()
                                onOpenShopTab(ShopTab.GOLD)
                            }
                            .testTag("gift_tray_balance_pill")
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoyalCoinIcon(size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = formatCoinsCompact(state.profile.coins),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.Add, contentDescription = "Top Up Gold", tint = GoldBright, modifier = Modifier.size(16.dp))
                    }

                    Spacer(Modifier.weight(1f))

                    // Combo Multiplier Pill (1, 3, 7, 10, 15, 30, 65, 99)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                            .background(Color(0xFF282438))
                            .border(1.dp, Color(0xFFF472B6).copy(alpha = 0.55f), RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                            .clickable { showComboMenu = !showComboMenu }
                            .testTag("gift_combo_selector_btn")
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$selectedCombo", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Combo Count", tint = Color.White, modifier = Modifier.size(16.dp))
                    }

                    // Send CTA Button
                    val btnLabel = when {
                        selectedGift == null -> "Empty"
                        vipLocked -> "VIP ${selectedGift.requiredVip}"
                        insufficientGold -> "Get Gold"
                        insufficientBag -> "Empty"
                        else -> "Send"
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                            .background(
                                if (canSend) Brush.horizontalGradient(listOf(Color(0xFFF472B6), Color(0xFFEC4899)))
                                else Brush.horizontalGradient(listOf(Color(0xFF4B5563), Color(0xFF374151)))
                            )
                            .clickable {
                                when {
                                    selectedGift == null -> {}
                                    vipLocked -> {
                                        onDismiss()
                                        onOpenShopTab(ShopTab.VIP)
                                    }
                                    insufficientGold -> {
                                        onDismiss()
                                        onOpenShopTab(ShopTab.GOLD)
                                    }
                                    canSend -> onSendGift(selectedGift, selectedCombo, selectedRecipient)
                                }
                            }
                            .testTag("gift_send_confirm_btn")
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (vipLocked || insufficientGold) Icons.Rounded.Lock else Icons.AutoMirrored.Rounded.Send,
                            contentDescription = btnLabel,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(btnLabel, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

private fun formatGiftPrice(price: Long): String {
    return if (price >= 1_000L) String.format(java.util.Locale.US, "%,d", price) else price.toString()
}
