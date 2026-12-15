package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveGiftShowcase
import com.example.data.GiftArtKind
import com.example.data.GiftCatalogItem
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaActive
import com.example.ui.theme.VipViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GiftItem3DArtwork(
    gift: GiftCatalogItem,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    val c1 = if (isLocked) Color(0xFF94A3B8) else gift.primaryColor
    val c2 = if (isLocked) Color(0xFF475569) else gift.secondaryColor

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    listOf(c1.copy(alpha = 0.28f), c2.copy(alpha = 0.08f), Color.Transparent)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.42f

            // Ground 3D shadow ellipse
            drawOval(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(cx - r * 0.72f, h * 0.80f),
                size = Size(r * 1.44f, r * 0.28f)
            )

            when (gift.artKind) {
                GiftArtKind.PIXEL_HEART -> {
                    val heart = Path().apply {
                        moveTo(cx, cy + r * 0.85f)
                        cubicTo(cx - r * 1.25f, cy + r * 0.12f, cx - r * 0.85f, cy - r * 0.92f, cx, cy - r * 0.28f)
                        cubicTo(cx + r * 0.85f, cy - r * 0.92f, cx + r * 1.25f, cy + r * 0.12f, cx, cy + r * 0.85f)
                        close()
                    }
                    drawPath(heart, Brush.linearGradient(listOf(c1, c2)))
                    drawCircle(Color.White.copy(alpha = 0.55f), r * 0.16f, Offset(cx - r * 0.35f, cy - r * 0.35f))
                }
                GiftArtKind.ROSE -> {
                    drawLine(Color(0xFF10B981), Offset(cx, cy + r * 0.15f), Offset(cx, cy + r * 0.88f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
                    drawOval(Color(0xFF059669), Offset(cx + r * 0.05f, cy + r * 0.4f), Size(r * 0.5f, r * 0.25f))
                    drawCircle(c2, r * 0.46f, Offset(cx, cy - r * 0.15f))
                    drawCircle(c1, r * 0.34f, Offset(cx - r * 0.08f, cy - r * 0.22f))
                    drawArc(Color.White.copy(alpha = 0.45f), 200f, 110f, false, Offset(cx - r * 0.24f, cy - r * 0.38f), Size(r * 0.48f, r * 0.48f), style = Stroke(3f))
                }
                GiftArtKind.SWORD -> {
                    val blade = Path().apply {
                        moveTo(cx + r * 0.7f, cy - r * 0.78f)
                        lineTo(cx - r * 0.15f, cy + r * 0.32f)
                        lineTo(cx - r * 0.32f, cy + r * 0.15f)
                        close()
                    }
                    drawPath(blade, Brush.linearGradient(listOf(Color.White, c1)))
                    drawLine(GoldBright, Offset(cx - r * 0.46f, cy - r * 0.02f), Offset(cx + r * 0.06f, cy + r * 0.50f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
                    drawLine(c2, Offset(cx - r * 0.25f, cy + r * 0.25f), Offset(cx - r * 0.65f, cy + r * 0.68f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
                }
                GiftArtKind.FAIRY_JAR, GiftArtKind.POTION -> {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(c1.copy(alpha = 0.8f), c2)),
                        topLeft = Offset(cx - r * 0.55f, cy - r * 0.32f),
                        size = Size(r * 1.1f, r * 1.15f),
                        cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
                    )
                    drawRoundRect(GoldBright, Offset(cx - r * 0.28f, cy - r * 0.62f), Size(r * 0.56f, r * 0.28f), CornerRadius(6f, 6f))
                    drawCircle(Color.White.copy(alpha = 0.75f), r * 0.15f, Offset(cx - r * 0.2f, cy + r * 0.05f))
                    drawCircle(Color(0xFFFEF08A), r * 0.11f, Offset(cx + r * 0.22f, cy + r * 0.35f))
                }
                GiftArtKind.CHAI -> {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(c1, c2)),
                        topLeft = Offset(cx - r * 0.52f, cy - r * 0.18f),
                        size = Size(r * 1.04f, r * 0.98f),
                        cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
                    )
                    drawOval(Color(0xFFFDE68A), Offset(cx - r * 0.46f, cy - r * 0.28f), Size(r * 0.92f, r * 0.28f))
                    drawArc(Color.White.copy(alpha = 0.7f), 190f, 120f, false, Offset(cx - r * 0.25f, cy - r * 0.75f), Size(r * 0.25f, r * 0.42f), style = Stroke(3f, cap = StrokeCap.Round))
                    drawArc(Color.White.copy(alpha = 0.6f), 190f, 120f, false, Offset(cx + r * 0.06f, cy - r * 0.82f), Size(r * 0.25f, r * 0.45f), style = Stroke(3f, cap = StrokeCap.Round))
                }
                GiftArtKind.CROWN, GiftArtKind.TROPHY -> {
                    val crown = Path().apply {
                        moveTo(cx - r * 0.82f, cy + r * 0.55f)
                        lineTo(cx - r * 0.82f, cy - r * 0.35f)
                        lineTo(cx - r * 0.35f, cy + r * 0.05f)
                        lineTo(cx, cy - r * 0.68f)
                        lineTo(cx + r * 0.35f, cy + r * 0.05f)
                        lineTo(cx + r * 0.82f, cy - r * 0.35f)
                        lineTo(cx + r * 0.82f, cy + r * 0.55f)
                        close()
                    }
                    drawPath(crown, Brush.verticalGradient(listOf(GoldBright, c1, c2)))
                    drawCircle(Color(0xFFF43F5E), r * 0.13f, Offset(cx, cy + r * 0.18f))
                }
                GiftArtKind.CAR, GiftArtKind.MOTORCYCLE -> {
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(c1, c2)),
                        topLeft = Offset(cx - r * 0.88f, cy - r * 0.05f),
                        size = Size(r * 1.76f, r * 0.55f),
                        cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
                    )
                    drawRoundRect(
                        Color.White.copy(alpha = 0.45f),
                        topLeft = Offset(cx - r * 0.48f, cy - r * 0.42f),
                        size = Size(r * 0.96f, r * 0.42f),
                        cornerRadius = CornerRadius(r * 0.22f, r * 0.22f)
                    )
                    drawCircle(Color(0xFF1E293B), r * 0.26f, Offset(cx - r * 0.48f, cy + r * 0.52f))
                    drawCircle(Color(0xFF1E293B), r * 0.26f, Offset(cx + r * 0.48f, cy + r * 0.52f))
                    drawCircle(GoldBright, r * 0.11f, Offset(cx - r * 0.48f, cy + r * 0.52f))
                    drawCircle(GoldBright, r * 0.11f, Offset(cx + r * 0.48f, cy + r * 0.52f))
                }
                GiftArtKind.MEME_LAUGH, GiftArtKind.MEME_CHAD, GiftArtKind.MEME_THALA -> {
                    drawCircle(Brush.radialGradient(listOf(c1, c2)), r * 0.78f, Offset(cx, cy))
                    if (gift.artKind == GiftArtKind.MEME_CHAD) {
                        // Cool meme sunglasses
                        drawRoundRect(Color(0xFF0F172A), Offset(cx - r * 0.62f, cy - r * 0.24f), Size(r * 0.56f, r * 0.32f), CornerRadius(5f, 5f))
                        drawRoundRect(Color(0xFF0F172A), Offset(cx + r * 0.06f, cy - r * 0.24f), Size(r * 0.56f, r * 0.32f), CornerRadius(5f, 5f))
                        drawArc(Color.White, 20f, 140f, false, Offset(cx - r * 0.32f, cy + r * 0.08f), Size(r * 0.64f, r * 0.34f), style = Stroke(4f, cap = StrokeCap.Round))
                    } else {
                        drawCircle(Color(0xFF1F2937), r * 0.10f, Offset(cx - r * 0.28f, cy - r * 0.16f))
                        drawCircle(Color(0xFF1F2937), r * 0.10f, Offset(cx + r * 0.28f, cy - r * 0.16f))
                        drawArc(Color.White, 0f, 180f, true, Offset(cx - r * 0.42f, cy - r * 0.02f), Size(r * 0.84f, r * 0.56f))
                    }
                }
                GiftArtKind.MEME_POOP -> {
                    drawOval(c1, Offset(cx - r * 0.75f, cy + r * 0.18f), Size(r * 1.5f, r * 0.55f))
                    drawOval(c1, Offset(cx - r * 0.55f, cy - r * 0.18f), Size(r * 1.1f, r * 0.48f))
                    drawOval(c1, Offset(cx - r * 0.28f, cy - r * 0.55f), Size(r * 0.56f, r * 0.42f))
                    drawCircle(Color.White, r * 0.16f, Offset(cx - r * 0.22f, cy + r * 0.06f))
                    drawCircle(Color.White, r * 0.16f, Offset(cx + r * 0.22f, cy + r * 0.06f))
                    drawCircle(Color.Black, r * 0.08f, Offset(cx - r * 0.20f, cy + r * 0.06f))
                    drawCircle(Color.Black, r * 0.08f, Offset(cx + r * 0.20f, cy + r * 0.06f))
                }
                GiftArtKind.VR -> {
                    drawRoundRect(
                        Brush.linearGradient(listOf(c1, c2)),
                        topLeft = Offset(cx - r * 0.85f, cy - r * 0.34f),
                        size = Size(r * 1.7f, r * 0.72f),
                        cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
                    )
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.56f, cy - r * 0.06f), Offset(cx + r * 0.56f, cy - r * 0.06f), strokeWidth = 4f, cap = StrokeCap.Round)
                }
                GiftArtKind.VIP_CARD -> {
                    drawRoundRect(
                        Brush.linearGradient(listOf(GoldBright, c1, c2)),
                        topLeft = Offset(cx - r * 0.86f, cy - r * 0.52f),
                        size = Size(r * 1.72f, r * 1.05f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(cx - r * 0.62f, cy - r * 0.22f), Size(r * 0.42f, r * 0.30f), CornerRadius(5f, 5f))
                }
                else -> {
                    // 3D Jewel / Nebula Starburst Emblem for Space Station, Dragon, Sakura, Lamp, Ship, etc.
                    drawCircle(Brush.radialGradient(listOf(c1, c2)), r * 0.68f, Offset(cx, cy))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = r * 0.88f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(Color.White.copy(alpha = 0.7f), r * 0.18f, Offset(cx - r * 0.24f, cy - r * 0.24f))
                }
            }
        }

        if (isLocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = GoldBright, modifier = Modifier.size(11.dp))
            }
        }
    }
}

@Composable
fun GiftBroadcastTopBanner(
    showcase: ActiveGiftShowcase,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1F1633), Color(0xFF4C1D95), Color(0xFF2D193C))
                )
            )
            .border(1.5.dp, GoldBright, RoundedCornerShape(24.dp))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag("gift_top_broadcast_banner"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GiftItem3DArtwork(gift = showcase.gift, modifier = Modifier.size(34.dp))
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${showcase.senderName} sent ${showcase.gift.name}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "x${showcase.comboCount}",
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
            Text(
                text = "to ${showcase.recipientName} • Charm +${showcase.charmGain} • Lucky +${showcase.luckyCoinBonus} Gold",
                color = Color(0xFFFDE68A),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(GoldBright, GoldPrimary)))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text("3D ★", color = Color(0xFF271300), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
        }
    }
}

@Composable
fun Gift3DCelebrationOverlay(
    showcase: ActiveGiftShowcase,
    onDismiss: () -> Unit
) {
    val scaleAnim = remember(showcase.id) { Animatable(0.25f) }
    val rotYAnim = remember(showcase.id) { Animatable(-32f) }
    val ringExpandAnim = remember(showcase.id) { Animatable(0.3f) }
    val density = LocalDensity.current.density

    val inf = rememberInfiniteTransition(label = "gift_3d_sparkle")
    val orbitAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )

    LaunchedEffect(showcase.id) {
        scaleAnim.animateTo(1.08f, spring(dampingRatio = 0.55f, stiffness = 280f))
        rotYAnim.animateTo(18f, tween(900, easing = FastOutSlowInEasing))
        rotYAnim.animateTo(-12f, tween(700, easing = FastOutSlowInEasing))
        rotYAnim.animateTo(0f, tween(500))
    }
    LaunchedEffect(showcase.id) {
        ringExpandAnim.animateTo(1.45f, tween(1300, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("gift_3d_celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // 3D Torus Shockwave & Orbiting Sparkles behind Center Stage
        Canvas(modifier = Modifier.size(310.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rad = size.minDimension * 0.36f * ringExpandAnim.value
            drawOval(
                brush = Brush.sweepGradient(listOf(GoldBright, MagentaActive, VipViolet, GoldBright)),
                topLeft = Offset(c.x - rad, c.y - rad * 0.45f),
                size = Size(rad * 2f, rad * 0.9f),
                style = Stroke(width = 6f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(showcase.gift.primaryColor.copy(alpha = 0.45f), Color.Transparent)
                ),
                radius = size.minDimension * 0.44f,
                center = c
            )
            for (i in 0 until 12) {
                val theta = (orbitAngle + i * 30f) * PI / 180.0
                val sx = c.x + (cos(theta) * size.minDimension * 0.42f).toFloat()
                val sy = c.y + (sin(theta) * size.minDimension * 0.32f).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) GoldBright else Color(0xFFF472B6),
                    radius = if (i % 3 == 0) 6f else 3.5f,
                    center = Offset(sx, sy)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    rotationY = rotYAnim.value
                    rotationX = 8f
                    cameraDistance = 16f * density
                }
                .shadow(24.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2D1652), Color(0xFF171128))
                    )
                )
                .border(2.dp, Brush.linearGradient(listOf(GoldBright, MagentaActive, Color(0xFF38BDF8))), RoundedCornerShape(30.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldBright.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldBright, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("3D GIFT SHOWCASE", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 1.sp)
                }
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close 3D Animation",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onDismiss)
                )
            }

            Spacer(Modifier.height(14.dp))

            Box(contentAlignment = Alignment.Center) {
                GiftItem3DArtwork(
                    gift = showcase.gift,
                    modifier = Modifier
                        .size(126.dp)
                        .graphicsLayer {
                            rotationY = rotYAnim.value * 0.8f
                            cameraDistance = 14f * density
                        }
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 18.dp, y = (-6).dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF59E0B))))
                        .border(1.5.dp, Color.White, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "x${showcase.comboCount} COMBO",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = showcase.gift.name,
                color = GoldBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${showcase.senderName} → ${showcase.recipientName}",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+${showcase.charmGain}", color = Color(0xFFF472B6), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("Receiver Charm", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                }
                Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+${showcase.luckyCoinBonus}", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("Lucky Gold", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                }
            }
        }
    }
}
