package com.royal.pokerclub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.data.local.Event
import com.royal.pokerclub.ui.theme.RoyalCard
import com.royal.pokerclub.ui.theme.RoyalCardBorder
import com.royal.pokerclub.ui.theme.RoyalFeaturedCard
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.theme.RoyalDisplayFont

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(top = 8.dp, bottom = 12.dp)) {
        Text(title, color = RoyalText, fontFamily = RoyalDisplayFont, fontSize = 32.sp, fontWeight = FontWeight.Medium)
        Text(subtitle, color = RoyalMuted, fontSize = 14.sp)
    }
}

@Composable
fun SectionHeading(title: String, action: String? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = RoyalText, fontFamily = RoyalDisplayFont, fontSize = 22.sp, fontWeight = FontWeight.Medium)
        if (action != null) Text(action, color = RoyalGold, fontSize = 10.sp, letterSpacing = 1.sp)
    }
}

@Composable
fun Metric(label: String, value: String) {
    Column {
        Text(label, color = RoyalMuted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = RoyalText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun RowScope.ProfileMetric(label: String, value: String) {
    Column(Modifier.weight(1f).background(RoyalCard, RoundedCornerShape(6.dp)).padding(vertical = 14.dp, horizontal = 11.dp)) {
        Text(label, color = RoyalMuted, fontSize = 9.sp, letterSpacing = .7.sp)
        Spacer(Modifier.height(7.dp))
        Text(value, color = RoyalLightGold, fontSize = 19.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun EventCard(event: Event, featured: Boolean) {
    val shape = RoundedCornerShape(10.dp)
    Column(Modifier.fillMaxWidth().border(1.dp, RoyalCardBorder, shape).background(if (featured) Brush.verticalGradient(listOf(Color(0xFF443721), RoyalFeaturedCard)) else Brush.verticalGradient(listOf(Color(0xFF342D23), RoyalCard)), shape).padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(event.date.uppercase(), color = if (featured) RoyalLightGold else RoyalGold, fontSize = 10.sp, letterSpacing = 1.sp)
            Text(event.status.uppercase(), color = RoyalMuted, fontSize = 9.sp)
        }
        Text(event.name, color = RoyalText, fontFamily = RoyalDisplayFont, fontSize = if (featured) 28.sp else 21.sp, fontWeight = FontWeight.Medium)
        Text(event.kind, color = RoyalMuted, fontSize = 13.sp)
        HorizontalDivider(color = RoyalGold.copy(alpha = 0.7f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${event.time}  ·  Свободно ${event.seats}", color = RoyalText, fontSize = 12.sp)
            Text("→", color = RoyalLightGold, fontSize = 16.sp)
        }
    }
}
