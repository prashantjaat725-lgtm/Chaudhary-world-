package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

// 5. LUDO (Smooth fast 2-token per side / 4-quadrant royal board)
@Composable
fun LudoGame(onFinish: (Boolean, Int) -> Unit) {
    // 28-step outer loop + 4-step home stretch -> 32 finishes!
    var seed by remember { mutableIntStateOf(0) }
    var myTokens by remember(seed) { mutableStateOf(listOf(0, -1)) } // 1 token starts on board for instant movement
    var botTokens by remember(seed) { mutableStateOf(listOf(14, -1)) }
    var dice by remember(seed) { mutableIntStateOf(6) }
    var isMyTurn by remember(seed) { mutableStateOf(true) }
    var awaitingTokenMove by remember(seed) { mutableStateOf(false) }
    var status by remember(seed) { mutableStateOf("Tap Roll Dice to start Ludo!") }
    var winner by remember(seed) { mutableStateOf<String?>(null) }

    fun finishBotTurn() {
        if (winner != null) return
        val roll = (1..6).random()
        dice = roll
        val updated = botTokens.toMutableList()
        val idxOut = updated.indexOfFirst { it in 0..31 }
        if (roll == 6 && updated.any { it == -1 }) {
            val b = updated.indexOfFirst { it == -1 }
            updated[b] = 14
            status = "Bot rolled 6 and deployed a token! Your turn."
        } else if (idxOut != -1) {
            updated[idxOut] = (updated[idxOut] + roll).coerceAtMost(32)
            status = "Bot rolled $roll! Your turn."
        } else {
            status = "Bot rolled $roll. Your turn!"
        }
        botTokens = updated
        if (botTokens.all { it >= 32 }) {
            winner = "Bot"
            onFinish(false, 499)
        } else {
            isMyTurn = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(status, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center)

        // Classic 4-Quadrant Ludo Visual Board
        Canvas(modifier = Modifier.size(270.dp)) {
            val s = size.minDimension
            val cell = s / 11f
            // Board Base
            drawRoundRect(color = Color(0xFFF3F0FA), size = Size(s, s), cornerRadius = CornerRadius(24f, 24f))
            // 4 Corner Homes
            drawRect(color = Color(0xFFEF4444), topLeft = Offset(0f, 0f), size = Size(cell * 4, cell * 4))
            drawRect(color = Color(0xFF22C55E), topLeft = Offset(cell * 7, 0f), size = Size(cell * 4, cell * 4))
            drawRect(color = Color(0xFF3B82F6), topLeft = Offset(0f, cell * 7), size = Size(cell * 4, cell * 4))
            drawRect(color = Color(0xFFF59E0B), topLeft = Offset(cell * 7, cell * 7), size = Size(cell * 4, cell * 4))
            // Center Home
            drawRect(color = VipViolet, topLeft = Offset(cell * 4, cell * 4), size = Size(cell * 3, cell * 3))

            // Grid lines
            for (i in 1 until 11) {
                drawLine(Color(0xFFCBD5E1), Offset(i * cell, 0f), Offset(i * cell, s), 1.5f)
                drawLine(Color(0xFFCBD5E1), Offset(0f, i * cell), Offset(s, i * cell), 1.5f)
            }

            // Map step 0..32 to board coordinates
            fun stepToOffset(step: Int, isBot: Boolean): Offset {
                if (step < 0) return if (isBot) Offset(cell * 9f, cell * 9f) else Offset(cell * 2f, cell * 2f)
                if (step >= 32) return Offset(s / 2f, s / 2f)
                val ring = listOf(
                    1 to 4, 2 to 4, 3 to 4, 4 to 4, 4 to 3, 4 to 2, 4 to 1, 4 to 0, 5 to 0, 6 to 0,
                    6 to 1, 6 to 2, 6 to 3, 6 to 4, 7 to 4, 8 to 4, 9 to 4, 10 to 4, 10 to 5, 10 to 6,
                    9 to 6, 8 to 6, 7 to 6, 6 to 6, 6 to 7, 6 to 8, 6 to 9, 6 to 10, 5 to 10, 4 to 10,
                    4 to 9, 4 to 8
                )
                val (gx, gy) = ring[step % ring.size]
                return Offset(gx * cell + cell / 2f, gy * cell + cell / 2f)
            }

            myTokens.forEach { st ->
                val pt = stepToOffset(st, false)
                drawCircle(color = Color(0xFFEF4444), radius = cell * 0.42f, center = pt)
                drawCircle(color = Color.White, radius = cell * 0.42f, center = pt, style = Stroke(3f))
            }
            botTokens.forEach { st ->
                val pt = stepToOffset(st, true)
                drawCircle(color = Color(0xFFF59E0B), radius = cell * 0.42f, center = pt)
                drawCircle(color = Color.Black, radius = cell * 0.42f, center = pt, style = Stroke(3f))
            }
        }

        // Dice & Token Actions
        if (winner == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(dice.toString(), color = BgDeep, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }

                if (!awaitingTokenMove) {
                    Button(
                        onClick = {
                            val roll = (1..6).random()
                            dice = roll
                            val canMove = myTokens.any { (it == -1 && roll == 6) || (it in 0..31) }
                            if (!canMove) {
                                status = "Rolled $roll. No moves, passing turn."
                                finishBotTurn()
                            } else {
                                awaitingTokenMove = true
                                status = "Rolled $roll! Tap a token button to move."
                            }
                        },
                        enabled = isMyTurn,
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaActive),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text("ROLL DICE", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                } else {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        myTokens.forEachIndexed { idx, pos ->
                            val movable = (pos == -1 && dice == 6) || (pos in 0..31)
                            Button(
                                onClick = {
                                    val updated = myTokens.toMutableList()
                                    updated[idx] = if (pos == -1) 0 else (pos + dice).coerceAtMost(32)
                                    myTokens = updated
                                    awaitingTokenMove = false
                                    if (myTokens.all { it >= 32 }) {
                                        winner = "You"
                                        status = "LUDO CHAMPION! You cleared the board!"
                                        onFinish(true, 499)
                                    } else {
                                        isMyTurn = false
                                        finishBotTurn()
                                    }
                                },
                                enabled = movable,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(54.dp)
                            ) {
                                Text(
                                    text = if (pos == -1) "T${idx + 1} (Base)" else if (pos >= 32) "Home" else "T${idx + 1} (#$pos)",
                                    color = BgDeep,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Button(
                onClick = { seed++ },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
            ) {
                Text(if (winner == "You") "Ludo Won! Play Again" else "Play Again", color = BgDeep, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// 6. POOL (Interactive 60fps 8-Ball Physics Table)
private data class PoolBall(val id: Int, var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Color, var pocketed: Boolean = false)

@Composable
fun PoolGame(onFinish: (Boolean, Int) -> Unit) {
    var seed by remember { mutableIntStateOf(0) }
    var balls by remember(seed) {
        mutableStateOf(
            listOf(
                PoolBall(0, 0.25f, 0.5f, 0f, 0f, Color.White),
                PoolBall(1, 0.68f, 0.5f, 0f, 0f, GoldBright),
                PoolBall(2, 0.74f, 0.43f, 0f, 0f, CrimsonAlert),
                PoolBall(3, 0.74f, 0.57f, 0f, 0f, Color(0xFF3B82F6)),
                PoolBall(8, 0.80f, 0.5f, 0f, 0f, Color(0xFF111827))
            )
        )
    }
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragCurrent by remember { mutableStateOf<Offset?>(null) }
    var shotsTaken by remember(seed) { mutableIntStateOf(0) }
    var pocketedCount by remember(seed) { mutableIntStateOf(0) }
    var gameWon by remember(seed) { mutableStateOf(false) }

    val anyMoving = balls.any { !it.pocketed && (abs(it.vx) > 0.0005f || abs(it.vy) > 0.0005f) }

    LaunchedEffect(anyMoving, seed) {
        while (balls.any { !it.pocketed && (abs(it.vx) > 0.0004f || abs(it.vy) > 0.0004f) }) {
            delay(16L)
            val next = balls.map { it.copy() }
            val r = 0.038f
            // Move & rail bounce
            for (b in next) {
                if (b.pocketed) continue
                b.x += b.vx
                b.y += b.vy
                b.vx *= 0.978f
                b.vy *= 0.978f
                if (abs(b.vx) < 0.0004f) b.vx = 0f
                if (abs(b.vy) < 0.0004f) b.vy = 0f

                if (b.x < 0.06f) { b.x = 0.06f; b.vx = abs(b.vx) }
                if (b.x > 0.94f) { b.x = 0.94f; b.vx = -abs(b.vx) }
                if (b.y < 0.09f) { b.y = 0.09f; b.vy = abs(b.vy) }
                if (b.y > 0.91f) { b.y = 0.91f; b.vy = -abs(b.vy) }
            }
            // Elastic collisions
            for (i in next.indices) {
                for (j in i + 1 until next.size) {
                    val a = next[i]
                    val b = next[j]
                    if (a.pocketed || b.pocketed) continue
                    val dx = b.x - a.x
                    val dy = b.y - a.y
                    val dist = hypot(dx, dy)
                    if (dist > 0f && dist < r * 2f) {
                        val nx = dx / dist
                        val ny = dy / dist
                        val overlap = (r * 2f - dist) * 0.5f
                        a.x -= nx * overlap
                        a.y -= ny * overlap
                        b.x += nx * overlap
                        b.y += ny * overlap
                        val dvx = a.vx - b.vx
                        val dvy = a.vy - b.vy
                        val dot = dvx * nx + dvy * ny
                        if (dot > 0f) {
                            a.vx -= dot * nx
                            a.vy -= dot * ny
                            b.vx += dot * nx
                            b.vy += dot * ny
                        }
                    }
                }
            }
            // Pockets
            val pockets = listOf(
                0.05f to 0.07f, 0.5f to 0.06f, 0.95f to 0.07f,
                0.05f to 0.93f, 0.5f to 0.94f, 0.95f to 0.93f
            )
            for (b in next) {
                if (b.pocketed) continue
                if (pockets.any { (px, py) -> hypot(b.x - px, b.y - py) < 0.07f }) {
                    if (b.id == 0) {
                        b.x = 0.25f; b.y = 0.5f; b.vx = 0f; b.vy = 0f
                    } else {
                        b.pocketed = true
                    }
                }
            }
            val pCount = next.count { it.id != 0 && it.pocketed }
            pocketedCount = pCount
            balls = next
            if (pCount == 4 && !gameWon) {
                gameWon = true
                onFinish(true, 650)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Drag anywhere to aim & shoot", color = TextSecondary, fontSize = 13.sp)
            Text("Pocketed: $pocketedCount/4 • Shots: $shotsTaken", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF4B2E1E))
                .padding(12.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0E6B4B))
                    .pointerInput(anyMoving, gameWon) {
                        if (anyMoving || gameWon) return@pointerInput
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragStart = offset
                                dragCurrent = offset
                            },
                            onDrag = { change, _ ->
                                dragCurrent = change.position
                            },
                            onDragEnd = {
                                val s = dragStart
                                val e = dragCurrent
                                if (s != null && e != null) {
                                    val dx = (s.x - e.x) / size.width
                                    val dy = (s.y - e.y) / size.height
                                    val speed = hypot(dx, dy)
                                    if (speed > 0.02f) {
                                        val scale = min(0.045f, speed * 0.14f) / speed
                                        balls = balls.map {
                                            if (it.id == 0) it.copy(vx = dx * scale, vy = dy * scale) else it
                                        }
                                        shotsTaken++
                                    }
                                }
                                dragStart = null
                                dragCurrent = null
                            }
                        )
                    }
            ) {
                val w = size.width
                val h = size.height
                // 6 pockets
                val pockets = listOf(
                    Offset(0.04f * w, 0.06f * h), Offset(0.5f * w, 0.04f * h), Offset(0.96f * w, 0.06f * h),
                    Offset(0.04f * w, 0.94f * h), Offset(0.5f * w, 0.96f * h), Offset(0.96f * w, 0.94f * h)
                )
                pockets.forEach { p -> drawCircle(Color.Black, radius = 20f, center = p) }

                // Aim guide line
                val s = dragStart
                val e = dragCurrent
                val cue = balls.firstOrNull { it.id == 0 }
                if (s != null && e != null && cue != null) {
                    val cuePos = Offset(cue.x * w, cue.y * h)
                    val dir = Offset(s.x - e.x, s.y - e.y)
                    drawLine(
                        color = GoldBright,
                        start = cuePos,
                        end = Offset(cuePos.x + dir.x * 1.4f, cuePos.y + dir.y * 1.4f),
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                }

                // Draw balls
                val ballR = w * 0.036f
                balls.filter { !it.pocketed }.forEach { b ->
                    val center = Offset(b.x * w, b.y * h)
                    drawCircle(color = b.color, radius = ballR, center = center)
                    drawCircle(color = Color.White.copy(alpha = 0.4f), radius = ballR * 0.3f, center = Offset(center.x - ballR * 0.25f, center.y - ballR * 0.25f))
                }
            }
        }

        if (gameWon) {
            Button(
                onClick = { seed++ },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Rack Em Again! (Cleared in $shotsTaken shots)", color = BgDeep, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

// 7. CHESS (Interactive 8x8 Royal Chessboard)
@Composable
fun ChessGame(onFinish: (Boolean, Int) -> Unit) {
    // Uppercase = White (You), Lowercase = Black (Bot)
    fun initialBoard(): Array<CharArray> = arrayOf(
        charArrayOf('r', 'n', 'b', 'q', 'k', 'b', 'n', 'r'),
        charArrayOf('p', 'p', 'p', 'p', 'p', 'p', 'p', 'p'),
        charArrayOf('.', '.', '.', '.', '.', '.', '.', '.'),
        charArrayOf('.', '.', '.', '.', '.', '.', '.', '.'),
        charArrayOf('.', '.', '.', '.', '.', '.', '.', '.'),
        charArrayOf('.', '.', '.', '.', '.', '.', '.', '.'),
        charArrayOf('P', 'P', 'P', 'P', 'P', 'P', 'P', 'P'),
        charArrayOf('R', 'N', 'B', 'Q', 'K', 'B', 'N', 'R')
    )

    var seed by remember { mutableIntStateOf(0) }
    var board by remember(seed) { mutableStateOf(initialBoard()) }
    var selected by remember(seed) { mutableStateOf<Pair<Int, Int>?>(null) }
    var isWhiteTurn by remember(seed) { mutableStateOf(true) }
    var status by remember(seed) { mutableStateOf("Your move (White)") }
    var winner by remember(seed) { mutableStateOf<String?>(null) }

    fun pieceSymbol(c: Char): String = when (c) {
        'K' -> "♔"; 'Q' -> "♕"; 'R' -> "♖"; 'B' -> "♗"; 'N' -> "♘"; 'P' -> "♙"
        'k' -> "♚"; 'q' -> "♛"; 'r' -> "♜"; 'b' -> "♝"; 'n' -> "♞"; 'p' -> "♟"
        else -> ""
    }

    fun isWhite(c: Char) = c in 'A'..'Z'
    fun isBlack(c: Char) = c in 'a'..'z'

    fun legalMoves(b: Array<CharArray>, r: Int, c: Int): List<Pair<Int, Int>> {
        val p = b[r][c]
        if (p == '.') return emptyList()
        val white = isWhite(p)
        val moves = mutableListOf<Pair<Int, Int>>()
        fun inBounds(nr: Int, nc: Int) = nr in 0..7 && nc in 0..7
        fun isEnemy(nr: Int, nc: Int) = if (white) isBlack(b[nr][nc]) else isWhite(b[nr][nc])
        fun isEmpty(nr: Int, nc: Int) = b[nr][nc] == '.'

        when (p.lowercaseChar()) {
            'p' -> {
                val dir = if (white) -1 else 1
                if (inBounds(r + dir, c) && isEmpty(r + dir, c)) {
                    moves.add(r + dir to c)
                    val startRow = if (white) 6 else 1
                    if (r == startRow && isEmpty(r + 2 * dir, c)) moves.add(r + 2 * dir to c)
                }
                listOf(-1, 1).forEach { dc ->
                    if (inBounds(r + dir, c + dc) && isEnemy(r + dir, c + dc)) moves.add(r + dir to c + dc)
                }
            }
            'n' -> {
                listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1).forEach { (dr, dc) ->
                    val nr = r + dr; val nc = c + dc
                    if (inBounds(nr, nc) && (isEmpty(nr, nc) || isEnemy(nr, nc))) moves.add(nr to nc)
                }
            }
            'k' -> {
                for (dr in -1..1) for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr; val nc = c + dc
                    if (inBounds(nr, nc) && (isEmpty(nr, nc) || isEnemy(nr, nc))) moves.add(nr to nc)
                }
            }
            'r', 'b', 'q' -> {
                val dirs = mutableListOf<Pair<Int, Int>>()
                if (p.lowercaseChar() in listOf('r', 'q')) dirs.addAll(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
                if (p.lowercaseChar() in listOf('b', 'q')) dirs.addAll(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
                for ((dr, dc) in dirs) {
                    var nr = r + dr; var nc = c + dc
                    while (inBounds(nr, nc)) {
                        if (isEmpty(nr, nc)) moves.add(nr to nc)
                        else {
                            if (isEnemy(nr, nc)) moves.add(nr to nc)
                            break
                        }
                        nr += dr; nc += dc
                    }
                }
            }
        }
        return moves
    }

    val highlights = remember(selected, board) {
        selected?.let { (r, c) -> legalMoves(board, r, c).toSet() } ?: emptySet()
    }

    fun botPlay(current: Array<CharArray>) {
        val allBlackMoves = mutableListOf<Triple<Pair<Int, Int>, Pair<Int, Int>, Boolean>>()
        for (r in 0..7) for (c in 0..7) {
            if (isBlack(current[r][c])) {
                legalMoves(current, r, c).forEach { to ->
                    val captures = isWhite(current[to.first][to.second])
                    allBlackMoves.add(Triple(r to c, to, captures))
                }
            }
        }
        val chosen = allBlackMoves.filter { it.third }.randomOrNull() ?: allBlackMoves.randomOrNull()
        if (chosen == null) {
            winner = "You"
            status = "Checkmate! White wins!"
            onFinish(true, 800)
            return
        }
        val nb = Array(8) { current[it].clone() }
        val captured = nb[chosen.second.first][chosen.second.second]
        nb[chosen.second.first][chosen.second.second] = nb[chosen.first.first][chosen.first.second]
        nb[chosen.first.first][chosen.first.second] = '.'
        board = nb
        if (captured == 'K') {
            winner = "Bot"
            status = "Black captured your King!"
            onFinish(false, 800)
        } else {
            isWhiteTurn = true
            status = "Your move (White)"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(status, color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 15.sp)

        // 8x8 Chessboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(2.dp, GoldPrimary, RoundedCornerShape(14.dp))
        ) {
            for (r in 0..7) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0..7) {
                        val isDark = (r + c) % 2 == 1
                        val isSel = selected == (r to c)
                        val isHighlight = (r to c) in highlights
                        val piece = board[r][c]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    when {
                                        isSel -> GoldPrimary.copy(alpha = 0.7f)
                                        isHighlight -> EmeraldLive.copy(alpha = 0.55f)
                                        isDark -> Color(0xFF3E2D63)
                                        else -> Color(0xFFDCD3EE)
                                    }
                                )
                                .clickable(enabled = winner == null && isWhiteTurn) {
                                    val sel = selected
                                    if (sel != null && (r to c) in highlights) {
                                        val nb = Array(8) { board[it].clone() }
                                        val captured = nb[r][c]
                                        var moved = nb[sel.first][sel.second]
                                        if (moved == 'P' && r == 0) moved = 'Q'
                                        nb[r][c] = moved
                                        nb[sel.first][sel.second] = '.'
                                        board = nb
                                        selected = null
                                        if (captured == 'k') {
                                            winner = "You"
                                            status = "ROYAL VICTORY! Black King captured!"
                                            onFinish(true, 800)
                                        } else {
                                            isWhiteTurn = false
                                            botPlay(nb)
                                        }
                                    } else if (isWhite(piece)) {
                                        selected = r to c
                                    } else {
                                        selected = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != '.') {
                                Text(
                                    text = pieceSymbol(piece),
                                    fontSize = 24.sp,
                                    color = if (isWhite(piece)) Color.White else Color(0xFF1A1025)
                                )
                            } else if (isHighlight) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(GoldBright)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { seed++ },
            colors = ButtonDefaults.buttonColors(containerColor = BgCardElevated),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (winner != null) "Play New Match" else "Restart Board", color = GoldBright, fontWeight = FontWeight.Bold)
        }
    }
}

// 8. ASTRA (Starlight Reflex Arena)
private data class AstraEntity(val id: Int, var x: Float, var y: Float, val isStar: Boolean, val speed: Float)

@Composable
fun AstraGame(onFinish: (Boolean, Int) -> Unit) {
    var seed by remember { mutableIntStateOf(0) }
    var shipX by remember(seed) { mutableFloatStateOf(0.5f) }
    var score by remember(seed) { mutableIntStateOf(0) }
    var lives by remember(seed) { mutableIntStateOf(3) }
    var timeLeft by remember(seed) { mutableIntStateOf(25) }
    var entities by remember(seed) { mutableStateOf<List<AstraEntity>>(emptyList()) }
    var ended by remember(seed) { mutableStateOf(false) }

    LaunchedEffect(seed, ended) {
        var nextId = 1
        var tick = 0
        while (!ended) {
            delay(28L)
            tick++
            if (tick % 35 == 0) {
                timeLeft = max(0, timeLeft - 1)
                if (timeLeft == 0) {
                    ended = true
                    onFinish(score >= 80, 620)
                    break
                }
            }
            val spawned = if (tick % 12 == 0) {
                entities + AstraEntity(
                    id = nextId++,
                    x = 0.08f + Math.random().toFloat() * 0.84f,
                    y = 0f,
                    isStar = Math.random() > 0.35,
                    speed = 0.014f + Math.random().toFloat() * 0.012f
                )
            } else entities

            val kept = mutableListOf<AstraEntity>()
            for (e in spawned) {
                val ny = e.y + e.speed
                if (ny in 0.78f..0.90f && abs(e.x - shipX) < 0.09f) {
                    if (e.isStar) {
                        score += 20
                    } else {
                        lives--
                        if (lives <= 0) {
                            ended = true
                            onFinish(score >= 80, 620)
                        }
                    }
                } else if (ny < 1.02f) {
                    kept.add(e.copy(y = ny))
                }
            }
            entities = kept
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Text("Time: ${timeLeft}s", color = TextPrimary, fontWeight = FontWeight.Bold)
            Text("Shields: ${"♥".repeat(lives.coerceAtLeast(0))}", color = CrimsonAlert, fontWeight = FontWeight.Bold)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1A0B2E), Color(0xFF3B123C))))
                .border(1.5.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(ended) {
                        if (ended) return@pointerInput
                        detectDragGestures { change, _ ->
                            shipX = (change.position.x / size.width).coerceIn(0.08f, 0.92f)
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                entities.forEach { e ->
                    val center = Offset(e.x * w, e.y * h)
                    if (e.isStar) {
                        drawCircle(color = GoldBright, radius = 18f, center = center)
                        drawCircle(color = Color.White.copy(alpha = 0.7f), radius = 8f, center = center)
                    } else {
                        drawCircle(color = CrimsonAlert, radius = 20f, center = center)
                        drawCircle(color = Color(0xFF7F1D1D), radius = 10f, center = center)
                    }
                }

                // Player Astra glider
                val px = shipX * w
                val py = 0.85f * h
                drawCircle(color = CyanGlow.copy(alpha = 0.28f), radius = 38f, center = Offset(px, py))
                drawCircle(color = CyanGlow, radius = 22f, center = Offset(px, py))
            }

            if (ended) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgDeep.copy(alpha = 0.92f))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (score >= 80) "Astra Victory!" else "Arena Complete!", color = GoldBright, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Final Score: $score", color = TextPrimary, fontSize = 16.sp)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { seed++ },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        Text("Play Again", color = BgDeep, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Text("Drag horizontally to catch Gold Stars & dodge Red Meteors!", color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
