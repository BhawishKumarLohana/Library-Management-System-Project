package com.example.assignment_03

import android.R
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object DataStoreInstance {
    private val Context.dataStore : DataStore<Preferences>
            by preferencesDataStore(name="settings")
    val TOKEN = stringPreferencesKey("jwt_token")
    val FIRST_NAME = stringPreferencesKey("first_name")
    val LAST_NAME = stringPreferencesKey("last_name")
    val EMAIL = stringPreferencesKey("email")
    val ROLE = stringPreferencesKey("role")

    val DARK_MODE = booleanPreferencesKey("dark_mode")

    suspend fun saveBooleanPreferences(
        context: Context,
        key: Preferences.Key<Boolean>,
        value: Boolean
    ) {
        context.dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    fun getBooleanPreferences(context: Context, key: Preferences.Key<Boolean>): Flow<Boolean?> {
        return context.dataStore.data.map { preferences ->
            preferences[key]
        }
    }

    suspend fun saveFirstName(context: Context,first_name:String){
        context.dataStore.edit {
                preferences -> preferences[FIRST_NAME]  = first_name
        }
    }
    fun getFirstName(context: Context): Flow<String?> {
        return context.dataStore.data.map{
                preferences -> preferences[FIRST_NAME]
        }
    }
    suspend fun saveLastName(context: Context,last_name:String){
        context.dataStore.edit {
                preferences -> preferences[LAST_NAME]  = last_name
        }
    }
    fun getLastName(context: Context): Flow<String?> {
        return context.dataStore.data.map{
                preferences -> preferences[LAST_NAME]
        }
    }

    suspend fun saveEmail(context: Context,email:String){
        context.dataStore.edit {
                preferences -> preferences[EMAIL]  = email
        }
    }
    fun getEmail(context: Context): Flow<String?> {
        return context.dataStore.data.map{
                preferences -> preferences[EMAIL]
        }
    }

    suspend fun saveRole(context: Context,role:String){
        context.dataStore.edit {
                preferences -> preferences[ROLE]  = role
        }
    }
    fun getRole(context: Context): Flow<String?> {
        return context.dataStore.data.map{
                preferences -> preferences[ROLE]
        }
    }

    suspend fun saveToken(context: Context,token:String){
        context.dataStore.edit {
            preferences -> preferences[TOKEN]  = token
        }
    }
    fun getToken(context: Context): Flow<String?> {
        return context.dataStore.data.map{
            preferences -> preferences[TOKEN]
        }
    }
    suspend fun clearToken(context: Context){
        context.dataStore.edit {
            preferences -> preferences.remove(TOKEN)
        }
    }
    suspend fun clearAll(context: Context) {
        Log.d("LOGOUT_DEBUG", "clearAll() called")
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN)
            prefs.remove(EMAIL)
            prefs.remove(FIRST_NAME)
            prefs.remove(LAST_NAME)
            prefs.remove(ROLE)
            prefs.remove(DARK_MODE)
        }
    }
}