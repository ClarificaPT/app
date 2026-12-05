package com.example.clarifica.core.ui.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

@Singleton
class UserPreferencesManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_AGE = intPreferencesKey("user_age")
        val USER_GENDER = stringPreferencesKey("user_gender")

        val USE_BIOMETRICS = booleanPreferencesKey("use_biometrics")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED] ?: false
        }

    val userAge: Flow<Int?> = context.dataStore.data.map { it[USER_AGE] }
    val userGender: Flow<String?> = context.dataStore.data.map { it[USER_GENDER] }
    val useBiometrics: Flow<Boolean> = context.dataStore.data.map { it[USE_BIOMETRICS] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveUserProfile(age: Int, gender: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_AGE] = age
            preferences[USER_GENDER] = gender
        }
    }

    suspend fun setUseBiometrics(use: Boolean) {
        context.dataStore.edit { preferences -> preferences[USE_BIOMETRICS] = use }
    }
}