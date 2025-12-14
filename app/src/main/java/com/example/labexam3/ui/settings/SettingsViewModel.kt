package com.example.labexam3.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.preference.PreferenceManager

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(application)

    fun getCurrentCurrency(): String {
        return sharedPreferences.getString(CURRENCY_KEY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    }

    fun setCurrency(currency: String) {
        sharedPreferences.edit().putString(CURRENCY_KEY, currency).apply()
    }

    companion object {
        private const val CURRENCY_KEY = "currency_preference"
        private const val DEFAULT_CURRENCY = "LKR"
    }
} 