package com.royal.pokerclub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.royal.pokerclub.ui.theme.ROYALTheme
import com.royal.pokerclub.navigation.RoyalApp
import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.repository.SupabaseAccountRepository
import com.royal.pokerclub.data.repository.SupabaseTournamentRepository
import io.github.jan.supabase.auth.handleDeeplinks
import com.royal.pokerclub.data.backend.BackendHealthCheck
import com.royal.pokerclub.ui.screens.tournaments.TournamentViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var authCallbackVersion by mutableIntStateOf(0)
    private val accountRepository by lazy { SupabaseAccountRepository() }
    private val tournamentRepository by lazy { SupabaseTournamentRepository() }
    private val tournamentViewModel by lazy {
        ViewModelProvider(this, TournamentViewModel.factory(tournamentRepository))[TournamentViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleAuthCallback(intent)
        if (BuildConfig.DEBUG) lifecycleScope.launch { BackendHealthCheck.check() }
        setContent { ROYALTheme { RoyalApp(accountRepository, tournamentRepository, tournamentViewModel, authCallbackVersion) } }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthCallback(intent)
    }

    private fun handleAuthCallback(intent: android.content.Intent?) {
        if (intent?.data?.scheme != "royal" || intent.data?.host != "auth" || intent.data?.path != "/callback") return
        try {
            SupabaseClientProvider.client.handleDeeplinks(intent) {
                authCallbackVersion++
            }
        } catch (_: Exception) {
            authCallbackVersion++
        }
    }
}
