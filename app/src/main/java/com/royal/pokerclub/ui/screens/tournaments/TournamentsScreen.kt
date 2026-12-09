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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TournamentsScreen(viewModel: TournamentViewModel, modifier: Modifier = Modifier) {
    val state = viewModel.state
    LaunchedEffect(viewModel) { viewModel.load(forceRefresh = true) }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { viewModel.load(forceRefresh = true) },
        modifier = modifier.fillMaxSize()
    ) {
        when {
            state.isLoading && state.tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalLightGold)
            }
            state.error != null && state.tournaments.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(state.error, color = RoyalMuted, fontSize = 14.sp)
                TextButton(onClick = { viewModel.load(forceRefresh = true) }) {
                    Text("Повторить загрузку", color = RoyalLightGold)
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
                    item { Text(message, color = RoyalLightGold, fontSize = 13.sp) }
                }
                if (state.error != null) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Не удалось обновить список турниров.", color = RoyalMuted, fontSize = 13.sp)
                            TextButton(onClick = { viewModel.load(forceRefresh = true) }) {
                                Text("Повторить", color = RoyalLightGold)
                            }
                        }
                    }
                }
                items(state.tournaments, key = { it.id }) { tournament ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TournamentEventCard(tournament, featured = false)
                        val isRegistered = tournament.id in state.registeredTournamentIds
                        val canRegister = tournament.status.equals("upcoming", true) &&
                            runCatching { OffsetDateTime.parse(tournament.startTime).toInstant().isAfter(Instant.now()) }.getOrDefault(false)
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
}
