package com.royal.pokerclub.ui.screens.rating

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText

@Composable
fun RatingScreen(modifier: Modifier = Modifier) {
    val players = listOf("northstar" to (2480 to 12), "RiverKing" to (2210 to 9), "ace.high" to (1985 to 8), "QuietStorm" to (1760 to 7), "MoscowMule" to (1540 to 6), "turnmaster" to (1410 to 5))
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ScreenHeader("Рейтинг", "Сезон 2026 · декабрь") }
        item { Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text("ИГРОК", color = RoyalMuted, fontSize = 10.sp, letterSpacing = 1.sp); Text("ОЧКИ     ПОБЕДЫ", color = RoyalMuted, fontSize = 10.sp, letterSpacing = 1.sp) } }
        itemsIndexed(players) { index, player ->
            Row(Modifier.fillMaxWidth().background(if (index == 0) Color(0xFF292720) else RoyalCard, RoundedCornerShape(8.dp)).padding(horizontal = 15.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(31.dp).height(27.dp).background(when (index) { 0 -> RoyalGold; 1 -> Color(0xFFB8AA8D); 2 -> Color(0xFFB17C57); else -> Color.Transparent }, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) { Text("%02d".format(index + 1), color = if (index < 3) Color(0xFF30291F) else RoyalMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.width(11.dp)); Text(player.first, color = RoyalText, fontSize = 15.sp, modifier = Modifier.weight(1f)); Text("${player.second.first}", color = if (index == 0) Color(0xFFF0D99D) else RoyalGold, fontSize = 14.sp, modifier = Modifier.width(58.dp)); Text("${player.second.second}", color = RoyalText, fontSize = 14.sp, modifier = Modifier.width(44.dp))
            }
        }
    }
}
