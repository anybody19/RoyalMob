package com.royal.pokerclub.ui.screens.admin

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.royal.pokerclub.domain.model.PokerClockLevel
import com.royal.pokerclub.domain.model.PokerClockSnapshot
import com.royal.pokerclub.domain.model.PokerClockStateMachine
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.BlindStructure
import com.royal.pokerclub.domain.repository.BlindStructureRepository
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalDarkSurfaceText
import com.royal.pokerclub.ui.theme.RoyalDarkSurfaceMuted
import com.royal.pokerclub.ui.theme.RoyalGraphite
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val CLOCK_PREFS = "royal_poker_clock"
private const val CLOCK_STATE = "state"
private val clockJson = Json { ignoreUnknownKeys = true }

@Composable
fun PokerClockScreen(
    tournamentRepository: TournamentRepository,
    blindRepository: BlindStructureRepository,
    modifier: Modifier = Modifier,
    onManageStructures: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var snapshot by remember { mutableStateOf(readClockState(context)) }
    var tournaments by remember { mutableStateOf(emptyList<Tournament>()) }
    var structures by remember { mutableStateOf(emptyList<BlindStructure>()) }
    var selectedTournament by remember { mutableStateOf<Tournament?>(null) }
    var selectedStructure by remember { mutableStateOf<BlindStructure?>(null) }
    var activeParticipantCount by remember { mutableStateOf<Int?>(null) }
    var totalParticipantCount by remember { mutableStateOf<Int?>(null) }
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var tournamentMenu by remember { mutableStateOf(false) }
    var structureMenu by remember { mutableStateOf(false) }
    var finishDialog by remember { mutableStateOf(false) }
    var resetDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var editingConfiguration by remember { mutableStateOf(false) }

    LaunchedEffect(tournamentRepository, blindRepository) {
        try {
            tournaments = tournamentRepository.getTournaments()
            structures = blindRepository.getStructures()
            selectedTournament = tournaments.firstOrNull { it.id == snapshot.tournamentId }
            selectedStructure = structures.firstOrNull { it.id == snapshot.structureId }
            loadError = false
        } catch (_: Throwable) {
            loadError = true
        } finally {
            loading = false
        }
    }

    LaunchedEffect(snapshot) { writeClockState(context, snapshot) }

    LaunchedEffect(snapshot.tournamentId) {
        if (snapshot.tournamentId.isNotBlank()) {
            runCatching { tournamentRepository.getTournamentParticipantRecords(snapshot.tournamentId) }
                .onSuccess { participants ->
                    activeParticipantCount = participants.count { it.status == "active" }
                    totalParticipantCount = participants.size
                }
                .onFailure {
                    activeParticipantCount = null
                    totalParticipantCount = null
                }
        } else {
            activeParticipantCount = null
            totalParticipantCount = null
        }
    }

    LaunchedEffect(snapshot.running, snapshot.deadlineEpochMillis, snapshot.currentIndex) {
        while (snapshot.running) {
            clockNow = System.currentTimeMillis()
            val deadline = snapshot.deadlineEpochMillis ?: break
            if (clockNow >= deadline) {
                snapshot = PokerClockStateMachine.advanceAt(snapshot, clockNow)
            }
            delay(1_000)
        }
    }

    val remainingMillis = PokerClockStateMachine.remainingMillis(snapshot, clockNow)
    val remainingSeconds = (remainingMillis.coerceAtLeast(0) + 999) / 1_000
    val current = snapshot.levels.getOrNull(snapshot.currentIndex)
    val next = snapshot.levels.getOrNull(snapshot.currentIndex + 1)
    val isConfigured = snapshot.levels.isNotEmpty() && snapshot.tournamentId.isNotBlank()

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        when {
            loading && !isConfigured -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalGold) }
            loadError && !isConfigured -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Не удалось загрузить турниры и структуры блайндов.", color = RoyalMuted)
                TextButton(onClick = {
                    loading = true
                    loadError = false
                    scope.launch {
                        try { tournaments = tournamentRepository.getTournaments(); structures = blindRepository.getStructures(); loadError = false }
                        catch (_: Throwable) { loadError = true }
                        finally { loading = false }
                    }
                }) { Text("Повторить", color = RoyalGold) }
            }
            else -> Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isConfigured) snapshot.tournamentTitle else "Настройка часов", color = RoyalText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    if (!snapshot.running) IconButton(onClick = { editingConfiguration = true }) {
                        Text("+", color = RoyalGold, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    }
                }
                if (!isConfigured || editingConfiguration) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ТУРНИР", color = RoyalMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                        Box {
                            OutlinedButton(onClick = { tournamentMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedTournament?.title ?: "Выберите турнир", maxLines = 1) }
                            DropdownMenu(expanded = tournamentMenu, onDismissRequest = { tournamentMenu = false }) {
                                tournaments.filter { it.status.equals("upcoming", true) || it.status.equals("active", true) }.forEach { tournament ->
                                    DropdownMenuItem(text = { Text(tournament.title) }, onClick = { selectedTournament = tournament; tournamentMenu = false })
                                }
                            }
                        }
                        Text("СТРУКТУРА БЛАЙНДОВ", color = RoyalMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                        Box {
                            OutlinedButton(onClick = { structureMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedStructure?.name ?: "Выберите структуру", maxLines = 1) }
                            DropdownMenu(expanded = structureMenu, onDismissRequest = { structureMenu = false }) {
                                structures.forEach { structure -> DropdownMenuItem(text = { Text(structure.name) }, onClick = { selectedStructure = structure; structureMenu = false }) }
                            }
                        }
                        TextButton(onClick = onManageStructures) { Text("Создать или изменить структуру", color = RoyalGold) }
                        selectedStructure?.let { structure ->
                            Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("Предпросмотр · ${structure.levels.size} уровней", color = RoyalText, fontWeight = FontWeight.SemiBold)
                                structure.levels.take(4).forEachIndexed { index, level ->
                                    Text(if (level.isBreak) "${index + 1}. Перерыв · ${level.durationMinutes} мин" else "${index + 1}. ${level.smallBlind}/${level.bigBlind} · Ante ${level.ante} · ${level.durationMinutes} мин", color = RoyalMuted, fontSize = 13.sp)
                                }
                                if (structure.levels.size > 4) Text("Ещё ${structure.levels.size - 4} уровней", color = RoyalMuted, fontSize = 12.sp)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val tournament = selectedTournament
                            val structure = selectedStructure
                            if (tournament != null && structure != null && structure.levels.isNotEmpty()) {
                                snapshot = PokerClockSnapshot(
                                    tournamentId = tournament.id,
                                    tournamentTitle = tournament.title,
                                    structureId = structure.id,
                                    levels = structure.levels.map { PokerClockLevel(it.durationMinutes, it.smallBlind, it.bigBlind, it.ante, it.isBreak) },
                                    currentIndex = 0,
                                    running = false,
                                    pausedRemainingMillis = structure.levels.first().durationMinutes * 60_000L
                                )
                                editingConfiguration = false
                            }
                        },
                        enabled = selectedTournament != null && selectedStructure?.levels?.isNotEmpty() == true,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color(0xFF171411))
                    ) { Text("Сохранить настройки") }
                }

                if (isConfigured && !editingConfiguration) {
                    if (loadError) Text("Нет связи с сервером. Таймер продолжает работать локально.", color = RoyalMuted, fontSize = 12.sp)
                    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(12.dp)).background(RoyalGraphite, RoundedCornerShape(12.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (current?.isBreak == true) "ПЕРЕРЫВ" else "УРОВЕНЬ ${snapshot.currentIndex + 1}", color = RoyalLightGold, fontSize = 13.sp, letterSpacing = 1.4.sp)
                        Text(formatClock(remainingSeconds), color = RoyalLightGold, fontSize = 50.sp, fontWeight = FontWeight.Bold)
                        if (current != null && !current.isBreak) Text("SB ${current.smallBlind}   BB ${current.bigBlind}   Ante ${current.ante}", color = RoyalDarkSurfaceText, fontSize = 16.sp)
                        next?.let { Text("Далее: ${if (it.isBreak) "перерыв" else "${it.smallBlind}/${it.bigBlind} · Ante ${it.ante}"}", color = RoyalDarkSurfaceMuted, fontSize = 13.sp) }
                        if (totalParticipantCount != null) Text("В игре: ${activeParticipantCount ?: 0} из $totalParticipantCount", color = RoyalDarkSurfaceText, fontSize = 14.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val now = System.currentTimeMillis()
                            val wasRunning = snapshot.running
                            snapshot = PokerClockStateMachine.setRunning(snapshot, !wasRunning, now)
                            if (!wasRunning) {
                                val statusId = snapshot.tournamentId
                                scope.launch { runCatching { tournamentRepository.updateTournamentStatus(statusId, "active") }.onFailure { statusMessage = "Часы запущены локально; статус турнира не обновился на сервере." } }
                            }
                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color(0xFF171411))) {
                            Text(if (snapshot.running) "Пауза" else if (snapshot.deadlineEpochMillis == null) "Продолжить" else "Продолжить")
                        }
                        OutlinedButton(onClick = { snapshot = PokerClockStateMachine.adjust(snapshot, -60_000L, clockNow) }, modifier = Modifier.weight(1f)) { Text("− 1 мин") }
                        OutlinedButton(onClick = { snapshot = PokerClockStateMachine.adjust(snapshot, 60_000L, clockNow) }, modifier = Modifier.weight(1f)) { Text("+ 1 мин") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { snapshot = PokerClockStateMachine.moveLevel(snapshot, -1, clockNow) }, modifier = Modifier.weight(1f), enabled = snapshot.currentIndex > 0) { Text("Предыдущий") }
                        OutlinedButton(onClick = { snapshot = PokerClockStateMachine.moveLevel(snapshot, 1, clockNow) }, modifier = Modifier.weight(1f), enabled = snapshot.currentIndex < snapshot.levels.lastIndex) { Text("Следующий") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { resetDialog = true }, modifier = Modifier.weight(1f)) { Text("Сбросить") }
                        OutlinedButton(onClick = { finishDialog = true }, modifier = Modifier.weight(1f)) { Text("Завершить турнир") }
                    }
                    Text("Состояние сохраняется на этом устройстве.", color = RoyalMuted, fontSize = 12.sp)
                }
                statusMessage?.let { Text(it, color = RoyalMuted, fontSize = 12.sp) }
                Spacer(Modifier.height(2.dp))
            }
        }
    }

    if (finishDialog || resetDialog) {
        val finishing = finishDialog
        AlertDialog(
            onDismissRequest = { finishDialog = false; resetDialog = false },
            containerColor = RoyalCard,
            title = { Text(if (finishing) "Завершить турнир?" else "Сбросить часы?", color = RoyalText) },
            text = { Text(if (finishing) "Турнир будет отмечен завершённым." else "Текущий отсчёт и выбранная структура будут сброшены.", color = RoyalMuted) },
            confirmButton = { TextButton(onClick = {
                val tournamentId = snapshot.tournamentId
                if (finishing) {
                    snapshot = PokerClockSnapshot()
                    scope.launch { runCatching { tournamentRepository.updateTournamentStatus(tournamentId, "completed") }.onFailure { statusMessage = "Часы остановлены локально; статус турнира не обновился на сервере." } }
                } else snapshot = PokerClockSnapshot()
                finishDialog = false
                resetDialog = false
            }) { Text(if (finishing) "Завершить" else "Сбросить", color = RoyalGold) } },
            dismissButton = { TextButton(onClick = { finishDialog = false; resetDialog = false }) { Text("Отмена", color = RoyalMuted) } }
        )
    }
}

private fun readClockState(context: Context): PokerClockSnapshot = runCatching {
    clockJson.decodeFromString<PokerClockSnapshot>(context.getSharedPreferences(CLOCK_PREFS, Context.MODE_PRIVATE).getString(CLOCK_STATE, "{}").orEmpty())
}.getOrDefault(PokerClockSnapshot())

private fun writeClockState(context: Context, state: PokerClockSnapshot) {
    context.getSharedPreferences(CLOCK_PREFS, Context.MODE_PRIVATE).edit { putString(CLOCK_STATE, clockJson.encodeToString(state)) }
}

private fun formatClock(totalSeconds: Long): String = "%02d:%02d:%02d".format(totalSeconds / 3600, totalSeconds / 60 % 60, totalSeconds % 60)

