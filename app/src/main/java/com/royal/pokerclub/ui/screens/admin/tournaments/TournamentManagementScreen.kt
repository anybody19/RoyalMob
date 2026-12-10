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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Switch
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
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.ui.theme.RoyalBlack
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardSurface
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TournamentManagementScreen(repository: TournamentRepository, modifier: Modifier = Modifier) {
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
    var participantNames by remember { mutableStateOf(emptyList<String>()) }
    var participantsLoading by remember { mutableStateOf(false) }
    var participantsError by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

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

    LaunchedEffect(repository) { loadTournaments() }

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showTemplates = !showTemplates }) {
                    Text(if (showTemplates) "К турнирам" else "Шаблоны", color = RoyalLightGold)
                }
            }
            if (showTemplates) {
                Box(Modifier.fillMaxSize())
            } else {
                error?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp)) }
                PullToRefreshBox(
                    isRefreshing = loading,
                    onRefresh = { loadTournaments() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        loading && tournaments.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalLightGold) }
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
                                        participantNames = emptyList()
                                        participantsError = null
                                        scope.launch {
                                            participantsLoading = true
                                            try {
                                                participantNames = repository.getTournamentParticipants(tournament.id)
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
        if (!showTemplates) {
            FloatingActionButton(
                onClick = { showCreate = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(22.dp),
                shape = CircleShape,
                containerColor = RoyalGold,
                contentColor = RoyalBlack
            ) {
                Text("+", fontSize = 30.sp, lineHeight = 30.sp, fontWeight = FontWeight.Light)
            }
        }
    }

    if (showCreate) {
        TournamentEditorDialog(
            tournament = null,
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
                    when {
                        participantsLoading -> CircularProgressIndicator(color = RoyalLightGold)
                        participantsError != null -> Text(participantsError.orEmpty(), color = Color(0xFFFFB4AB), fontSize = 13.sp)
                        participantNames.isEmpty() -> Text("Записанных участников пока нет", color = RoyalMuted, fontSize = 13.sp)
                        else -> participantNames.forEachIndexed { index, nickname ->
                            Text("${index + 1}. $nickname", color = RoyalText, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { participantsTournament = null }, enabled = !participantsLoading) { Text("Закрыть", color = RoyalLightGold) } }
        )
    }

    editing?.let { tournament ->
        TournamentEditorDialog(
            tournament = tournament,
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
                }, enabled = !busy) { Text("Удалить", color = Color(0xFFFFB4AB)) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }, enabled = !busy) { Text("Отмена", color = RoyalLightGold) } }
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
                Text(tournament.tournamentType.orEmpty(), color = RoyalLightGold, fontSize = 13.sp)
            }
            Text(tournament.status, color = RoyalGold, fontSize = 12.sp)
        }
        Text(formatDateTime(tournament.startTime), color = RoyalMuted, fontSize = 13.sp)
        Text("Вход: ${formatRubles(tournament.entryFee)} · До ${tournament.maxPlayers} участников", color = RoyalText, fontSize = 13.sp)
        tournament.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = RoyalMuted, fontSize = 12.sp, maxLines = 3) }
        HorizontalDivider(color = RoyalCardBorder)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onParticipants) { Text("Участники", color = RoyalLightGold) }
            TextButton(onClick = onStatus) { Text("Статус", color = RoyalLightGold) }
            TextButton(onClick = onEdit) { Text("Изменить", color = RoyalLightGold) }
            TextButton(onClick = onDelete) { Text("Удалить", color = Color(0xFFFFB4AB)) }
        }
    }
}

@Composable
private fun TournamentEditorDialog(
    tournament: Tournament?,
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
    var lateRegistrationMinutes by remember(tournament?.id) { mutableStateOf(tournament?.toLateRegistrationMinutes().orEmpty()) }
    var reentryAllowed by remember(tournament?.id) { mutableStateOf(tournament?.reentryAllowed ?: false) }
    var reentryFee by remember(tournament?.id) { mutableStateOf(tournament?.reentryFee?.toString().orEmpty()) }
    var reentryStack by remember(tournament?.id) { mutableStateOf(tournament?.reentryStack?.toString().orEmpty()) }
    var maxReentries by remember(tournament?.id) { mutableStateOf(tournament?.maxReentries?.toString().orEmpty()) }
    var addonAllowed by remember(tournament?.id) { mutableStateOf(tournament?.addonAllowed ?: false) }
    var addonFee by remember(tournament?.id) { mutableStateOf(tournament?.addonFee?.toString().orEmpty()) }
    var addonStack by remember(tournament?.id) { mutableStateOf(tournament?.addonStack?.toString().orEmpty()) }
    var status by remember(tournament?.id) { mutableStateOf(tournament?.status.orEmpty()) }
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
                FormTextField(maxPlayers, { maxPlayers = it }, "Максимум участников", numeric = true, required = true)
                FormTextField(entryFee, { entryFee = it }, "Вход, ₽", numeric = true, required = true)
                FormTextField(startingStack, { startingStack = it }, "Стартовый стек", numeric = true, required = true)
                FormTextField(lateRegistrationMinutes, { lateRegistrationMinutes = it }, "Поздняя регистрация, минут", numeric = true)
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
                FormTextField(status, { status = it }, "Статус", required = true)
                validationError?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                val parsedMaxPlayers = maxPlayers.toIntOrNull()
                val parsedEntryFee = entryFee.toLongOrNull()
                val parsedStartingStack = startingStack.toLongOrNull()
                val parsedLateRegistrationMinutes = lateRegistrationMinutes.toLongOrNull()
                val lateRegistrationEnd = parsedLateRegistrationMinutes?.let { minutes ->
                    startTime.toInstantOrNull()?.plus(Duration.ofMinutes(minutes))?.atZone(ZoneId.systemDefault())?.toOffsetDateTime()?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                }
                val parsedReentryFee = if (reentryAllowed) reentryFee.toLongOrNull() else null
                val parsedReentryStack = if (reentryAllowed) reentryStack.toLongOrNull() else null
                val parsedMaxReentries = if (reentryAllowed) maxReentries.toIntOrNull() else null
                val parsedAddonFee = if (addonAllowed) addonFee.toLongOrNull() else null
                val parsedAddonStack = if (addonAllowed) addonStack.toLongOrNull() else null
                validationError = when {
                    title.isBlank() || type.isBlank() || status.isBlank() || startTime.isBlank() -> "Заполните название, тип, дату начала и статус."
                    parsedMaxPlayers == null || parsedMaxPlayers <= 0 -> "Укажите положительное число участников."
                    parsedEntryFee == null || parsedEntryFee < 0 -> "Вход должен быть целым числом не меньше нуля."
                    parsedStartingStack == null || parsedStartingStack <= 0 -> "Стартовый стек должен быть больше нуля."
                    lateRegistrationMinutes.isNotBlank() && (parsedLateRegistrationMinutes == null || parsedLateRegistrationMinutes < 0 || lateRegistrationEnd == null) -> "Укажите корректную продолжительность поздней регистрации в минутах."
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
                            lateRegistrationEnd = lateRegistrationEnd,
                            reentryAllowed = reentryAllowed,
                            reentryFee = parsedReentryFee,
                            reentryStack = parsedReentryStack,
                            maxReentries = parsedMaxReentries,
                            addonAllowed = addonAllowed,
                            addonFee = parsedAddonFee,
                            addonStack = parsedAddonStack,
                            status = status.trim()
                        )
                    )
                }
            }) { Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalLightGold) }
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
                Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalLightGold)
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
            focusedLabelColor = RoyalLightGold,
            cursorColor = RoyalLightGold,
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
    onClear: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth()) {
        Text(if (required) "$label *" else label, color = RoyalMuted, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onPick) {
                Text(if (value.isBlank()) "Выбрать дату и время" else formatDateTime(value), color = RoyalLightGold)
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

private fun Tournament.toLateRegistrationMinutes(): String {
    val start = startTime.toInstantOrNull() ?: return ""
    val end = lateRegistrationEnd?.toInstantOrNull() ?: return ""
    return Duration.between(start, end).toMinutes().takeIf { it >= 0 }?.toString().orEmpty()
}

private fun String.toInstantOrNull(): Instant? =
    runCatching { OffsetDateTime.parse(this).toInstant() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(this).atZone(ZoneId.systemDefault()).toInstant() }.getOrNull()
private fun formatRubles(amount: Long): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(amount) + " ₽"
