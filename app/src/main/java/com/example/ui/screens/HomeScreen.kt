package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.AvatarWithFrame
import com.example.ui.components.GameArcadeBannerCard
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsCompact
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    state: AppUiState,
    onSelectCategory: (GameCategory) -> Unit,
    onOpenGame: (GameId) -> Unit,
    onOpenRoom: (VoiceRoom) -> Unit,
    onOpenDailyTasks: () -> Unit,
    onOpenDailyLogin: () -> Unit,
    onOpenRanking: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenShop: () -> Unit,
    onToggleFriend: (String) -> Unit,
    onToggleJoinClub: (String) -> Unit,
    onViewAllRooms: () -> Unit
) {
    val filteredGames = if (state.selectedCategory == GameCategory.ALL) {
        ChaudharyGameCatalog
    } else {
        ChaudharyGameCatalog.filter { it.category == state.selectedCategory }
    }
    val gameRows = filteredGames.chunked(2)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Top Profile & Coin Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AvatarWithFrame(
                        name = state.profile.playerName,
                        avatarColor = MagentaActive,
                        frameName = state.profile.equippedFrame,
                        size = 44.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hi, ${state.profile.playerName.take(15)}...",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(VipViolet.copy(alpha = 0.25f))
                                .border(1.dp, VipViolet.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "VIP ${state.profile.vipLevel}",
                                color = Color(0xFFD6BCFA),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Coin Pill with '+' button (opens Shop)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(BgCard)
                        .border(1.2.dp, GoldPrimary.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenShop)
                        .testTag("home_coin_pill")
                        .padding(start = 10.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoyalCoinIcon(size = 22.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = formatCoinsCompact(state.profile.coins),
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Earn Coins",
                            tint = BgDeep,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2. Gold-Bordered Announcement / Daily Login Banner (like Screenshot 2)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF281B3F), Color(0xFF151023), Color(0xFF2B1C3D))
                        )
                    )
                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenDailyLogin)
                    .testTag("home_event_banner")
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(MagentaActive, GoldPrimary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Daily Login Bonus",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chaudhary World Day ${state.displayLoginDay} Bonus",
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (state.canClaimTodayLogin) "Tap to claim 2,50,000 Coins & Hoverboard!" else "Daily Login claimed! Check Daily Tasks for more.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open Daily Login",
                    tint = GoldBright
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // 2b. 4 Quick Action Buttons (Ranking, Tasks, Friends, Shop — matching screenshot)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HomeQuickIconTile(
                    label = "Ranking",
                    icon = Icons.Rounded.EmojiEvents,
                    bgColor = Color(0xFFFBBF24),
                    badgeText = null,
                    showRankAvatar = true,
                    testTag = "home_quick_ranking",
                    onClick = onOpenRanking,
                    modifier = Modifier.weight(1f)
                )
                HomeQuickIconTile(
                    label = "Tasks",
                    icon = Icons.Rounded.Assignment,
                    bgColor = Color(0xFF34D399),
                    badgeText = null,
                    showRankAvatar = false,
                    testTag = "home_quick_tasks",
                    onClick = onOpenDailyTasks,
                    modifier = Modifier.weight(1f)
                )
                HomeQuickIconTile(
                    label = "Friends",
                    icon = Icons.Rounded.Group,
                    bgColor = Color(0xFF60A5FA),
                    badgeText = "${state.onlinePlayers.size + 8}",
                    showRankAvatar = false,
                    testTag = "home_quick_friends",
                    onClick = onOpenFriends,
                    modifier = Modifier.weight(1f)
                )
                HomeQuickIconTile(
                    label = "Shop",
                    icon = Icons.Rounded.ShoppingBag,
                    bgColor = Color(0xFFFB7185),
                    badgeText = null,
                    showRankAvatar = false,
                    testTag = "home_quick_shop",
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(18.dp))
        }

        // 3. Featured Games Section (Exact Requested Game Lineup)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Chaudhary World Games",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Tap any game to play smoothly & earn coins",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        color = BgCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable(onClick = onOpenDailyTasks)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TaskAlt,
                                contentDescription = "Daily Tasks",
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Tasks", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Category filter strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameCategory.entries.forEach { cat ->
                        val selected = state.selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat) },
                            label = {
                                Text(
                                    text = cat.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MagentaActive,
                                selectedLabelColor = Color.White,
                                containerColor = BgCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BgBorderSubtle,
                                selectedBorderColor = MagentaActive
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        // 2-column Arcade Grid of the 8 requested games
        items(gameRows) { rowGames ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowGames.forEach { game ->
                    GameArcadeBannerCard(
                        game = game,
                        onClick = { onOpenGame(game.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowGames.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // 4. Live Voice & Game Rooms (matching Screenshot 2)
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Party Rooms",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onViewAllRooms)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("View all", color = TextSecondary, fontSize = 13.sp)
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        items(state.rooms.take(3), key = { it.id }) { room ->
            VoiceRoomRow(room = room, onClick = { onOpenRoom(room) })
        }

        // 5. "Online now" Horizontal Strip (matching Screenshot 2)
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Online now",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "592",
                            color = EmeraldLive,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Tap to add friend",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.onlinePlayers, key = { it.id }) { player ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(78.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleFriend(player.id) }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .border(2.2.dp, EmeraldLive, CircleShape)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(player.avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = player.name.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = player.name,
                            color = if (player.isFriend) GoldBright else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (player.isFriend) "Friend ✓" else player.status,
                                color = EmeraldLive,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 6. "Top pages" Section (matching Screenshot 2 with Chaudhary World branding)
        item {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Top pages",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text("See all >", color = TextSecondary, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.topPages, key = { it.id }) { club ->
                    Box(
                        modifier = Modifier
                            .width(134.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BgCard)
                            .border(1.dp, BgBorderSubtle, RoundedCornerShape(16.dp))
                            .clickable { onToggleJoinClub(club.id) }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(club.accentColor.copy(alpha = 0.55f), BgCardElevated)
                                        )
                                    )
                            )
                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = club.name,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Text(
                                text = club.followersLabel,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (club.joined) "Joined ✓" else "Follow +",
                                color = if (club.joined) EmeraldLive else GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        // Circular club emblem overlapping cover
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 30.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0E2B22))
                                .border(2.dp, GoldPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = club.badgeText,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceRoomRow(
    room: VoiceRoom,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(room.accentColor.copy(alpha = 0.85f), BgCardElevated)
                    )
                )
                .border(1.dp, room.accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = room.hostName.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (room.isHot) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CrimsonAlert.copy(alpha = 0.22f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("HOT", color = Color(0xFFFF7878), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VipViolet.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(room.tag, color = Color(0xFFD6BCFA), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "${room.listeners}  ${room.hostName}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(EmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = "Join Room",
                tint = EmeraldLive,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
