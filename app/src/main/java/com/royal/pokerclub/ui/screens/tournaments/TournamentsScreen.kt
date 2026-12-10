package com.royal.pokerclub.ui.screens.tournaments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import java.time.Instant
import java.time.OffsetDateTime
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.components.TournamentEventCard
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentRegistrationWindow
import java.text.NumberFormat
import java.util.Locale

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TournamentsScreen(viewModel: TournamentViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state
    var registrationClock by remember { mutableStateOf(Instant.now()) }
    var details by remember { mutableStateOf<Tournament?>(null) }
    LaunchedEffect(viewModel) { viewModel.load(forceRefresh = true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            registrationClock = Instant.now()
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { viewModel.load(forceRefresh = true) },
        modifier = modifier.fillMaxSize()
    ) {
        when {
            state.isLoading && state.tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalGold)
            }
            state.error != null && state.tournaments.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(state.error, color = RoyalMuted, fontSize = 14.sp)
                TextButton(onClick = { viewModel.load(forceRefresh = true) }) {
                    Text("Повторить загрузку", color = RoyalGoldText)
                }
            }
            state.tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Турниров пока нет", color = RoyalMuted, fontSize = 14.sp)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { ScreenHeader("Турниры", "Календарь клуба") }
                state.registrationMessage?.let { message ->
                    item { Text(message, color = RoyalGoldText, fontSize = 13.sp) }
                }
                if (state.error != null) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Не удалось обновить список турниров.", color = RoyalMuted, fontSize = 13.sp)
                            TextButton(onClick = { viewModel.load(forceRefresh = true) }) {
                                Text("Повторить", color = RoyalGoldText)
                            }
                        }
                    }
                }
                items(state.tournaments, key = { it.id }) { tournament ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TournamentEventCard(tournament, featured = false, onClick = { details = tournament })
                        val isRegistered = tournament.id in state.registeredTournamentIds
                        val registrationDeadline = tournament.lateRegistrationEnd?.let { value ->
                            runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()
                        } ?: runCatching { OffsetDateTime.parse(tournament.startTime).toInstant() }.getOrNull()
                        val startInstant = runCatching { OffsetDateTime.parse(tournament.startTime).toInstant() }.getOrNull()
                        val canRegister = startInstant != null && TournamentRegistrationWindow.canRegister(
                            tournament.status,
                            startInstant,
                            registrationDeadline,
                            registrationClock
                        )
                        if (isRegistered || canRegister) {
                            Button(
                                onClick = {
                                    if (isRegistered) viewModel.cancelRegistration(tournament.id)
                                    else viewModel.register(tournament.id)
                                },
                                enabled = state.registrationBusyId == null,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRegistered) Color(0xFF40372B) else RoyalLightGold,
                                    contentColor = if (isRegistered) RoyalLightGold else Color(0xFF17130D)
                                )
                            ) {
                                Text(
                                    when {
                                        state.registrationBusyId == tournament.id -> "Обработка…"
                                        isRegistered -> "Отменить запись"
                                        else -> "Записаться"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    details?.let { tournament ->
        AlertDialog(
            onDismissRequest = { details = null },
            containerColor = RoyalCard,
            title = { Text(tournament.title, color = RoyalText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    tournament.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = RoyalText, fontSize = 14.sp) }
                    Text("Дата и время: ${tournament.startTime.toLocalDisplay()}", color = RoyalText)
                    Text("Вход: ${tournament.entryFee.toRubles()}", color = RoyalText)
                    Text("Стартовый стек: ${tournament.startingStack}", color = RoyalText)
                    Text("Максимум участников: ${tournament.maxPlayers}", color = RoyalText)
                    tournament.lateRegistrationEnd?.let { deadline -> Text("Поздняя регистрация до ${deadline.toClockTime()}", color = RoyalGold) }
                    if (tournament.reentryAllowed) Text("Re-entry: разрешён${tournament.maxReentries?.let { ", до $it" }.orEmpty()}", color = RoyalText)
                    if (tournament.addonAllowed) Text("Add-on: разрешён", color = RoyalText)
                }
            },
            confirmButton = { TextButton(onClick = { details = null }) { Text("Закрыть", color = RoyalGold) } }
        )
    }
}

private fun String.toLocalDisplay(): String = runCatching {
    OffsetDateTime.parse(this).atZoneSameInstant(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm", Locale.forLanguageTag("ru")))
}.getOrDefault(this)

private fun String.toClockTime(): String = runCatching {
    OffsetDateTime.parse(this).atZoneSameInstant(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm · dd.MM.yyyy", Locale.forLanguageTag("ru")))
}.getOrDefault(this)

private fun Long.toRubles(): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(this) + " ₽"
