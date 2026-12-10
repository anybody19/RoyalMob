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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.BlindLevelDraft
import com.royal.pokerclub.domain.model.BlindStructure
import com.royal.pokerclub.domain.repository.BlindStructureRepository
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch

@Composable
fun BlindStructuresScreen(repository: BlindStructureRepository, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var structures by remember { mutableStateOf(emptyList<BlindStructure>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<BlindStructure?>(null) }
    var creating by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<BlindStructure?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = false
            try { structures = repository.getStructures() } catch (_: Throwable) { error = true } finally { loading = false }
        }
    }

    LaunchedEffect(repository) { load() }

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = RoyalGold) }
            error -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Не удалось загрузить структуры блайндов.", color = RoyalMuted)
                TextButton(onClick = ::load) { Text("Повторить", color = RoyalGold) }
            }
            structures.isEmpty() -> Column(Modifier.fillMaxSize().padding(22.dp)) {
                Text("Структур пока нет.", color = RoyalMuted)
            }
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(structures, key = { it.id }) { structure ->
                    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(structure.name, color = RoyalText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("${structure.levels.size} уровней · ${structure.levelDuration} мин по умолчанию", color = RoyalMuted, fontSize = 12.sp)
                        structure.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = RoyalText, fontSize = 13.sp) }
                        structure.levels.forEach { level ->
                            Text(if (level.isBreak) "${level.levelNumber}. Перерыв · ${level.durationMinutes} мин" else "${level.levelNumber}. ${level.smallBlind}/${level.bigBlind} · анте ${level.ante} · ${level.durationMinutes} мин", color = RoyalText, fontSize = 12.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editorTarget = structure }) { Text("Изменить", color = RoyalGold) }
                            TextButton(onClick = {
                                scope.launch {
                                    val copyName = "${structure.name} — копия"
                                    runCatching { repository.duplicateStructure(structure.id, copyName) }.onSuccess { load() }.onFailure { error = true }
                                }
                            }) { Text("Копировать", color = RoyalGold) }
                            TextButton(onClick = { deleteTarget = structure }) { Text("Удалить", color = RoyalMuted) }
                        }
                    }
                }
            }
        }
        IconButton(onClick = { creating = true }, modifier = Modifier.align(Alignment.TopEnd).padding(end = 14.dp, top = 2.dp)) { Text("+", color = RoyalGold, fontSize = 28.sp) }
    }

    if (creating || editorTarget != null) BlindStructureEditor(
        initial = editorTarget,
        busy = busy,
        onDismiss = { if (!busy) { creating = false; editorTarget = null } },
        onSave = { name, description, duration, levels ->
            scope.launch {
                busy = true
                runCatching { repository.saveStructure(editorTarget?.id, name, description, duration, levels) }
                    .onSuccess { creating = false; editorTarget = null; load() }
                    .onFailure { error = true }
                busy = false
            }
        }
    )

    deleteTarget?.let { structure ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = RoyalCard,
            title = { Text("Удалить структуру?", color = RoyalText) },
            text = { Text("Связанные уровни также будут удалены.", color = RoyalMuted) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    runCatching { repository.deleteStructure(structure.id) }.onSuccess { deleteTarget = null; load() }.onFailure { error = true }
                }
            }) { Text("Удалить", color = Color(0xFF8F3022)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Отмена", color = RoyalMuted) } }
        )
    }
}

@Composable
private fun BlindStructureEditor(
    initial: BlindStructure?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, List<BlindLevelDraft>) -> Unit
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember(initial?.id) { mutableStateOf(initial?.description.orEmpty()) }
    var levelDuration by remember(initial?.id) { mutableStateOf((initial?.levelDuration ?: 20).toString()) }
    val levels = remember(initial?.id) {
        mutableStateListOf<BlindLevelDraft>().apply {
            initial?.levels?.forEach { add(BlindLevelDraft(it.levelNumber, it.durationMinutes, it.smallBlind, it.bigBlind, it.ante, it.isBreak)) }
            if (isEmpty()) add(BlindLevelDraft(1, 20, 50, 100, 0, false))
        }
    }
    val valid = name.isNotBlank() && levelDuration.toIntOrNull()?.let { it > 0 } == true && levels.isNotEmpty() && levels.all { it.durationMinutes > 0 && it.smallBlind >= 0 && it.bigBlind > 0 && it.ante >= 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalCard,
        title = { Text(if (initial == null) "Новая структура" else "Редактировать структуру", color = RoyalText) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RoyalField(name, { name = it }, "Название")
                RoyalField(description, { description = it }, "Описание", numeric = false)
                RoyalField(levelDuration, { levelDuration = it }, "Длительность по умолчанию, мин")
                levels.forEachIndexed { index, level ->
                    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (level.isBreak) "Уровень ${index + 1} · перерыв" else "Уровень ${index + 1}", color = RoyalGold, fontWeight = FontWeight.SemiBold)
                            Row {
                                TextButton(onClick = { if (index > 0) { val prior = levels[index - 1]; levels[index - 1] = level.copy(levelNumber = index); levels[index] = prior.copy(levelNumber = index + 1) } }, enabled = index > 0) { Text("↑", color = RoyalGold) }
                                TextButton(onClick = { if (index < levels.lastIndex) { val next = levels[index + 1]; levels[index + 1] = level.copy(levelNumber = index + 2); levels[index] = next.copy(levelNumber = index + 1) } }, enabled = index < levels.lastIndex) { Text("↓", color = RoyalGold) }
                                TextButton(onClick = { if (levels.size > 1) { levels.removeAt(index); levels.indices.forEach { levels[it] = levels[it].copy(levelNumber = it + 1) } } }) { Text("×", color = RoyalMuted) }
                            }
                        }
                        RoyalField(level.durationMinutes.toString(), { value -> levels[index] = levels[index].copy(durationMinutes = value.toIntOrNull() ?: 0) }, "Длительность, мин")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RoyalField(level.smallBlind.toString(), { value -> levels[index] = levels[index].copy(smallBlind = value.toIntOrNull() ?: 0) }, "SB", Modifier.weight(1f))
                            RoyalField(level.bigBlind.toString(), { value -> levels[index] = levels[index].copy(bigBlind = value.toIntOrNull() ?: 0) }, "BB", Modifier.weight(1f))
                            RoyalField(level.ante.toString(), { value -> levels[index] = levels[index].copy(ante = value.toIntOrNull() ?: 0) }, "Ante", Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Перерыв", color = RoyalText, fontSize = 13.sp)
                            Switch(level.isBreak, { checked -> levels[index] = levels[index].copy(isBreak = checked) })
                        }
                    }
                }
                TextButton(onClick = { levels.add(BlindLevelDraft(levels.size + 1, levelDuration.toIntOrNull() ?: 20, 0, 100, 0, false)) }) { Text("Добавить уровень", color = RoyalGold) }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name.trim(), description.trim(), levelDuration.toInt(), levels.toList()) }, enabled = !busy && valid) { Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalGold) } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
    )
}

@Composable
private fun RoyalField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, numeric: Boolean = true) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onChange(if (numeric) input.filter(Char::isDigit) else input) },
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText)
    )
}

