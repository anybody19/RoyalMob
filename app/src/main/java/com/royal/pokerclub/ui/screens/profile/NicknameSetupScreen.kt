package com.royal.pokerclub.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalText

@Composable
fun NicknameSetupScreen(busy: Boolean, message: String?, onSave: (String) -> Unit) {
    var nickname by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().background(RoyalBackdrop).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.fillMaxWidth().background(RoyalCard, RoundedCornerShape(12.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ROYAL", color = RoyalGold, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
            Text("Введите имя или никнейм", color = RoyalText, fontSize = 24.sp, fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = nickname,
                onValueChange = {
                    nickname = it
                    if (validationMessage != null) validationMessage = it.validateNickname()
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Имя или никнейм") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText)
            )
            (validationMessage ?: message)?.let { Text(it, color = Color(0xFF8B2E21), fontSize = 13.sp) }
            Button(
                onClick = {
                    val cleaned = nickname.trim()
                    validationMessage = cleaned.validateNickname()
                    if (validationMessage == null) onSave(cleaned)
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalLightGold, contentColor = Color(0xFF17130D))
            ) { Text(if (busy) "Сохранение…" else "Продолжить") }
        }
    }
}

private fun String.validateNickname(): String? = when {
    !matches(Regex("^[\\p{L}\\p{N}_.-]{3,20}$")) -> "Введите от 3 до 20 букв, цифр, точек, дефисов или подчёркиваний."
    startsWith("player_", true) -> "Префикс player_ зарезервирован. Введите другое имя или никнейм."
    else -> null
}
