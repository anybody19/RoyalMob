package com.royal.pokerclub.data.repository

import android.util.Log
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.ProfileDto
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.repository.AccountRepository
import java.util.UUID
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseAccountRepository : AccountRepository {
    private val client get() = SupabaseClientProvider.client
    private val avatarBucket = "royal-avatars"

    override val isConfigured: Boolean
        get() = com.royal.pokerclub.data.SupabaseConfig.isConfigured

    override fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    override suspend fun signUp(email: String, password: String) {
        client.auth.signUpWith(Email, redirectUrl = com.royal.pokerclub.data.SupabaseConfig.AUTH_REDIRECT_URL) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signIn(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signOut() = client.auth.signOut()

    override suspend fun getProfile(): User {
        val profile = getProfileDto()
        return User(id = profile.id, nickname = profile.nickname.orEmpty(), avatarPath = profile.avatarUrl, role = profile.role)
    }

    private suspend fun getProfileDto(): ProfileDto {
        val userId = currentUserId() ?: error("Сначала войдите в аккаунт.")
        return client.from("profiles").select {
            filter { eq("id", userId) }
        }.decodeSingle<ProfileDto>()
    }

    override suspend fun updateNickname(nickname: String) {
        require(nickname.matches(Regex("^[\\p{L}\\p{N}_.-]{3,20}$"))) { "Никнейм должен содержать от 3 до 20 букв, цифр, точек, дефисов или подчёркиваний." }
        try {
            val result = client.postgrest.rpc("set_my_nickname", buildJsonObject { put("p_nickname", nickname.trim()) })
            Log.i("ROYAL_PROFILE", "set_my_nickname rpc_succeeded return_type=void response_empty=${result.data.isEmpty()}")
        } catch (failure: Throwable) {
            val restError = generateSequence(failure) { it.cause }.filterIsInstance<PostgrestRestException>().firstOrNull()
            Log.e("ROYAL_PROFILE", "set_my_nickname rpc_failed exception=${failure::class.java.simpleName} code=${restError?.code ?: "none"}")
            throw failure
        }
    }

    override suspend fun uploadAvatar(bytes: ByteArray, contentType: String): User {
        require(bytes.isNotEmpty() && bytes.size <= 5 * 1024 * 1024) { "Изображение должно быть не больше 5 МБ." }
        val extension = when (contentType.lowercase()) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> error("Выберите изображение JPG, PNG или WebP.")
        }
        val userId = currentUserId() ?: error("Сначала войдите в аккаунт.")
        val oldPath = getProfileDto().avatarUrl?.takeIf { !it.startsWith("http://") && !it.startsWith("https://") }
        val newPath = "$userId/${UUID.randomUUID()}.$extension"
        client.storage.from(avatarBucket).upload(newPath, bytes) {
            upsert = true
            this.contentType = ContentType.parse(contentType)
        }
        try {
            client.postgrest.rpc("set_my_avatar", buildJsonObject { put("p_object_path", newPath) })
        } catch (failure: Throwable) {
            runCatching { client.storage.from(avatarBucket).delete(newPath) }
            throw failure
        }
        if (oldPath != null && oldPath != newPath) runCatching { client.storage.from(avatarBucket).delete(oldPath) }
        return getProfile()
    }

    override suspend fun deleteAvatar(): User {
        val oldPath = getProfileDto().avatarUrl?.takeIf { !it.startsWith("http://") && !it.startsWith("https://") }
        client.postgrest.rpc("set_my_avatar", buildJsonObject { put("p_object_path", JsonNull) })
        if (oldPath != null) runCatching { client.storage.from(avatarBucket).delete(oldPath) }
        return getProfile()
    }

    override suspend fun downloadAvatar(path: String): ByteArray =
        client.storage.from(avatarBucket).downloadAuthenticated(path)
}
