package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopOverlay(
    state: AppUiState,
    onClose: () -> Unit,
    onSelectTab: (ShopTab) -> Unit,
    onBuyGoldPack: (GoldPack) -> Unit,
    onBuyRedPacket: (RedPacketPack, Int) -> Unit,
    onBuyVipPass: (VipPassOption) -> Unit,
    onBuyOrEquipRing: (ShopRingItem) -> Unit,
    onClaimVipDailyCoins: () -> Unit,
    onConfirmPayment: (PaymentMethod) -> Unit,
    onCancelPayment: () -> Unit,
    onDismissReceipt: () -> Unit,
    onThrowRedPacket: (String) -> Unit,
    onProposeRing: (String, String) -> Unit,
    onEquipFrame: (String) -> Unit,
    onEquipEntrance: (String) -> Unit
) {
    BackHandler { onClose() }
    var showHistory by remember { mutableStateOf(false) }
    var showMyItems by remember { mutableStateOf(false) }
    var selectedRingForPreview by remember { mutableStateOf<ShopRingItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShopBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header: < Shop   [History]  [My items]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_shop_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ShopInk
                    )
                }
                Text(
                    text = "Shop",
                    color = ShopInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderPillChip(
                    icon = Icons.Rounded.History,
                    label = "History",
                    testTag = "shop_history_btn",
                    onClick = { showHistory = true }
                )
                HeaderPillChip(
                    icon = Icons.Rounded.ShoppingBag,
                    label = "My items",
                    testTag = "shop_my_items_btn",
                    onClick = { showMyItems = true }
                )
            }
        }

        // YOUR BALANCE Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ShopCardBg)
                .border(1.dp, ShopBorder, RoundedCornerShape(20.dp))
        ) {
            // Large decorative coin watermark on right edge (matching screenshot)
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(92.dp)
                    .offset(x = 18.dp)
            ) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFEF08A).copy(alpha = 0.7f), Color(0xFFF59E0B).copy(alpha = 0.25f))
                    ),
                    radius = r,
                    center = c
                )
                drawCircle(
                    color = Color(0xFFD97706).copy(alpha = 0.22f),
                    radius = r * 0.78f,
                    center = c,
                    style = Stroke(width = 4f)
                )
            }

            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                Text(
                    text = "YOUR BALANCE",
                    color = ShopMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoyalCoinIcon(size = 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatCoinsIndian(state.profile.coins),
                        color = ShopInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        modifier = Modifier.testTag("shop_balance_text")
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 4 Pill Tabs: Gold | Red Packets | VIP | Rings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShopTab.entries.forEach { tab ->
                val selected = state.selectedShopTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (selected) ShopPurple else ShopCardBg)
                        .border(
                            width = 1.dp,
                            color = if (selected) ShopPurple else ShopBorder,
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag("shop_tab_${tab.name.lowercase()}")
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else ShopInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (state.selectedShopTab) {
            ShopTab.GOLD -> GoldTabContent(
                onBuyPack = onBuyGoldPack
            )
            ShopTab.RED_PACKETS -> RedPacketsTabContent(
                onBuyRedPacket = onBuyRedPacket
            )
            ShopTab.VIP -> VipTabContent(
                state = state,
                onBuyVipPass = onBuyVipPass,
                onClaimDailyCoins = onClaimVipDailyCoins
            )
            ShopTab.RINGS -> RingsTabContent(
                state = state,
                onSelectRing = { selectedRingForPreview = it }
            )
        }
    }

    // Ring Detail & Proposal Dialog
    selectedRingForPreview?.let { ring ->
        val isOwned = ring.id in state.profile.ownedRings
        RingPreviewDialog(
            ring = ring,
            isOwned = isOwned,
            userCoins = state.profile.coins,
            onDismiss = { selectedRingForPreview = null },
            onBuyOrEquip = {
                onBuyOrEquipRing(ring)
                selectedRingForPreview = null
            },
            onProposeInRoom = { partner ->
                onProposeRing(ring.id, partner)
                selectedRingForPreview = null
            }
        )
    }

    // Payment Checkout Dialog (mandatory gate before granting any ₹ item)
    PaymentCheckoutDialog(
        pendingOrder = state.pendingPayment,
        isProcessing = state.isPaymentProcessing,
        completedReceipt = state.completedPaymentReceipt,
        onConfirmPay = onConfirmPayment,
        onCancel = onCancelPayment,
        onDismissReceipt = onDismissReceipt
    )

    if (showHistory) {
        ShopHistoryDialog(
            history = state.profile.purchaseHistory,
            onDismiss = { showHistory = false }
        )
    }

    if (showMyItems) {
        ShopMyItemsDialog(
            state = state,
            onDismiss = { showMyItems = false },
            onThrowRedPacket = { packId ->
                showMyItems = false
                onThrowRedPacket(packId)
            },
            onProposeRing = { ringId, partner ->
                showMyItems = false
                onProposeRing(ringId, partner)
            },
            onEquipFrame = onEquipFrame,
            onEquipEntrance = onEquipEntrance
        )
    }
}

@Composable
private fun HeaderPillChip(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFECEBF2))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = ShopInk, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoldTabContent(
    onBuyPack: (GoldPack) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ChaudharyGoldPacks, key = { it.id }) { pack ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ShopCardBg)
                    .border(1.dp, ShopBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldPackIllustration(visualTier = pack.visualTier)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = pack.tierLabel,
                                color = ShopMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFDB2777))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(pack.badgeTag, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoyalCoinIcon(size = 20.dp)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = formatCoinsIndian(pack.baseCoins),
                                color = ShopInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        if (pack.bonusPercent > 0) {
                            Text(
                                text = "+${pack.bonusPercent}% bonus coins",
                                color = Color(0xFF16A34A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (pack.discountLabel != null) {
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFCE7F3))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = pack.discountLabel,
                                    color = Color(0xFFBE185D),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    // Purple Price CTA Button
                    Button(
                        onClick = { onBuyPack(pack) },
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("buy_${pack.id}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "₹${pack.originalPriceInr}",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                style = TextStyle(textDecoration = TextDecoration.LineThrough)
                            )
                            Text(
                                text = "₹${pack.priceInr}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Reward Perks Pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pack.vipDays > 0) {
                        PerkChip(
                            icon = Icons.Rounded.WorkspacePremium,
                            iconTint = Color(0xFFD97706),
                            bg = Color(0xFFFEF3C7),
                            text = "VIP • ${pack.vipDays}d"
                        )
                    }
                    pack.rewardFrames.forEach { frame ->
                        PerkChip(
                            icon = Icons.Rounded.FilterTiltShift,
                            iconTint = Color(0xFFDB2777),
                            bg = Color(0xFFF3F4F6),
                            text = "$frame • ${if (pack.vipDays >= 10) "7d" else "3d"}"
                        )
                    }
                    pack.rewardEntrances.forEach { ent ->
                        PerkChip(
                            icon = Icons.Rounded.AutoAwesome,
                            iconTint = ShopPurple,
                            bg = Color(0xFFF3F4F6),
                            text = if (ent == "Ocean's Whisper") ent else "$ent • ${if (pack.vipDays >= 10) "7d" else "3d"}"
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Special discounted coins & VIP rewards are credited immediately after payment confirmation.",
                    color = ShopMuted,
                    fontSize = 11.sp
                )
            }
        }

        // How it works 3-step info card (matching screenshot)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ShopCardBg)
                    .border(1.dp, ShopBorder, RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Text("How it works", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HowItWorksStep("1", "Tap Buy", "Checkout opens", Modifier.weight(1f))
                    HowItWorksStep("2", "Pay via UPI/QR", "Exact ₹ amount", Modifier.weight(1f))
                    HowItWorksStep("3", "Get your coins", "Credited once payment succeeds", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PerkChip(icon: ImageVector, iconTint: Color, bg: Color, text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, ShopBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = ShopInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HowItWorksStep(num: String, title: String, sub: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(end = 6.dp)) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(ShopPurple),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(sub, color = ShopMuted, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun RedPacketsTabContent(
    onBuyRedPacket: (RedPacketPack, Int) -> Unit
) {
    val quantities = remember { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Throw one in a voice room: envelopes rain on everyone there, and every tap grabs some of the coins.",
                color = ShopMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }

        // Top 2 cards in a row (500k and 10L)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChaudharyRedPacketPacks.take(2).forEach { pack ->
                    val qty = quantities[pack.id] ?: 1
                    RedPacketCard(
                        pack = pack,
                        qty = qty,
                        onDecrement = { if (qty > 1) quantities[pack.id] = qty - 1 },
                        onIncrement = { if (qty < 99) quantities[pack.id] = qty + 1 },
                        onBuy = { onBuyRedPacket(pack, qty) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bottom full-width 50L Red Packet card
        item {
            val bigPack = ChaudharyRedPacketPacks.last()
            val qty = quantities[bigPack.id] ?: 1
            RedPacketCard(
                pack = bigPack,
                qty = qty,
                onDecrement = { if (qty > 1) quantities[bigPack.id] = qty - 1 },
                onIncrement = { if (qty < 99) quantities[bigPack.id] = qty + 1 },
                onBuy = { onBuyRedPacket(bigPack, qty) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RedPacketCard(
    pack: RedPacketPack,
    qty: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(ShopCardBg)
            .border(1.dp, ShopBorder, RoundedCornerShape(22.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RedPacketIllustration()
        Spacer(Modifier.height(10.dp))
        Text(
            text = pack.titleCoins,
            color = ShopInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoyalCoinIcon(size = 15.dp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = formatCoinsIndian(pack.coinsAmount),
                color = ShopInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(10.dp))

        // - 1 + Quantity Selector
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFF1F0F6))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = if (qty > 1) ShopInk else ShopMuted, modifier = Modifier.size(16.dp))
            }
            Text("$qty", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            IconButton(onClick = onIncrement, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = ShopInk, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onBuy,
            colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("buy_${pack.id}")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (pack.originalPriceInr != null) {
                    Text(
                        text = "₹${pack.originalPriceInr * qty}",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        style = TextStyle(textDecoration = TextDecoration.LineThrough)
                    )
                }
                Text(
                    text = "₹${pack.priceInr * qty}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun VipTabContent(
    state: AppUiState,
    onBuyVipPass: (VipPassOption) -> Unit,
    onClaimDailyCoins: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Become VIP Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ShopCardBg)
                    .border(1.2.dp, Color(0xFFE6C875), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Become VIP • Level ${state.profile.vipLevel}",
                        color = Color(0xFFB45309),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Daily coins, golden entry and more (${state.profile.vipDaysRemaining}d active)",
                        color = ShopMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Text("Choose your pass", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }

        items(ChaudharyVipPasses, key = { it.id }) { pass ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ShopCardBg)
                    .border(
                        width = if (pass.isBestValue) 1.5.dp else 1.dp,
                        color = if (pass.isBestValue) Color(0xFFD97706) else ShopBorder,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (pass.isBestValue) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFB45309))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("BEST VALUE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${pass.days} days", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            Text("VIP Pass • ${pass.perDayLabel}", color = ShopMuted, fontSize = 13.sp)
                        }
                        Button(
                            onClick = { onBuyVipPass(pass) },
                            colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                            shape = RoundedCornerShape(22.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("buy_${pass.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (pass.originalPriceInr != null) {
                                    Text(
                                        text = "₹${pass.originalPriceInr}",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 12.sp,
                                        style = TextStyle(textDecoration = TextDecoration.LineThrough)
                                    )
                                }
                                Text(
                                    text = "₹${pass.priceInr}",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // What you get
        item {
            Spacer(Modifier.height(4.dp))
            Text("What you get", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VipPerkCard(
                    icon = Icons.Rounded.MonetizationOn,
                    title = "Daily coins",
                    desc = "Free coins every day, more at higher levels",
                    actionLabel = "Claim Today",
                    onAction = onClaimDailyCoins,
                    modifier = Modifier.weight(1f)
                )
                VipPerkCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "VIP badge",
                    desc = "Next to your name in every room",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                VipPerkCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Golden entry",
                    desc = "Golden name and a grand entrance",
                    modifier = Modifier.weight(1f)
                )
                VipPerkCard(
                    icon = Icons.Rounded.MeetingRoom,
                    title = "Your own rooms",
                    desc = "Open private & custom rooms anytime",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            VipPerkCard(
                icon = Icons.Rounded.CardGiftcard,
                title = "Create gifts",
                desc = "Design custom gifts & ring proposals in Chaudhary World",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // VIP levels horizontal cards
        item {
            Spacer(Modifier.height(4.dp))
            Text("VIP levels", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ChaudharyVipLevels, key = { it.level }) { tier ->
                    val unlocked = state.profile.vipLevel >= tier.level
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ShopCardBg)
                            .border(
                                width = if (state.profile.vipLevel == tier.level) 1.5.dp else 1.dp,
                                color = if (state.profile.vipLevel == tier.level) Color(0xFFD97706) else ShopBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        VipCrestBadge(level = tier.level, start = tier.badgeStart, end = tier.badgeEnd)
                        Spacer(Modifier.height(6.dp))
                        Text("VIP ${tier.level}", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Text(tier.pointsLabel, color = ShopMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoyalCoinIcon(size = 13.dp)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${formatCoinsIndian(tier.dailyCoins)}/day",
                                color = if (unlocked) Color(0xFFB45309) else ShopMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Entrance effects preview
        item {
            Spacer(Modifier.height(4.dp))
            Text("Entrance effects", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            val shortName = state.profile.playerName.substringBefore(" ")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChaudharyVipLevels.filter { it.entranceTitle != null }.forEach { tier ->
                    val unlocked = state.profile.vipLevel >= tier.level
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        tier.badgeStart.copy(alpha = if (unlocked) 0.25f else 0.1f),
                                        tier.badgeEnd.copy(alpha = if (unlocked) 0.12f else 0.04f)
                                    )
                                )
                            )
                            .border(1.dp, tier.badgeStart.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tier.badgeEnd)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text("VIP ${tier.level}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "$shortName walks in",
                                color = ShopInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = if (unlocked) "Unlocked ✓" else "VIP ${tier.level}",
                            color = if (unlocked) Color(0xFF16A34A) else ShopMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipPerkCard(
    icon: ImageVector,
    title: String,
    desc: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ShopCardBg)
            .border(1.dp, ShopBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFFEF3C7)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(title, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(3.dp))
        Text(desc, color = ShopMuted, fontSize = 12.sp, lineHeight = 16.sp)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = actionLabel,
                color = ShopPurple,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ShopPurpleLight)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun RingsTabContent(
    state: AppUiState,
    onSelectRing: (ShopRingItem) -> Unit
) {
    var activeFilter by remember { mutableStateOf(RingFilter.ALL) }
    val filteredRings = when (activeFilter) {
        RingFilter.ALL -> ChaudharyRingsCatalog
        RingFilter.COIN_SHOP -> ChaudharyRingsCatalog.filter { it.priceCoins != null }
        RingFilter.ROYAL -> ChaudharyRingsCatalog.filter { it.rarity in listOf("Royal", "Mythic", "Legend", "Emperor", "Wedding") }
        RingFilter.EVENT -> ChaudharyRingsCatalog.filter { it.priceCoins == null }
    }
    val ringRows = filteredRings.chunked(3)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Proposal & Ring Hero Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF3B1D63), Color(0xFF6D28D9))
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = GoldBright, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wedding & Proposal Rings",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Buy a ring, then propose in a voice room. Stored in My items until they say yes!",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RingFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        items(ringRows) { rowRings ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowRings.forEach { ring ->
                    val isOwned = ring.id in state.profile.ownedRings
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ShopCardBg)
                            .border(
                                width = if (isOwned) 1.5.dp else 1.dp,
                                color = if (isOwned) ShopPurple else ShopBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectRing(ring) }
                            .testTag("ring_card_${ring.id}")
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ring.cardBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            RingJewelArtwork(ring = ring, size = 74.dp)
                            if (isOwned) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ShopPurple)
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text("Owned", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (ring.rarity in listOf("Mythic", "Legend", "Emperor")) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1F1638).copy(alpha = 0.78f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(ring.rarity, color = GoldBright, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = ring.name,
                            color = ShopInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        if (ring.priceCoins != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RoyalCoinIcon(size = 13.dp)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = formatCoinsIndian(ring.priceCoins),
                                    color = ShopInk,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        } else {
                            Text(
                                text = ring.sourceTag ?: "From event",
                                color = ShopPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                repeat(3 - rowRings.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RingPreviewDialog(
    ring: ShopRingItem,
    isOwned: Boolean,
    userCoins: Long,
    onDismiss: () -> Unit,
    onBuyOrEquip: () -> Unit,
    onProposeInRoom: (String) -> Unit
) {
    var partner by remember { mutableStateOf("Vinasha") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ShopCardBg,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ring_preview_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color.White, ring.cardBgColor)
                            )
                        )
                        .border(1.5.dp, ring.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    RingJewelArtwork(ring = ring, size = 112.dp, animateShimmer = true)
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ShopPurpleLight)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(ring.rarity.uppercase(), color = ShopPurple, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(6.dp))
                Text(ring.name, color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Spacer(Modifier.height(4.dp))
                Text(ring.description, color = ShopMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))

                if (isOwned) {
                    Text("Propose in Voice Room to:", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Vinasha", "Spidey", "Abhii").forEach { name ->
                            FilterChip(
                                selected = partner == name,
                                onClick = { partner = name },
                                label = { Text(name, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onProposeInRoom(partner) },
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Propose to $partner in Room", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                } else if (ring.priceCoins != null) {
                    val canAfford = userCoins >= ring.priceCoins
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoyalCoinIcon(size = 20.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${formatCoinsIndian(ring.priceCoins)} Coins",
                            color = ShopInk,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Text("Close", color = ShopMuted)
                        }
                        Button(
                            onClick = onBuyOrEquip,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (canAfford) ShopPurple else Color(0xFF9CA3AF)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(46.dp)
                                .testTag("ring_buy_confirm_btn")
                        ) {
                            Text(
                                text = if (canAfford) "Buy Ring" else "Need Coins",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Exclusive Event Ring — earned from Chaudhary World seasonal events & Daily Tasks!",
                        color = ShopPurple,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text("Got it", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
