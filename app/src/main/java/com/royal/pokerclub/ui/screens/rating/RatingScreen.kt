package com.royal.pokerclub.ui.screens.rating

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.PlayerPerformance
import com.royal.pokerclub.domain.repository.PlayerStatsRepository
import com.royal.pokerclub.ui.components.RoyalAvatar
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch

@Composable
fun RatingScreen(
    currentUserId: String?,
    repository: PlayerStatsRepository,
    avatarLoader: suspend (String) -> ByteArray?,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true
) {
    var players by remember { mutableStateOf(emptyList<PlayerPerformance>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true
            error = false
            try {
                players = repository.getPlayerPerformances()
            } catch (_: Throwable) {
                error = true
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(repository) { refresh() }

    LazyColumn(modifier.fillMaxSize().background(RoyalBackdrop), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showHeader) item { ScreenHeader("Рейтинг", "По завершённым турнирам") }
        if (loading) {
            item { Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalGold) } }
        } else if (error) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Не удалось загрузить рейтинг.", color = RoyalMuted, fontSize = 14.sp)
                    TextButton(onClick = ::refresh) { Text("Повторить", color = RoyalGold) }
                }
            }
        } else if (players.isEmpty()) {
            item { Text("Завершённых результатов пока нет.", color = RoyalMuted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 24.dp)) }
        } else {
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ИГРОК", color = RoyalMuted, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text("ОЧКИ · ПОБЕДЫ · БАУНТИ · ТУРНИРЫ", color = RoyalMuted, fontSize = 11.sp, letterSpacing = 0.2.sp)
                }
            }
            itemsIndexed(players, key = { _, player -> player.userId }) { _, player ->
                val highlighted = player.userId == currentUserId
                Row(
                    Modifier.fillMaxWidth()
                        .border(1.dp, if (highlighted) RoyalGold else RoyalCardBorder, RoundedCornerShape(10.dp))
                        .background(RoyalCard, RoundedCornerShape(10.dp))
                        .padding(horizontal = 13.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("%02d".format(player.ratingPosition), color = RoyalGoldText, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp))
                    RoyalAvatar(player.avatarPath, Modifier.size(42.dp), avatarLoader)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(player.nickname, color = RoyalText, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("${player.points} баллов · ${player.wins} побед", color = RoyalMuted, fontSize = 13.sp)
                        Text("${player.bountyCount?.toString() ?: "—"} баунти · ${player.tournamentsPlayed} турниров", color = RoyalMuted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
