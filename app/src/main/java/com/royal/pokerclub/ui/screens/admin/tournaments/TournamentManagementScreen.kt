package com.royal.pokerclub.ui.screens.admin.tournaments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Switch
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentDraft
import com.royal.pokerclub.domain.model.TournamentRegistrationWindow
import com.royal.pokerclub.domain.model.TournamentParticipant
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.model.BlindStructure
import com.royal.pokerclub.domain.repository.BlindStructureRepository
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardSurface
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TournamentManagementScreen(repository: TournamentRepository, blindStructureRepository: BlindStructureRepository, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var tournaments by remember { mutableStateOf(emptyList<Tournament>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreate by rememberSaveable { mutableStateOf(false) }
    var showTemplates by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Tournament?>(null) }
    var deleting by remember { mutableStateOf<Tournament?>(null) }
    var changingStatus by remember { mutableStateOf<Tournament?>(null) }
    var participantsTournament by remember { mutableStateOf<Tournament?>(null) }
    var participantRecords by remember { mutableStateOf(emptyList<TournamentParticipant>()) }
    var availablePlayers by remember { mutableStateOf(emptyList<User>()) }
    var registeredPlayers by remember { mutableStateOf(emptyList<User>()) }
    var selectedPlayer by remember { mutableStateOf<User?>(null) }
    var playerMenu by remember { mutableStateOf(false) }
    var participantsLoading by remember { mutableStateOf(false) }
    var participantsError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var blindStructures by remember { mutableStateOf(emptyList<BlindStructure>()) }

    fun loadTournaments() {
        scope.launch {
            loading = true
            error = null
            try {
                tournaments = repository.getTournaments()
            } catch (failure: Throwable) {
                error = "Не удалось загрузить турниры. Проверьте подключение и доступ к таблице tournaments."
            } finally {
                loading = false
            }
        }
    }

    fun performParticipantAction(tournament: Tournament, action: suspend () -> Unit) {
        scope.launch {
            participantsLoading = true
            participantsError = null
            val result = runCatching {
                action()
                val refreshed = repository.getTournamentParticipantRecords(tournament.id)
                val players = repository.getPlayers().filter { player -> refreshed.none { it.playerId == player.id } }
                val registered = repository.getRegisteredPlayers(tournament.id).filter { player -> refreshed.none { it.playerId == player.id } }
                Triple(refreshed, players, registered)
            }
            result.onSuccess { (refreshed, players, registered) ->
                participantRecords = refreshed
                availablePlayers = players
                registeredPlayers = registered
                selectedPlayer = availablePlayers.firstOrNull()
            }.onFailure { failure ->
                participantsError = failure.message?.takeIf { it.isNotBlank() } ?: "Не удалось обновить список участников."
            }
            participantsLoading = false
        }
    }

    LaunchedEffect(repository) { loadTournaments() }
    LaunchedEffect(blindStructureRepository) { blindStructures = runCatching { blindStructureRepository.getStructures() }.getOrDefault(emptyList()) }

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showTemplates = !showTemplates }) {
                    Text(if (showTemplates) "К турнирам" else "Шаблоны", color = RoyalGoldText)
                }
                if (!showTemplates) IconButton(onClick = { showCreate = true }) { Text("+", color = RoyalGold, fontSize = 28.sp) }
            }
            if (showTemplates) {
                Box(Modifier.fillMaxSize())
            } else {
                error?.let { Text(it, color = Color(0xFF8B2E21), fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp)) }
                PullToRefreshBox(
                    isRefreshing = loading,
                    onRefresh = { loadTournaments() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        loading && tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalGold) }
                        tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Турниров пока нет", color = RoyalMuted, fontSize = 14.sp)
                        }
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 92.dp)
                        ) {
                            items(tournaments, key = { it.id }) { tournament ->
                                TournamentCard(
                                    tournament = tournament,
                                    onEdit = { editing = tournament },
                                    onStatus = { changingStatus = tournament },
                                    onDelete = { deleting = tournament },
                                    onParticipants = {
                                        participantsTournament = tournament
                                        participantRecords = emptyList()
                                        availablePlayers = emptyList()
                                        registeredPlayers = emptyList()
                                        selectedPlayer = null
                                        participantsError = null
                                        scope.launch {
                                            participantsLoading = true
                                            try {
                                                participantRecords = repository.getTournamentParticipantRecords(tournament.id)
                                                availablePlayers = repository.getPlayers().filter { player -> participantRecords.none { it.playerId == player.id } }
                                                registeredPlayers = repository.getRegisteredPlayers(tournament.id).filter { player -> participantRecords.none { it.playerId == player.id } }
                                                selectedPlayer = availablePlayers.firstOrNull()
                                            } catch (failure: Throwable) {
                                                participantsError = "Не удалось загрузить список участников. Проверьте подключение и права администратора."
                                            } finally {
                                                participantsLoading = false
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        TournamentEditorDialog(
            tournament = null,
            blindStructures = blindStructures,
            busy = busy,
            onDismiss = { if (!busy) showCreate = false },
            onSave = { draft ->
                scope.launch {
                    busy = true
                    error = null
                    try {
                        repository.createTournament(draft)
                        showCreate = false
                        loadTournaments()
                    } catch (failure: Throwable) {
                        error = "Не удалось создать турнир. Проверьте поля и права доступа к таблице tournaments."
                    } finally {
                        busy = false
                    }
                }
            }
        )
    }

    participantsTournament?.let { tournament ->
        AlertDialog(
            onDismissRequest = { if (!participantsLoading) participantsTournament = null },
            containerColor = RoyalCard,
            title = { Text("Участники · ${tournament.title}", color = RoyalText) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (participantsLoading) CircularProgressIndicator(color = RoyalGold)
                    participantsError?.let { Text(it, color = Color(0xFF8B2E21), fontSize = 13.sp) }
                    if (registeredPlayers.isNotEmpty()) {
                        Text("Записаны на турнир", color = RoyalGoldText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        registeredPlayers.forEach { player ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(player.nickname, color = RoyalText, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                TextButton(enabled = !participantsLoading, onClick = {
                                    performParticipantAction(tournament) { repository.confirmTournamentParticipant(tournament.id, player.id) }
                                }) { Text("Подтвердить", color = RoyalGoldText) }
                            }
                        }
                    }
                    if (availablePlayers.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(Modifier.weight(1f)) {
                                TextButton(onClick = { playerMenu = true }) { Text(selectedPlayer?.nickname ?: "Выбрать игрока", color = RoyalGoldText, maxLines = 1) }
                                DropdownMenu(expanded = playerMenu, onDismissRequest = { playerMenu = false }) {
                                    availablePlayers.forEach { player -> DropdownMenuItem(text = { Text(player.nickname) }, onClick = { selectedPlayer = player; playerMenu = false }) }
                                }
                            }
                            TextButton(enabled = !participantsLoading && selectedPlayer != null, onClick = {
                                val player = selectedPlayer ?: return@TextButton
                                performParticipantAction(tournament) { repository.confirmTournamentParticipant(tournament.id, player.id) }
                            }) { Text("Добавить", color = RoyalGoldText) }
                        }
                    }
                    if (participantRecords.isEmpty() && !participantsLoading) Text("Фактические участники ещё не отмечены", color = RoyalMuted, fontSize = 13.sp)
                    participantRecords.forEachIndexed { index, participant ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${index + 1}. ${participant.nickname} · ${if (participant.status == "active") "в игре" else "выбыл"}", color = RoyalText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Re-entry ${participant.reentryCount} · Add-on ${participant.addonCount} · Баунти ${participant.bountyCount}", color = RoyalMuted, fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                if (participant.status == "eliminated") TextButton(onClick = { performParticipantAction(tournament) { repository.recordTournamentReentry(tournament.id, participant.playerId) } }) { Text("Re-entry", color = RoyalGoldText) }
                                if (participant.status == "active" && participant.addonCount == 0) TextButton(onClick = { performParticipantAction(tournament) { repository.recordTournamentAddon(tournament.id, participant.playerId) } }) { Text("Add-on", color = RoyalGoldText) }
                                if (participant.status == "active") TextButton(onClick = { performParticipantAction(tournament) { repository.recordTournamentBounty(tournament.id, participant.playerId) } }) { Text("+ Баунти", color = RoyalGoldText) }
                                TextButton(onClick = { performParticipantAction(tournament) { repository.setTournamentParticipantEliminated(tournament.id, participant.playerId, participant.status == "active") } }) { Text(if (participant.status == "active") "Выбыл" else "Вернуть в игру", color = RoyalGoldText) }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { participantsTournament = null }, enabled = !participantsLoading) { Text("Закрыть", color = RoyalGoldText) } }
        )
    }

    editing?.let { tournament ->
        TournamentEditorDialog(
            tournament = tournament,
            blindStructures = blindStructures,
            busy = busy,
            onDismiss = { if (!busy) editing = null },
            onSave = { draft ->
                scope.launch {
                    busy = true
                    error = null
                    try {
                        repository.updateTournament(tournament.id, draft)
                        editing = null
                        loadTournaments()
                    } catch (failure: Throwable) {
                        error = "Не удалось сохранить изменения. Проверьте поля и права доступа к таблице tournaments."
                    } finally {
                        busy = false
                    }
                }
            }
        )
    }

    deleting?.let { tournament ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = RoyalCard,
            title = { Text("Удалить турнир?", color = RoyalText) },
            text = { Text(tournament.title, color = RoyalMuted) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        error = null
                        try {
                            repository.deleteTournament(tournament.id)
                            deleting = null
                            loadTournaments()
                        } catch (failure: Throwable) {
                            error = "Не удалось удалить турнир. Проверьте связанные записи и права доступа к таблице tournaments."
                        } finally {
                            busy = false
                        }
                    }
                }, enabled = !busy) { Text("Удалить", color = Color(0xFF8B2E21)) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }, enabled = !busy) { Text("Отмена", color = RoyalGoldText) } }
        )
    }

    changingStatus?.let { tournament ->
        StatusEditorDialog(
            currentStatus = tournament.status,
            busy = busy,
            onDismiss = { if (!busy) changingStatus = null },
            onSave = { status ->
                scope.launch {
                    busy = true
                    error = null
                    try {
                        repository.updateTournamentStatus(tournament.id, status)
                        changingStatus = null
                        loadTournaments()
                    } catch (failure: Throwable) {
                        error = "Не удалось изменить статус. Проверьте допустимое значение и права доступа к таблице tournaments."
                    } finally {
                        busy = false
                    }
                }
            }
        )
    }
}

@Composable
private fun TournamentCard(
    tournament: Tournament,
    onEdit: () -> Unit,
    onStatus: () -> Unit,
    onDelete: () -> Unit,
    onParticipants: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp))
            .background(RoyalCardSurface, RoundedCornerShape(10.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tournament.title, color = RoyalText, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                Text(tournament.tournamentType.orEmpty(), color = RoyalGoldText, fontSize = 13.sp)
            }
            Text(tournament.status, color = RoyalGold, fontSize = 12.sp)
        }
        Text(formatDateTime(tournament.startTime), color = RoyalMuted, fontSize = 13.sp)
        Text("Вход: ${formatRubles(tournament.entryFee)} · До ${tournament.maxPlayers} участников", color = RoyalText, fontSize = 13.sp)
        tournament.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = RoyalMuted, fontSize = 12.sp, maxLines = 3) }
        HorizontalDivider(color = RoyalCardBorder)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onParticipants) { Text("Участники", color = RoyalGoldText) }
            TextButton(onClick = onStatus) { Text("Статус", color = RoyalGoldText) }
            TextButton(onClick = onEdit) { Text("Изменить", color = RoyalGoldText) }
            TextButton(onClick = onDelete) { Text("Удалить", color = Color(0xFFFFB4AB)) }
        }
    }
}

@Composable
private fun TournamentEditorDialog(
    tournament: Tournament?,
    blindStructures: List<BlindStructure>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (TournamentDraft) -> Unit
) {
    val context = LocalContext.current
    var title by remember(tournament?.id) { mutableStateOf(tournament?.title.orEmpty()) }
    var description by remember(tournament?.id) { mutableStateOf(tournament?.description.orEmpty()) }
    var type by remember(tournament?.id) { mutableStateOf(tournament?.tournamentType.orEmpty()) }
    var startTime by remember(tournament?.id) { mutableStateOf(tournament?.startTime.orEmpty()) }
    var maxPlayers by remember(tournament?.id) { mutableStateOf(tournament?.maxPlayers?.toString().orEmpty()) }
    var entryFee by remember(tournament?.id) { mutableStateOf(tournament?.entryFee?.toString().orEmpty()) }
    var startingStack by remember(tournament?.id) { mutableStateOf(tournament?.startingStack?.toString().orEmpty()) }
    var lateRegistrationEnd by remember(tournament?.id) { mutableStateOf(tournament?.lateRegistrationEnd.orEmpty()) }
    var reentryAllowed by remember(tournament?.id) { mutableStateOf(tournament?.reentryAllowed ?: false) }
    var reentryFee by remember(tournament?.id) { mutableStateOf(tournament?.reentryFee?.toString().orEmpty()) }
    var reentryStack by remember(tournament?.id) { mutableStateOf(tournament?.reentryStack?.toString().orEmpty()) }
    var maxReentries by remember(tournament?.id) { mutableStateOf(tournament?.maxReentries?.toString().orEmpty()) }
    var addonAllowed by remember(tournament?.id) { mutableStateOf(tournament?.addonAllowed ?: false) }
    var addonFee by remember(tournament?.id) { mutableStateOf(tournament?.addonFee?.toString().orEmpty()) }
    var addonStack by remember(tournament?.id) { mutableStateOf(tournament?.addonStack?.toString().orEmpty()) }
    var blindStructureId by remember(tournament?.id) { mutableStateOf(tournament?.blindStructureId) }
    var blindStructureMenu by remember { mutableStateOf(false) }

    var validationError by remember(tournament?.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalCard,
        title = { Text(if (tournament == null) "Новый турнир" else "Изменить турнир", color = RoyalText) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                FormTextField(title, { title = it }, "Название", required = true)
                FormTextField(type, { type = it }, "Тип турнира", required = true)
                FormTextField(description, { description = it }, "Описание", singleLine = false)
                DateTimePickerField("Начало турнира", startTime, { pickDateTime(context, startTime, { startTime = it }) }, required = true)
                if (blindStructures.isNotEmpty()) {
                    Box {
                        TextButton(onClick = { blindStructureMenu = true }) {
                            Text(blindStructures.firstOrNull { it.id == blindStructureId }?.name ?: "Структура блайндов не выбрана", color = RoyalGoldText)
                        }
                        androidx.compose.material3.DropdownMenu(expanded = blindStructureMenu, onDismissRequest = { blindStructureMenu = false }) {
                            DropdownMenuItem(text = { Text("Без структуры") }, onClick = { blindStructureId = null; blindStructureMenu = false })
                            blindStructures.forEach { structure ->
                                DropdownMenuItem(text = { Text(structure.name) }, onClick = { blindStructureId = structure.id; blindStructureMenu = false })
                            }
                        }
                    }
                }
                FormTextField(maxPlayers, { maxPlayers = it }, "Максимум участников", numeric = true, required = true)
                FormTextField(entryFee, { entryFee = it }, "Вход, ₽", numeric = true, required = true)
                FormTextField(startingStack, { startingStack = it }, "Стартовый стек", numeric = true, required = true)
                DateTimePickerField(
                    "Поздняя регистрация до",
                    lateRegistrationEnd,
                    { pickDateTime(context, lateRegistrationEnd.ifBlank { startTime }, { lateRegistrationEnd = it }) },
                    onClear = { lateRegistrationEnd = "" },
                    displayValue = lateRegistrationEnd.toLateRegistrationDisplay(startTime)
                )
                SwitchRow("Разрешить Re-entry", reentryAllowed) { reentryAllowed = it }
                if (reentryAllowed) {
                    FormTextField(reentryFee, { reentryFee = it }, "Стоимость Re-entry, ₽", numeric = true, required = true)
                    FormTextField(reentryStack, { reentryStack = it }, "Стек Re-entry", numeric = true, required = true)
                    FormTextField(maxReentries, { maxReentries = it }, "Максимум Re-entry", numeric = true, required = true)
                }
                SwitchRow("Разрешить Add-on", addonAllowed) { addonAllowed = it }
                if (addonAllowed) {
                    FormTextField(addonFee, { addonFee = it }, "Стоимость Add-on, ₽", numeric = true, required = true)
                    FormTextField(addonStack, { addonStack = it }, "Стек Add-on", numeric = true, required = true)
                }

        validationError?.let { Text(it, color = Color(0xFF8B2E21), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                val parsedMaxPlayers = maxPlayers.toIntOrNull()
                val parsedEntryFee = entryFee.toLongOrNull()
                val parsedStartingStack = startingStack.toLongOrNull()
                val parsedStart = startTime.toInstantOrNull()
                val parsedLateEnd = lateRegistrationEnd.toInstantOrNull()
                val savedLateEnd = if (parsedLateEnd != null && parsedStart != null && !parsedLateEnd.isBefore(parsedStart)) {
                    TournamentRegistrationWindow.normalizedDeadline(parsedStart, parsedLateEnd)
                } else null
                val parsedReentryFee = if (reentryAllowed) reentryFee.toLongOrNull() else null
                val parsedReentryStack = if (reentryAllowed) reentryStack.toLongOrNull() else null
                val parsedMaxReentries = if (reentryAllowed) maxReentries.toIntOrNull() else null
                val parsedAddonFee = if (addonAllowed) addonFee.toLongOrNull() else null
                val parsedAddonStack = if (addonAllowed) addonStack.toLongOrNull() else null
                validationError = when {
                    title.isBlank() || type.isBlank() || startTime.isBlank() -> "Заполните название, тип и дату начала."
                    parsedMaxPlayers == null || parsedMaxPlayers <= 0 -> "Укажите положительное число участников."
                    parsedEntryFee == null || parsedEntryFee < 0 -> "Вход должен быть целым числом не меньше нуля."
                    parsedStartingStack == null || parsedStartingStack <= 0 -> "Стартовый стек должен быть больше нуля."
                    lateRegistrationEnd.isNotBlank() && (parsedLateEnd == null || parsedStart == null || parsedLateEnd.isBefore(parsedStart)) -> "Время окончания поздней регистрации должно быть не раньше начала турнира."
                    reentryAllowed && (parsedReentryFee == null || parsedReentryFee < 0 || parsedReentryStack == null || parsedReentryStack <= 0 || parsedMaxReentries == null || parsedMaxReentries <= 0) -> "Проверьте стоимость, стек и максимум Re-entry."
                    addonAllowed && (parsedAddonFee == null || parsedAddonFee < 0 || parsedAddonStack == null || parsedAddonStack <= 0) -> "Проверьте стоимость и стек Add-on."
                    else -> null
                }
                if (validationError == null) {
                    onSave(
                        TournamentDraft(
                            title = title.trim(),
                            description = description.trim().ifBlank { null },
                            tournamentType = type.trim(),
                            startTime = startTime,
                            maxPlayers = parsedMaxPlayers!!,
                            entryFee = parsedEntryFee!!,
                            startingStack = parsedStartingStack!!,
                            lateRegistrationEnd = savedLateEnd?.atZone(ZoneId.systemDefault())?.toOffsetDateTime()?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                            reentryAllowed = reentryAllowed,
                            reentryFee = parsedReentryFee,
                            reentryStack = parsedReentryStack,
                            maxReentries = parsedMaxReentries,
                            addonAllowed = addonAllowed,
                            addonFee = parsedAddonFee,
                            addonStack = parsedAddonStack,
                            status = tournament?.status ?: "upcoming",
                            blindStructureId = blindStructureId
                        )
                    )
                }
            }) { Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalGoldText) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
    )
}

@Composable
private fun StatusEditorDialog(
    currentStatus: String,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var status by remember(currentStatus) { mutableStateOf(currentStatus) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalCard,
        title = { Text("Статус турнира", color = RoyalText) },
        text = { FormTextField(status, { status = it }, "Статус", required = true) },
        confirmButton = {
            TextButton(onClick = { if (status.isNotBlank()) onSave(status.trim()) }, enabled = !busy && status.isNotBlank()) {
                Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalGoldText)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
    )
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    numeric: Boolean = false,
    required: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(if (required) "$label *" else label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 2,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RoyalGold,
            unfocusedBorderColor = RoyalCardBorder,
            focusedLabelColor = RoyalGold,
            cursorColor = RoyalGold,
            focusedTextColor = RoyalText,
            unfocusedTextColor = RoyalText
        )
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = RoyalText, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DateTimePickerField(
    label: String,
    value: String,
    onPick: () -> Unit,
    required: Boolean = false,
    onClear: (() -> Unit)? = null,
    displayValue: String? = null
) {
    Column(Modifier.fillMaxWidth()) {
        Text(if (required) "$label *" else label, color = RoyalMuted, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onPick) {
                Text(if (value.isBlank()) "Выбрать дату и время" else displayValue ?: formatDateTime(value), color = RoyalGoldText)
            }
            if (value.isNotBlank() && onClear != null) TextButton(onClick = onClear) { Text("Очистить", color = RoyalMuted) }
        }
        HorizontalDivider(color = RoyalCardBorder)
    }
}

private fun pickDateTime(context: android.content.Context, value: String, onSelected: (String) -> Unit) {
    val initial = parseLocalDateTime(value) ?: LocalDateTime.now().withSecond(0).withNano(0)
    DatePickerDialog(
        context,
        { _, year, month, day ->
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val localDateTime = LocalDateTime.of(year, month + 1, day, hour, minute)
                    onSelected(localDateTime.atZone(ZoneId.systemDefault()).toOffsetDateTime().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                },
                initial.hour,
                initial.minute,
                true
            ).show()
        },
        initial.year,
        initial.monthValue - 1,
        initial.dayOfMonth
    ).show()
}

private fun parseLocalDateTime(value: String): LocalDateTime? {
    if (value.isBlank()) return null
    return runCatching { OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(value) }.getOrNull()
}

private fun formatDateTime(value: String): String {
    val dateTime = parseLocalDateTime(value) ?: return value
    return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm", Locale.forLanguageTag("ru")))
}

private fun String.toLateRegistrationDisplay(startValue: String): String? {
    val end = parseLocalDateTime(this) ?: return null
    val start = parseLocalDateTime(startValue) ?: return end.format(DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm", Locale.forLanguageTag("ru")))
    return if (end.toLocalDate() == start.toLocalDate()) end.format(DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("ru")))
    else end.format(DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm", Locale.forLanguageTag("ru")))
}

private fun String.toInstantOrNull(): Instant? =
    runCatching { OffsetDateTime.parse(this).toInstant() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(this).atZone(ZoneId.systemDefault()).toInstant() }.getOrNull()
private fun formatRubles(amount: Long): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(amount) + " ₽"
