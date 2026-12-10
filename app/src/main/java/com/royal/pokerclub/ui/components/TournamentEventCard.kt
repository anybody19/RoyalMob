package com.royal.pokerclub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalFeaturedCard
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.theme.RoyalDisplayFont
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TournamentEventCard(tournament: Tournament, featured: Boolean, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(10.dp)
    val surface = if (featured) {
        Brush.verticalGradient(listOf(Color(0xFF2D2419), RoyalFeaturedCard))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF30271D), Color(0xFF201A14)))
    }
    Column(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .border(1.dp, RoyalCardBorder, shape)
            .background(surface, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                tournament.startTime.toDisplayDate(),
                color = RoyalLightGold,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
            Text(tournament.status.toRussianStatus(), color = Color(0xFFC5B49C), fontSize = 9.sp)
        }
        Text(
            tournament.title,
            color = Color(0xFFF3E9D7),
            fontFamily = RoyalDisplayFont,
            fontSize = if (featured) 28.sp else 21.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            "${tournament.tournamentType?.takeIf { it.isNotBlank() } ?: "Тип не указан"} · Вход ${tournament.entryFee.toRubles()}",
            color = Color(0xFFC5B49C),
            fontSize = 13.sp
        )
        HorizontalDivider(color = RoyalGold.copy(alpha = 0.7f))
        tournament.lateRegistrationEnd?.let { lateEnd ->
            lateEnd.toDisplayTimeOrNull()?.let { time ->
                Text("Поздняя регистрация до $time", color = RoyalLightGold, fontSize = 12.sp)
            }
        }
        Text(
            "${tournament.startTime.toDisplayTime()}  ·  До ${tournament.maxPlayers} участников",
            color = Color(0xFFF3E9D7),
            fontSize = 12.sp
        )
    }
}

private fun String.toDisplayDate(): String {
    val dateTime = toLocalDateTime() ?: return "Дата не указана"
    val date = if (dateTime.toLocalDate() == java.time.LocalDate.now()) {
        "Сегодня"
    } else {
        dateTime.format(DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru")))
    }
    return "$date · ${dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru")))}"
}

private fun String.toDisplayTime(): String =
    toLocalDateTime()?.format(DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("ru"))) ?: "Время не указано"

private fun String.toDisplayTimeOrNull(): String? =
    toLocalDateTime()?.format(DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("ru")))

private fun String.toLocalDateTime() =
    runCatching { OffsetDateTime.parse(this).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime() }.getOrNull()

private fun String.toRussianStatus(): String = when (lowercase()) {
    "upcoming" -> "Скоро"
    "active" -> "Идёт"
    "completed" -> "Завершён"
    "cancelled" -> "Отменён"
    else -> this
}

private fun Long.toRubles(): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(this) + " ₽"
