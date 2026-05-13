package com.taskmanager.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.taskmanager.app.data.remote.api.AuthApiService
import com.taskmanager.app.data.remote.dto.*
import com.taskmanager.app.domain.model.User
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApiService,
    private val dataStore: DataStore<Preferences>
) {
    private val ACCESS_TOKEN  = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    private val USER_ID       = stringPreferencesKey("user_id")
    private val USER_NAME     = stringPreferencesKey("user_name")
    private val USER_EMAIL    = stringPreferencesKey("user_email")
    private val ONBOARDING    = stringPreferencesKey("onboarding_done")

    val isLoggedIn get() = dataStore.data.map { it[ACCESS_TOKEN] != null }

    suspend fun getAccessToken() = dataStore.data.firstOrNull()?.get(ACCESS_TOKEN)

    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val res = api.login(LoginRequest(email, password))
        val body = res.body()?.data ?: error(res.body()?.message ?: "Login failed")
        saveAuth(body)
        User(body.user.id, body.user.email, body.user.fullName)
    }

    suspend fun register(fullName: String, email: String, password: String): Result<User> = runCatching {
        val res = api.register(RegisterRequest(fullName, email, password))
        val body = res.body()?.data ?: error(res.body()?.message ?: "Registration failed")
        saveAuth(body)
        User(body.user.id, body.user.email, body.user.fullName)
    }

    suspend fun logout() {
        val token = dataStore.data.firstOrNull()?.get(REFRESH_TOKEN)
        if (token != null) runCatching { api.logout(RefreshRequest(token)) }
        dataStore.edit { it.clear() }
    }

    suspend fun markOnboardingDone() = dataStore.edit { it[ONBOARDING] = "true" }
    suspend fun isOnboardingDone()   = dataStore.data.firstOrNull()?.get(ONBOARDING) == "true"

    suspend fun getUserName()  = dataStore.data.firstOrNull()?.get(USER_NAME)  ?: ""
    suspend fun getUserEmail() = dataStore.data.firstOrNull()?.get(USER_EMAIL) ?: ""

    suspend fun updateFcmToken(token: String) {
        runCatching { api.updateFcmToken(FcmTokenRequest(token)) }
    }

    suspend fun getCurrentUser(): User? {
        val prefs = dataStore.data.firstOrNull() ?: return null
        val id    = prefs[USER_ID]    ?: return null
        val name  = prefs[USER_NAME]  ?: return null
        val email = prefs[USER_EMAIL] ?: return null
        return User(id, email, name)
    }

    private suspend fun saveAuth(data: AuthResponse) {
        dataStore.edit {
            it[ACCESS_TOKEN]  = data.accessToken
            it[REFRESH_TOKEN] = data.refreshToken
            it[USER_ID]       = data.user.id
            it[USER_NAME]     = data.user.fullName
            it[USER_EMAIL]    = data.user.email
        }
    }
}
