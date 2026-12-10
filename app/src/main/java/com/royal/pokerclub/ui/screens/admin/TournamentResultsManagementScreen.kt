package com.royal.pokerclub.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentResultRecord
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.domain.repository.TournamentResultsRepository
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch

@Composable
fun TournamentResultsManagementScreen(
    tournamentRepository: TournamentRepository,
    resultsRepository: TournamentResultsRepository,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var tournaments by remember { mutableStateOf(emptyList<Tournament>()) }
    var selectedTournament by remember { mutableStateOf<Tournament?>(null) }
    var results by remember { mutableStateOf(emptyList<TournamentResultRecord>()) }
    var players by remember { mutableStateOf(emptyList<User>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<TournamentResultRecord?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<TournamentResultRecord?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun load(tournamentId: String? = selectedTournament?.id) {
        scope.launch {
            loading = true
            error = false
            try {
                if (tournaments.isEmpty()) tournaments = tournamentRepository.getTournaments()
                if (players.isEmpty()) players = resultsRepository.getPlayers()
                if (selectedTournament == null && tournaments.isNotEmpty()) selectedTournament = tournaments.first()
                val target = tournamentId ?: selectedTournament?.id
                results = if (target == null) emptyList() else resultsRepository.getResults(target)
            } catch (_: Throwable) {
                error = true
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(tournamentRepository, resultsRepository) { load() }

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Box {
                TextButton(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedTournament?.title ?: "Выберите турнир", color = RoyalGold, maxLines = 1)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    tournaments.forEach { tournament ->
                        DropdownMenuItem(text = { Text(tournament.title) }, onClick = {
                            selectedTournament = tournament
                            menuOpen = false
                            load(tournament.id)
                        })
                    }
                }
            }
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalGold) }
                error -> Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Не удалось загрузить результаты или список игроков.", color = RoyalMuted)
                    TextButton(onClick = { load() }) { Text("Повторить", color = RoyalGold) }
                }
                selectedTournament == null -> Text("Турниров пока нет.", color = RoyalMuted, modifier = Modifier.padding(12.dp))
                results.isEmpty() -> Text("Результаты ещё не внесены.", color = RoyalMuted, modifier = Modifier.padding(12.dp))
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 90.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(results, key = { it.id }) { result ->
                        Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(9.dp)).background(RoyalCard, RoundedCornerShape(9.dp)).padding(14.dp)) {
                            Text("${result.place?.let { "$it место" } ?: "Место не указано"} · ${result.nickname}", color = RoyalText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("${result.points} баллов · Баунти: ${result.bountyCount?.toString() ?: "—"}${result.prizeDescription?.let { " · $it" }.orEmpty()}", color = RoyalMuted, fontSize = 12.sp)
                            Text(if (result.publishedAt == null) "Не опубликовано" else "Опубликовано", color = RoyalMuted, fontSize = 11.sp)
                            Row {
                                TextButton(onClick = { editorTarget = result }) { Text("Изменить", color = RoyalGold) }
                                TextButton(onClick = { deleteTarget = result }) { Text("Удалить", color = RoyalMuted) }
                            }
                        }
                    }
                }
            }
        }
        if (selectedTournament != null) IconButton(onClick = { creating = true }, modifier = Modifier.align(Alignment.TopEnd).padding(end = 14.dp, top = 2.dp)) { Text("+", color = RoyalGold, fontSize = 28.sp) }
    }

    if (creating || editorTarget != null) ResultEditorDialog(
        players = players,
        initial = editorTarget,
        existingResults = results,
        busy = busy,
        onDismiss = { if (!busy) { creating = false; editorTarget = null } },
        onSave = { playerId, place, points, prize, bountyCount, published ->
            scope.launch {
                busy = true
                runCatching { resultsRepository.saveResult(editorTarget?.id, selectedTournament!!.id, playerId, place, points, prize, bountyCount, published) }
                    .onSuccess { creating = false; editorTarget = null; load() }
                    .onFailure { error = true }
                busy = false
            }
        }
    )

    deleteTarget?.let { result ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = RoyalCard,
            title = { Text("Удалить результат?", color = RoyalText) },
            text = { Text(result.nickname, color = RoyalMuted) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    busy = true
                    runCatching { resultsRepository.deleteResult(result.id) }.onSuccess { deleteTarget = null; load() }.onFailure { error = true }
                    busy = false
                }
            }, enabled = !busy) { Text("Удалить", color = Color(0xFF8F3022)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Отмена", color = RoyalMuted) } }
        )
    }
}

@Composable
private fun ResultEditorDialog(
    players: List<User>,
    initial: TournamentResultRecord?,
    existingResults: List<TournamentResultRecord>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Int?, Int, String?, Int?, Boolean) -> Unit
) {
    var player by remember(initial?.id, players) { mutableStateOf(players.firstOrNull { it.id == initial?.playerId } ?: players.firstOrNull()) }
    var place by remember(initial?.id) { mutableStateOf(initial?.place?.toString().orEmpty()) }
    var points by remember(initial?.id) { mutableStateOf(initial?.points?.toString() ?: "0") }
    var prize by remember(initial?.id) { mutableStateOf(initial?.prizeDescription.orEmpty()) }
    var bounty by remember(initial?.id) { mutableStateOf(initial?.bountyCount?.toString().orEmpty()) }
    var published by remember(initial?.id) { mutableStateOf(initial?.publishedAt != null) }
    var expanded by remember { mutableStateOf(false) }
    val eligible = players.filter { it.id == initial?.playerId || existingResults.none { row -> row.playerId == it.id } }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalCard,
        title = { Text(if (initial == null) "Добавить результат" else "Изменить результат", color = RoyalText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(player?.nickname ?: "Выберите игрока", color = RoyalGold, maxLines = 1) }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        eligible.forEach { item -> DropdownMenuItem(text = { Text(item.nickname) }, onClick = { player = item; expanded = false }) }
                    }
                }
                ResultField(place, { place = it }, "Место")
                ResultField(points, { points = it }, "Баллы")
                ResultField(bounty, { bounty = it }, "Количество баунти")
                OutlinedTextField(prize, { prize = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Приз или примечание") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Опубликовать результат", color = RoyalText, fontSize = 13.sp)
                    Switch(published, { published = it })
                }
            }
        },
        confirmButton = {
            val parsedPlace = place.toIntOrNull()
            val parsedPoints = points.toIntOrNull()
            val parsedBounty = bounty.toIntOrNull()
            val canSave = player != null && parsedPoints != null && parsedPoints >= 0 && (place.isBlank() || parsedPlace != null && parsedPlace > 0) && (bounty.isBlank() || parsedBounty != null && parsedBounty >= 0) && eligible.any { it.id == player?.id }
            TextButton(onClick = { onSave(player!!.id, parsedPlace, parsedPoints!!, prize.trim().ifBlank { null }, parsedBounty, published) }, enabled = !busy && canSave) { Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalGold) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
    )
}

@Composable
private fun ResultField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(value, { text -> onChange(text.filter(Char::isDigit)) }, modifier = Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
}
