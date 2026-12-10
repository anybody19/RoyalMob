package com.royal.pokerclub.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.ui.components.RoyalAvatar
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText

@Composable
fun ProfileScreen(
    user: User,
    nextRegisteredTournament: Tournament?,
    avatarLoader: suspend (String) -> ByteArray?,
    modifier: Modifier = Modifier,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(modifier.fillMaxSize().background(RoyalBackdrop).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Профиль", "Участник клуба")
        Row(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoyalAvatar(user.avatarPath, Modifier.size(86.dp), avatarLoader)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(user.nickname, color = RoyalText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Профиль ROYAL", color = RoyalMuted, fontSize = 13.sp)
            }
            IconButton(onClick = onEditProfile, modifier = Modifier.size(40.dp)) {
                Canvas(Modifier.size(21.dp)) {
                    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    val path = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.82f)
                        lineTo(size.width * 0.25f, size.height * 0.58f)
                        lineTo(size.width * 0.71f, size.height * 0.12f)
                        lineTo(size.width * 0.88f, size.height * 0.29f)
                        lineTo(size.width * 0.42f, size.height * 0.75f)
                        close()
                        moveTo(size.width * 0.59f, size.height * 0.24f)
                        lineTo(size.width * 0.76f, size.height * 0.41f)
                    }
                    drawPath(path, RoyalLightGold, style = stroke)
                    drawLine(RoyalLightGold, Offset(size.width * 0.18f, size.height * 0.82f), Offset(size.width * 0.42f, size.height * 0.75f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Место в рейтинге", "—", Modifier.weight(1f))
                StatCard("Общие баллы", "—", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Баунти", "—", Modifier.weight(1f))
                StatCard("Выигранные турниры", "—", Modifier.weight(1f))
            }
        }
        Column(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("БЛИЖАЙШАЯ ЗАПИСЬ", color = RoyalLightGold, fontSize = 10.sp, letterSpacing = 1.6.sp)
            if (nextRegisteredTournament == null) {
                Text("Пока нет активных записей", color = RoyalMuted, fontSize = 14.sp)
            } else {
                Text(nextRegisteredTournament.title, color = RoyalText, fontSize = 18.sp)
                Text(nextRegisteredTournament.startTime, color = RoyalMuted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Выйти из аккаунта", color = RoyalLightGold) }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.height(82.dp).border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(horizontal = 13.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = RoyalMuted, fontSize = 11.sp, lineHeight = 14.sp)
        Text(value, color = RoyalLightGold, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}