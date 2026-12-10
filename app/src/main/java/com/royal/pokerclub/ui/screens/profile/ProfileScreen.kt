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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.royal.pokerclub.domain.model.PlayerPerformance
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.repository.PlayerStatsRepository
import com.royal.pokerclub.ui.components.RoyalAvatar
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalBronze
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProfileScreen(
    user: User,
    nextRegisteredTournament: Tournament?,
    avatarLoader: suspend (String) -> ByteArray?,
    statsRepository: PlayerStatsRepository,
    modifier: Modifier = Modifier,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    var performance by remember(user.id) { mutableStateOf<PlayerPerformance?>(null) }
    var statsLoading by remember(user.id) { mutableStateOf(true) }
    var statsError by remember(user.id) { mutableStateOf(false) }

    LaunchedEffect(user.id, statsRepository) {
        statsLoading = true
        statsError = false
        try {
            performance = statsRepository.getPlayerPerformances().firstOrNull { it.userId == user.id }
        } catch (_: Throwable) {
            statsError = true
        } finally {
            statsLoading = false
        }
    }

    val unknownOrLoading = statsLoading || statsError
    val position = if (unknownOrLoading) "—" else performance?.ratingPosition?.takeIf { it > 0 }?.toString() ?: "—"
    val points = if (unknownOrLoading) "—" else (performance?.points ?: 0).toString()
    val bounties = if (unknownOrLoading) "—" else performance?.bountyCount?.toString() ?: "—"
    val wins = if (unknownOrLoading) "—" else (performance?.wins ?: 0).toString()

    Column(modifier.fillMaxSize().background(RoyalBackdrop).verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeader("Профиль", "Участник клуба")
        Row(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoyalAvatar(user.avatarPath, Modifier.size(86.dp), avatarLoader)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(user.nickname, color = RoyalText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Игрок ROYAL", color = RoyalMuted, fontSize = 14.sp)
            }
            IconButton(onClick = onEditProfile, modifier = Modifier.size(40.dp)) {
                Canvas(Modifier.size(21.dp)) {
                    val strokeWidth = 2.2.dp.toPx()
                    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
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
                    drawPath(path, RoyalGold, style = stroke)
                    drawLine(RoyalGold, Offset(size.width * 0.18f, size.height * 0.82f), Offset(size.width * 0.42f, size.height * 0.75f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Место в рейтинге", position, Modifier.weight(1f))
            StatCard("Общие баллы", points, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Баунти", bounties, Modifier.weight(1f))
            StatCard("Победы", wins, Modifier.weight(1f))
        }
        Column(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("БЛИЖАЙШАЯ ЗАПИСЬ", color = RoyalGoldText, fontSize = 12.sp, letterSpacing = 1.sp)
            if (nextRegisteredTournament == null) {
                Text("Пока нет активных записей", color = RoyalMuted, fontSize = 14.sp)
            } else {
                Text(nextRegisteredTournament.title, color = RoyalText, fontSize = 18.sp)
                Text(nextRegisteredTournament.startTime, color = RoyalMuted, fontSize = 13.sp)
            }
        }
        Column(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ИСТОРИЯ ТУРНИРОВ", color = RoyalGoldText, fontSize = 12.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
            when {
                statsLoading -> CircularProgressIndicator(color = RoyalGold, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                statsError -> Text("Не удалось загрузить историю результатов.", color = RoyalMuted, fontSize = 14.sp)
                performance?.history.isNullOrEmpty() -> Text("Завершённых результатов пока нет.", color = RoyalMuted, fontSize = 14.sp)
                else -> performance?.history?.take(5)?.forEach { result ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(result.tournamentTitle, color = RoyalText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(result.startTime.toLocalDisplayDate(), color = RoyalMuted, fontSize = 13.sp)
                        }
                        Text("${result.place?.let { "$it место" } ?: "Место —"} · +${result.points} · Баунти ${result.bountyCount?.toString() ?: "—"}", color = RoyalGoldText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        if (statsError) Text("Не удалось загрузить статистику профиля.", color = Color(0xFF8F3022), fontSize = 12.sp)
        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Выйти из аккаунта", color = RoyalBronze) }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.height(90.dp).border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(horizontal = 13.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = RoyalMuted, fontSize = 12.sp, lineHeight = 15.sp)
        Text(value, color = RoyalGoldText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

private fun String.toLocalDisplayDate(): String = runCatching {
    OffsetDateTime.parse(this).atZoneSameInstant(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru")))
}.getOrDefault(this)
