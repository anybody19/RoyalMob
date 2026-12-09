package com.royal.pokerclub.ui.screens.profile

import android.net.Uri
import java.io.ByteArrayOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.repository.AccountRepository
import com.royal.pokerclub.ui.components.RoyalAvatar
import com.royal.pokerclub.ui.components.ScreenHeader
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileScreen(
    user: User,
    nextRegisteredTournament: Tournament?,
    repository: AccountRepository,
    modifier: Modifier = Modifier,
    onProfileUpdated: (User) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingNickname by remember { mutableStateOf(false) }
    var nickname by remember(user.nickname) { mutableStateOf(user.nickname) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                busy = true
                error = null
                try {
                    val contentType = context.contentResolver.getType(uri) ?: throw IllegalArgumentException("Не удалось определить формат изображения.")
                    val bytes = withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw IllegalArgumentException("Не удалось прочитать изображение.")
                        input.use { stream ->
                            val output = ByteArrayOutputStream()
                            val buffer = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val count = stream.read(buffer)
                                if (count < 0) break
                                total += count
                                if (total > 5 * 1024 * 1024) throw IllegalArgumentException("Изображение должно быть не больше 5 МБ.")
                                output.write(buffer, 0, count)
                            }
                            output.toByteArray()
                        }
                    }
                    onProfileUpdated(repository.uploadAvatar(bytes, contentType))
                } catch (failure: Throwable) {
                    error = failure.message?.takeIf { it.isNotBlank() } ?: "Не удалось загрузить изображение. Проверьте подключение и повторите попытку."
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(modifier.fillMaxSize().background(RoyalBackdrop).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ScreenHeader("Профиль", "Участник клуба")
        Row(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(10.dp)).background(RoyalCard, RoundedCornerShape(10.dp)).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoyalAvatar(user.avatarPath, Modifier.size(72.dp), repository::downloadAvatar)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(user.nickname, color = RoyalText, fontSize = 21.sp, fontWeight = FontWeight.Medium)
                Text("Профиль ROYAL", color = RoyalMuted, fontSize = 13.sp)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { editingNickname = true; error = null }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Изменить никнейм", color = RoyalLightGold)
            }
            OutlinedButton(onClick = { imagePicker.launch("image/*") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Загрузить или заменить аватар", color = RoyalLightGold)
            }
            if (user.avatarPath != null) {
                TextButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                onProfileUpdated(repository.deleteAvatar())
                            } catch (failure: Throwable) {
                                error = failure.message?.takeIf { it.isNotBlank() } ?: "Не удалось удалить аватар. Попробуйте ещё раз."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Удалить аватар", color = RoyalMuted) }
            }
        }
        if (busy) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(color = RoyalLightGold, modifier = Modifier.size(24.dp), strokeWidth = 2.dp) }
        error?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 13.sp) }
        Column(
            Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, RoundedCornerShape(8.dp)).background(RoyalCard, RoundedCornerShape(8.dp)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("БЛИЖАЙШАЯ ЗАПИСЬ", color = RoyalLightGold, fontSize = 10.sp, letterSpacing = 1.6.sp)
            if (nextRegisteredTournament == null) {
                Text("Пока нет активных записей", color = RoyalMuted, fontSize = 14.sp)
            } else {
                Text(nextRegisteredTournament.title, color = RoyalText, fontSize = 18.sp)
                Text(nextRegisteredTournament.startTime, color = RoyalMuted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onSignOut, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Выйти из аккаунта", color = RoyalLightGold) }
    }

    if (editingNickname) {
        AlertDialog(
            onDismissRequest = { if (!busy) editingNickname = false },
            containerColor = RoyalCard,
            title = { Text("Никнейм", color = RoyalText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("От 3 до 20 символов. Префикс player_ зарезервирован.", color = RoyalMuted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it },
                        singleLine = true,
                        label = { Text("Никнейм") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalLightGold, focusedLabelColor = RoyalLightGold, cursorColor = RoyalLightGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText)
                    )
                    error?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                repository.updateNickname(nickname.trim())
                                onProfileUpdated(repository.getProfile())
                                editingNickname = false
                            } catch (failure: Throwable) {
                                error = failure.message?.takeIf { it.isNotBlank() } ?: "Не удалось сохранить никнейм. Проверьте его и повторите попытку."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    enabled = !busy && nickname.trim().matches(Regex("^[\\p{L}\\p{N}_.-]{3,20}$")) && !nickname.trim().startsWith("player_", true),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalLightGold, contentColor = Color(0xFF17130D))
                ) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { editingNickname = false }, enabled = !busy) { Text("Отмена", color = RoyalMuted) } }
        )
    }
}
