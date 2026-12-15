package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChaudharyGameCatalog
import com.example.data.GameId
import com.example.ui.components.RoyalCoinIcon
import com.example.ui.components.formatCoinsCompact
import com.example.ui.theme.*

@Composable
fun GameHostScreen(
    gameId: GameId,
    coins: Long,
    onClose: () -> Unit,
    onGameFinished: (GameId, Boolean, Int) -> Unit
) {
    BackHandler { onClose() }
    val game = ChaudharyGameCatalog.first { it.id == gameId }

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
                .background(BgSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Home", tint = TextPrimary)
                }
                Column {
                    Text(game.title, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(game.subtitle, color = TextSecondary, fontSize = 11.sp)
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCard)
                    .border(1.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoyalCoinIcon(size = 18.dp)
                Spacer(Modifier.width(5.dp))
                Text(formatCoinsCompact(coins), color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (gameId) {
                GameId.WHOS_THE_SPY -> WhosTheSpyGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.OH_MY_CARD -> OhMyCardGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.MIC_GRAB -> MicGrabGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.LUDO -> LudoGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.JACKAROO -> JackarooGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.POOL -> PoolGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.CHESS -> ChessGame { won, bonus -> onGameFinished(gameId, won, bonus) }
                GameId.ASTRA -> AstraGame { won, bonus -> onGameFinished(gameId, won, bonus) }
            }
        }
    }
}
