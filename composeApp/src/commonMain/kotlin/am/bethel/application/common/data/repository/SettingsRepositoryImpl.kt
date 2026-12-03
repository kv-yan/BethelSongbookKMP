package am.bethel.application.common.data.repository

import am.bethel.application.common.data.preferences.PreferencesKeys
import am.bethel.application.common.domain.repository.SettingsRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val themeIndexFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.THEME_INDEX] ?: 0
    }

    override val fontSizeFlow: Flow<Float> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.FONT_SIZE] ?: 16f
    }
    override val dataVersionFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DB_VERSION] ?: 1
    }

    override val isScreenKeepAwakeFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SCREEN_KEEP_AWAKE] ?: false
    }

    override val selectedTabIndexFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[PreferencesKeys.SELECTED_TAB_INDEX] ?: 0
    }

    override suspend fun setThemeIndex(value: Int) {
        dataStore.edit { it[PreferencesKeys.THEME_INDEX] = value }
    }

    override suspend fun setFontSize(value: Float) {
        dataStore.edit { it[PreferencesKeys.FONT_SIZE] = value }
    }

    override suspend fun setDataVersion(value: Int) {
        dataStore.edit { it[PreferencesKeys.DB_VERSION] = value }
    }

    override suspend fun setScreenKeepAwake(value: Boolean) {
        dataStore.edit { it[PreferencesKeys.SCREEN_KEEP_AWAKE] = value }
    }

    override suspend fun setSelectedTabIndex(value: Int) {
        dataStore.edit { it[PreferencesKeys.SELECTED_TAB_INDEX] = value }
    }
}
