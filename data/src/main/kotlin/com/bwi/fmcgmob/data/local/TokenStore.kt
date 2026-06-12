package com.bwi.fmcgmob.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bwi.fmcgmob.domain.model.User
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("fmcg_session")

class TokenStore(
    private val context: Context,
) {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val userAdapter = moshi.adapter(StoredUser::class.java)

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var cachedUser: User? = null

    suspend fun saveSession(token: String, user: User) {
        cachedToken = token
        cachedUser = user
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER] = userAdapter.toJson(
                StoredUser(user.id, user.name, user.email, user.phone, user.role),
            )
        }
    }

    suspend fun clear() {
        cachedToken = null
        cachedUser = null
        context.dataStore.edit { it.clear() }
    }

    suspend fun getToken(): String? {
        val cached = cachedToken
        if (cached != null) return cached
        val token = context.dataStore.data.map { it[KEY_TOKEN] }.first()
        cachedToken = token
        return token
    }

    suspend fun getUser(): User? {
        val cached = cachedUser
        if (cached != null) return cached
        val json = context.dataStore.data.map { it[KEY_USER] }.first() ?: return null
        val stored = userAdapter.fromJson(json) ?: return null
        val user = User(stored.id, stored.name, stored.email, stored.phone, stored.role)
        cachedUser = user
        return user
    }

    suspend fun isLoggedIn(): Boolean = getToken()?.isNotBlank() == true

    private data class StoredUser(
        val id: Long,
        val name: String,
        val email: String,
        val phone: String?,
        val role: String,
    )

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USER = stringPreferencesKey("user")
    }
}
