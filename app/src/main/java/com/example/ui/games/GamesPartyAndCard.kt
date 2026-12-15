package com.example.ui.games

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameId
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// 1. WHO'S THE SPY
private data class SpyWordPair(val civilian: String, val spy: String, val clues: List<String>)

@Composable
fun WhosTheSpyGame(onFinish: (Boolean, Int) -> Unit) {
    val wordPairs = remember {
        listOf(
            SpyWordPair("Mango", "Papaya", listOf("Yellow", "Summer fruit", "Sweet", "Tropical", "Juicy")),
            SpyWordPair("Cricket", "Baseball", listOf("Bat and ball", "Stadium", "Overs", "Wickets", "Team sport")),
            SpyWordPair("Chai", "Coffee", listOf("Hot drink", "Morning", "Milk", "Cup", "Aroma")),
            SpyWordPair("Guitar", "Sitar", listOf("Strings", "Music", "Concert", "Melody", "Wood"))
        )
    }
    var roundKey by remember { mutableIntStateOf(0) }
    val pair = remember(roundKey) { wordPairs.random() }
    val players = remember { listOf("You", "Spidey", "Vinasha", "Sid") }
    val spyIndex = remember(roundKey) { (0..3).random() }
    val myWord = if (spyIndex == 0) pair.spy else pair.civilian

    var phase by remember(roundKey) { mutableStateOf("CLUE") } // CLUE, VOTE, RESULT
    var givenClues by remember(roundKey) { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var votedIndex by remember(roundKey) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Secret Word Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(BannerSpyStart, BannerSpyEnd)))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("YOUR SECRET WORD", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(myWord, color = GoldBright, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text("Give a clue without revealing the exact word!", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        }

        // Clues Feed
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BgCard)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(givenClues) { (name, clue) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgCardElevated)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(name, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("\"$clue\"", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        when (phase) {
            "CLUE" -> {
                Text("Pick your clue:", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pair.clues.indices.toList()) { clueIdx ->
                        val clue = pair.clues[clueIdx]
                        Button(
                            onClick = {
                                val botClues = listOf(
                                    "You" to clue,
                                    "Spidey" to if (spyIndex == 1) "Something different" else pair.clues.random(),
                                    "Vinasha" to if (spyIndex == 2) "Hard to explain" else pair.clues.random(),
                                    "Sid" to if (spyIndex == 3) "Maybe similar" else pair.clues.random()
                                )
                                givenClues = botClues
                                phase = "VOTE"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("spy_clue_btn_$clueIdx")
                        ) {
                            Text(clue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            "VOTE" -> {
                Text("Vote who is the Spy!", color = GoldBright, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    players.forEachIndexed { idx, name ->
                        if (idx != 0) {
                            Button(
                                onClick = {
                                    votedIndex = idx
                                    phase = "RESULT"
                                    val won = (idx == spyIndex) || (spyIndex == 0)
                                    onFinish(won, 600)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            "RESULT" -> {
                val caught = votedIndex == spyIndex
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (caught) EmeraldContainer else CrimsonAlert.copy(alpha = 0.2f))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (spyIndex == 0) "You were the Spy! Survived!" else if (caught) "Spy Caught! ${players[spyIndex]} was the Spy!" else "Missed! ${players[spyIndex]} was the Spy.",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { roundKey++ },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = BgDeep, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play Again", color = BgDeep, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 2. OH MY CARD (UNO-style)
private enum class CardColor(val color: Color, val label: String) {
    RED(Color(0xFFEF4444), "R"),
    BLUE(Color(0xFF3B82F6), "B"),
    GREEN(Color(0xFF22C55E), "G"),
    GOLD(Color(0xFFF59E0B), "Y")
}

private data class OhCard(val id: Int, val color: CardColor, val value: String)

@Composable
fun OhMyCardGame(onFinish: (Boolean, Int) -> Unit) {
    var seed by remember { mutableIntStateOf(0) }
    var nextId by remember(seed) { mutableIntStateOf(100) }
    fun randomCard(): OhCard {
        nextId++
        val colors = CardColor.entries
        val vals = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "+2", "SKIP")
        return OhCard(nextId, colors.random(), vals.random())
    }

    var topCard by remember(seed) { mutableStateOf(OhCard(1, CardColor.RED, "5")) }
    var myHand by remember(seed) { mutableStateOf(List(6) { randomCard() }) }
    var botCount by remember(seed) { mutableIntStateOf(6) }
    var statusText by remember(seed) { mutableStateOf("Your turn! Match color or symbol.") }
    var winner by remember(seed) { mutableStateOf<String?>(null) }

    fun botTurn() {
        if (winner != null) return
        if (botCount <= 1) {
            winner = "Bot"
            statusText = "Opponent played last card!"
            onFinish(false, 550)
            return
        }
        val plays = (0..10).random() < 7
        if (plays) {
            botCount--
            topCard = OhCard(nextId++, CardColor.entries.random(), listOf("2", "4", "7", "9", "SKIP").random())
            statusText = "Opponent played ${topCard.color.label}-${topCard.value}. Your turn!"
        } else {
            botCount++
            statusText = "Opponent drew a card. Your turn!"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Opponent Status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgCard)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Opponent (Vinasha)", color = TextPrimary, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(VipViolet.copy(alpha = 0.25f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("$botCount cards left", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Center Discard Pile
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(statusText, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(width = 110.dp, height = 152.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(topCard.color.color)
                    .border(3.dp, Color.White, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = topCard.value,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(14.dp))
            if (winner == null) {
                Button(
                    onClick = {
                        myHand = myHand + randomCard()
                        statusText = "You drew a card."
                        botTurn()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Draw Card", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { seed++ },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                ) {
                    Text(if (winner == "You") "You Won! Play Again" else "Play Again", color = BgDeep, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Player Hand
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Your Hand (${myHand.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(myHand, key = { it.id }) { card ->
                    val playable = winner == null && (card.color == topCard.color || card.value == topCard.value || card.value == "+2")
                    Box(
                        modifier = Modifier
                            .size(width = 66.dp, height = 96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(card.color.color.copy(alpha = if (playable) 1f else 0.45f))
                            .border(
                                width = if (playable) 2.5.dp else 1.dp,
                                color = if (playable) GoldBright else Color.White.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = playable) {
                                myHand = myHand.filterNot { it.id == card.id }
                                topCard = card
                                if (card.value == "+2") botCount += 2
                                if (myHand.isEmpty()) {
                                    winner = "You"
                                    statusText = "OH MY CARD! You cleared your hand!"
                                    onFinish(true, 550)
                                } else if (card.value == "SKIP") {
                                    statusText = "Skipped opponent! Play again!"
                                } else {
                                    botTurn()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(card.value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// 3. MIC GRAB
private data class LyricChallenge(val prompt: String, val options: List<String>, val correctIdx: Int)

@Composable
fun MicGrabGame(onFinish: (Boolean, Int) -> Unit) {
    val challenges = remember {
        listOf(
            LyricChallenge("Kala Chashma jachda ae...", listOf("Gore mukhde te!", "Raat ke chaand pe!", "Sitaron ki gali!"), 0),
            LyricChallenge("Apna time...", listOf("Kal aayega", "Aayega!", "Chala gaya"), 1),
            LyricChallenge("Tujh mein rab dikhta hai...", listOf("Yaara main kya karun", "Chand mein kho gaya", "Dil se gaya"), 0),
            LyricChallenge("London thumakda...", listOf("Sab nachde ne", "Oye balle balle", "Thumka lagaa"), 0),
            LyricChallenge("Channa mereya...", listOf("Mereya", "Sajna", "Dholna"), 0)
        )
    }

    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var micGrabbed by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("Hit GRAB MIC when the cursor hits the Gold Zone!") }

    val transition = rememberInfiniteTransition(label = "mic_cursor")
    val cursorPos by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "pos"
    )

    val finished = round >= challenges.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Round ${(round + 1).coerceAtMost(challenges.size)}/${challenges.size}", color = TextSecondary, fontWeight = FontWeight.Bold)
            Text("Hype Score: $score", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }

        if (!finished) {
            val current = challenges[round]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(BannerMicStart.copy(alpha = 0.35f), BgCard)))
                    .border(1.dp, MagentaActive.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = GoldBright, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(10.dp))
                Text(current.prompt, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(feedback, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
            }

            if (!micGrabbed) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Beat Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(BgCardElevated)
                    ) {
                        // Gold sweet spot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.28f)
                                .fillMaxHeight()
                                .align(Alignment.Center)
                                .background(GoldPrimary.copy(alpha = 0.5f))
                        )
                        // Moving needle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(cursorPos.coerceIn(0.03f, 0.97f))
                                .fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(width = 8.dp, height = 26.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val inGold = abs(cursorPos - 0.5f) <= 0.18f
                            if (inGold) {
                                score += 50
                                micGrabbed = true
                                feedback = "Nice grab! +50 pts! Complete the lyric:"
                            } else {
                                micGrabbed = true
                                feedback = "Grabbed! Complete the lyric fast:"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text("GRAB MIC!", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    current.options.forEachIndexed { idx, opt ->
                        Button(
                            onClick = {
                                if (idx == current.correctIdx) {
                                    score += 100
                                    feedback = "Crowd goes wild! +100 pts!"
                                } else {
                                    feedback = "Missed lyric! Next song!"
                                }
                                micGrabbed = false
                                round++
                                if (round >= challenges.size) {
                                    onFinish(score >= 300, 700)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(opt, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Mic Grab Finale!", color = GoldBright, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Final Hype Score: $score", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = {
                        round = 0
                        score = 0
                        micGrabbed = false
                        feedback = "Hit GRAB MIC when the cursor hits the Gold Zone!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                ) {
                    Text("Sing Again", color = BgDeep, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

// 4. JACKAROO (Marble & Card Board Race)
@Composable
fun JackarooGame(onFinish: (Boolean, Int) -> Unit) {
    // 24-tile track. -1 = base, 0..23 = track, 24 = Home Goal
    var seed by remember { mutableIntStateOf(0) }
    var myMarbles by remember(seed) { mutableStateOf(listOf(0, -1)) } // Start 1 marble out for brisk play!
    var botMarbles by remember(seed) { mutableStateOf(listOf(12, -1)) }
    var hand by remember(seed) { mutableStateOf(listOf("K", "7", "4", "J", "A")) }
    var status by remember(seed) { mutableStateOf("Play a card to move your cyan marbles around the ring!") }
    var winner by remember(seed) { mutableStateOf<String?>(null) }

    fun drawCard(): String = listOf("A", "2", "4", "5", "7", "10", "J", "K").random()

    fun botMove() {
        if (winner != null) return
        val activeIdx = botMarbles.indexOfFirst { it in 0..23 }
        if (activeIdx != -1) {
            val step = (2..6).random()
            val next = botMarbles[activeIdx] + step
            val updated = botMarbles.toMutableList()
            updated[activeIdx] = if (next >= 24) 24 else next
            botMarbles = updated
            status = "Bot advanced marble by $step. Your turn!"
        } else {
            val baseIdx = botMarbles.indexOfFirst { it == -1 }
            if (baseIdx != -1) {
                val updated = botMarbles.toMutableList()
                updated[baseIdx] = 12
                botMarbles = updated
                status = "Bot deployed a marble! Your turn!"
            }
        }
        if (botMarbles.all { it == 24 }) {
            winner = "Bot"
            onFinish(false, 750)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(status, color = GoldBright, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)

        // Jackaroo Circular Track Canvas
        Canvas(modifier = Modifier.size(250.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.42f

            drawCircle(color = BgCard, radius = radius + 24f, center = Offset(cx, cy))
            drawCircle(color = GoldPrimary.copy(alpha = 0.4f), radius = radius + 24f, center = Offset(cx, cy), style = Stroke(width = 3f))

            for (i in 0 until 24) {
                val angle = Math.toRadians((i * 15 - 90).toDouble())
                val x = cx + (radius * cos(angle)).toFloat()
                val y = cy + (radius * sin(angle)).toFloat()
                val hasMe = i in myMarbles
                val hasBot = i in botMarbles
                drawCircle(
                    color = when {
                        hasMe -> CyanGlow
                        hasBot -> CrimsonAlert
                        i == 0 -> CyanGlow.copy(alpha = 0.25f)
                        i == 12 -> CrimsonAlert.copy(alpha = 0.25f)
                        else -> BgCardElevated
                    },
                    radius = if (hasMe || hasBot) 15f else 9f,
                    center = Offset(x, y)
                )
            }

            // Center Home indicators
            val myHomeCount = myMarbles.count { it == 24 }
            val botHomeCount = botMarbles.count { it == 24 }
            drawCircle(color = CyanGlow.copy(alpha = if (myHomeCount > 0) 0.9f else 0.2f), radius = 20f, center = Offset(cx - 26f, cy))
            drawCircle(color = CrimsonAlert.copy(alpha = if (botHomeCount > 0) 0.9f else 0.2f), radius = 20f, center = Offset(cx + 26f, cy))
        }

        // Player Controls
        if (winner == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Your Cards (Tap to play)", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hand.forEachIndexed { idx, card ->
                        Box(
                            modifier = Modifier
                                .size(width = 56.dp, height = 78.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.verticalGradient(listOf(BannerJackarooStart, BannerJackarooEnd)))
                                .border(1.5.dp, GoldBright, RoundedCornerShape(12.dp))
                                .clickable {
                                    val updated = myMarbles.toMutableList()
                                    when (card) {
                                        "K", "A" -> {
                                            val bIdx = updated.indexOfFirst { it == -1 }
                                            if (bIdx != -1) {
                                                updated[bIdx] = 0
                                            } else {
                                                val aIdx = updated.indexOfFirst { it in 0..23 }
                                                if (aIdx != -1) updated[aIdx] = (updated[aIdx] + 1).coerceAtMost(24)
                                            }
                                        }
                                        "J" -> {
                                            val aIdx = updated.indexOfFirst { it in 0..23 }
                                            val botIdx = botMarbles.indexOfFirst { it in 0..23 }
                                            if (aIdx != -1 && botIdx != -1) {
                                                val tmp = updated[aIdx]
                                                updated[aIdx] = botMarbles[botIdx]
                                                val newBot = botMarbles.toMutableList()
                                                newBot[botIdx] = tmp
                                                botMarbles = newBot
                                            } else if (aIdx != -1) {
                                                updated[aIdx] = (updated[aIdx] + 4).coerceAtMost(24)
                                            }
                                        }
                                        else -> {
                                            val step = card.toIntOrNull() ?: 4
                                            val aIdx = updated.indexOfFirst { it in 0..23 }
                                            if (aIdx != -1) {
                                                val target = updated[aIdx] + step
                                                updated[aIdx] = if (target >= 24) 24 else target
                                                // Check capture
                                                val hitBot = botMarbles.indexOfFirst { it == updated[aIdx] && it < 24 }
                                                if (hitBot != -1) {
                                                    val nb = botMarbles.toMutableList()
                                                    nb[hitBot] = -1
                                                    botMarbles = nb
                                                }
                                            }
                                        }
                                    }
                                    myMarbles = updated
                                    val newHand = hand.toMutableList()
                                    newHand[idx] = drawCard()
                                    hand = newHand

                                    if (myMarbles.all { it == 24 }) {
                                        winner = "You"
                                        status = "JACKAROO VICTORY! Both marbles home!"
                                        onFinish(true, 750)
                                    } else {
                                        botMove()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(card, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = { seed++ },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
            ) {
                Text(if (winner == "You") "You Won! Play Again" else "Play Again", color = BgDeep, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
