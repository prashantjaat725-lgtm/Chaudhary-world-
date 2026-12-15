package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsIndian
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import kotlin.math.cos
import kotlin.math.sin

val ShopBg = Color(0xFFF6F6FA)
val ShopCardBg = Color(0xFFFFFFFF)
val ShopInk = Color(0xFF1A1625)
val ShopMuted = Color(0xFF6B7280)
val ShopPurple = Color(0xFF7C3AED)
val ShopPurpleLight = Color(0xFFEDE9FE)
val ShopBorder = Color(0xFFE9E7F2)

@Composable
fun GoldPackIllustration(visualTier: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFFFFF7D6), Color(0xFFFDE68A), Color(0xFFF59E0B).copy(alpha = 0.25f))
                )
            )
    ) {
        val w = size.width
        val h = size.height
        fun coin(cx: Float, cy: Float, r: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF59D), Color(0xFFFACC15), Color(0xFFB45309)),
                    center = Offset(cx - r * 0.2f, cy - r * 0.2f)
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFFFFFBEB),
                radius = r * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = r * 0.14f)
            )
        }

        when (visualTier) {
            1 -> {
                coin(w * 0.36f, h * 0.38f, w * 0.22f)
                coin(w * 0.65f, h * 0.45f, w * 0.2f)
                coin(w * 0.48f, h * 0.66f, w * 0.23f)
            }
            2 -> {
                // Red satin pouch behind coins
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B))),
                    topLeft = Offset(w * 0.45f, h * 0.28f),
                    size = Size(w * 0.42f, h * 0.54f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                coin(w * 0.34f, h * 0.44f, w * 0.22f)
                coin(w * 0.60f, h * 0.56f, w * 0.21f)
                coin(w * 0.44f, h * 0.72f, w * 0.19f)
            }
            3 -> {
                // Full crimson & gold treasure pouch overflowing with coins
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFDC2626), Color(0xFF7F1D1D))),
                    topLeft = Offset(w * 0.18f, h * 0.34f),
                    size = Size(w * 0.64f, h * 0.52f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawLine(
                    color = Color(0xFFFBBF24),
                    start = Offset(w * 0.24f, h * 0.42f),
                    end = Offset(w * 0.76f, h * 0.42f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                coin(w * 0.35f, h * 0.31f, w * 0.15f)
                coin(w * 0.52f, h * 0.27f, w * 0.16f)
                coin(w * 0.67f, h * 0.33f, w * 0.14f)
                coin(w * 0.22f, h * 0.78f, w * 0.11f)
                coin(w * 0.79f, h * 0.79f, w * 0.11f)
            }
            else -> {
                // Royal wooden treasure chest overflowing with gold
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF9A3412), Color(0xFF7C2D12))),
                    topLeft = Offset(w * 0.14f, h * 0.44f),
                    size = Size(w * 0.72f, h * 0.42f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFDC2626), Color(0xFF991B1B))),
                    topLeft = Offset(w * 0.16f, h * 0.18f),
                    size = Size(w * 0.68f, h * 0.26f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(w * 0.14f, h * 0.44f),
                    size = Size(w * 0.72f, h * 0.42f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 5f)
                )
                coin(w * 0.34f, h * 0.41f, w * 0.14f)
                coin(w * 0.50f, h * 0.37f, w * 0.16f)
                coin(w * 0.66f, h * 0.41f, w * 0.14f)
                drawCircle(color = Color(0xFFFDE047), radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.62f))
            }
        }
    }
}

@Composable
fun RedPacketIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(width = 64.dp, height = 78.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFDC2626))),
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(1.5f, 1.5f),
                size = Size(w - 3f, h - 3f),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 3f)
            )
            val flap = Path().apply {
                moveTo(0f, h * 0.16f)
                quadraticTo(w * 0.5f, h * 0.44f, w, h * 0.16f)
            }
            drawPath(flap, color = Color(0xFFFCA5A5), style = Stroke(width = 3f))
            // Gold coin seal
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
                radius = w * 0.22f,
                center = Offset(w * 0.5f, h * 0.38f)
            )
            drawLine(
                color = Color(0xFFFBBF24).copy(alpha = 0.7f),
                start = Offset(w * 0.26f, h * 0.74f),
                end = Offset(w * 0.74f, h * 0.74f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFBBF24).copy(alpha = 0.45f),
                start = Offset(w * 0.34f, h * 0.84f),
                end = Offset(w * 0.66f, h * 0.84f),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }
        Text(
            text = "₹",
            color = Color(0xFF92400E),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            modifier = Modifier.offset(y = (-9).dp)
        )
    }
}

@Composable
fun VipCrestBadge(level: Int, start: Color, end: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(46.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Small side wings
            drawLine(start, Offset(w * 0.08f, h * 0.42f), Offset(w * 0.26f, h * 0.52f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(start, Offset(w * 0.92f, h * 0.42f), Offset(w * 0.74f, h * 0.52f), strokeWidth = 6f, cap = StrokeCap.Round)
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.1f)
                lineTo(w * 0.82f, h * 0.26f)
                lineTo(w * 0.74f, h * 0.68f)
                lineTo(w * 0.5f, h * 0.88f)
                lineTo(w * 0.26f, h * 0.68f)
                lineTo(w * 0.18f, h * 0.26f)
                close()
            }
            drawPath(shield, brush = Brush.linearGradient(listOf(start, end)))
            drawPath(shield, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 2.5f))
        }
        Text(
            text = "V$level",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun RingJewelArtwork(
    ring: ShopRingItem,
    size: Dp = 74.dp,
    animateShimmer: Boolean = false
) {
    val shimmer = if (animateShimmer) {
        val inf = rememberInfiniteTransition(label = "ring_shimmer")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
            label = "ring_glow"
        ).value
    } else 0.5f

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.58f
        val ringR = w * 0.31f

        // Subtle aura glow behind ring
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ring.primaryColor.copy(alpha = 0.24f + shimmer * 0.14f), Color.Transparent)
            ),
            radius = w * 0.48f,
            center = Offset(cx, h * 0.48f)
        )

        // Metallic Band
        drawCircle(
            brush = Brush.linearGradient(
                listOf(ring.bandColor, Color.White, ring.bandColor.copy(alpha = 0.8f))
            ),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.085f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.6f),
            radius = ringR * 0.94f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.018f)
        )

        // Centerpiece sculpted crest per design
        val topY = cy - ringR
        when (ring.design) {
            RingDesignType.ROSE_GOLD, RingDesignType.ENCHANTED_ROSE, RingDesignType.RUBY_ROSE -> {
                // Layered Rose petals + crystal dome/leaves
                drawCircle(color = ring.secondaryColor, radius = w * 0.09f, center = Offset(cx - w * 0.14f, topY + h * 0.04f))
                drawCircle(color = ring.secondaryColor, radius = w * 0.09f, center = Offset(cx + w * 0.14f, topY + h * 0.04f))
                drawCircle(color = ring.primaryColor, radius = w * 0.17f, center = Offset(cx, topY - h * 0.03f))
                drawCircle(color = Color.White.copy(alpha = 0.35f), radius = w * 0.1f, center = Offset(cx - w * 0.03f, topY - h * 0.06f))
                if (ring.design == RingDesignType.ENCHANTED_ROSE) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.7f),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.22f, topY - h * 0.24f),
                        size = Size(w * 0.44f, h * 0.44f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
            RingDesignType.CRYSTAL_SOLITAIRE, RingDesignType.DIAMOND_HEART -> {
                // Faceted diamond / heart jewel
                val gem = Path().apply {
                    moveTo(cx, topY - h * 0.22f)
                    lineTo(cx + w * 0.19f, topY - h * 0.05f)
                    lineTo(cx, topY + h * 0.12f)
                    lineTo(cx - w * 0.19f, topY - h * 0.05f)
                    close()
                }
                drawPath(gem, brush = Brush.linearGradient(listOf(Color.White, ring.primaryColor, ring.secondaryColor)))
                drawPath(gem, color = Color.White, style = Stroke(width = 2.5f))
                drawSparkle(Offset(cx + w * 0.2f, topY - h * 0.18f), w * 0.06f)
            }
            RingDesignType.PLATINUM_TWIN -> {
                drawCircle(
                    brush = Brush.linearGradient(listOf(ring.primaryColor, Color.White, ring.secondaryColor)),
                    radius = ringR * 0.88f,
                    center = Offset(cx + w * 0.11f, cy - h * 0.06f),
                    style = Stroke(width = w * 0.075f)
                )
                drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(cx + w * 0.12f, topY - h * 0.06f))
            }
            RingDesignType.BUTTERFLY, RingDesignType.CHERRY_BLOSSOM -> {
                // Butterfly wings or cherry petals
                for (i in 0 until 5) {
                    val ang = Math.toRadians((i * 72 - 90).toDouble())
                    val px = cx + (w * 0.11f * cos(ang)).toFloat()
                    val py = (topY - h * 0.04f) + (w * 0.11f * sin(ang)).toFloat()
                    drawCircle(color = ring.primaryColor, radius = w * 0.085f, center = Offset(px, py))
                }
                drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(cx, topY - h * 0.04f))
            }
            RingDesignType.RAINBOW_PRISM -> {
                val rainbow = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFFA855F7))
                rainbow.forEachIndexed { idx, c ->
                    drawRoundRect(
                        color = c,
                        topLeft = Offset(cx - w * 0.22f + idx * w * 0.09f, topY - h * 0.18f + (idx % 2) * 4f),
                        size = Size(w * 0.07f, h * 0.18f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            RingDesignType.CROWN_TIARA, RingDesignType.WINTER_CROWN, RingDesignType.SAPPHIRE_CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - w * 0.24f, topY + h * 0.05f)
                    lineTo(cx - w * 0.20f, topY - h * 0.14f)
                    lineTo(cx - w * 0.09f, topY - h * 0.04f)
                    lineTo(cx, topY - h * 0.24f)
                    lineTo(cx + w * 0.09f, topY - h * 0.04f)
                    lineTo(cx + w * 0.20f, topY - h * 0.14f)
                    lineTo(cx + w * 0.24f, topY + h * 0.05f)
                    close()
                }
                drawPath(crown, brush = Brush.verticalGradient(listOf(ring.secondaryColor, ring.primaryColor)))
                drawPath(crown, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2f))
                drawCircle(color = ring.primaryColor, radius = w * 0.075f, center = Offset(cx, topY - h * 0.03f))
                drawSparkle(Offset(cx, topY - h * 0.27f), w * 0.055f)
            }
            RingDesignType.ANGEL_WINGS, RingDesignType.SWAN_PAIR -> {
                // Twin arched wings / swans
                val leftWing = Path().apply {
                    moveTo(cx - w * 0.04f, topY)
                    quadraticTo(cx - w * 0.34f, topY - h * 0.28f, cx - w * 0.26f, topY + h * 0.04f)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(cx + w * 0.04f, topY)
                    quadraticTo(cx + w * 0.34f, topY - h * 0.28f, cx + w * 0.26f, topY + h * 0.04f)
                    close()
                }
                drawPath(leftWing, color = Color.White.copy(alpha = 0.92f))
                drawPath(rightWing, color = Color.White.copy(alpha = 0.92f))
                drawCircle(color = ring.primaryColor, radius = w * 0.11f, center = Offset(cx, topY - h * 0.02f))
                drawOval(
                    color = GoldBright,
                    topLeft = Offset(cx - w * 0.12f, topY - h * 0.24f),
                    size = Size(w * 0.24f, h * 0.07f),
                    style = Stroke(width = 3f)
                )
            }
            RingDesignType.GALAXY_ORBIT, RingDesignType.STAR_GALAXY -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, ring.primaryColor, Color(0xFF1E1B4B))),
                    radius = w * 0.17f,
                    center = Offset(cx, topY - h * 0.06f)
                )
                drawOval(
                    color = ring.secondaryColor,
                    topLeft = Offset(cx - w * 0.28f, topY - h * 0.13f),
                    size = Size(w * 0.56f, h * 0.14f),
                    style = Stroke(width = 3.5f)
                )
                drawSparkle(Offset(cx - w * 0.22f, topY - h * 0.2f), w * 0.055f)
                drawSparkle(Offset(cx + w * 0.22f, topY - h * 0.17f), w * 0.05f)
            }
            RingDesignType.GOLDEN_DRAGON, RingDesignType.TWIN_KOI, RingDesignType.FIRE_AND_ICE -> {
                // Split opposing arcs with central radiant orb
                drawArc(
                    color = ring.primaryColor,
                    startAngle = 150f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.26f, topY - h * 0.22f),
                    size = Size(w * 0.36f, h * 0.36f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ring.secondaryColor,
                    startAngle = 240f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.10f, topY - h * 0.22f),
                    size = Size(w * 0.36f, h * 0.36f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(cx, topY - h * 0.03f))
            }
            RingDesignType.MOON_CRESCENT -> {
                drawCircle(color = ring.primaryColor, radius = w * 0.16f, center = Offset(cx, topY - h * 0.08f))
                drawCircle(color = ring.cardBgColor, radius = w * 0.13f, center = Offset(cx + w * 0.07f, topY - h * 0.12f))
                drawSparkle(Offset(cx + w * 0.18f, topY - h * 0.02f), w * 0.06f)
                drawSparkle(Offset(cx - w * 0.20f, topY - h * 0.04f), w * 0.05f)
            }
            else -> {
                // Sakura lantern, Crystal stag, Wolf crest, Ocean heart, Hourglass
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(ring.primaryColor, ring.secondaryColor)),
                    topLeft = Offset(cx - w * 0.15f, topY - h * 0.18f),
                    size = Size(w * 0.3f, h * 0.28f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawCircle(color = Color.White.copy(alpha = 0.5f), radius = w * 0.06f, center = Offset(cx - w * 0.04f, topY - h * 0.08f))
                drawSparkle(Offset(cx + w * 0.2f, topY - h * 0.16f), w * 0.055f)
            }
        }
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float) {
    drawLine(Color.White, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), strokeWidth = 2.5f, cap = StrokeCap.Round)
}

@Composable
fun PaymentCheckoutDialog(
    pendingOrder: PendingPaymentOrder?,
    isProcessing: Boolean,
    completedReceipt: PendingPaymentOrder?,
    onConfirmPay: (PaymentMethod) -> Unit,
    onCancel: () -> Unit,
    onDismissReceipt: () -> Unit
) {
    if (pendingOrder == null && completedReceipt == null) return
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI_QR) }

    Dialog(onDismissRequest = {
        if (completedReceipt != null) onDismissReceipt() else if (!isProcessing) onCancel()
    }) {
        Surface(
            color = ShopCardBg,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("payment_checkout_dialog")
        ) {
            if (completedReceipt != null) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCFCE7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Payment Verified",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Payment Successful!",
                        color = ShopInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Order #${completedReceipt.orderId} • ₹${completedReceipt.amountInr} Paid",
                        color = ShopMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ShopBg)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(completedReceipt.title, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(completedReceipt.summary, color = ShopMuted, fontSize = 12.sp)
                        Text("Status: Credited to your account", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onDismissReceipt,
                        colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("payment_receipt_done_btn")
                    ) {
                        Text("Done & Collect", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else if (pendingOrder != null) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Complete Payment", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                            Text("Ticket #${pendingOrder.orderId}", color = ShopMuted, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ShopPurpleLight)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "₹${pendingOrder.amountInr}",
                                color = ShopPurple,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }
                    }

                    // Order summary box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ShopBg)
                            .padding(12.dp)
                    ) {
                        Text(pendingOrder.title, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(pendingOrder.summary, color = ShopMuted, fontSize = 12.sp)
                    }

                    Text("Choose Payment Method", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    PaymentMethod.entries.forEach { method ->
                        val active = selectedMethod == method
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) ShopPurpleLight.copy(alpha = 0.55f) else ShopBg)
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) ShopPurple else ShopBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = !isProcessing) { selectedMethod = method }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (method) {
                                    PaymentMethod.UPI_QR -> Icons.Rounded.QrCode2
                                    PaymentMethod.UPI_APP -> Icons.Rounded.AccountBalanceWallet
                                    PaymentMethod.CARD -> Icons.Rounded.CreditCard
                                },
                                contentDescription = null,
                                tint = if (active) ShopPurple else ShopMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(method.label, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(method.subtitle, color = ShopMuted, fontSize = 11.sp)
                            }
                            RadioButton(
                                selected = active,
                                onClick = { if (!isProcessing) selectedMethod = method },
                                colors = RadioButtonDefaults.colors(selectedColor = ShopPurple)
                            )
                        }
                    }

                    if (selectedMethod == PaymentMethod.UPI_QR) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFAF5FF))
                                .border(1.dp, ShopPurple.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stylized scannable QR block
                            Canvas(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .padding(6.dp)
                            ) {
                                val cell = size.width / 7f
                                val pattern = listOf(
                                    "1110111",
                                    "1010101",
                                    "1110111",
                                    "0011010",
                                    "1101101",
                                    "1010011",
                                    "1110101"
                                )
                                pattern.forEachIndexed { r, row ->
                                    row.forEachIndexed { c, ch ->
                                        if (ch == '1') {
                                            drawRect(
                                                color = ShopInk,
                                                topLeft = Offset(c * cell, r * cell),
                                                size = Size(cell * 0.88f, cell * 0.88f)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pay Exact ₹${pendingOrder.amountInr}", color = ShopPurple, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Text("UPI ID: chaudharyworld@upi", color = ShopInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Items unlock immediately once payment is verified.", color = ShopMuted, fontSize = 11.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isProcessing,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("payment_cancel_btn")
                        ) {
                            Text("Cancel", color = ShopMuted, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onConfirmPay(selectedMethod) },
                            enabled = !isProcessing,
                            colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.6f)
                                .height(48.dp)
                                .testTag("payment_confirm_btn")
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Verifying...", color = Color.White, fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    text = "Pay ₹${pendingOrder.amountInr} Now",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShopHistoryDialog(
    history: List<PurchaseRecord>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ShopCardBg,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .testTag("shop_history_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order History", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShopMuted)
                    }
                }
                HorizontalDivider(color = ShopBorder)
                Spacer(Modifier.height(10.dp))
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No purchases yet. Complete a Gold, Red Packet, VIP or Ring purchase to see your receipts here.",
                            color = ShopMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history, key = { it.orderId }) { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ShopBg)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.title, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("#${rec.orderId} • ${rec.methodLabel} • ${rec.timestampLabel}", color = ShopMuted, fontSize = 11.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(rec.amountLabel, color = ShopPurple, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Text(rec.status, color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShopMyItemsDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onThrowRedPacket: (String) -> Unit,
    onProposeRing: (String, String) -> Unit,
    onEquipFrame: (String) -> Unit,
    onEquipEntrance: (String) -> Unit
) {
    var proposePartner by remember { mutableStateOf("Vinasha") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ShopCardBg,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .testTag("shop_my_items_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("My Items (Package)", color = ShopInk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Equip styles or use Red Packets & Rings in rooms", color = ShopMuted, fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShopMuted)
                    }
                }
                HorizontalDivider(color = ShopBorder)
                Spacer(Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Red Packets section
                    item {
                        Text("Red Packets", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        val ownedPackets = ChaudharyRedPacketPacks.filter { (state.profile.ownedRedPackets[it.id] ?: 0) > 0 }
                        if (ownedPackets.isEmpty()) {
                            Text("No Red Packets in package yet.", color = ShopMuted, fontSize = 12.sp)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ownedPackets.forEach { pack ->
                                    val count = state.profile.ownedRedPackets[pack.id] ?: 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ShopBg)
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RedPacketIllustration(modifier = Modifier.size(width = 36.dp, height = 44.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${pack.titleCoins} Coins Packet", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Owned: x$count", color = ShopPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = { onThrowRedPacket(pack.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Throw in Room", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Rings section
                    item {
                        Text("Rings", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        val ownedRingObjects = ChaudharyRingsCatalog.filter { it.id in state.profile.ownedRings }
                        if (ownedRingObjects.isEmpty()) {
                            Text("No Rings in package yet. Buy one from the Rings tab!", color = ShopMuted, fontSize = 12.sp)
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Text("Propose to:", color = ShopMuted, fontSize = 11.sp)
                                listOf("Vinasha", "Spidey", "Abhii").forEach { name ->
                                    FilterChip(
                                        selected = proposePartner == name,
                                        onClick = { proposePartner = name },
                                        label = { Text(name, fontSize = 11.sp) }
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ownedRingObjects.forEach { ring ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ShopBg)
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RingJewelArtwork(ring = ring, size = 42.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ring.name, color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(ring.rarity, color = ShopMuted, fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = { onProposeRing(ring.id, proposePartner) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ShopPurple),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("Propose", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Unlocked Frames
                    item {
                        Text("Avatar Frames", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.profile.unlockedFrames.take(4).forEach { frame ->
                                val equipped = state.profile.equippedFrame == frame
                                FilterChip(
                                    selected = equipped,
                                    onClick = { onEquipFrame(frame) },
                                    label = {
                                        Text(
                                            text = if (equipped) "$frame ✓" else frame,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Unlocked Entrances
                    item {
                        Text("Entrance Effects", color = ShopInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.profile.unlockedEntrances.forEach { ent ->
                                val equipped = state.profile.equippedEntrance == ent
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ShopBg)
                                        .clickable { onEquipEntrance(ent) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ent, color = ShopInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(
                                        text = if (equipped) "Equipped ✓" else "Equip",
                                        color = if (equipped) Color(0xFF16A34A) else ShopPurple,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
