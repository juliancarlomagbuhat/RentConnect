package com.example.boardinghouse.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "boarding_house_preferences")

class PreferencesStore(private val context: Context) {
    private val roleKey = stringPreferencesKey("last_selected_role")
    private val onboardingKey = booleanPreferencesKey("onboarding_complete")
    private val presenceConsentKey = booleanPreferencesKey("presence_consent")

    val lastRole: Flow<String?> = context.dataStore.data.map { it[roleKey] }
    val presenceConsent: Flow<Boolean> = context.dataStore.data.map { it[presenceConsentKey] ?: false }

    suspend fun saveLastRole(role: String) {
        context.dataStore.edit { it[roleKey] = role }
    }
    suspend fun setOnboardingComplete(value: Boolean) {
        context.dataStore.edit { it[onboardingKey] = value }
    }
    suspend fun setPresenceConsent(value: Boolean) {
        context.dataStore.edit { it[presenceConsentKey] = value }
    }
}
