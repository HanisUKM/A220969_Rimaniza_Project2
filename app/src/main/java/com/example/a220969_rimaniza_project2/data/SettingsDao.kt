package com.example.a220969_rimaniza_project2.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    fun observe(): Flow<SettingsEntity?>
    @Upsert suspend fun save(value: SettingsEntity)
}
