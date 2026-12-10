package com.royal.pokerclub.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.R
import com.royal.pokerclub.domain.model.Announcement
import com.royal.pokerclub.domain.repository.AnnouncementRepository
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.ui.components.RoyalAvatar
import com.royal.pokerclub.ui.components.SectionHeading
import com.royal.pokerclub.ui.components.TournamentEventCard
import com.royal.pokerclub.ui.screens.tournaments.TournamentViewModel
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalGraphite
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalDisplayFont
import com.royal.pokerclub.ui.theme.RoyalTextFont
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.util.Locale

@Composable
fun HomeScreen(viewModel: TournamentViewModel, user: User, avatarLoader: suspend (String) -> ByteArray?, modifier: Modifier = Modifier, onProfileClick: () -> Unit = {}, announcementRepository: AnnouncementRepository? = null) {
    val state = viewModel.state
    var homeNow by remember { mutableStateOf(Instant.now()) }
    var announcements by remember { mutableStateOf(emptyList<Announcement>()) }
    var announcementLoadFailed by remember { mutableStateOf(false) }
    val upcoming = state.tournaments
        .filter { it.status.equals("upcoming", ignoreCase = true) && it.startTime.toInstantOrNull()?.isAfter(homeNow) == true }
        .take(3)

    LaunchedEffect(viewModel) { viewModel.load(forceRefresh = true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            homeNow = Instant.now()
        }
    }
    LaunchedEffect(announcementRepository) {
        if (announcementRepository != null) {
            runCatching { announcementRepository.getPublishedAnnouncements() }
                .onSuccess { announcements = it; announcementLoadFailed = false }
                .onFailure { announcementLoadFailed = true }
        }
    }

    LazyColumn(
        modifier.fillMaxSize().background(RoyalBackdrop),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.royal_crown),
                        contentDescription = "Корона клуба ROYAL",
                        modifier = Modifier.size(width = 92.dp, height = 68.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("ROYAL", color = RoyalGold, fontFamily = RoyalDisplayFont, fontSize = 33.sp, letterSpacing = 2.5.sp, fontWeight = FontWeight.ExtraBold)
                        Text("КЛУБ СПОРТИВНОГО ПОКЕРА", color = RoyalMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                }
                Spacer(Modifier.height(25.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Твоё место за столом", color = RoyalMuted, fontFamily = RoyalTextFont, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(user.nickname, color = RoyalText, fontSize = 35.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    RoyalAvatar(
                        user.avatarPath,
                        Modifier.size(64.dp).clickable(onClick = onProfileClick),
                        avatarLoader
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                SectionHeading("Ближайшие турниры", "ВСЁ РАСПИСАНИЕ")
                when {
                    state.isLoading && state.tournaments.isEmpty() -> Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalGold)
                    }
                    state.error != null && state.tournaments.isEmpty() -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error, color = RoyalMuted, fontSize = 13.sp)
                        TextButton(onClick = { viewModel.load(forceRefresh = true) }) { Text("Повторить", color = RoyalGoldText) }
                    }
                    upcoming.isEmpty() -> Text("Ближайших турниров пока нет", color = RoyalMuted, fontSize = 14.sp)
                    else -> TournamentEventCard(upcoming.first(), featured = true)
                }
                if (state.error != null && state.tournaments.isNotEmpty()) {
                    TextButton(onClick = { viewModel.load(forceRefresh = true) }) {
                        Text("Не удалось обновить список · Повторить", color = RoyalGoldText)
                    }
                }
            }
        }
        upcoming.firstOrNull { tournament ->
            tournament.startTime.toInstantOrNull()?.let { Duration.between(homeNow, it).seconds in 0..10_800 } == true
        }?.let { countdownTournament ->
            item { HomeCountdownCard(countdownTournament) }
        }
        if (upcoming.size > 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    SectionHeading("Дальше по расписанию")
                    upcoming.drop(1).forEach { TournamentEventCard(it, featured = false) }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(RoyalCard, RoundedCornerShape(8.dp)).padding(18.dp)) {
                Text("О клубе", color = RoyalGoldText, fontSize = 12.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("ROYAL — закрытый клуб для тех, кто ценит игру, атмосферу и достойную компанию.", color = RoyalText, fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
        if (announcements.isNotEmpty()) item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading("Объявления клуба")
                announcements.take(2).forEach { announcement ->
                    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(announcement.title, color = RoyalText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(announcement.message, color = RoyalText, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
        if (announcementLoadFailed) item { Text("Объявления временно недоступны.", color = RoyalMuted, fontSize = 12.sp) }
    }
}

@Composable
private fun HomeCountdownCard(tournament: Tournament) {
    var now by remember(tournament.id) { mutableStateOf(Instant.now()) }
    LaunchedEffect(tournament.id) {
        while (true) {
            now = Instant.now()
            delay(1_000)
        }
    }
    val start = tournament.startTime.toInstantOrNull()
    val remaining = start?.let { Duration.between(now, it).seconds.coerceAtLeast(0) } ?: 0
    val hours = remaining / 3600
    val minutes = (remaining % 3600) / 60
    val seconds = remaining % 60
    val countdown = if (start == null) "— : — : —" else "%02d : %02d : %02d".format(hours, minutes, seconds)
    Row(
        Modifier.fillMaxWidth()
            .border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp))
            .background(RoyalGraphite, RoundedCornerShape(10.dp))
            .padding(horizontal = 18.dp, vertical = 17.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("ДО НАЧАЛА", color = Color(0xFFC5B49C), fontSize = 9.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(4.dp))
            Text(countdown, color = RoyalLightGold, fontSize = 23.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.3.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("ВХОД", color = Color(0xFFC5B49C), fontSize = 9.sp, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(4.dp))
            Text(NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(tournament.entryFee) + " ₽", color = RoyalLightGold, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun String.toInstantOrNull(): Instant? =
    runCatching { OffsetDateTime.parse(this).toInstant() }.getOrNull()
