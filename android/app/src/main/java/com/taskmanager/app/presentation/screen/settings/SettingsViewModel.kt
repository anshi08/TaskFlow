package com.taskmanager.app.presentation.screen.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val dataStore: DataStore<Preferences>) : ViewModel() {
    private val KEY_NOTIF    = booleanPreferencesKey("notif_enabled")
    private val KEY_DARK     = booleanPreferencesKey("dark_mode")
    private val KEY_SOUND    = booleanPreferencesKey("sound_enabled")

    private val _notifEnabled = MutableStateFlow(true)
    private val _darkMode     = MutableStateFlow(false)
    private val _soundEnabled = MutableStateFlow(true)

    val notifEnabled = _notifEnabled.asStateFlow()
    val darkMode     = _darkMode.asStateFlow()
    val soundEnabled = _soundEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                _notifEnabled.value = prefs[KEY_NOTIF] ?: true
                _darkMode.value     = prefs[KEY_DARK]  ?: false
                _soundEnabled.value = prefs[KEY_SOUND] ?: true
            }
        }
    }

    fun toggleNotif() = save(KEY_NOTIF, !_notifEnabled.value)
    fun toggleDark()  = save(KEY_DARK,  !_darkMode.value)
    fun toggleSound() = save(KEY_SOUND, !_soundEnabled.value)

    private fun save(key: Preferences.Key<Boolean>, value: Boolean) = viewModelScope.launch {
        dataStore.edit { it[key] = value }
    }
}
