package com.royal.pokerclub.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.royal.pokerclub.ui.screens.home.HomeScreen
import com.royal.pokerclub.ui.screens.profile.ProfileScreen
import com.royal.pokerclub.ui.screens.rating.RatingScreen
import com.royal.pokerclub.ui.screens.tournaments.TournamentsScreen
import com.royal.pokerclub.ui.screens.tournaments.TournamentViewModel
import com.royal.pokerclub.ui.theme.RoyalBlack
import com.royal.pokerclub.ui.theme.RoyalGraphite
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.domain.repository.AccountRepository
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.ui.screens.auth.AuthScreen
import com.royal.pokerclub.ui.screens.profile.NicknameSetupScreen
import com.royal.pokerclub.ui.screens.admin.AdminScreen
import com.royal.pokerclub.ui.components.RoyalNavigationIcon
import com.royal.pokerclub.ui.components.RoyalNavigationIconType
import kotlinx.coroutines.launch
import java.io.IOException

private enum class Section(val title: String, val icon: RoyalNavigationIconType) {
    HOME("Главная", RoyalNavigationIconType.HOME),
    EVENTS("Турниры", RoyalNavigationIconType.TOURNAMENTS),
    RANKING("Рейтинг", RoyalNavigationIconType.RATING),
    PROFILE("Профиль", RoyalNavigationIconType.PROFILE),
    ADMIN("Админка", RoyalNavigationIconType.ADMIN)
}

@Composable
fun RoyalApp(repository: AccountRepository, tournamentRepository: TournamentRepository, tournamentViewModel: TournamentViewModel, authCallbackVersion: Int = 0) {
    var selected by remember { mutableStateOf(Section.HOME) }
    val scope = rememberCoroutineScope()
    var sessionChecked by remember { mutableStateOf(false) }
    var signedIn by remember { mutableStateOf(false) }
    var isAdmin by remember { mutableStateOf(false) }
    var currentProfile by remember { mutableStateOf<User?>(null) }
    var nicknameSetupRequired by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var authMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isAdmin) {
        if (!isAdmin && selected == Section.ADMIN) selected = Section.HOME
    }

    LaunchedEffect(authCallbackVersion) {
        if (repository.isConfigured) {
            signedIn = repository.currentUserId() != null
            if (signedIn) {
                try {
                    currentProfile = repository.getProfile()
                    isAdmin = currentProfile?.role == "admin"
                    nicknameSetupRequired = currentProfile?.nickname.isNullOrBlank() || currentProfile?.nickname?.startsWith("player_", ignoreCase = true) == true
                    if (authCallbackVersion > 0) authMessage = "Почта подтверждена. Вы вошли в аккаунт."
                } catch (error: Throwable) {
                    isAdmin = false
                    currentProfile = null
                    signedIn = false
                    if (authCallbackVersion > 0) authMessage = error.toRussianAuthMessage()
                }
            } else if (authCallbackVersion > 0) {
                isAdmin = false
                currentProfile = null
                authMessage = "Ссылка обработана. Теперь войдите в аккаунт."
            }
        }
        sessionChecked = true
    }

    if (!sessionChecked) {
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { CircularProgressIndicator(color = RoyalLightGold) }
        return
    }
    if (!signedIn) {
        AuthScreen(busy, authMessage) { email, password, register ->
            scope.launch {
                busy = true
                authMessage = null
                try {
                    if (!repository.isConfigured) error("Заполните Project URL и Publishable Key в конфигурации Supabase.")
                    if (register) {
                        repository.signUp(email, password)
                        if (repository.currentUserId() != null) {
                            currentProfile = repository.getProfile()
                            isAdmin = currentProfile?.role == "admin"
                            nicknameSetupRequired = currentProfile?.nickname.isNullOrBlank() || currentProfile?.nickname?.startsWith("player_", ignoreCase = true) == true
                            signedIn = true
                        } else {
                            authMessage = "Проверьте почту и подтвердите регистрацию, затем войдите в аккаунт."
                        }
                    } else {
                        repository.signIn(email, password)
                        currentProfile = repository.getProfile()
                        isAdmin = currentProfile?.role == "admin"
                        nicknameSetupRequired = currentProfile?.nickname.isNullOrBlank() || currentProfile?.nickname?.startsWith("player_", ignoreCase = true) == true
                        signedIn = true
                    }
                } catch (error: Throwable) {
                    authMessage = error.toRussianAuthMessage()
                } finally {
                    busy = false
                }
            }
        }
        return
    }

    if (nicknameSetupRequired) {
        NicknameSetupScreen(busy, authMessage) { nickname ->
            scope.launch {
                busy = true
                authMessage = null
                try {
                    repository.updateNickname(nickname)
                    currentProfile = repository.getProfile()
                    isAdmin = currentProfile?.role == "admin"
                    nicknameSetupRequired = false
                } catch (error: Throwable) {
                    authMessage = error.toRussianAuthMessage()
                } finally {
                    busy = false
                }
            }
        }
        return
    }

    val activeRegistrationIds = tournamentViewModel.state.registeredTournamentIds
    val nextRegisteredTournament = tournamentViewModel.state.tournaments.firstOrNull { it.id in activeRegistrationIds }
    val user = currentProfile ?: User(repository.currentUserId().orEmpty(), "")

    Scaffold(containerColor = RoyalBlack, bottomBar = {
        NavigationBar(containerColor = RoyalGraphite, tonalElevation = 0.dp) {
            Section.values().filter { it != Section.ADMIN || isAdmin }.forEach { section ->
                NavigationBarItem(selected == section, onClick = {
                    if (section == Section.ADMIN) {
                        scope.launch {
                            try {
                                val authorized = repository.isCurrentUserAdmin()
                                isAdmin = authorized
                                if (authorized) selected = Section.ADMIN
                            } catch (_: Throwable) {
                                isAdmin = false
                            }
                        }
                    } else {
                        selected = section
                    }
                },
                    icon = { Box(Modifier.size(34.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { RoyalNavigationIcon(section.icon, RoyalGold, if (section == Section.ADMIN) 32.dp else 30.dp) } },
                    label = { Text(section.title, fontSize = 12.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalGold, selectedTextColor = RoyalLightGold,
                        unselectedIconColor = RoyalGold, unselectedTextColor = RoyalLightGold, indicatorColor = RoyalGold.copy(alpha = 0.20f)))
            }
        }
    }) { padding ->
        when (selected) {
            Section.HOME -> HomeScreen(tournamentViewModel, user, repository::downloadAvatar, Modifier.padding(padding), onProfileClick = { selected = Section.PROFILE })
            Section.EVENTS -> TournamentsScreen(tournamentViewModel, Modifier.padding(padding))
            Section.RANKING -> RatingScreen(Modifier.padding(padding))
            Section.PROFILE -> ProfileScreen(user, nextRegisteredTournament, repository, Modifier.padding(padding), onProfileUpdated = { currentProfile = it }, onSignOut = {
                scope.launch {
                    busy = true
                    try {
                        repository.signOut()
                        signedIn = false
                        isAdmin = false
                        currentProfile = null
                        nicknameSetupRequired = false
                        authMessage = null
                    } catch (error: Throwable) {
                        authMessage = error.toRussianAuthMessage()
                    } finally { busy = false }
                }
            })
            Section.ADMIN -> if (isAdmin) AdminScreen(tournamentRepository, Modifier.padding(padding)) else HomeScreen(tournamentViewModel, user, repository::downloadAvatar, Modifier.padding(padding), onProfileClick = { selected = Section.PROFILE })
        }
    }
}

private fun Throwable.toRussianAuthMessage(): String {
    if (generateSequence(this) { it.cause }.any { it is IOException }) return "Нет подключения к интернету. Проверьте сеть и попробуйте снова."
    val raw = message.orEmpty().lowercase()
    return when {
        "23505" in raw || "уже занят" in raw || "duplicate key" in raw -> "Этот никнейм уже занят. Выберите другой."
        "подтвердите электронную почту" in raw || "email not confirmed" in raw -> "Сначала подтвердите электронную почту."
        "invalid login" in raw || "invalid_credentials" in raw || "invalid credentials" in raw -> "Неверная почта или пароль. Проверьте данные и попробуйте снова."
        "already registered" in raw || "user_already_exists" in raw -> "Аккаунт с этой почтой уже существует. Войдите или используйте другую почту."
        "password" in raw && ("weak" in raw || "short" in raw || "least" in raw) -> "Пароль слишком короткий. Используйте пароль не короче 6 символов."
        "email" in raw && ("invalid" in raw || "valid" in raw) -> "Проверьте правильность адреса электронной почты."
        "profiles" in raw || "row-level security" in raw || "permission denied" in raw -> "Не удалось загрузить профиль. Проверьте таблицу profiles и права доступа в Supabase."
        raw.isBlank() -> "Не удалось выполнить запрос. Попробуйте ещё раз."
        else -> "Не удалось выполнить запрос. Проверьте данные и подключение к интернету."
    }
}
