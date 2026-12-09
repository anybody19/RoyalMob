package com.royal.pokerclub.ui.screens.tournaments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentRegistration
import com.royal.pokerclub.domain.repository.TournamentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime

data class TournamentUiState(
    val tournaments: List<Tournament> = emptyList(),
    val registeredTournamentIds: Set<String> = emptySet(),
    val registrationBusyId: String? = null,
    val registrationMessage: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class TournamentViewModel(private val repository: TournamentRepository) : ViewModel() {
    var state by mutableStateOf(TournamentUiState())
        private set

    private var hasLoaded = false

    fun load(forceRefresh: Boolean = false) {
        if (state.isLoading || (hasLoaded && !forceRefresh)) return
        state = state.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val tournaments = repository.getTournaments().sortedBy { it.startTime.toInstantOrMax() }
                val registrations = runCatching { repository.getCurrentUserRegistrations() }.getOrDefault(emptyList())
                state = TournamentUiState(
                    tournaments = tournaments,
                    registeredTournamentIds = registrations.mapTo(mutableSetOf()) { it.tournamentId }
                )
                hasLoaded = true
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                state = state.copy(
                    isLoading = false,
                    error = "Не удалось загрузить турниры. Проверьте подключение и повторите попытку."
                )
                hasLoaded = true
            }
        }
    }

    fun register(tournamentId: String) {
        if (state.registrationBusyId != null) return
        state = state.copy(registrationBusyId = tournamentId, registrationMessage = null)
        viewModelScope.launch {
            try {
                repository.registerForTournament(tournamentId)
                state = state.copy(
                    registeredTournamentIds = state.registeredTournamentIds + tournamentId,
                    registrationMessage = "Вы записаны на турнир."
                )
                runCatching { repository.getCurrentUserRegistrations() }.onSuccess { registrations ->
                    state = state.copy(registeredTournamentIds = registrations.mapTo(mutableSetOf()) { it.tournamentId })
                }
            } catch (failure: Throwable) {
                state = state.copy(registrationMessage = failure.toRegistrationMessage())
            } finally {
                state = state.copy(registrationBusyId = null)
            }
        }
    }

    fun cancelRegistration(tournamentId: String) {
        if (state.registrationBusyId != null) return
        state = state.copy(registrationBusyId = tournamentId, registrationMessage = null)
        viewModelScope.launch {
            try {
                repository.cancelTournamentRegistration(tournamentId)
                state = state.copy(
                    registeredTournamentIds = state.registeredTournamentIds - tournamentId,
                    registrationMessage = "Запись отменена."
                )
                runCatching { repository.getCurrentUserRegistrations() }.onSuccess { registrations ->
                    state = state.copy(registeredTournamentIds = registrations.mapTo(mutableSetOf()) { it.tournamentId })
                }
            } catch (failure: Throwable) {
                state = state.copy(registrationMessage = failure.toRegistrationMessage())
            } finally {
                state = state.copy(registrationBusyId = null)
            }
        }
    }

    companion object {
        fun factory(repository: TournamentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(TournamentViewModel::class.java))
                    return TournamentViewModel(repository) as T
                }
            }
    }
}

private fun String.toInstantOrMax(): Instant =
    runCatching { OffsetDateTime.parse(this).toInstant() }.getOrElse { Instant.MAX }

private fun Throwable.toRegistrationMessage(): String {
    val raw = generateSequence(this) { it.cause }.mapNotNull { it.message }.joinToString(" ").lowercase()
    return when {
        "full" in raw || "capacity" in raw || "заполн" in raw -> "Свободных мест больше нет."
        "start" in raw || "time" in raw || "начал" in raw || "закрыт" in raw -> "Запись на этот турнир уже закрыта."
        "status" in raw || "cancelled" in raw || "отмен" in raw -> "Этот турнир сейчас недоступен для записи."
        "network" in raw || "connect" in raw || "timeout" in raw -> "Не удалось связаться с сервером. Проверьте подключение к интернету."
        "function" in raw || "rpc" in raw -> "Серверные правила записи ещё не настроены. Примените подготовленные SQL-миграции."
        else -> "Не удалось изменить запись. Попробуйте ещё раз."
    }
}
