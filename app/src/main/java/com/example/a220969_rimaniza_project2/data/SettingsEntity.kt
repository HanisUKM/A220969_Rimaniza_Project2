package com.example.a220969_rimaniza_project2.data

import androidx.room.*
@Entity(tableName = "settings")
data class SettingsEntity(@PrimaryKey val id: Int = 1, val semester: Int = 1, val currentWeek: Int = 1, val totalSemesterWeeks: Int = 12, val darkMode: Boolean = false, val notificationsEnabled: Boolean = true)
