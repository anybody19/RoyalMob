package com.royal.pokerclub.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText

@Composable
fun NicknameSetupScreen(busy: Boolean, message: String?, onSave: (String) -> Unit) {
    var nickname by remember { mutableStateOf("") }
    val valid = nickname.trim().matches(Regex("^[\\p{L}\\p{N}_.-]{3,20}$")) && !nickname.trim().startsWith("player_", true)
    Column(
        Modifier.fillMaxSize().background(RoyalBackdrop).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.fillMaxWidth().background(RoyalCard, RoundedCornerShape(12.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("ROYAL", color = RoyalLightGold, fontSize = 34.sp, fontWeight = FontWeight.Medium)
            Text("Выберите никнейм", color = RoyalText, fontSize = 24.sp, fontWeight = FontWeight.Medium)
            Text("После подтверждения почты никнейм будет виден участникам клуба. Его можно изменить в профиле.", color = RoyalMuted, fontSize = 14.sp, lineHeight = 20.sp)
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Никнейм") },
                supportingText = { Text("3–20 символов: буквы, цифры, точка, дефис или подчёркивание. player_ зарезервирован") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalLightGold, focusedLabelColor = RoyalLightGold, cursorColor = RoyalLightGold, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText)
            )
            message?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 13.sp) }
            Button(
                onClick = { onSave(nickname.trim()) },
                enabled = valid && !busy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalLightGold, contentColor = Color(0xFF17130D))
            ) { Text(if (busy) "Сохранение…" else "Продолжить") }
        }
        Spacer(Modifier.height(20.dp))
    }
}
