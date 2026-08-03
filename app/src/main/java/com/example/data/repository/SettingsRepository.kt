package com.example.data.repository

import com.example.data.dao.AppSettingsDao
import com.example.data.model.AppSettings
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDao: AppSettingsDao) {
    val settings: Flow<AppSettings?> = settingsDao.getSettings()

    suspend fun updateSettings(settings: AppSettings) {
        settingsDao.saveSettings(settings)
    }
}
