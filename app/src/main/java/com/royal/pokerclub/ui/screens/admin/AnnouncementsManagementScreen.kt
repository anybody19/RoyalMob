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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.Announcement
import com.royal.pokerclub.domain.repository.AnnouncementRepository
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.launch

@Composable
fun AnnouncementsManagementScreen(repository: AnnouncementRepository, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var announcements by remember { mutableStateOf(emptyList<Announcement>()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Announcement?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Announcement?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun load() {
        scope.launch {
            loading = true
            error = false
            try {
                announcements = repository.getAnnouncementsForAdmin()
            } catch (_: Throwable) {
                error = true
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(repository) { load() }

    Box(modifier.fillMaxSize().background(RoyalBackdrop)) {
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalGold)
            }
            error -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Не удалось загрузить объявления. Проверьте права администратора и подключение.", color = RoyalMuted, fontSize = 14.sp)
                TextButton(onClick = ::load) { Text("Повторить", color = RoyalGold) }
            }
            announcements.isEmpty() -> Column(Modifier.fillMaxSize().padding(22.dp)) {
                Text("Объявлений пока нет.", color = RoyalMuted, fontSize = 14.sp)
            }
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(announcements, key = { it.id }) { announcement ->
                    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(announcement.title, color = RoyalText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(announcement.message, color = RoyalText, fontSize = 14.sp)
                        Text(if (announcement.isPublished) "Опубликовано" else "Скрыто", color = RoyalMuted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = { editing = announcement }) { Text("Изменить", color = RoyalGold) }
                            TextButton(onClick = {
                                scope.launch {
                                    busy = true
                                    runCatching { repository.saveAnnouncement(announcement.id, announcement.title, announcement.message, !announcement.isPublished) }
                                        .onSuccess { load() }
                                        .onFailure { error = true }
                                    busy = false
                                }
                            }, enabled = !busy) { Text(if (announcement.isPublished) "Снять" else "Опубликовать", color = RoyalGold) }
                            TextButton(onClick = { deleting = announcement }) { Text("Удалить", color = RoyalMuted) }
                        }
                    }
                }
            }
        }
        IconButton(onClick = { creating = true }, modifier = Modifier.align(Alignment.TopEnd).padding(end = 14.dp, top = 2.dp)) { Text("+", color = RoyalGold, fontSize = 28.sp) }
    }

    if (creating || editing != null) {
        AnnouncementEditorDialog(
            initial = editing,
            busy = busy,
            onDismiss = { if (!busy) { creating = false; editing = null } },
            onSave = { title, content, published ->
                scope.launch {
                    busy = true
                    runCatching { repository.saveAnnouncement(editing?.id, title, content, published) }
                        .onSuccess { creating = false; editing = null; load() }
                        .onFailure { error = true }
                    busy = false
                }
            }
        )
    }

    deleting?.let { announcement ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = RoyalCard,
            title = { Text("Удалить объявление?", color = RoyalText) },
            text = { Text(announcement.title, color = RoyalMuted) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        busy = true
                        runCatching { repository.deleteAnnouncement(announcement.id) }
                            .onSuccess { deleting = null; load() }
                            .onFailure { error = true }
                        busy = false
                    }
                }, enabled = !busy) { Text("Удалить", color = Color(0xFF8F3022)) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Отмена", color = RoyalMuted) } }
        )
    }
}

@Composable
private fun AnnouncementEditorDialog(
    initial: Announcement?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var content by remember(initial?.id) { mutableStateOf(initial?.message.orEmpty()) }
    var published by remember(initial?.id) { mutableStateOf(initial?.isPublished ?: false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalCard,
        title = { Text(if (initial == null) "Новое объявление" else "Редактировать объявление", color = RoyalText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Заголовок") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
                OutlinedTextField(content, { content = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Текст объявления") }, minLines = 4, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Опубликовать", color = RoyalText, fontSize = 14.sp)
                    Switch(published, { published = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title.trim(), content.trim(), published) }, enabled = !busy && title.isNotBlank() && content.isNotBlank()) { Text(if (busy) "Сохранение…" else "Сохранить", color = RoyalGold) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
    )
}
