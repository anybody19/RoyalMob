package com.royal.pokerclub.ui.screens.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.domain.repository.AnnouncementRepository
import com.royal.pokerclub.domain.repository.BlindStructureRepository
import com.royal.pokerclub.domain.repository.TournamentResultsRepository
import com.royal.pokerclub.domain.repository.PlayerStatsRepository
import com.royal.pokerclub.ui.screens.rating.RatingScreen
import com.royal.pokerclub.ui.screens.admin.tournaments.TournamentManagementScreen
import com.royal.pokerclub.ui.screens.admin.AnnouncementsManagementScreen
import com.royal.pokerclub.ui.screens.admin.BlindStructuresScreen
import com.royal.pokerclub.ui.screens.admin.TournamentResultsManagementScreen
import com.royal.pokerclub.ui.screens.admin.PokerClockScreen
import com.royal.pokerclub.ui.theme.RoyalBackdrop
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGraphite
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.ui.components.RoyalNavigationIcon
import com.royal.pokerclub.ui.components.RoyalNavigationIconType
import kotlinx.coroutines.launch

private enum class AdminSection(val title: String) {
    TOURNAMENTS("Турниры"), BLINDS("Структуры блайндов"), RESULTS("Результаты"), RATING("Рейтинг"), CLOCK("Часы"), ANNOUNCEMENTS("Объявления")
}

@Composable
fun AdminScreen(tournamentRepository: TournamentRepository, announcementRepository: AnnouncementRepository, blindStructureRepository: BlindStructureRepository, resultsRepository: TournamentResultsRepository, playerStatsRepository: PlayerStatsRepository, currentUserId: String, avatarLoader: suspend (String) -> ByteArray?, modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableStateOf(AdminSection.TOURNAMENTS) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        modifier = modifier.fillMaxSize(),
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = RoyalGraphite) {
                Text("Админка", color = RoyalLightGold, fontSize = 23.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 22.dp, top = 26.dp, bottom = 22.dp))
                AdminSection.values().forEach { section ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .background(if (selected == section) RoyalGold.copy(alpha = 0.18f) else RoyalGraphite, RoundedCornerShape(8.dp))
                            .clickable {
                                selected = section
                                scope.launch { drawerState.close() }
                            }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RoyalNavigationIcon(sectionIcon(section), if (selected == section) RoyalLightGold else RoyalGold, Modifier.size(26.dp), 25.dp)
                        Text(section.title, color = if (selected == section) RoyalLightGold else Color(0xFFF3E9D7), fontSize = 15.sp)
                    }
                }
            }
        }
    ) {
        Column(Modifier.fillMaxSize().background(RoyalBackdrop)) {
            Row(
                Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { scope.launch { if (drawerState.isOpen) drawerState.close() else drawerState.open() } }, modifier = Modifier.size(48.dp)) {
                    HamburgerIcon()
                }
                Text(selected.title, color = RoyalText, fontSize = 19.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 6.dp))
            }
            when (selected) {
                AdminSection.TOURNAMENTS -> TournamentManagementScreen(tournamentRepository, blindStructureRepository, Modifier.weight(1f))
                AdminSection.BLINDS -> BlindStructuresScreen(blindStructureRepository, Modifier.weight(1f))
                AdminSection.RESULTS -> TournamentResultsManagementScreen(tournamentRepository, resultsRepository, Modifier.weight(1f))
                AdminSection.CLOCK -> PokerClockScreen(tournamentRepository, blindStructureRepository, Modifier.weight(1f)) { selected = AdminSection.BLINDS }
                AdminSection.RATING -> RatingScreen(currentUserId, playerStatsRepository, avatarLoader, Modifier.weight(1f), showHeader = false)
                AdminSection.ANNOUNCEMENTS -> AnnouncementsManagementScreen(announcementRepository, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HamburgerIcon() {
    Canvas(Modifier.size(width = 23.dp, height = 20.dp)) {
        val stroke = 2.dp.toPx()
        val xStart = 2.dp.toPx()
        val xEnd = size.width - 2.dp.toPx()
        val ys = listOf(3.dp.toPx(), size.height / 2f, size.height - 3.dp.toPx())
        ys.forEach { y -> drawLine(RoyalLightGold, Offset(xStart, y), Offset(xEnd, y), strokeWidth = stroke, cap = StrokeCap.Round) }
    }
}

private fun sectionIcon(section: AdminSection): RoyalNavigationIconType = when (section) {
    AdminSection.TOURNAMENTS -> RoyalNavigationIconType.TOURNAMENTS
    AdminSection.BLINDS -> RoyalNavigationIconType.CLOCK
    AdminSection.RESULTS -> RoyalNavigationIconType.RESULTS
    AdminSection.RATING -> RoyalNavigationIconType.RATING
    AdminSection.CLOCK -> RoyalNavigationIconType.CLOCK
    AdminSection.ANNOUNCEMENTS -> RoyalNavigationIconType.NEWS
}
