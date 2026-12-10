package com.royal.pokerclub.navigation

import android.util.Log
import androidx.compose.material3.*
import androidx.activity.compose.BackHandler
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
import com.royal.pokerclub.data.repository.SupabasePlayerStatsRepository
import com.royal.pokerclub.data.repository.SupabaseAnnouncementRepository
import com.royal.pokerclub.data.repository.SupabaseBlindStructureRepository
import com.royal.pokerclub.data.repository.SupabaseTournamentResultsRepository
import com.royal.pokerclub.ui.screens.home.HomeScreen
import com.royal.pokerclub.ui.screens.profile.ProfileScreen
import com.royal.pokerclub.ui.screens.profile.ProfileEditScreen
import com.royal.pokerclub.ui.screens.rating.RatingScreen
import com.royal.pokerclub.ui.screens.tournaments.TournamentsScreen
import com.royal.pokerclub.ui.screens.tournaments.TournamentViewModel
import com.royal.pokerclub.ui.theme.RoyalBlack
import com.royal.pokerclub.ui.theme.RoyalGraphite
import com.royal.pokerclub.ui.theme.RoyalLightGold
import com.royal.pokerclub.ui.theme.RoyalGold
import com.royal.pokerclub.ui.theme.RoyalGoldText
import com.royal.pokerclub.ui.theme.RoyalCashmere
import com.royal.pokerclub.ui.theme.RoyalMilk
import com.royal.pokerclub.ui.theme.RoyalMuted
import com.royal.pokerclub.ui.theme.RoyalText
import com.royal.pokerclub.domain.repository.AccountRepository
import com.royal.pokerclub.domain.repository.AnnouncementRepository
import com.royal.pokerclub.domain.repository.TournamentRepository
import com.royal.pokerclub.domain.model.User
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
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
    var editingProfile by remember { mutableStateOf(false) }
    val playerStatsRepository = remember { SupabasePlayerStatsRepository() }
    val announcementRepository = remember { SupabaseAnnouncementRepository() }
    val blindStructureRepository = remember { SupabaseBlindStructureRepository() }
    val resultsRepository = remember { SupabaseTournamentResultsRepository() }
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
        Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) { CircularProgressIndicator(color = RoyalGold) }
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
                var saveStage = "rpc"
                try {
                    repository.updateNickname(nickname)
                    saveStage = "profile_refresh"
                    currentProfile = repository.getProfile()
                    isAdmin = currentProfile?.role == "admin"
                    nicknameSetupRequired = false
                } catch (error: Throwable) {
                    val restError = generateSequence(error) { it.cause }.filterIsInstance<PostgrestRestException>().firstOrNull()
                    Log.e("ROYAL_PROFILE", "nickname_setup_failed stage=$saveStage exception=${error::class.java.simpleName} code=${restError?.code ?: "none"}")
                    authMessage = error.toRussianAuthMessage()
                } finally {
                    busy = false
                }
            }
        }
        return
    }

    BackHandler(enabled = editingProfile) { editingProfile = false }

    val activeRegistrationIds = tournamentViewModel.state.registeredTournamentIds
    val nextRegisteredTournament = tournamentViewModel.state.tournaments.firstOrNull { it.id in activeRegistrationIds }
    val user = currentProfile ?: User(repository.currentUserId().orEmpty(), "")

    Scaffold(containerColor = RoyalCashmere, bottomBar = {
        NavigationBar(containerColor = RoyalMilk, tonalElevation = 0.dp) {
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
                    icon = { Box(Modifier.size(34.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { RoyalNavigationIcon(section.icon, if (selected == section) RoyalLightGold else RoyalGoldText, size = if (section == Section.ADMIN) 32.dp else 30.dp) } },
                    label = { Text(section.title, fontSize = 12.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = RoyalLightGold, selectedTextColor = RoyalGoldText,
                        unselectedIconColor = RoyalGoldText, unselectedTextColor = RoyalText, indicatorColor = RoyalGold))
            }
        }
    }) { padding ->
        when (selected) {
            Section.HOME -> HomeScreen(tournamentViewModel, user, repository::downloadAvatar, Modifier.padding(padding), onProfileClick = { selected = Section.PROFILE }, announcementRepository = announcementRepository)
            Section.EVENTS -> TournamentsScreen(tournamentViewModel, Modifier.padding(padding))
            Section.RANKING -> RatingScreen(user.id, playerStatsRepository, repository::downloadAvatar, Modifier.padding(padding))
            Section.PROFILE -> if (editingProfile) {
                ProfileEditScreen(user, repository, Modifier.padding(padding), onProfileUpdated = { currentProfile = it }, onBack = { editingProfile = false })
            } else {
                ProfileScreen(user, nextRegisteredTournament, repository::downloadAvatar, playerStatsRepository, Modifier.padding(padding), onEditProfile = { editingProfile = true }, onSignOut = {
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
            }
            Section.ADMIN -> if (isAdmin) AdminScreen(tournamentRepository, announcementRepository, blindStructureRepository, resultsRepository, playerStatsRepository, user.id, repository::downloadAvatar, Modifier.padding(padding)) else HomeScreen(tournamentViewModel, user, repository::downloadAvatar, Modifier.padding(padding), onProfileClick = { selected = Section.PROFILE }, announcementRepository = announcementRepository)
        }
    }
}

private fun Throwable.toRussianAuthMessage(): String {
    val causes = generateSequence(this) { it.cause }.toList()
    if (causes.any { it is IOException }) return "Нет подключения к интернету. Проверьте сеть и попробуйте снова."
    val restError = causes.filterIsInstance<PostgrestRestException>().firstOrNull()
    val raw = causes.mapNotNull { it.message }.joinToString(" ").lowercase()
    when (restError?.code?.uppercase()) {
        "23505" -> return "Это имя или никнейм уже занят. Выберите другой."
        "22023" -> return if ("player_" in raw) "Префикс player_ зарезервирован. Введите другое имя или никнейм." else "Имя или никнейм должен содержать от 3 до 20 букв, цифр, точек, дефисов или подчёркиваний."
        "42501" -> return when {
            "почту" in raw || "email" in raw -> "Подтвердите электронную почту и войдите снова."
            "никнейм" in raw || "профиле" in raw -> "Сначала выберите имя или никнейм."
            else -> "У аккаунта нет доступа к сохранению профиля. Проверьте права RPC set_my_nickname в Supabase."
        }
        "28000" -> return "Сессия истекла. Войдите в аккаунт снова."
        "P0002" -> return "Профиль не найден. Повторите вход или обратитесь к администратору клуба."
        "PGRST202" -> return "Supabase не находит функцию set_my_nickname. Проверьте её имя, параметр p_nickname и обновление схемы API."
        "PGRST301", "PGRST302" -> return "Сессия авторизации недействительна. Войдите в аккаунт снова."
    }
    return when {
        "23505" in raw || "уже занят" in raw || "duplicate key" in raw -> "Этот никнейм уже занят. Выберите другой."
        "подтвердите электронную почту" in raw || "email not confirmed" in raw -> "Сначала подтвердите электронную почту."
        "pgrst202" in raw || "could not find the function" in raw -> "Supabase не находит функцию set_my_nickname. Проверьте её имя, параметр p_nickname и обновление схемы API."
        "timeout" in raw || "timed out" in raw -> "Сервер не ответил вовремя. Проверьте подключение и повторите попытку."
        "row-level security" in raw || "permission denied" in raw -> "Supabase запретил изменение профиля. Проверьте права RPC set_my_nickname."
        "invalid login" in raw || "invalid_credentials" in raw || "invalid credentials" in raw -> "Неверная почта или пароль. Проверьте данные и попробуйте снова."
        "already registered" in raw || "user_already_exists" in raw -> "Аккаунт с этой почтой уже существует. Войдите или используйте другую почту."
        "password" in raw && ("weak" in raw || "short" in raw || "least" in raw) -> "Пароль слишком короткий. Используйте пароль не короче 6 символов."
        "email" in raw && ("invalid" in raw || "valid" in raw) -> "Проверьте правильность адреса электронной почты."
        "profiles" in raw || "row-level security" in raw || "permission denied" in raw -> "Не удалось загрузить профиль. Проверьте таблицу profiles и права доступа в Supabase."
        raw.isBlank() -> "Не удалось выполнить запрос. Попробуйте ещё раз."
        else -> "Не удалось выполнить запрос. Проверьте данные и подключение к интернету."
    }
}
