package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.User

interface AccountRepository {
    val isConfigured: Boolean

    fun currentUserId(): String?

    suspend fun signUp(email: String, password: String)

    suspend fun signIn(email: String, password: String)

    suspend fun signOut()

    suspend fun getProfile(): User

    suspend fun isCurrentUserAdmin(): Boolean = getProfile().role == "admin"

    suspend fun updateNickname(nickname: String)

    suspend fun uploadAvatar(bytes: ByteArray, contentType: String): User

    suspend fun deleteAvatar(): User

    suspend fun downloadAvatar(path: String): ByteArray
}
