package com.royal.pokerclub.data

object SupabaseConfig {
    const val AUTH_REDIRECT_URL = "royal://auth/callback"
    const val PROJECT_URL = "https://lgssmnurfkefbuoqdtvw.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_ZK9c6HRxYetxXLeHqlrjIw_PHa8chc7"

    val isConfigured: Boolean
        get() = PROJECT_URL.isNotBlank() && PUBLISHABLE_KEY.isNotBlank()
}
