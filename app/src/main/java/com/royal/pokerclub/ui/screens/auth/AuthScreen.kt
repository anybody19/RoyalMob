package com.royal.pokerclub.ui.screens.auth

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.royal.pokerclub.ui.theme.RoyalBlack
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.theme.RoyalDisplayFont

@Composable
fun AuthScreen(
    busy: Boolean,
    message: String?,
    onSubmit: (email: String, password: String, register: Boolean) -> Unit
) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("royal_auth", Context.MODE_PRIVATE) }
    var email by remember { mutableStateOf(preferences.getString("last_email", "").orEmpty()) }
    var password by remember { mutableStateOf("") }
    var register by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(com.royal.pokerclub.ui.theme.RoyalBackdrop).verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("ROYAL", color = RoyalGold, fontFamily = RoyalDisplayFont, fontSize = 38.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(8.dp))
        Text("КЛУБ СПОРТИВНОГО ПОКЕРА", color = RoyalMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(30.dp))
        Column(Modifier.fillMaxWidth().background(RoyalCard, RoundedCornerShape(12.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(if (register) "Создать аккаунт" else "Вход в клуб", color = RoyalText, fontFamily = RoyalDisplayFont, fontSize = 28.sp)
            OutlinedTextField(email, { email = it; preferences.edit { putString("last_email", it) } }, modifier = Modifier.fillMaxWidth(), label = { Text("Электронная почта") }, singleLine = true, shape = RoundedCornerShape(9.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, unfocusedBorderColor = RoyalCardBorder, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
            OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Пароль") }, singleLine = true, shape = RoundedCornerShape(9.dp), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = RoyalGold, cursorColor = RoyalGold, unfocusedBorderColor = RoyalCardBorder, focusedTextColor = RoyalText, unfocusedTextColor = RoyalText))
            if (message != null) Text(message, color = if (message.startsWith("Проверьте почту")) RoyalGoldText else Color(0xFF8B2E21), fontSize = 13.sp)
            Button(onClick = { onSubmit(email.trim(), password, register) }, enabled = !busy, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp), colors = ButtonDefaults.buttonColors(containerColor = RoyalLightGold, contentColor = RoyalBlack, disabledContainerColor = Color(0xFFB8A178), disabledContentColor = RoyalBlack)) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = RoyalBlack, strokeWidth = 2.dp)
                else Text(if (register) "Зарегистрироваться" else "Войти")
            }
            TextButton(onClick = { register = !register }) {
                Text(if (register) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться", color = RoyalGoldText)
            }
        }
    }
}
