package cz.mendelup.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

class DataStoreRepositoryImpl(private val context: Context) : IDataStoreRepository {

    override suspend fun setLoginSuccessful() {
        val preferencesKey = booleanPreferencesKey(DataStoreConstants.LOGIN_SUCCESSFUL)
        context.dataStore.edit { preferences ->
            preferences[preferencesKey] = true
        }
    }

    // TODO change default to false
    override suspend fun getLoginSuccessful(): Boolean {
        return try {
            val preferencesKey = booleanPreferencesKey(DataStoreConstants.LOGIN_SUCCESSFUL)
            val preferences = context.dataStore.data.first()
            if (!preferences.contains(preferencesKey))
                true
            else
                preferences[preferencesKey]!!
        } catch (e: Exception) {
            e.printStackTrace()
            true
        }
    }

    override suspend fun setWelcomeShown(shown: Boolean) {
        val preferencesKey = booleanPreferencesKey(DataStoreConstants.WELCOME_SHOWN)
        context.dataStore.edit { preferences ->
            preferences[preferencesKey] = shown
        }
    }

    override suspend fun isWelcomeShown(): Boolean {
        return try {
            val preferencesKey = booleanPreferencesKey(DataStoreConstants.WELCOME_SHOWN)
            val preferences = context.dataStore.data.first()
            preferences[preferencesKey] ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
