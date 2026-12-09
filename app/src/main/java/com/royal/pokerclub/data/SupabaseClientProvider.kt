package com.royal.pokerclub.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.auth.FlowType

object SupabaseClientProvider {
    val client by lazy {
        require(SupabaseConfig.isConfigured) { "Добавьте Project URL и Publishable Key в SupabaseConfig." }
        createSupabaseClient(SupabaseConfig.PROJECT_URL, SupabaseConfig.PUBLISHABLE_KEY) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "royal"
                host = "auth"
                defaultRedirectUrl = SupabaseConfig.AUTH_REDIRECT_URL
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
