package com.vtc.kas.prefs

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("vtc_prefs")

object Keys {
    val MONTHLY_AMOUNT = intPreferencesKey("monthly_amount") // default 20000
    val SEEDED = booleanPreferencesKey("seeded")
}

class Prefs(private val context: Context) {
    val monthlyAmount = context.ds.data.map { it[Keys.MONTHLY_AMOUNT] ?: 20000 }
    suspend fun setMonthlyAmount(value: Int) = context.ds.edit { it[Keys.MONTHLY_AMOUNT] = value }
    val seeded = context.ds.data.map { it[Keys.SEEDED] ?: false }
    suspend fun setSeeded(value: Boolean) = context.ds.edit { it[Keys.SEEDED] = value }
}
